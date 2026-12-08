package com.aether.client.core

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Exercises the real Rust core through JNI on the build host. The native
 * library is produced by the `cargoBuildHost` Gradle task, so these tests cover
 * the actual serialization contract instead of a mock.
 */
class CoreNativeTest {

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var core: Core
    private lateinit var dir: File

    @Before
    fun setUp() {
        core = Core()
        dir = folder.newFolder("aether")
        core.init(dir)
    }

    @After
    fun tearDown() {
        runCatching { core.reset() }
    }

    @Test
    fun versionMatchesSchema() {
        val version = core.version()
        assertEquals("1.1.0", version.core)
        assertEquals(2, version.schema)
        assertNotNull(version.build)
    }

    @Test
    fun initCreatesConfigFile() {
        assertTrue(File(dir, "config/config.json").exists())
        val load = core.load()
        assertEquals(2, load.config.schemaVersion)
        assertEquals("default", load.config.activeProfile)
        assertEquals("#8B5CF6", load.config.appearance.accent)
    }

    @Test
    fun saveThenLoadRoundTripsEveryField() {
        val updated = core.load().config.copy(
            general = GeneralSettings(language = "turkish", haptics = false, onboardingDone = true),
            appearance = Appearance(accent = "#A855F7", uiScale = 1.1f, compactLists = true),
            hud = core.load().config.hud.copy(grid = 4f, masterScale = 1.3f),
            overlay = OverlaySettings(enabled = true, buttonSizeDp = 64f, positionX = 0.1f, positionY = 0.9f),
            controls = ControlSettings(sensitivity = 1.8f, invertY = true, gyroEnabled = true),
            performance = PerformanceSettings(mode = "performance", sampleIntervalMs = 250),
        )
        core.save(updated)
        val loaded = core.load().config
        assertEquals(updated.copy(overlay = updated.overlay.copy(enabled = false)), loaded)
    }

    @Test
    fun validateRejectsMalformedJson() {
        try {
            core.validate("{ not json")
            fail("malformed config must be rejected")
        } catch (expected: CoreException) {
            assertTrue(expected.message!!.isNotBlank())
        }
    }

    @Test
    fun validateNormalisesOutOfRangeValues() {
        val raw = """{"schema_version":1,"hud":{"master_scale":99.0,"master_opacity":-3.0},"appearance":{"ui_scale":0.01}}"""
        val config = core.validate(raw)
        assertEquals(1.8f, config.hud.masterScale, 0.001f)
        assertEquals(0.2f, config.hud.masterOpacity, 0.001f)
        assertEquals(0.85f, config.appearance.uiScale, 0.001f)
    }

    @Test
    fun profilesCanBeCreatedActivatedAndDeleted() {
        assertEquals("pvp", core.saveProfile("pvp"))
        assertTrue(core.profiles().profiles.contains("pvp"))

        core.save(core.load().config.copy(performance = PerformanceSettings(mode = "performance")))
        core.saveProfile("performance")

        val activated = core.activateProfile("pvp")
        assertEquals("pvp", activated.activeProfile)
        assertEquals("balanced", core.load().config.performance.mode)

        core.deleteProfile("performance")
        assertTrue(!core.profiles().profiles.contains("performance"))
    }

    @Test
    fun exportImportRoundTrip() {
        core.save(core.load().config.copy(appearance = Appearance(accent = "#C084FC")))
        val json = core.export()
        assertTrue(json.contains("#C084FC"))

        val imported = core.import(json)
        assertEquals("#C084FC", imported.appearance.accent)
    }

    @Test
    fun hudClampKeepsElementsInsideCanvas() {
        val rect = core.clamp(-40f, -12f, 100f, 30f)
        assertEquals(0f, rect.x, 0.01f)
        assertEquals(0f, rect.y, 0.01f)
        assertEquals(100f, rect.w, 0.01f)

        val edge = core.clamp(400f, 800f, 100f, 30f)
        assertEquals(260f, edge.x, 0.01f)
        assertEquals(750f, edge.y, 0.01f)
    }

    @Test
    fun hudSnapAlignsWithNeighbouringElement() {
        val layout = HudLayout(
            elements = listOf(
                HudElement("fps", "fps", x = 8f, y = 8f, w = 92f, h = 22f),
                HudElement("cps", "cps", x = 260f, y = 8f, w = 92f, h = 22f),
            ),
        )
        val snap = core.snap(layout, "cps", 10f, 9f, 92f, 22f)
        assertEquals(8f, snap.x, 0.01f)
        assertEquals(8f, snap.y, 0.01f)
        assertTrue(snap.guides.any { it.axis == "vertical" })
        assertTrue(snap.guides.any { it.axis == "horizontal" })
    }

    @Test
    fun hudSnapFallsBackToGrid() {
        val layout = HudLayout(elements = listOf(HudElement("fps", "fps", x = 8f, y = 8f, w = 92f, h = 22f)))
        val snap = core.snap(layout, "cps", 150f, 250f, 92f, 22f, threshold = 2f)
        assertEquals(0f, snap.x % 8f, 0.01f)
        assertEquals(0f, snap.y % 8f, 0.01f)
    }

    @Test
    fun localeResolutionFollowsSpecification() {
        assertEquals("tr", core.resolveLocale("tr-TR"))
        assertEquals("tr", core.resolveLocale("az"))
        assertEquals("tr", core.resolveLocale("tr"))
        assertEquals("en", core.resolveLocale("de-DE"))
        assertEquals("en", core.resolveLocale("en-US"))
        assertEquals("en", core.resolveLocale(""))
    }

    @Test
    fun stringsPayloadMergesSelectedLanguageOverEnglish() {
        val payload = core.strings("tr", """{"a":"bir","b":"iki"}""", """{"a":"one","c":"three"}""")
        assertEquals("tr", payload.language)
        assertEquals("bir", payload.strings["a"])
        assertEquals("iki", payload.strings["b"])
        assertEquals("three", payload.strings["c"])
    }

    @Test
    fun frameStatsTrackJank() {
        NativeFrameStats(60).use { stats ->
            repeat(30) { stats.push(8.3f) }
            val calm = stats.snapshot()
            assertTrue("average fps ${calm.average}", calm.average in 115f..125f)
            assertEquals(0f, calm.jankRatio, 0.001f)

            repeat(8) { stats.push(80f) }
            val janky = stats.snapshot()
            assertTrue(janky.jankRatio > 0f)
            assertTrue(janky.p99FrameMs >= 60f)
            assertTrue(janky.min <= janky.average)
        }
    }

    @Test
    fun cpsCounterHonoursWindow() {
        NativeCpsCounter(1000).use { cps ->
            repeat(5) { i -> cps.push(i * 100L) }
            assertEquals(5, cps.snapshot(400L).cps)
            assertEquals(0, cps.snapshot(1600L).cps)
            assertEquals(5, cps.snapshot(400L).peak)
            assertEquals(5, cps.snapshot(400L).total)
        }
    }
}
