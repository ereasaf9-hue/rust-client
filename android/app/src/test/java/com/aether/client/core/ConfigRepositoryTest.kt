package com.aether.client.core

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ConfigRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun repo(scope: TestScope, dir: File): ConfigRepository =
        ConfigRepository(
            core = Core(),
            scope = scope,
            io = StandardTestDispatcher(scope.testScheduler),
        ).also { it.init(dir) }

    @Test
    fun updatePublishesImmediatelyAndPersistsAfterDebounce() = runTest {
        val repo = repo(this, folder.newFolder("state"))
        repo.update { it.copy(appearance = it.appearance.copy(uiScale = 1.1f)) }
        assertEquals(1.1f, repo.config.value.appearance.uiScale, 0.001f)

        advanceTimeBy(100)
        runCurrent()
        assertEquals(1f, Core().load().config.appearance.uiScale, 0.001f)

        advanceTimeBy(300)
        runCurrent()
        assertEquals(1.1f, Core().load().config.appearance.uiScale, 0.001f)
    }

    @Test
    fun identicalUpdateDoesNotEmit() = runTest {
        val repo = repo(this, folder.newFolder("noop"))
        val before = repo.config.value
        repo.update { it }
        assertEquals(before, repo.config.value)
    }

    @Test
    fun flushPersistsWithoutWaiting() = runTest {
        val repo = repo(this, folder.newFolder("flush"))
        repo.update { it.copy(general = it.general.copy(onboardingDone = true)) }
        repo.flush()
        advanceTimeBy(10)
        runCurrent()
        assertTrue(Core().load().config.general.onboardingDone)
    }

    @Test
    fun profilesRoundTripThroughRepository() = runTest {
        val repo = repo(this, folder.newFolder("profiles"))
        repo.update { it.copy(performance = it.performance.copy(mode = PerformanceModes.BATTERY_SAVER)) }
        assertEquals(PerformanceModes.BATTERY_SAVER, repo.saveProfile(PerformanceModes.BATTERY_SAVER).getOrThrow())
        assertTrue(repo.profiles().profiles.contains(PerformanceModes.BATTERY_SAVER))

        repo.update { it.copy(performance = it.performance.copy(mode = "performance")) }
        val activated = repo.activateProfile(PerformanceModes.BATTERY_SAVER).getOrThrow()
        assertEquals(PerformanceModes.BATTERY_SAVER, activated.activeProfile)
        assertEquals(PerformanceModes.BATTERY_SAVER, repo.config.value.performance.mode)

        assertTrue(repo.deleteProfile(PerformanceModes.BATTERY_SAVER).isSuccess)
        assertFalse(repo.profiles().profiles.contains(PerformanceModes.BATTERY_SAVER))
    }

    @Test
    fun invalidImportLeavesStateUntouched() = runTest {
        val repo = repo(this, folder.newFolder("import"))
        val before = repo.config.value
        val result = repo.importJson("""{"schema_version":"banana"}""")
        assertTrue(result.isFailure)
        assertEquals(before, repo.config.value)
    }

    @Test
    fun exportIncludesPendingEdits() = runTest {
        val repo = repo(this, folder.newFolder("export"))
        repo.update { it.copy(overlay = it.overlay.copy(buttonSizeDp = 64f)) }
        val json = repo.exportJson().getOrThrow()
        val imported = repo.importJson(json).getOrThrow()
        assertEquals(64f, imported.overlay.buttonSizeDp, 0.001f)
    }

    @Test
    fun lastErrorStaysNullForHealthyWrites() = runTest {
        val repo = repo(this, folder.newFolder("healthy"))
        repo.update { it.copy(appearance = it.appearance.copy(showGlow = false)) }
        assertTrue(repo.saveNow())
        assertNull(repo.lastError)
    }
}
