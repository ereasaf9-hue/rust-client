//! Versioned, defensive configuration engine.
//!
//! Every value that reaches the engine from disk or from an import is treated as
//! untrusted: it is deserialized with `#[serde(default)]`, migrated, and then
//! clamped by [`AetherConfig::validate`]. A malformed file can never crash the
//! application; the store falls back to its backup and finally to defaults.

use std::collections::BTreeMap;
use std::fmt;
use std::fs;
use std::io;
use std::path::{Path, PathBuf};

use serde::{Deserialize, Serialize};

use crate::hud::{HudElement, HudLayout};

/// Current on-disk schema version. Bump when a migration step is added.
pub const SCHEMA_VERSION: u32 = 2;

const MAX_PROFILE_BYTES: u64 = 512 * 1024;
const MAX_PROFILE_NAME: usize = 40;

// ---------------------------------------------------------------------------
// Errors
// ---------------------------------------------------------------------------

#[derive(Debug)]
pub enum ConfigError {
    Io(io::Error),
    Parse(String),
    UnsupportedVersion(u32),
    Invalid(String),
}

impl fmt::Display for ConfigError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            ConfigError::Io(e) => write!(f, "io error: {e}"),
            ConfigError::Parse(e) => write!(f, "invalid configuration: {e}"),
            ConfigError::UnsupportedVersion(v) => {
                write!(f, "configuration version {v} is newer than this build")
            }
            ConfigError::Invalid(e) => write!(f, "invalid configuration: {e}"),
        }
    }
}

impl std::error::Error for ConfigError {}

impl From<io::Error> for ConfigError {
    fn from(e: io::Error) -> Self {
        ConfigError::Io(e)
    }
}

// ---------------------------------------------------------------------------
// Settings blocks
// ---------------------------------------------------------------------------

