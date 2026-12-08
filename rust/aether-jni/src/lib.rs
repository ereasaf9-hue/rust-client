//! JNI surface for `com.aether.client.core.AetherCore`.
//!
//! Design rules:
//! * One call per user action - no chatty getters crossing the boundary.
//! * Every response is a single JSON document `{"ok":..,"error":..,"data":..}`,
//!   so Kotlin can parse it once and never deal with nullable primitives.
//! * Panics are caught and converted to `ok:false` instead of aborting the app.

use std::panic::{catch_unwind, AssertUnwindSafe};
use std::sync::{Mutex, OnceLock, RwLock};

use aether_core::config::{AetherConfig, ConfigStore, LoadOutcome};
use aether_core::hud::{self, HudLayout};
use aether_core::i18n::{self, Language, Strings};
use aether_core::stats::{CpsCounter, FrameStats};
use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use serde_json::{json, Value};

/// Active configuration store. `ConfigStore` is just a directory handle, so it is
/// cheap to clone out of the lock; re-initialising (tests, restored data) simply
/// replaces the handle instead of being a one-shot operation.
static STORE: RwLock<Option<ConfigStore>> = RwLock::new(None);

fn store() -> Option<ConfigStore> {
    STORE.read().ok().and_then(|guard| guard.clone())
}

fn install_store(store: ConfigStore) {
    if let Ok(mut guard) = STORE.write() {
        *guard = Some(store);
    }
}

fn ok(data: Value) -> String {
    json!({ "ok": true, "error": Value::Null, "data": data }).to_string()
}

fn err(message: impl Into<String>) -> String {
    json!({ "ok": false, "error": message.into(), "data": Value::Null }).to_string()
}

fn respond<F>(f: F) -> String
where
    F: FnOnce() -> Result<Value, String> + std::panic::UnwindSafe,
{
    match catch_unwind(AssertUnwindSafe(f)) {
        Ok(Ok(v)) => ok(v),
        Ok(Err(e)) => err(e),
        Err(_) => err("native panic"),
    }
}

