package com.aether.client.core

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Single source of truth for the active configuration.
 *
 * Writes are debounced by 250 ms and performed on [Dispatchers.IO]; the UI only
 * ever sees an immutable snapshot, which keeps recomposition predictable. The
 * same instance is shared with the overlay service so both surfaces stay in
 * sync without polling.
 */
class ConfigRepository(
    private val core: Core,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _config = MutableStateFlow(AetherConfig())
    val config: StateFlow<AetherConfig> = _config.asStateFlow()

    private val _warnings = MutableStateFlow<List<String>>(emptyList())
    val warnings: StateFlow<List<String>> = _warnings.asStateFlow()

    private val _recovered = MutableStateFlow(false)
    val recovered: StateFlow<Boolean> = _recovered.asStateFlow()

    @Volatile
    var lastError: String? = null
        private set

    private var saveJob: Job? = null

    fun init(filesDir: File): CoreLoad {
        val load = core.init(filesDir)
        _config.value = load.config
        _warnings.value = load.warnings
        _recovered.value = load.recoveredFromBackup || load.usedDefaults
        return load
    }

    /** Apply a pure transformation and schedule a debounced persist. */
    fun update(transform: (AetherConfig) -> AetherConfig) {
        val next = transform(_config.value)
        if (next == _config.value) return
        _config.value = next
        scheduleSave(next)
    }

    fun scheduleSave(snapshot: AetherConfig) {
        saveJob?.cancel()
        saveJob = scope.launch(io) {
            delay(SAVE_DEBOUNCE_MS)
            persist(snapshot)
        }
    }

    /** Write immediately (called from onStop and destructive actions). */
    fun flush() {
        saveJob?.cancel()
        val snapshot = _config.value
        scope.launch(io) { persist(snapshot) }
    }

    private fun persist(snapshot: AetherConfig) {
        try {
            core.save(snapshot)
            lastError = null
        } catch (t: Throwable) {
            lastError = t.message
        }
    }

    suspend fun saveNow(): Boolean = withContext(io) {
        try {
            core.save(_config.value)
            true
        } catch (t: Throwable) {
            lastError = t.message
            false
        }
    }

    fun replace(config: AetherConfig) {
        _config.value = config
        scheduleSave(config)
    }

    suspend fun profiles(): ProfilesInfo = withContext(io) { core.profiles() }

    suspend fun saveProfile(name: String): Result<String> = withContext(io) {
        runCatching {
            core.save(_config.value)
            core.saveProfile(name)
        }
    }

    suspend fun activateProfile(name: String): Result<AetherConfig> = withContext(io) {
        runCatching {
            core.activateProfile(name).also { _config.value = it }
        }
    }

    suspend fun deleteProfile(name: String): Result<Unit> = withContext(io) {
        runCatching { core.deleteProfile(name) }
    }

    suspend fun exportJson(): Result<String> = withContext(io) {
        runCatching {
            // The core exports what is on disk; persist the pending snapshot first
            // so a quick "edit then export" never loses the last change.
            core.save(_config.value)
            core.export()
        }
    }

    suspend fun importJson(raw: String): Result<AetherConfig> = withContext(io) {
        runCatching {
            core.import(raw).also {
                _config.value = it
                _warnings.value = emptyList()
            }
        }
    }

    suspend fun resetAll(): Result<AetherConfig> = withContext(io) {
        runCatching {
            core.reset().also { _config.value = it }
        }
    }

    suspend fun validate(raw: String): Result<AetherConfig> = withContext(io) {
        runCatching { core.validate(raw) }
    }

    private companion object {
        const val SAVE_DEBOUNCE_MS = 250L
    }
}