#[derive(Serialize, Deserialize, Clone, Copy, Debug, PartialEq, Eq, Default)]
#[serde(rename_all = "snake_case")]
pub enum LanguagePreference {
    #[default]
    System,
    Turkish,
    English,
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct GeneralSettings {
    pub language: LanguagePreference,
    pub haptics: bool,
    pub notifications: bool,
    pub onboarding_done: bool,
    pub animations: bool,
    pub launch_minecraft_prompt: bool,
    pub crash_reporting: bool,
}

impl Default for GeneralSettings {
    fn default() -> Self {
        Self {
            language: LanguagePreference::System,
            haptics: true,
            notifications: true,
            onboarding_done: false,
            animations: true,
            launch_minecraft_prompt: true,
            crash_reporting: false,
        }
    }
}

#[derive(Serialize, Deserialize, Clone, Copy, Debug, PartialEq, Eq, Default)]
#[serde(rename_all = "snake_case")]
pub enum BackgroundStyle {
    #[default]
    Midnight,
    Nebula,
    Minimal,
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct Appearance {
    /// Accent color as `#RRGGBB`.
    pub accent: String,
    /// 0.85 ..= 1.15
    pub ui_scale: f32,
    pub background: BackgroundStyle,
    pub reduce_motion: bool,
    pub show_glow: bool,
    pub compact_lists: bool,
}

impl Default for Appearance {
    fn default() -> Self {
        Self {
            accent: "#8B5CF6".to_string(),
            ui_scale: 1.0,
            background: BackgroundStyle::Midnight,
            reduce_motion: false,
            show_glow: true,
            compact_lists: false,
        }
    }
}

#[derive(Serialize, Deserialize, Clone, Copy, Debug, PartialEq, Eq, Default)]
#[serde(rename_all = "snake_case")]
pub enum PerformanceMode {
    #[default]
    Balanced,
    Performance,
    BatterySaver,
    Custom,
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct PerformanceSettings {
    pub mode: PerformanceMode,
    /// Telemetry sampling period, milliseconds. 250 ..= 5000
    pub sample_interval_ms: u32,
    pub diagnostic_logging: bool,
    pub keep_screen_on: bool,
}

impl Default for PerformanceSettings {
    fn default() -> Self {
        Self {
            mode: PerformanceMode::Balanced,
            sample_interval_ms: 1000,
            diagnostic_logging: false,
            keep_screen_on: false,
        }
    }
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct ControlSettings {
    pub sensitivity: f32,
    pub horizontal_sensitivity: f32,
    pub vertical_sensitivity: f32,
    pub dead_zone: f32,
    pub invert_x: bool,
    pub invert_y: bool,
    /// 0 = raw, 1 = heavy smoothing
    pub smoothing: f32,
    pub gyro_enabled: bool,
    pub button_size: f32,
    pub button_opacity: f32,
    pub active_preset: String,
}

impl Default for ControlSettings {
    fn default() -> Self {
        Self {
            sensitivity: 1.0,
            horizontal_sensitivity: 1.0,
            vertical_sensitivity: 1.0,
            dead_zone: 0.05,
            invert_x: false,
            invert_y: false,
            smoothing: 0.2,
            gyro_enabled: false,
            button_size: 1.0,
            button_opacity: 0.9,
            active_preset: "default".to_string(),
        }
    }
}

/// Legacy fields retained only so existing v1 config files can be read safely.
/// The Android application no longer creates a system overlay window.
#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct OverlaySettings {
    pub enabled: bool,
    /// 40 ..= 72 dp
    pub button_size_dp: f32,
    /// 0.30 ..= 1.00
    pub opacity: f32,
    /// Normalized 0..1 position of the floating button centre.
    pub position_x: f32,
    pub position_y: f32,
    pub haptics: bool,
    /// When true the button stays hidden until re-enabled from the app.
    pub hidden: bool,
    /// 0.85 ..= 1.15
    pub panel_scale: f32,
    pub auto_attach: bool,
}

impl Default for OverlaySettings {
    fn default() -> Self {
        Self {
            enabled: false,
            button_size_dp: 52.0,
            opacity: 0.92,
            position_x: 0.88,
            position_y: 0.42,
            haptics: true,
            hidden: false,
            panel_scale: 1.0,
            auto_attach: true,
        }
    }
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq, Default)]
#[serde(default)]
pub struct ModuleState {
    pub enabled: bool,
    pub favorite: bool,
    pub settings: BTreeMap<String, serde_json::Value>,
}

#[derive(Serialize, Deserialize, Clone, Debug, PartialEq)]
#[serde(default)]
pub struct AetherConfig {
    pub schema_version: u32,
    pub active_profile: String,
    pub general: GeneralSettings,
    pub appearance: Appearance,
    pub hud: HudLayout,
    pub modules: BTreeMap<String, ModuleState>,
    pub controls: ControlSettings,
    pub performance: PerformanceSettings,
    pub overlay: OverlaySettings,
}

impl Default for AetherConfig {
    fn default() -> Self {
        Self {
            schema_version: SCHEMA_VERSION,
            active_profile: "default".to_string(),
            general: GeneralSettings::default(),
            appearance: Appearance::default(),
            hud: HudLayout::default(),
            modules: BTreeMap::new(),
            controls: ControlSettings::default(),
            performance: PerformanceSettings::default(),
            overlay: OverlaySettings::default(),
        }
    }
}

fn clamp01(v: f32, min: f32, max: f32) -> f32 {
    if v.is_nan() {
        return min;
    }
    v.max(min).min(max)
}

fn valid_hex_color(s: &str) -> bool {
    let b = s.as_bytes();
    b.len() == 7 && b[0] == b'#' && b[1..].iter().all(|c| c.is_ascii_hexdigit())
}

impl AetherConfig {
    /// Defensive normalization. Never fails; reports what it changed.
    pub fn validate(&mut self) -> Vec<String> {
        let mut warnings = Vec::new();

        if self.schema_version > SCHEMA_VERSION {
            warnings.push(format!(
                "schema {} is newer than supported {}",
                self.schema_version, SCHEMA_VERSION
            ));
        }
        self.schema_version = SCHEMA_VERSION;

        if self.active_profile.trim().is_empty() {
            self.active_profile = "default".to_string();
        }

        self.appearance.ui_scale = clamp01(self.appearance.ui_scale, 0.85, 1.15);
        if !valid_hex_color(&self.appearance.accent) {
            warnings.push("accent color was reset".to_string());
            self.appearance.accent = "#8B5CF6".to_string();
        }

        self.performance.sample_interval_ms = self.performance.sample_interval_ms.clamp(250, 5000);

        let c = &mut self.controls;
        c.sensitivity = clamp01(c.sensitivity, 0.1, 3.0);
        c.horizontal_sensitivity = clamp01(c.horizontal_sensitivity, 0.1, 3.0);
        c.vertical_sensitivity = clamp01(c.vertical_sensitivity, 0.1, 3.0);
        c.dead_zone = clamp01(c.dead_zone, 0.0, 0.4);
        c.smoothing = clamp01(c.smoothing, 0.0, 1.0);
        c.button_size = clamp01(c.button_size, 0.6, 1.6);
        c.button_opacity = clamp01(c.button_opacity, 0.2, 1.0);

        let o = &mut self.overlay;
        o.button_size_dp = clamp01(o.button_size_dp, 40.0, 72.0);
        o.opacity = clamp01(o.opacity, 0.30, 1.0);
        o.position_x = clamp01(o.position_x, 0.04, 0.96);
        o.position_y = clamp01(o.position_y, 0.06, 0.94);
        o.panel_scale = clamp01(o.panel_scale, 0.85, 1.15);
        // The former cross-app Android overlay is retired; imported or edited
        // legacy settings must not reactivate it.
        o.enabled = false;

        warnings.extend(self.hud.validate());

        // De-duplicate HUD element identifiers, keeping the first occurrence.
        let mut seen = std::collections::BTreeSet::new();
        self.hud.elements.retain(|e| {
            if e.id.trim().is_empty() {
                return false;
            }
            seen.insert(e.id.clone())
        });

        warnings
    }

