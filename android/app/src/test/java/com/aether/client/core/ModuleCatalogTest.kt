package com.aether.client.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleCatalogTest {

    private fun catalog(language: String): Set<String> {
        val text = AssetLocator.file("i18n/strings-$language.json").readText()
        return (Json.parseToJsonElement(text) as JsonObject).keys
    }

    @Test
    fun moduleIdsAreUnique() {
        val ids = ModuleCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyModuleHasANameDescriptionAndReason() {
        listOf("tr", "en").map(::catalog).forEach { keys ->
            ModuleCatalog.all.forEach { module ->
                listOf(module.nameKey, module.descKey).forEach { key ->
                    assertTrue("${module.id} missing $key", key in keys)
                }
                // Modules that cannot fully work must explain why; ACTIVE modules
                // have nothing to apologise for.
                if (module.availability != Availability.ACTIVE) {
                    assertTrue("${module.id} missing reason", module.reasonKey in keys)
                }
            }
        }
    }

    @Test
    fun settingsReferToTranslatedLabels() {
        val en = catalog("en")
        ModuleCatalog.all.flatMap { it.settings }.forEach { setting ->
            assertTrue("${setting.key} missing label ${setting.labelKey}", setting.labelKey in en)
        }
    }

    @Test
    fun sliderDefaultsSitInsideTheirRange() {
        ModuleCatalog.all.flatMap { it.settings }.filterIsInstance<SliderSetting>().forEach { slider ->
            assertTrue("${slider.key} min<max", slider.min < slider.max)
            assertTrue("${slider.key} default in range", slider.default in slider.min..slider.max)
        }
    }

    @Test
    fun choiceDefaultsAreOneOfTheOptions() {
        ModuleCatalog.all.flatMap { it.settings }.filterIsInstance<ChoiceSetting>().forEach { choice ->
            assertTrue("${choice.key} default '${choice.default}'", choice.default in choice.options)
        }
    }

    @Test
    fun activeModulesNeverDependOnGameData() {
        // ACTIVE means "works inside Aether today"; anything that needs Minecraft
        // internals must be PREVIEW or UNAVAILABLE.
        val gameDataModules = setOf("coordinates", "health_display", "armor_hud", "ping_display", "direction")
        ModuleCatalog.all.filter { it.id in gameDataModules }.forEach {
            assertEquals("${it.id} must not claim to be active", Availability.UNAVAILABLE, it.availability)
        }
        assertTrue(ModuleCatalog.all.any { it.availability == Availability.ACTIVE })
    }

    @Test
    fun catalogIsLargeEnoughToBeUseful() {
        assertTrue(ModuleCatalog.all.size >= 30)
        ModuleCategory.entries.forEach { category ->
            assertTrue("empty category $category", ModuleCatalog.all.any { it.category == category })
        }
    }
}
