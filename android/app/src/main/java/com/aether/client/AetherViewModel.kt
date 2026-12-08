package com.aether.client

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aether.client.core.AetherConfig
import com.aether.client.core.AetherJson
import com.aether.client.core.Availability
import com.aether.client.core.ConfigRepository
import com.aether.client.core.Core
import com.aether.client.core.CoreVersion
import com.aether.client.core.CpsSnapshot
import com.aether.client.core.DeviceProbe
import com.aether.client.core.DeviceSnapshot
import com.aether.client.core.FrameMonitor
import com.aether.client.core.FrameSnapshot
import com.aether.client.core.HudElement
import com.aether.client.core.HudLayout
import com.aether.client.core.LanguagePref
import com.aether.client.core.Localization
import com.aether.client.core.MinecraftInfo
import com.aether.client.core.MinecraftLaunchFailure
import com.aether.client.core.MinecraftLaunchResult
import com.aether.client.core.MinecraftProbe
import com.aether.client.core.ModuleCatalog
import com.aether.client.core.ModuleState
import com.aether.client.core.NativeCpsCounter
import com.aether.client.core.OverlayStartStatus
import com.aether.client.core.PerformanceModes
import com.aether.client.core.ReleaseInfo
import com.aether.client.core.Strings
import com.aether.client.core.UpdateChecker
import com.aether.client.overlay.OverlayPermissions
import com.aether.client.overlay.OverlayService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import java.util.Locale

data class Diagnostic(
    val id: String,
    val labelKey: String,
    val ok: Boolean,
    val detail: String,
)

class AetherViewModel(application: Application) : AndroidViewModel(application) {

    private val aetherApp = application as AetherApp

    val core: Core get() = aetherApp.core
    val repo: ConfigRepository get() = aetherApp.repository

    val config: StateFlow<AetherConfig> = repo.config
    val warnings: StateFlow<List<String>> = repo.warnings

    private val _strings = MutableStateFlow(Strings.EMPTY)
    val strings: StateFlow<Strings> = _strings.asStateFlow()

    private val _device = MutableStateFlow(DeviceSnapshot())
    val device: StateFlow<DeviceSnapshot> = _device.asStateFlow()

    var minecraft by mutableStateOf(MinecraftInfo())
        private set
    var frames by mutableStateOf(FrameSnapshot())
        private set
    var cps by mutableStateOf(CpsSnapshot())
        private set

    var coreVersion by mutableStateOf(CoreVersion())
        private set
    var overlayRunning by mutableStateOf(OverlayService.isRunning)
        private set

    private val frameMonitor = FrameMonitor()
    private val cpsCounter = NativeCpsCounter(1000)
    private var telemetryJob: Job? = null
    private var lastDeviceSample = 0L
    private var initialized = false

    val deviceTag: String = Locale.getDefault().toLanguageTag()

    init {
        viewModelScope.launch {
            repo.config.map { it.general.language }.distinctUntilChanged().collect {
                refreshStrings()
            }
        }
        viewModelScope.launch { ensureInitialized() }
    }

    private suspend fun ensureInitialized() {
        if (initialized) return
        withContext(Dispatchers.IO) {
            runCatching { repo.init(getApplication<Application>().filesDir) }
            runCatching { core.version() }.onSuccess { coreVersion = it }
        }
        refreshStrings()
        refreshMinecraft()
        initialized = true
    }

    fun refreshStrings() {
        val prefs = repo.config.value.general
        runCatching {
            Localization.load(
                getApplication(),
                core,
                prefs.language,
                deviceTag,
            )
        }.onSuccess { _strings.value = it }
    }

    fun refreshMinecraft() {
        minecraft = MinecraftProbe.detect(getApplication())
    }

    // ---------------------------------------------------------------- config

    fun update(transform: (AetherConfig) -> AetherConfig) = repo.update(transform)

    fun setLanguage(preference: String) {
        repo.update { it.copy(general = it.general.copy(language = preference)) }
        refreshStrings()
    }

    fun setAccent(hex: String) = update { it.copy(appearance = it.appearance.copy(accent = hex)) }

    fun setPerformanceMode(mode: String) {
        val interval = when (mode) {
            PerformanceModes.PERFORMANCE -> 500
            PerformanceModes.BATTERY_SAVER -> 4000
            else -> 1000
        }
        update {
            it.copy(
                performance = it.performance.copy(
                    mode = mode,
                    sampleIntervalMs = if (mode == PerformanceModes.CUSTOM) it.performance.sampleIntervalMs else interval,
                ),
            )
        }
        restartTelemetry()
    }