    pub fn to_json_pretty(&self) -> String {
        serde_json::to_string_pretty(self).unwrap_or_else(|_| "{}".to_string())
    }

    /// Parse, migrate and validate an untrusted JSON document.
    pub fn from_json(raw: &str) -> Result<Self, ConfigError> {
        let mut cfg: AetherConfig =
            serde_json::from_str(raw).map_err(|e| ConfigError::Parse(e.to_string()))?;
        cfg.migrate()?;
        cfg.validate();
        Ok(cfg)
    }

    /// Apply schema migrations in place. Unknown newer versions are rejected.
    pub fn migrate(&mut self) -> Result<(), ConfigError> {
        if self.schema_version > SCHEMA_VERSION {
            return Err(ConfigError::UnsupportedVersion(self.schema_version));
        }
        // v0 -> v1: v0 had no `overlay` block and no per-element opacity.
        // `#[serde(default)]` already supplies those, so only the tag changes.
        if self.schema_version < 1 {
            self.schema_version = 1;
        }
        // v1 -> v2 retires the separate Android system overlay. Keep its
        // fields readable for compatibility, but never restore it as enabled.
        if self.schema_version < 2 {
            self.overlay.enabled = false;
            self.schema_version = 2;
        }
        Ok(())
    }

    pub fn module(&self, id: &str) -> ModuleState {
        self.modules.get(id).cloned().unwrap_or_default()
    }

    pub fn module_mut(&mut self, id: &str) -> &mut ModuleState {
        self.modules.entry(id.to_string()).or_default()
    }

    pub fn enabled_module_ids(&self) -> Vec<String> {
        self.modules
            .iter()
            .filter(|(_, s)| s.enabled)
            .map(|(k, _)| k.clone())
            .collect()
    }

    pub fn toggle_module(&mut self, id: &str) -> bool {
        let state = self.module_mut(id);
        state.enabled = !state.enabled;
        state.enabled
    }

    /// Rebuild the HUD layout to defaults while keeping appearance settings.
    pub fn reset_hud(&mut self) {
        self.hud = HudLayout::default();
    }

    /// Reset every module to its factory state.
    pub fn reset_modules(&mut self) {
        for state in self.modules.values_mut() {
            state.enabled = false;
            state.settings.clear();
        }
        self.hud = HudLayout::default();
    }

