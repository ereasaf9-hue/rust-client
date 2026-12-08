package com.aether.client.core

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull

enum class ModuleCategory(val key: String) {
    HUD("hud"),
    CONTROLS("controls"),
    VISUAL("visual"),
    UTILITY("utility"),
}

/**
 * How a module actually behaves on this build. Nothing here claims an in-game
 * hook: Android does not expose Minecraft's rendering, input or game state to a
 * companion app, so every value is explicit about what is and is not possible.
 */
enum class Availability {
    /** Fully functional inside Aether. */
    ACTIVE,

    /** Configurable and previewed in Aether's HUD editor; needs a game-side hook to appear in Minecraft. */
    PREVIEW,

    /** Requires game data that Android does not expose to third-party apps. */
    UNAVAILABLE,
}

enum class PerfImpact { NEGLIGIBLE, LOW, MEDIUM }

sealed interface SettingDef {
    val key: String
    val labelKey: String
}

data class ToggleSetting(
    override val key: String,
    override val labelKey: String,
    val default: Boolean = false,
) : SettingDef

data class SliderSetting(
    override val key: String,
    override val labelKey: String,
    val min: Float,
    val max: Float,
    val steps: Int = 0,
    val default: Float,
    val unit: String = "",
) : SettingDef

data class ChoiceSetting(
    override val key: String,
    override val labelKey: String,
    val options: List<String>,
    val default: String,
) : SettingDef

data class ModuleDef(
    val id: String,
    val category: ModuleCategory,
    val icon: String,
    val availability: Availability,
    val impact: PerfImpact,
    val settings: List<SettingDef> = emptyList(),
) {
    val nameKey: String get() = "module.$id.name"
    val descKey: String get() = "module.$id.desc"
    val reasonKey: String get() = "module.$id.reason"
}

object ModuleCatalog {

