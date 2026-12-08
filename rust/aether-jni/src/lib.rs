//! JNI surface for `com.aether.client.core.AetherCore`.
//!
//! Design rules:
//! * One call per user action - no chatty getters crossing the boundary.
//! * Every response is a single JSON document `{"ok":..,"error":..,"data":..}`,
//!   so Kotlin can parse it once and never deal with nullable primitives.
//! * Panics are caught and converted to `ok:false` instead of aborting the app.

use std::panic::{catch_unwind, AssertUnwindSafe};
use std::sync::{Mutex, MutexGuard, OnceLock};

use aether_core::config::{AetherConfig, ConfigStore, LoadOutcome};
use aether_core::hud::{self, HudLayout};
use aether_core::i18n::{self, Language, Strings};
use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use serde_json::{json, Value};

static STORE: OnceLock<Mutex<ConfigStore>> = OnceLock::new();

fn store() -> Option<MutexGuard<'static, ConfigStore>> {
    STORE.get().and_then(|m| m.lock().ok())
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
        "recoveredFromBackup": outcome.recovered_from_backup,
        "usedDefaults": outcome.used_defaults,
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
    let payload = json!({
        "core": aether_core::CORE_VERSION,
        "build": aether_core::core_build_id(),
        "schema": aether_core::SCHEMA_VERSION,
    })
    .to_string();
    java_string(&mut env, payload)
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
        STORE
            .set(Mutex::new(store))
            .map_err(|_| "core already initialised".to_string())?;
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
        let saved = store.save_profile(&name, &outcome.config).map_err(|e| e.to_string())?;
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
        Ok(json!({ "deleted": true }))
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
        let (catalog, raw) = match language {
            Language::Turkish => (Language::Turkish, tr),
            Language::English => (Language::English, en),
        };
        let strings = Strings::from_json(catalog, &raw).map_err(|e| e.to_string())?;
        let map: Value = serde_json::from_str(&strings.to_json()).map_err(|e| e.to_string())?;
        Ok(json!({ "language": catalog.code(), "strings": map }))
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

use aether_core::stats::{CpsCounter, FrameStats};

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
        Ok(json!({
            "instant": stats.instant_fps(),
            "average": stats.average_fps(),
            "min": stats.min_fps(),
            "averageFrameMs": stats.average_frame_ms(),
            "p99FrameMs": stats.percentile_frame_ms(0.99),
            "jankRatio": stats.jank_ratio(),
            "frames": stats.total_frames(),
            "history": stats.history(64),
        }))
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