    pub fn hud_element(&self, id: &str) -> Option<&HudElement> {
        self.hud.elements.iter().find(|e| e.id == id)
    }

    pub fn hud_element_mut(&mut self, id: &str) -> Option<&mut HudElement> {
        self.hud.elements.iter_mut().find(|e| e.id == id)
    }
}

// ---------------------------------------------------------------------------
// Store
// ---------------------------------------------------------------------------

#[derive(Debug, Clone)]
pub struct LoadOutcome {
    pub config: AetherConfig,
    /// True when the primary file was unusable and the backup was used.
    pub recovered_from_backup: bool,
    /// True when no usable file existed at all.
    pub used_defaults: bool,
    pub warnings: Vec<String>,
}

/// File-backed configuration store rooted at a private app directory.
#[derive(Debug, Clone)]
pub struct ConfigStore {
    dir: PathBuf,
}

impl ConfigStore {
    pub fn new(dir: impl Into<PathBuf>) -> Self {
        Self { dir: dir.into() }
    }

    pub fn dir(&self) -> &Path {
        &self.dir
    }

    fn current_path(&self) -> PathBuf {
        self.dir.join("config.json")
    }

    fn backup_path(&self) -> PathBuf {
        self.dir.join("config.backup.json")
    }

    fn profiles_dir(&self) -> PathBuf {
        self.dir.join("profiles")
    }

    fn ensure_dir(&self) -> Result<(), ConfigError> {
        fs::create_dir_all(&self.dir)?;
        Ok(())
    }

    /// Read + migrate + validate. Corrupt or oversized files are rejected.
    pub fn load(&self) -> Result<AetherConfig, ConfigError> {
        let path = self.current_path();
        let meta = fs::metadata(&path)?;
        if meta.len() > MAX_PROFILE_BYTES {
            return Err(ConfigError::Invalid("configuration file too large".into()));
        }
        let raw = fs::read_to_string(&path)?;
        AetherConfig::from_json(&raw)
    }

    /// Load with backup recovery. This never returns an error.
    pub fn load_with_recovery(&self) -> LoadOutcome {
        let mut warnings = Vec::new();
        match self.load() {
            Ok(mut cfg) => {
                warnings.extend(cfg.validate());
                LoadOutcome {
                    config: cfg,
                    recovered_from_backup: false,
                    used_defaults: false,
                    warnings,
                }
            }
            Err(primary_err) => {
                warnings.push(format!("primary configuration unusable: {primary_err}"));
                match self.load_backup() {
                    Some(mut cfg) => {
                        warnings.extend(cfg.validate());
                        warnings.push("restored from backup".to_string());
                        LoadOutcome {
                            config: cfg,
                            recovered_from_backup: true,
                            used_defaults: false,
                            warnings,
                        }
                    }
                    None => {
                        let mut cfg = AetherConfig::default();
                        cfg.validate();
                        warnings.push("factory defaults applied".to_string());
                        LoadOutcome {
                            config: cfg,
                            recovered_from_backup: false,
                            used_defaults: true,
                            warnings,
                        }
                    }
                }
            }
        }
    }

    fn load_backup(&self) -> Option<AetherConfig> {
        let raw = fs::read_to_string(self.backup_path()).ok()?;
        AetherConfig::from_json(&raw).ok()
    }

    /// Atomic save: previous good file becomes the backup.
    pub fn save(&self, cfg: &AetherConfig) -> Result<(), ConfigError> {
        self.ensure_dir()?;
        let mut snapshot = cfg.clone();
        snapshot.validate();

        let json = serde_json::to_string_pretty(&snapshot)
            .map_err(|e| ConfigError::Parse(e.to_string()))?;

        let current = self.current_path();
        if current.exists() {
            let _ = fs::copy(&current, self.backup_path());
        }

        let tmp = self.dir.join("config.tmp");
        fs::write(&tmp, json.as_bytes())?;
        fs::rename(&tmp, &current)?;
        Ok(())
    }

    // -- profiles ----------------------------------------------------------