fn java_string(env: &mut JNIEnv, value: String) -> jstring {
    match env.new_string(value) {
        Ok(s) => s.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

fn read_string(env: &mut JNIEnv, value: &JString) -> String {
    env.get_string(value)
        .map(|s| s.into())
        .unwrap_or_else(|_| String::new())
}

fn outcome_json(outcome: LoadOutcome) -> Value {
    json!({
        "config": outcome.config,
        "warnings": outcome.warnings,
        "recovered_from_backup": outcome.recovered_from_backup,
        "used_defaults": outcome.used_defaults,
    })
}

/// JSON contract for `FrameSnapshot` in Kotlin. Kept as a pure function so the
/// key names can be unit-tested without a JVM.
fn frame_snapshot_json(stats: &FrameStats) -> Value {
    json!({
        "instant": stats.instant_fps(),
        "average": stats.average_fps(),
        "min": stats.min_fps(),
        "average_frame_ms": stats.average_frame_ms(),
        "p99_frame_ms": stats.percentile_frame_ms(0.99),
        "jank_ratio": stats.jank_ratio(),
        "frames": stats.total_frames(),
        "history": stats.history(64),
    })
}

fn config_json(cfg: &AetherConfig) -> Value {
    serde_json::to_value(cfg).unwrap_or(Value::Null)
}

// ---------------------------------------------------------------------------
// Lifecycle
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeVersion(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = ok(json!({
        "core": aether_core::CORE_VERSION,
        "build": aether_core::core_build_id(),
        "schema": aether_core::SCHEMA_VERSION,
    }));
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeInit(
    mut env: JNIEnv,
    _class: JClass,
    dir: JString,
) -> jstring {
    let dir = read_string(&mut env, &dir);
    let out = respond(move || {
        let config_dir = std::path::PathBuf::from(&dir).join("config");
        let store = ConfigStore::new(config_dir);
        let outcome = store.load_with_recovery();
        let _ = store.save(&outcome.config);
        install_store(store);
        Ok(outcome_json(outcome))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeLoad(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = respond(|| {
        let store = store().ok_or("core not initialised")?;
        Ok(outcome_json(store.load_with_recovery()))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeSave(
    mut env: JNIEnv,
    _class: JClass,
    payload: JString,
) -> jstring {
    let payload = read_string(&mut env, &payload);
    let out = respond(move || {
        let store = store().ok_or("core not initialised")?;
        let cfg = AetherConfig::from_json(&payload).map_err(|e| e.to_string())?;
        store.save(&cfg).map_err(|e| e.to_string())?;
        Ok(json!({ "saved": true, "schema": cfg.schema_version }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeReset(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = respond(|| {
        let store = store().ok_or("core not initialised")?;
        store.wipe().map_err(|e| e.to_string())?;
        let cfg = AetherConfig::default();
        store.save(&cfg).map_err(|e| e.to_string())?;
        Ok(config_json(&cfg))
    });
    java_string(&mut env, out)
}

// ---------------------------------------------------------------------------
// Validation / import / export
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeValidate(
    mut env: JNIEnv,
    _class: JClass,
    payload: JString,
) -> jstring {
    let payload = read_string(&mut env, &payload);
    let out = respond(move || {
        let cfg = AetherConfig::from_json(&payload).map_err(|e| e.to_string())?;
        Ok(json!({ "valid": true, "config": cfg }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeImport(
    mut env: JNIEnv,
    _class: JClass,
    payload: JString,
) -> jstring {
    let payload = read_string(&mut env, &payload);
    let out = respond(move || {
        let store = store().ok_or("core not initialised")?;
        let cfg = store.import_json(&payload).map_err(|e| e.to_string())?;
        Ok(config_json(&cfg))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeExport(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = respond(|| {
        let store = store().ok_or("core not initialised")?;
        let outcome = store.load_with_recovery();
        Ok(json!({ "json": store.export_json(&outcome.config) }))
    });
    java_string(&mut env, out)
}

// ---------------------------------------------------------------------------
// Profiles
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeProfiles(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = respond(|| {
        let store = store().ok_or("core not initialised")?;
        let outcome = store.load_with_recovery();
        let mut profiles = store.list_profiles();
        if !profiles.iter().any(|p| p == &outcome.config.active_profile) {
            profiles.insert(0, outcome.config.active_profile.clone());
        }
        Ok(json!({ "active": outcome.config.active_profile, "profiles": profiles }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeSaveProfile(
    mut env: JNIEnv,
    _class: JClass,
    name: JString,
) -> jstring {
    let name = read_string(&mut env, &name);
    let out = respond(move || {
        let store = store().ok_or("core not initialised")?;
        let outcome = store.load_with_recovery();
        let saved = store
            .save_profile(&name, &outcome.config)
            .map_err(|e| e.to_string())?;
        Ok(json!({ "name": saved }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeActivateProfile(
    mut env: JNIEnv,
    _class: JClass,
    name: JString,
) -> jstring {
    let name = read_string(&mut env, &name);
    let out = respond(move || {
        let store = store().ok_or("core not initialised")?;
        let mut cfg = store.load_profile(&name).map_err(|e| e.to_string())?;
        cfg.active_profile = name.clone();
        store.save(&cfg).map_err(|e| e.to_string())?;
        Ok(config_json(&cfg))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeDeleteProfile(
    mut env: JNIEnv,
    _class: JClass,
    name: JString,
) -> jstring {
    let name = read_string(&mut env, &name);
    let out = respond(move || {
        let store = store().ok_or("core not initialised")?;
        store.delete_profile(&name).map_err(|e| e.to_string())?;
        // Deleting the profile you are using must not leave the app pointing at
        // a file that no longer exists.
        let outcome = store.load_with_recovery();
        let mut cfg = outcome.config;
        if cfg.active_profile == name {
            cfg.active_profile = "default".to_string();
            store.save(&cfg).map_err(|e| e.to_string())?;
        }
        Ok(json!({ "deleted": true, "active_profile": cfg.active_profile }))
    });
    java_string(&mut env, out)
}

// ---------------------------------------------------------------------------
// HUD math
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeHudSnap(
    mut env: JNIEnv,
    _class: JClass,
    payload: JString,
) -> jstring {
    let payload = read_string(&mut env, &payload);
    let out = respond(move || {
        let req: Value = serde_json::from_str(&payload).map_err(|e| e.to_string())?;
        let layout: HudLayout =
            serde_json::from_value(req.get("layout").cloned().unwrap_or(Value::Null))
                .map_err(|e| e.to_string())?;
        let id = req.get("id").and_then(Value::as_str).unwrap_or_default();
        let x = req.get("x").and_then(Value::as_f64).unwrap_or(0.0) as f32;
        let y = req.get("y").and_then(Value::as_f64).unwrap_or(0.0) as f32;
        let w = req.get("w").and_then(Value::as_f64).unwrap_or(0.0) as f32;
        let h = req.get("h").and_then(Value::as_f64).unwrap_or(0.0) as f32;
        let threshold = req.get("threshold").and_then(Value::as_f64).unwrap_or(6.0) as f32;
        let result = layout.snap_rect(id, x, y, w, h, threshold);
        Ok(serde_json::to_value(result).unwrap_or(Value::Null))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeHudClamp(
    mut env: JNIEnv,
    _class: JClass,
    payload: JString,
) -> jstring {
    let payload = read_string(&mut env, &payload);
    let out = respond(move || {
        let req: Value = serde_json::from_str(&payload).map_err(|e| e.to_string())?;
        let get = |k: &str| req.get(k).and_then(Value::as_f64).unwrap_or(0.0) as f32;
        let (x, y, w, h) = hud::clamp_rect(get("x"), get("y"), get("w"), get("h"));
        Ok(json!({ "x": x, "y": y, "w": w, "h": h }))
    });
    java_string(&mut env, out)
}

// ---------------------------------------------------------------------------
// Localization
// ---------------------------------------------------------------------------

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeStrings(
    mut env: JNIEnv,
    _class: JClass,
    lang: JString,
    tr_catalog: JString,
    en_catalog: JString,
) -> jstring {
    let lang = read_string(&mut env, &lang);
    let tr = read_string(&mut env, &tr_catalog);
    let en = read_string(&mut env, &en_catalog);
    let out = respond(move || {
        let language = Language::from_code(&lang).unwrap_or(Language::English);
        let english = Strings::from_json(Language::English, &en).map_err(|e| e.to_string())?;
        let selected = match language {
            Language::Turkish => {
                Strings::from_json(Language::Turkish, &tr).map_err(|e| e.to_string())?
            }
            Language::English => english.clone(),
        };
        let strings = selected.merged_with(&english);
        let map: Value = serde_json::from_str(&strings.to_json()).map_err(|e| e.to_string())?;
        Ok(json!({ "language": language.code(), "strings": map }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeResolveLocale(
    mut env: JNIEnv,
    _class: JClass,
    locale: JString,
) -> jstring {
    let locale = read_string(&mut env, &locale);
    let language = i18n::resolve(&locale);
    java_string(&mut env, language.code().to_string())
}

// ---------------------------------------------------------------------------
// Stateful statistics handles
//
// Frame and click statistics are updated at up to 240 Hz, so they must not
// cross the JNI boundary as JSON. Each monitor owns a `u64` handle and only
// the once-per-second snapshot is serialized.
// ---------------------------------------------------------------------------

use std::collections::HashMap;
use std::sync::atomic::{AtomicU64, Ordering};

static NEXT_HANDLE: AtomicU64 = AtomicU64::new(1);
static FRAME_MONITORS: OnceLock<Mutex<HashMap<u64, FrameStats>>> = OnceLock::new();
static CPS_MONITORS: OnceLock<Mutex<HashMap<u64, CpsCounter>>> = OnceLock::new();

fn frame_monitors() -> &'static Mutex<HashMap<u64, FrameStats>> {
    FRAME_MONITORS.get_or_init(|| Mutex::new(HashMap::new()))
}

fn cps_monitors() -> &'static Mutex<HashMap<u64, CpsCounter>> {
    CPS_MONITORS.get_or_init(|| Mutex::new(HashMap::new()))
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeFrameStatsCreate(
    _env: JNIEnv,
    _class: JClass,
    capacity: jni::sys::jint,
) -> jni::sys::jlong {
    let id = NEXT_HANDLE.fetch_add(1, Ordering::Relaxed);
    if let Ok(mut map) = frame_monitors().lock() {
        map.insert(id, FrameStats::new(capacity.max(8) as usize));
    }
    id as jni::sys::jlong
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeFrameStatsPush(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
    frame_ms: jni::sys::jfloat,
) -> jni::sys::jfloat {
    if let Ok(mut map) = frame_monitors().lock() {
        if let Some(stats) = map.get_mut(&(id as u64)) {
            stats.record(frame_ms);
            return stats.instant_fps();
        }
    }
    0.0
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeFrameStatsSnapshot(
    mut env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
) -> jstring {
    let out = respond(move || {
        let map = frame_monitors().lock().map_err(|_| "stats lock poisoned")?;
        let stats = map.get(&(id as u64)).ok_or("unknown monitor")?;
        Ok(frame_snapshot_json(stats))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeFrameStatsReset(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
) {
    if let Ok(mut map) = frame_monitors().lock() {
        if let Some(stats) = map.get_mut(&(id as u64)) {
            stats.reset();
        }
    }
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeFrameStatsDestroy(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
) {
    if let Ok(mut map) = frame_monitors().lock() {
        map.remove(&(id as u64));
    }
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeCpsCreate(
    _env: JNIEnv,
    _class: JClass,
    window_ms: jni::sys::jlong,
) -> jni::sys::jlong {
    let id = NEXT_HANDLE.fetch_add(1, Ordering::Relaxed);
    if let Ok(mut map) = cps_monitors().lock() {
        map.insert(id, CpsCounter::new(window_ms.max(200) as u64));
    }
    id as jni::sys::jlong
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeCpsPush(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
    now_ms: jni::sys::jlong,
) -> jni::sys::jint {
    if let Ok(mut map) = cps_monitors().lock() {
        if let Some(counter) = map.get_mut(&(id as u64)) {
            return counter.record(now_ms.max(0) as u64) as jni::sys::jint;
        }
    }
    0
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeCpsSnapshot(
    mut env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
    now_ms: jni::sys::jlong,
) -> jstring {
    let out = respond(move || {
        let map = cps_monitors().lock().map_err(|_| "stats lock poisoned")?;
        let counter = map.get(&(id as u64)).ok_or("unknown counter")?;
        Ok(json!({
            "cps": counter.cps(now_ms.max(0) as u64),
            "peak": counter.peak(),
            "total": counter.total(),
        }))
    });
    java_string(&mut env, out)
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeCpsReset(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
) {
    if let Ok(mut map) = cps_monitors().lock() {
        if let Some(counter) = map.get_mut(&(id as u64)) {
            counter.reset();
        }
    }
}

#[no_mangle]
pub extern "system" fn Java_com_aether_client_core_AetherCore_nativeCpsDestroy(
    _env: JNIEnv,
    _class: JClass,
    id: jni::sys::jlong,
) {
    if let Ok(mut map) = cps_monitors().lock() {
        map.remove(&(id as u64));
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    /// The Kotlin side decodes with `JsonNamingStrategy.SnakeCase`; any camelCase
    /// key silently falls back to the Kotlin default value, so this guards the
    /// boundary contract.
    #[test]
    fn frame_snapshot_uses_snake_case_keys() {
        let mut stats = FrameStats::new(64);
        stats.record(16.0);
        let value = frame_snapshot_json(&stats);
        let keys: Vec<&str> = value
            .as_object()
            .unwrap()
            .keys()
            .map(String::as_str)
            .collect();
        for key in [
            "instant",
            "average",
            "min",
            "average_frame_ms",
            "p99_frame_ms",
            "jank_ratio",
            "frames",
            "history",
        ] {
            assert!(keys.contains(&key), "missing {key} in {keys:?}");
        }
        for key in &keys {
            assert!(
                !key.chars().any(|c| c.is_ascii_uppercase()),
                "{key} must be snake_case"
            );
        }
    }

    #[test]
    fn load_outcome_uses_snake_case_keys() {
        let outcome = LoadOutcome {
            config: AetherConfig::default(),
            warnings: Vec::new(),
            recovered_from_backup: true,
            used_defaults: false,
        };
        let value = outcome_json(outcome);
        assert_eq!(value["recovered_from_backup"], json!(true));
        assert_eq!(value["used_defaults"], json!(false));
        assert!(value["config"].is_object());
    }

    #[test]
    fn ok_and_err_envelopes_have_a_stable_shape() {
        let good: Value = serde_json::from_str(&ok(json!({"x": 1}))).unwrap();
        assert_eq!(good["ok"], json!(true));
        assert!(good["error"].is_null());
        assert_eq!(good["data"]["x"], json!(1));

        let bad: Value = serde_json::from_str(&err("boom")).unwrap();
        assert_eq!(bad["ok"], json!(false));
        assert_eq!(bad["error"], json!("boom"));
    }

    #[test]
    fn strings_response_language_matches_catalog() {
        let strings = Strings::from_json(Language::Turkish, r#"{"a":"bir"}"#).unwrap();
        let en = Strings::from_json(Language::English, r#"{"b":"two"}"#).unwrap();
        let merged = strings.merged_with(&en);
        assert_eq!(merged.language().code(), "tr");
        assert_eq!(merged.get("b"), "two");
    }
}