    val all: List<ModuleDef> = buildList {
        // ---------------------------------------------------------------- HUD
        add(ModuleDef("fps_counter", ModuleCategory.HUD, "speed", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("style", "setting.style", listOf("text", "pill", "bar"), "pill"),
            SliderSetting("text_size", "setting.text_size", 9f, 24f, 7, 13f, "sp"),
        )))
        add(ModuleDef("cps_counter", ModuleCategory.HUD, "touch_app", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("window", "setting.window", listOf("500", "1000", "2000"), "1000"),
            ChoiceSetting("style", "setting.style", listOf("text", "pill"), "pill"),
        )))
        add(ModuleDef("ping_display", ModuleCategory.HUD, "wifi_tethering", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("coordinates", ModuleCategory.HUD, "explore", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("direction", ModuleCategory.HUD, "navigation", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("keystrokes", ModuleCategory.HUD, "keyboard", Availability.PREVIEW, PerfImpact.LOW, listOf(
            ToggleSetting("show_mouse", "setting.show_mouse", true),
            SliderSetting("key_gap", "setting.key_gap", 2f, 10f, 4, 4f, "dp"),
        )))
        add(ModuleDef("armor_hud", ModuleCategory.HUD, "shield", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("health_display", ModuleCategory.HUD, "favorite", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("compass", ModuleCategory.HUD, "explore", Availability.UNAVAILABLE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("stopwatch", ModuleCategory.HUD, "timer", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ToggleSetting("auto_start", "setting.auto_start", false),
        )))
        add(ModuleDef("session_stats", ModuleCategory.HUD, "query_stats", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ToggleSetting("show_peak", "setting.show_peak", true),
        )))
        add(ModuleDef("custom_crosshair", ModuleCategory.HUD, "add", Availability.PREVIEW, PerfImpact.LOW, listOf(
            ChoiceSetting("preset", "setting.preset", listOf("dot", "cross", "circle", "diamond"), "cross"),
            SliderSetting("thickness", "setting.thickness", 1f, 6f, 5, 2f, "dp"),
        )))
        add(ModuleDef("custom_hud", ModuleCategory.HUD, "dashboard_customize", Availability.PREVIEW, PerfImpact.MEDIUM, listOf(
            ToggleSetting("rounded", "setting.rounded", true),
            SliderSetting("padding", "setting.padding", 2f, 12f, 5, 6f, "dp"),
        )))
        add(ModuleDef("hud_scaling", ModuleCategory.HUD, "zoom_out_map", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("scale", "setting.scale", 0.5f, 1.8f, 13, 1f, "x"),
        )))
        add(ModuleDef("hud_opacity", ModuleCategory.HUD, "opacity", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("opacity", "setting.opacity", 0.2f, 1f, 8, 1f, ""),
        )))
        add(ModuleDef("movable_hud", ModuleCategory.HUD, "open_with", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ToggleSetting("snap", "setting.snap_to_grid", true),
            ToggleSetting("guides", "setting.alignment_guides", true),
        )))

        // ----------------------------------------------------------- CONTROLS
        add(ModuleDef("gyroscope", ModuleCategory.CONTROLS, "screen_rotation", Availability.ACTIVE, PerfImpact.LOW, listOf(
            SliderSetting("sensitivity", "setting.sensitivity", 0.1f, 3f, 29, 1f, "x"),
            SliderSetting("dead_zone", "setting.dead_zone", 0f, 0.4f, 8, 0.05f, ""),
            ToggleSetting("invert_x", "setting.invert_x", false),
            ToggleSetting("invert_y", "setting.invert_y", false),
        )))
        add(ModuleDef("touch_sensitivity", ModuleCategory.CONTROLS, "touch_app", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.sensitivity", 0.1f, 3f, 29, 1f, "x"),
        )))
        add(ModuleDef("horizontal_sensitivity", ModuleCategory.CONTROLS, "swap_horiz", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.horizontal", 0.1f, 3f, 29, 1f, "x"),
        )))
        add(ModuleDef("vertical_sensitivity", ModuleCategory.CONTROLS, "swap_vert", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.vertical", 0.1f, 3f, 29, 1f, "x"),
        )))
        add(ModuleDef("dead_zone", ModuleCategory.CONTROLS, "radio_button_unchecked", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.dead_zone", 0f, 0.4f, 8, 0.05f, ""),
        )))
        add(ModuleDef("touch_layout", ModuleCategory.CONTROLS, "grid_view", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("layout", "setting.layout", listOf("classic", "compact", "split"), "classic"),
        )))
        add(ModuleDef("button_size", ModuleCategory.CONTROLS, "zoom_out_map", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.scale", 0.6f, 1.6f, 10, 1f, "x"),
        )))
        add(ModuleDef("button_opacity", ModuleCategory.CONTROLS, "opacity", Availability.PREVIEW, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.opacity", 0.2f, 1f, 8, 0.9f, ""),
        )))
        add(ModuleDef("hotbar_shortcuts", ModuleCategory.CONTROLS, "pin", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("preset", "setting.preset", listOf("default", "pvp", "build", "farm"), "default"),
            ToggleSetting("labels", "setting.show_labels", true),
        )))
        add(ModuleDef("control_profiles", ModuleCategory.CONTROLS, "tune", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("input_calibration", ModuleCategory.CONTROLS, "straighten", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))

        // ------------------------------------------------------------- VISUAL
        add(ModuleDef("purple_themes", ModuleCategory.VISUAL, "palette", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("theme", "setting.theme", listOf("aether", "midnight", "nebula"), "aether"),
        )))
        add(ModuleDef("accent_colors", ModuleCategory.VISUAL, "color_lens", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("hud_presets", ModuleCategory.VISUAL, "dashboard", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ChoiceSetting("preset", "setting.preset", listOf("minimal", "competitive", "full"), "minimal"),
        )))
        add(ModuleDef("crosshair_presets", ModuleCategory.VISUAL, "center_focus_strong", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("custom_backgrounds", ModuleCategory.VISUAL, "wallpaper", Availability.ACTIVE, PerfImpact.LOW, listOf(
            ChoiceSetting("style", "setting.style", listOf("midnight", "nebula", "minimal"), "midnight"),
        )))
        add(ModuleDef("ui_scale", ModuleCategory.VISUAL, "aspect_ratio", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("scale", "setting.scale", 0.85f, 1.15f, 6, 1f, "x"),
        )))
        add(ModuleDef("transparency", ModuleCategory.VISUAL, "opacity", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            SliderSetting("value", "setting.opacity", 0.4f, 1f, 6, 1f, ""),
        )))
        add(ModuleDef("animation_prefs", ModuleCategory.VISUAL, "animation", Availability.ACTIVE, PerfImpact.NEGLIGIBLE, listOf(
            ToggleSetting("enabled", "setting.animations", true),
        )))

        // ------------------------------------------------------------ UTILITY
        add(ModuleDef("multiple_configs", ModuleCategory.UTILITY, "folder_copy", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("config_import", ModuleCategory.UTILITY, "file_upload", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("config_export", ModuleCategory.UTILITY, "file_download", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("favorites", ModuleCategory.UTILITY, "star", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("module_search", ModuleCategory.UTILITY, "search", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("update_checker", ModuleCategory.UTILITY, "system_update", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
        add(ModuleDef("diagnostics", ModuleCategory.UTILITY, "monitor_heart", Availability.ACTIVE, PerfImpact.LOW))
        add(ModuleDef("local_backup", ModuleCategory.UTILITY, "backup", Availability.ACTIVE, PerfImpact.NEGLIGIBLE))
    }

    private val byId = all.associateBy { it.id }

    fun find(id: String): ModuleDef? = byId[id]

    fun inCategory(category: ModuleCategory): List<ModuleDef> = all.filter { it.category == category }

    fun search(query: String, strings: Strings): List<ModuleDef> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.id.contains(q) ||
                strings.t(it.nameKey).lowercase().contains(q) ||
                strings.t(it.descKey).lowercase().contains(q)
        }
    }
}

// ---------------------------------------------------------------------------
// Typed access to `ModuleState.settings`
// ---------------------------------------------------------------------------

fun Map<String, JsonElement>.boolValue(key: String, default: Boolean): Boolean =
    (this[key] as? JsonPrimitive)?.booleanOrNull ?: default

fun Map<String, JsonElement>.floatValue(key: String, default: Float): Float =
    (this[key] as? JsonPrimitive)?.floatOrNull ?: default

fun Map<String, JsonElement>.intValue(key: String, default: Int): Int =
    (this[key] as? JsonPrimitive)?.intOrNull ?: default

fun Map<String, JsonElement>.stringValue(key: String, default: String): String =
    (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content ?: default

fun JsonElement.asFloat(): Float = (this as? JsonPrimitive)?.floatOrNull ?: 0f

fun JsonElement.asBool(): Boolean = (this as? JsonPrimitive)?.booleanOrNull ?: false

fun JsonElement.asString(): String =
    (this as? JsonPrimitive)?.takeIf { it.isString }?.content ?: ""