    fn profile_path(&self, name: &str) -> Result<PathBuf, ConfigError> {
        Ok(self
            .profiles_dir()
            .join(format!("{}.json", sanitize_profile_name(name)?)))
    }

    pub fn list_profiles(&self) -> Vec<String> {
        let mut out = Vec::new();
        let Ok(entries) = fs::read_dir(self.profiles_dir()) else {
            return out;
        };
        for entry in entries.flatten() {
            let path = entry.path();
            if path.extension().and_then(|e| e.to_str()) == Some("json") {
                if let Some(stem) = path.file_stem().and_then(|s| s.to_str()) {
                    out.push(stem.to_string());
                }
            }
        }
        out.sort();
        out
    }

    pub fn save_profile(&self, name: &str, cfg: &AetherConfig) -> Result<String, ConfigError> {
        let path = self.profile_path(name)?;
        if let Some(parent) = path.parent() {
            fs::create_dir_all(parent)?;
        }
        let mut snapshot = cfg.clone();
        snapshot.active_profile = sanitize_profile_name(name)?;
        snapshot.validate();
        let json = serde_json::to_string_pretty(&snapshot)
            .map_err(|e| ConfigError::Parse(e.to_string()))?;
        fs::write(path, json)?;
        Ok(snapshot.active_profile)
    }

    pub fn load_profile(&self, name: &str) -> Result<AetherConfig, ConfigError> {
        let path = self.profile_path(name)?;
        let raw = fs::read_to_string(path)?;
        AetherConfig::from_json(&raw)
    }

    pub fn delete_profile(&self, name: &str) -> Result<(), ConfigError> {
        let path = self.profile_path(name)?;
        if path.exists() {
            fs::remove_file(path)?;
        }
        Ok(())
    }

    /// Import a JSON document, validate it, persist it and return the snapshot.
    pub fn import_json(&self, raw: &str) -> Result<AetherConfig, ConfigError> {
        let cfg = AetherConfig::from_json(raw)?;
        self.save(&cfg)?;
        Ok(cfg)
    }

    pub fn export_json(&self, cfg: &AetherConfig) -> String {
        cfg.to_json_pretty()
    }

    /// Remove every managed file (used by "reset application settings").
    pub fn wipe(&self) -> Result<(), ConfigError> {
        if self.dir.exists() {
            fs::remove_dir_all(&self.dir)?;
        }
        self.ensure_dir()?;
        Ok(())
    }
}

/// Profile names are restricted to a filesystem-safe alphabet.
pub fn sanitize_profile_name(name: &str) -> Result<String, ConfigError> {
    let trimmed = name.trim();
    if trimmed.is_empty() {
        return Err(ConfigError::Invalid("profile name is empty".into()));
    }
    if trimmed.chars().count() > MAX_PROFILE_NAME {
        return Err(ConfigError::Invalid("profile name is too long".into()));
    }
    let cleaned: String = trimmed
        .chars()
        .map(|c| {
            if c.is_alphanumeric() || c == '-' || c == '_' || c == ' ' {
                c
            } else {
                '_'
            }
        })
        .collect();
    Ok(cleaned)
}

#[cfg(test)]
mod tests {
    use super::*;

    fn temp_store(tag: &str) -> ConfigStore {
        let nanos = std::time::SystemTime::now()
            .duration_since(std::time::UNIX_EPOCH)
            .unwrap()
            .as_nanos();
        let dir = std::env::temp_dir().join(format!("aether-test-{tag}-{nanos}"));
        ConfigStore::new(dir)
    }

    #[test]
    fn defaults_are_valid() {
        let mut cfg = AetherConfig::default();
        assert!(cfg.validate().is_empty());
        assert_eq!(cfg.schema_version, SCHEMA_VERSION);
    }

    #[test]
    fn clamps_out_of_range_values() {
        let mut cfg = AetherConfig::default();
        cfg.appearance.ui_scale = 99.0;
        cfg.overlay.opacity = -5.0;
        cfg.overlay.position_x = f32::NAN;
        cfg.controls.dead_zone = 7.0;
        cfg.performance.sample_interval_ms = 0;
        cfg.validate();
        assert_eq!(cfg.appearance.ui_scale, 1.15);
        assert_eq!(cfg.overlay.opacity, 0.30);
        assert!(cfg.overlay.position_x >= 0.0 && cfg.overlay.position_x <= 1.0);
        assert_eq!(cfg.controls.dead_zone, 0.4);
        assert_eq!(cfg.performance.sample_interval_ms, 250);
    }

