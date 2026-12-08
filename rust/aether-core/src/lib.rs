//! Aether Client core library.
//!
//! The core is deliberately free of Android dependencies so that every piece of
//! business logic can be unit tested on the host. It owns:
//!
//! * [`config`] - versioned JSON configuration, profiles, migration, recovery.
//! * [`hud`]    - HUD layout math: clamping, snapping, alignment guides, layering.
//! * [`stats`]  - allocation-light frame time and click statistics.
//! * [`i18n`]   - Turkish/English string catalogs and locale resolution.

pub mod config;
pub mod hud;
pub mod i18n;
pub mod stats;

pub use config::{AetherConfig, ConfigError, ConfigStore, LoadOutcome, SCHEMA_VERSION};
pub use hud::{HudElement, HudLayout, SnapResult};
pub use i18n::{Language, Strings};
pub use stats::{CpsCounter, FrameStats};

/// Semantic version of the Rust core, surfaced in the About screen.
pub const CORE_VERSION: &str = env!("CARGO_PKG_VERSION");

/// Short build fingerprint (compile-time), used by diagnostics.
pub fn core_build_id() -> &'static str {
    concat!(env!("CARGO_PKG_VERSION"), "-", env!("CARGO_PKG_NAME"))
}
