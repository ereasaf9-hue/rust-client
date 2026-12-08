package com.aether.client.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Validates the shipped catalogs directly from `src/main/assets`, so the tests
 * never need an emulator and still fail if a translation is dropped from the APK.
 */
class LocalizationTest {

    private fun catalog(language: String): Map<String, String> {
        val text = AssetLocator.file("i18n/strings-$language.json").readText()
        val obj = Json.parseToJsonElement(text) as JsonObject
        return obj.mapValues { (_, v) -> v.toString().removeSurrounding("\"") }
    }

    @Test
    fun bothCatalogsShipWithTheApk() {
        val tr = catalog("tr")
        val en = catalog("en")
        assertTrue(tr.size > 300)
        assertEquals(tr.size, en.size)
    }

    @Test
    fun catalogsHaveIdenticalKeys() {
        val tr = catalog("tr").keys
        val en = catalog("en").keys
        assertEquals(emptySet<String>(), tr - en)
        assertEquals(emptySet<String>(), en - tr)
    }

    @Test
    fun turkishCatalogIsActuallyTurkish() {
        val tr = catalog("tr")
        assertTrue(tr.getValue("nav.home").lowercase().contains("ana"))
        assertTrue(tr.getValue("splash.tagline").isNotBlank())
    }

    @Test
    fun englishCatalogHasNoTurkishCharactersInCoreLabels() {
        val offenders = catalog("en").filterValues { v -> v.any { it in "çğışöüÇĞİŞÖÜ" } }
        assertEquals("unexpected Turkish characters in English catalog: $offenders", 0, offenders.size)
    }

    @Test
    fun everyValueIsNonEmpty() {
        listOf("tr", "en").forEach { language ->
            catalog(language).forEach { (key, value) ->
                assertTrue("empty value for $key in $language", value.isNotBlank())
            }
        }
    }

    @Test
    fun resolveHonoursManualOverrideAndDeviceLanguage() {
        val core = Core()
        assertEquals("tr", Localization.resolve(core, LanguagePref.TURKISH, "en-US"))
        assertEquals("en", Localization.resolve(core, LanguagePref.ENGLISH, "tr-TR"))
        assertEquals("tr", Localization.resolve(core, LanguagePref.SYSTEM, "tr-TR"))
        assertEquals("tr", Localization.resolve(core, LanguagePref.SYSTEM, "az-AZ"))
        assertEquals("en", Localization.resolve(core, LanguagePref.SYSTEM, "fr-FR"))
    }

    @Test
    fun turkishCatalogKeepsEveryEnglishKeyThroughFallback() {
        val core = Core()
        val trRaw = AssetLocator.file("i18n/strings-tr.json").readText()
        val enRaw = AssetLocator.file("i18n/strings-en.json").readText()
        val payload = core.strings("tr", trRaw, enRaw)
        assertEquals("tr", payload.language)
        assertEquals(catalog("en").size, payload.strings.size)
        assertEquals("Ana Sayfa", payload.strings["nav.home"])
    }

    @Test
    fun missingKeyFallsBackToTheKey() {
        val strings = Strings("en", mapOf("a" to "b"))
        assertEquals("b", strings.t("a"))
        assertFalse(strings.has("nope"))
        assertEquals("nope", strings.t("nope"))
    }

    @Test
    fun placeholdersAreSubstituted() {
        val strings = Strings("en", mapOf("greet" to "Hello {0}, {1} sessions"))
        assertEquals("Hello Ömer, 3 sessions", strings.t("greet", "Ömer", 3))
    }
}

/** Finds APK assets on disk regardless of the test working directory. */
internal object AssetLocator {
    fun file(relative: String): File {
        val candidates = listOf(
            File("src/main/assets/$relative"),
            File("app/src/main/assets/$relative"),
            File(System.getProperty("aether.project.dir") ?: ".", "src/main/assets/$relative"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("asset not found: $relative (cwd=${File(".").absolutePath})")
    }
}