    #[test]
    fn rejects_invalid_accent() {
        let mut cfg = AetherConfig::default();
        cfg.appearance.accent = "purple".into();
        cfg.validate();
        assert_eq!(cfg.appearance.accent, "#8B5CF6");
    }

    #[test]
    fn migrates_legacy_document() {
        let raw = r#"{"schema_version":0,"active_profile":"legacy"}"#;
        let cfg = AetherConfig::from_json(raw).unwrap();
        assert_eq!(cfg.schema_version, SCHEMA_VERSION);
        assert_eq!(cfg.active_profile, "legacy");
        assert!(cfg.overlay.button_size_dp >= 40.0);
    }

    #[test]
    fn rejects_future_schema() {
        let raw = format!(r#"{{"schema_version":{}}}"#, SCHEMA_VERSION + 1);
        assert!(matches!(
            AetherConfig::from_json(&raw),
            Err(ConfigError::UnsupportedVersion(_))
        ));
    }

    #[test]
    fn round_trips_through_disk() {
        let store = temp_store("roundtrip");
        let mut cfg = AetherConfig::default();
        cfg.appearance.accent = "#22C55E".into();
        cfg.overlay.enabled = true;
        store.save(&cfg).unwrap();
        let loaded = store.load().unwrap();
        assert_eq!(loaded.appearance.accent, "#22C55E");
        assert!(!loaded.overlay.enabled);
    }

    #[test]
    fn v1_overlay_configuration_migrates_to_inactive_legacy_state() {
        let raw = r#"{"schema_version":1,"overlay":{"enabled":true,"button_size_dp":60.0}}"#;
        let cfg = AetherConfig::from_json(raw).unwrap();
        assert_eq!(cfg.schema_version, 2);
        assert!(!cfg.overlay.enabled);
        assert_eq!(cfg.overlay.button_size_dp, 60.0);
    }

    #[test]
    fn recovers_from_corrupt_primary() {
        let store = temp_store("recovery");
        let cfg = AetherConfig::default();
        store.save(&cfg).unwrap();
        store.save(&cfg).unwrap(); // second save creates backup
        fs::write(store.current_path(), b"{ not json").unwrap();
        let outcome = store.load_with_recovery();
        assert!(outcome.recovered_from_backup);
        assert!(!outcome.used_defaults);
    }

    #[test]
    fn falls_back_to_defaults_when_empty() {
        let store = temp_store("empty");
        let outcome = store.load_with_recovery();
        assert!(outcome.used_defaults);
        assert_eq!(outcome.config.schema_version, SCHEMA_VERSION);
    }

    #[test]
    fn profile_lifecycle() {
        let store = temp_store("profiles");
        let mut cfg = AetherConfig::default();
        cfg.controls.sensitivity = 1.7;
        store.save_profile("Ranked PvP", &cfg).unwrap();
        store.save_profile("Casual", &cfg).unwrap();
        let names = store.list_profiles();
        assert_eq!(names, vec!["Casual".to_string(), "Ranked PvP".to_string()]);
        let loaded = store.load_profile("Ranked PvP").unwrap();
        assert!((loaded.controls.sensitivity - 1.7).abs() < 1e-6);
        store.delete_profile("Casual").unwrap();
        assert_eq!(store.list_profiles(), vec!["Ranked PvP".to_string()]);
    }

    #[test]
    fn rejects_unsafe_profile_names() {
        assert!(sanitize_profile_name("   ").is_err());
        assert_eq!(
            sanitize_profile_name("../../etc/passwd").unwrap(),
            "______etc_passwd"
        );
        assert!(sanitize_profile_name(&"x".repeat(41)).is_err());
    }

    #[test]
    fn import_rejects_garbage() {
        let store = temp_store("import");
        assert!(store.import_json("<html>").is_err());
    }
}