    fun resetAll(onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val result = repo.resetAll()
            result.onSuccess { refreshStrings() }
            onDone(result.isSuccess)
        }
    }

    // --------------------------------------------------------------- modules

    fun setModuleEnabled(id: String, enabled: Boolean) {
        repo.update { cfg ->
            val state = cfg.modules[id] ?: ModuleState()
            cfg.copy(modules = cfg.modules + (id to state.copy(enabled = enabled)))
        }
    }

    fun toggleFavorite(id: String) {
        repo.update { cfg ->
            val state = cfg.modules[id] ?: ModuleState()
            cfg.copy(modules = cfg.modules + (id to state.copy(favorite = !state.favorite)))
        }
    }

    fun updateModuleSetting(moduleId: String, key: String, value: JsonElement) {
        repo.update { cfg ->
            val state = cfg.modules[moduleId] ?: ModuleState()
            cfg.copy(
                modules = cfg.modules + (moduleId to state.copy(settings = state.settings + (key to value))),
            )
        }
    }

    fun updateModuleSetting(moduleId: String, key: String, value: Boolean) =
        updateModuleSetting(moduleId, key, JsonPrimitive(value))

    fun updateModuleSetting(moduleId: String, key: String, value: Float) =
        updateModuleSetting(moduleId, key, JsonPrimitive(value))

    fun updateModuleSetting(moduleId: String, key: String, value: String) =
        updateModuleSetting(moduleId, key, JsonPrimitive(value))

    fun resetModule(moduleId: String) {
        repo.update { cfg ->
            val state = cfg.modules[moduleId] ?: ModuleState()
            cfg.copy(modules = cfg.modules + (moduleId to state.copy(enabled = false, settings = emptyMap())))
        }
    }

    fun resetAllModules() {
        repo.update { cfg ->
            val cleared = cfg.modules.mapValues { (_, s) -> s.copy(enabled = false, settings = emptyMap()) }
            cfg.copy(modules = cleared, hud = HudLayout())
        }
    }

    fun enabledModuleIds(): List<String> =
        ModuleCatalog.all.filter { repo.config.value.modules[it.id]?.enabled == true }.map { it.id }

    // ------------------------------------------------------------------- HUD

    fun updateHud(transform: (HudLayout) -> HudLayout) = update { it.copy(hud = transform(it.hud)) }

    fun setHudRect(id: String, x: Float, y: Float, w: Float, h: Float) {
        updateHud { layout ->
            layout.copy(elements = layout.elements.map { if (it.id == id) it.copy(x = x, y = y, w = w, h = h) else it })
        }
    }

    fun updateHudElement(id: String, transform: (HudElement) -> HudElement) {
        updateHud { layout ->
            layout.copy(elements = layout.elements.map { if (it.id == id) transform(it) else it })
        }
    }

    fun resetHud() = updateHud { HudLayout() }

    fun bringToFront(id: String) {
        updateHud { layout ->
            val next = (layout.elements.maxOfOrNull { it.layer } ?: 0) + 1
            layout.copy(elements = layout.elements.map { if (it.id == id) it.copy(layer = next) else it })
        }
    }

    fun sendToBack(id: String) {
        updateHud { layout ->
            val min = (layout.elements.minOfOrNull { it.layer } ?: 0) - 1
            layout.copy(elements = layout.elements.map { if (it.id == id) it.copy(layer = min) else it })
        }
    }

    fun addHudElement(kind: String): String {
        val id = "$kind-${SystemClock.elapsedRealtime()}"
        val element = HudElement(
            id = id,
            kind = kind,
            x = 140f,
            y = 340f,
            w = 80f,
            h = 22f,
            layer = (repo.config.value.hud.elements.maxOfOrNull { it.layer } ?: 0) + 1,
        )
        updateHud { it.copy(elements = it.elements + element) }
        return id
    }

    fun removeHudElement(id: String) {
        updateHud { layout -> layout.copy(elements = layout.elements.filterNot { it.id == id }) }
    }

    fun toggleHudVisibility(id: String) {
        updateHudElement(id) { it.copy(visible = !it.visible) }
    }

    // ------------------------------------------------------------------ misc

    fun registerTap() {
        cps = cpsCounter.snapshot(SystemClock.elapsedRealtime())
        cpsCounter.push(SystemClock.elapsedRealtime())
    }

    fun resetCps() {
        cpsCounter.reset()
        cps = CpsSnapshot()
    }

    fun onVisible() {
        frameMonitor.start()
        refreshMinecraft()
        restartTelemetry()
    }

    fun onHidden() {
        frameMonitor.stop()
        telemetryJob?.cancel()
        telemetryJob = null
        repo.flush()
    }

    private fun restartTelemetry() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                frames = frameMonitor.snapshot()
                cps = cpsCounter.snapshot(now)
                if (now - lastDeviceSample > 2_000) {
                    lastDeviceSample = now
                    val snapshot = withContext(Dispatchers.IO) { DeviceProbe.snapshot(getApplication()) }
                    _device.value = snapshot
                }
                delay(repo.config.value.performance.sampleIntervalMs.toLong().coerceIn(250, 5_000))
            }
        }
    }

    // -------------------------------------------------------------- overlay

    fun canDrawOverlays(): Boolean = OverlayPermissions.canDraw(getApplication())

    fun startOverlay(): Boolean {
        if (!canDrawOverlays()) return false
        return runCatching {
            OverlayService.start(getApplication())
            overlayRunning = true
            true
        }.getOrElse {
            overlayRunning = false
            false
        }
    }

    fun stopOverlay() {
        OverlayService.stop(getApplication())
        overlayRunning = false
    }

    fun syncOverlayState() {
        overlayRunning = OverlayService.isRunning
    }

    fun launchMinecraft(): MinecraftLaunchResult {
        val overlayStatus = if (repo.config.value.overlay.enabled) {
            when {
                !canDrawOverlays() -> OverlayStartStatus.PERMISSION_MISSING
                startOverlay() -> OverlayStartStatus.STARTED
                else -> OverlayStartStatus.FAILED
            }
        } else {
            OverlayStartStatus.NOT_REQUESTED
        }
        return MinecraftProbe.launch(getApplication()).copy(overlayStatus = overlayStatus)
    }

    fun launchMessageKey(result: MinecraftLaunchResult): String = when {
        !result.launched -> when (result.failure) {
            MinecraftLaunchFailure.NOT_INSTALLED -> "home.minecraft_missing"
            MinecraftLaunchFailure.NO_LAUNCHER_ACTIVITY -> "error.minecraft_no_launcher"
            MinecraftLaunchFailure.SYSTEM_REJECTED, null -> "error.launch_failed"
        }
        result.overlayStatus == OverlayStartStatus.PERMISSION_MISSING -> "overlay.permission_missing"
        result.overlayStatus == OverlayStartStatus.FAILED -> "overlay.start_failed"
        result.overlayStatus == OverlayStartStatus.STARTED -> "home.launched_with_overlay"
        else -> "home.launched"
    }

    // ----------------------------------------------------------- diagnostics

    suspend fun runDiagnostics(): List<Diagnostic> = withContext(Dispatchers.IO) {
        val context: Context = getApplication()
        val checks = mutableListOf<Diagnostic>()

        checks += Diagnostic(
            "core",
            "diag.core",
            coreVersion.core != "unknown",
            "${coreVersion.core} · schema ${coreVersion.schema}",
        )

        val export = repo.exportJson()
        checks += Diagnostic(
            "config",
            "diag.config",
            export.isSuccess && export.getOrNull()?.isNotBlank() == true,
            if (export.isSuccess) "${repo.config.value.modules.size} modules" else (export.exceptionOrNull()?.message ?: ""),
        )

        val roundTrip = export.getOrNull()?.let { repo.validate(it) }
        checks += Diagnostic(
            "schema",
            "diag.schema",
            roundTrip?.isSuccess == true,
            if (roundTrip?.isSuccess == true) "v${roundTrip.getOrNull()?.schemaVersion}" else "validation failed",
        )

        val overlay = OverlayPermissions.canDraw(context)
        checks += Diagnostic("overlay", "diag.overlay", overlay, if (overlay) "granted" else "not granted")

        val sensor = runCatching {
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as android.hardware.SensorManager
            sm.getDefaultSensor(android.hardware.Sensor.TYPE_ROTATION_VECTOR) != null
        }.getOrDefault(false)
        checks += Diagnostic("gyro", "diag.gyro", sensor, if (sensor) "rotation vector" else "missing")

        val storage = _device.value.storageFreeMb
        checks += Diagnostic("storage", "diag.storage", storage > 20, "$storage MB")

        checks += Diagnostic(
            "minecraft",
            "diag.minecraft",
            minecraft.installed,
            minecraft.version ?: "not installed",
        )

        val notifications = Build.VERSION.SDK_INT < 33 ||
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        checks += Diagnostic("notifications", "diag.notifications", notifications, if (notifications) "ok" else "denied")

        val tr = runCatching { Localization.readAsset(context, "i18n/strings-tr.json") }.getOrDefault("{}")
        val en = runCatching { Localization.readAsset(context, "i18n/strings-en.json") }.getOrDefault("{}")
        val trKeys = runCatching { AetherJson.decodeFromString<Map<String, String>>(tr).keys }.getOrDefault(emptySet())
        val enKeys = runCatching { AetherJson.decodeFromString<Map<String, String>>(en).keys }.getOrDefault(emptySet())
        val missing = (trKeys - enKeys) + (enKeys - trKeys)
        checks += Diagnostic(
            "i18n",
            "diag.i18n",
            missing.isEmpty(),
            if (missing.isEmpty()) "${trKeys.size} keys" else "${missing.size} mismatched",
        )

        checks
    }

    suspend fun checkUpdates(): Result<ReleaseInfo> = withContext(Dispatchers.IO) { UpdateChecker.check() }

    fun currentVersionName(): String = BuildConfig.VERSION_NAME

    fun isAvailable(id: String): Boolean =
        ModuleCatalog.find(id)?.availability != Availability.UNAVAILABLE
}
