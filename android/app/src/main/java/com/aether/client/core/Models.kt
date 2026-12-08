package com.aether.client.core

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Mirror of `aether-core::config::AetherConfig`.
 *
 * Property names are mapped to the Rust schema by [AetherJson]'s snake_case
 * naming strategy, so no field is annotated by hand and the two sides cannot
 * drift apart silently. Every property has the same default as its Rust
 * counterpart; `encodeDefaults = true` keeps round-trips lossless.
 */
@Serializable
data class AetherConfig(
    val schemaVersion: Int = 2,
    val activeProfile: String = "default",
    val general: GeneralSettings = GeneralSettings(),
    val appearance: Appearance = Appearance(),
    val hud: HudLayout = HudLayout(),
    val modules: Map<String, ModuleState> = emptyMap(),
    val controls: ControlSettings = ControlSettings(),
    val performance: PerformanceSettings = PerformanceSettings(),
    val overlay: OverlaySettings = OverlaySettings(),
)

@Serializable
data class GeneralSettings(
    val language: String = LanguagePref.SYSTEM,
    val haptics: Boolean = true,
    val notifications: Boolean = true,
    val onboardingDone: Boolean = false,
    val animations: Boolean = true,
    val launchMinecraftPrompt: Boolean = true,
    val crashReporting: Boolean = false,
)

@Serializable
data class Appearance(
    val accent: String = "#8B5CF6",
    val uiScale: Float = 1f,
    val background: String = "midnight",
    val reduceMotion: Boolean = false,
    val showGlow: Boolean = true,
    val compactLists: Boolean = false,
)

@Serializable
data class PerformanceSettings(
    val mode: String = "balanced",
    val sampleIntervalMs: Int = 1000,
    val diagnosticLogging: Boolean = false,
    val keepScreenOn: Boolean = false,
)

@Serializable
data class ControlSettings(
    val sensitivity: Float = 1f,
    val horizontalSensitivity: Float = 1f,
    val verticalSensitivity: Float = 1f,
    val deadZone: Float = 0.05f,
    val invertX: Boolean = false,
    val invertY: Boolean = false,
    val smoothing: Float = 0.2f,
    val gyroEnabled: Boolean = false,
    val buttonSize: Float = 1f,
    val buttonOpacity: Float = 0.9f,
    val activePreset: String = "default",
)

@Serializable
data class OverlaySettings(
    val enabled: Boolean = false,
    val buttonSizeDp: Float = 52f,
    val opacity: Float = 0.92f,
    val positionX: Float = 0.88f,
    val positionY: Float = 0.42f,
    val haptics: Boolean = true,
    val hidden: Boolean = false,
    val panelScale: Float = 1f,
    val autoAttach: Boolean = true,
)

@Serializable
data class ModuleState(
    val enabled: Boolean = false,
    val favorite: Boolean = false,
    val settings: Map<String, JsonElement> = emptyMap(),
)

@Serializable
data class HudElement(
    val id: String,
    val kind: String,
    val label: String = "",
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val scale: Float = 1f,
    val opacity: Float = 1f,
    val textSize: Float = 13f,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val layer: Int = 0,
    val color: String = "#FFFFFF",
)

@Serializable
data class HudLayout(
    val grid: Float = 8f,
    val snap: Boolean = true,
    val guides: Boolean = true,
    val masterScale: Float = 1f,
    val masterOpacity: Float = 1f,
    val elements: List<HudElement> = defaultHudElements(),
)

fun defaultHudElements(): List<HudElement> = listOf(
    HudElement("fps", "fps", "", 8f, 8f, 92f, 22f, layer = 1),
    HudElement("cps", "cps", "", 260f, 8f, 92f, 22f, layer = 1),
    HudElement("coords", "coords", "", 8f, 740f, 150f, 22f, layer = 1),
    HudElement("keystrokes", "keystrokes", "", 268f, 690f, 84f, 72f, layer = 1),
    HudElement("crosshair", "crosshair", "", 168f, 378f, 24f, 24f, layer = 2),
    HudElement("health", "health", "", 8f, 40f, 120f, 12f, layer = 1),
)

object LanguagePref {
    const val SYSTEM = "system"
    const val TURKISH = "turkish"
    const val ENGLISH = "english"
}

object PerformanceModes {
    const val BALANCED = "balanced"
    const val PERFORMANCE = "performance"
    const val BATTERY_SAVER = "battery_saver"
    const val CUSTOM = "custom"
}

object BackgroundStyles {
    const val MIDNIGHT = "midnight"
    const val NEBULA = "nebula"
    const val MINIMAL = "minimal"
}

object Accents {
    val all = listOf(
        "#8B5CF6", // Rust Client violet (default)
        "#A855F7", // Bright violet
        "#6366F1", // Indigo
        "#0EA5E9", // Cyan
        "#22C55E", // Emerald
        "#F59E0B", // Amber
        "#EF4444", // Crimson
        "#EC4899", // Rose
    )
}
