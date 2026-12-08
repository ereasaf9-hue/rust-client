package com.aether.client.core

import android.app.ActivityManager
import android.content.Context
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import android.view.Choreographer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class DeviceSnapshot(
    val model: String = "",
    val manufacturer: String = "",
    val androidRelease: String = "",
    val sdk: Int = 0,
    val ramTotalMb: Long = 0,
    val ramAvailableMb: Long = 0,
    val cpuCores: Int = 0,
    val cpuMaxMhz: Int = 0,
    val cpuUsagePercent: Float = 0f,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val charging: Boolean = false,
    val thermalStatus: Int = 0,
    val refreshRate: Float = 0f,
    val storageFreeMb: Long = 0,
) {
    val ramUsedMb: Long get() = (ramTotalMb - ramAvailableMb).coerceAtLeast(0)
    val ramUsedRatio: Float get() = if (ramTotalMb > 0) ramUsedMb.toFloat() / ramTotalMb else 0f
}

enum class ThermalLevel { NONE, LIGHT, MODERATE, SEVERE, CRITICAL, EMERGENCY, SHUTDOWN }

fun thermalLevelOf(status: Int): ThermalLevel = when (status) {
    0 -> ThermalLevel.NONE
    1 -> ThermalLevel.LIGHT
    2 -> ThermalLevel.MODERATE
    3 -> ThermalLevel.SEVERE
    4 -> ThermalLevel.CRITICAL
    5 -> ThermalLevel.EMERGENCY
    6 -> ThermalLevel.SHUTDOWN
    else -> ThermalLevel.NONE
}

object DeviceProbe {

    private var lastTotal: Long = 0
    private var lastIdle: Long = 0

    /** Reads `/proc/stat` deltas. Returns 0 until a second sample exists. */
    fun cpuUsagePercent(): Float {
        val line = try {
            File("/proc/stat").useLines { lines -> lines.firstOrNull { it.startsWith("cpu ") } }
        } catch (t: Throwable) {
            null
        } ?: return 0f

        val parts = line.trim().split(Regex("\\s+")).drop(1).mapNotNull { it.toLongOrNull() }
        if (parts.size < 4) return 0f
        val idle = parts[3] + (parts.getOrNull(4) ?: 0L)
        val total = parts.sum()
        val deltaTotal = total - lastTotal
        val deltaIdle = idle - lastIdle
        lastTotal = total
        lastIdle = idle
        if (deltaTotal <= 0) return 0f
        return ((deltaTotal - deltaIdle).toFloat() / deltaTotal * 100f).coerceIn(0f, 100f)
    }

    private fun cpuMaxMhz(): Int = try {
        File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq")
            .readText().trim().toLongOrNull()?.div(1000)?.toInt() ?: 0
    } catch (t: Throwable) {
        0
    }

    fun snapshot(context: Context, refreshRate: Float = 0f): DeviceSnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am?.getMemoryInfo(it) }

        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val tempTenths = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                pm?.currentThermalStatus ?: 0
            } catch (t: Throwable) {
                0
            }
        } else {
            0
        }

        val stat = StatFs(context.filesDir.absolutePath)
        val freeMb = stat.availableBytes / (1024 * 1024)

        return DeviceSnapshot(
            model = Build.MODEL ?: "",
            manufacturer = Build.MANUFACTURER ?: "",
            androidRelease = Build.VERSION.RELEASE ?: "",
            sdk = Build.VERSION.SDK_INT,
            ramTotalMb = (mi?.totalMem ?: 0L) / (1024 * 1024),
            ramAvailableMb = (mi?.availMem ?: 0L) / (1024 * 1024),
            cpuCores = Runtime.getRuntime().availableProcessors(),
            cpuMaxMhz = cpuMaxMhz(),
            cpuUsagePercent = cpuUsagePercent(),
            batteryPercent = percent,
            batteryTempC = tempTenths / 10f,
            charging = charging,
            thermalStatus = thermal,
            refreshRate = refreshRate,
            storageFreeMb = freeMb,
        )
    }
}

// ---------------------------------------------------------------------------
// Minecraft Bedrock detection
// ---------------------------------------------------------------------------

const val MINECRAFT_PACKAGE = "com.mojang.minecraftpe"

/** Minimum Bedrock build this release is validated against. */
val TARGET_BEDROCK = listOf(1, 26, 60)

enum class Compatibility { NOT_INSTALLED, SUPPORTED, BELOW_TARGET, UNKNOWN }

enum class MinecraftLaunchFailure { NOT_INSTALLED, NO_LAUNCHER_ACTIVITY, SYSTEM_REJECTED }

enum class OverlayStartStatus { NOT_REQUESTED, STARTED, PERMISSION_MISSING, FAILED }

data class MinecraftLaunchResult(
    val launched: Boolean,
    val failure: MinecraftLaunchFailure? = null,
    val overlayStatus: OverlayStartStatus = OverlayStartStatus.NOT_REQUESTED,
)

data class MinecraftInfo(
    val installed: Boolean = false,
    val version: String? = null,
    val targetSdk: Int = 0,
    val updatedAt: Long = 0,
    val compatibility: Compatibility = Compatibility.NOT_INSTALLED,
)

object MinecraftProbe {

    fun parseVersion(raw: String?): List<Int>? {
        if (raw.isNullOrBlank()) return null
        val parts = raw.trim().split('.', '-', '+').mapNotNull { it.takeWhile(Char::isDigit).toIntOrNull() }
        return parts.takeIf { it.isNotEmpty() }
    }

    fun compare(a: List<Int>, b: List<Int>): Int {
        val size = maxOf(a.size, b.size)
        for (i in 0 until size) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }

    fun detect(context: Context): MinecraftInfo {
        return try {
            val info = context.packageManager.getPackageInfo(MINECRAFT_PACKAGE, 0)
            val version = info.versionName
            val parsed = parseVersion(version)
            val compatibility = when {
                parsed == null -> Compatibility.UNKNOWN
                compare(parsed, TARGET_BEDROCK) >= 0 -> Compatibility.SUPPORTED
                else -> Compatibility.BELOW_TARGET
            }
            MinecraftInfo(
                installed = true,
                version = version,
                targetSdk = info.applicationInfo?.targetSdkVersion ?: 0,
                updatedAt = info.lastUpdateTime,
                compatibility = compatibility,
            )
        } catch (e: PackageManager.NameNotFoundException) {
            MinecraftInfo()
        } catch (t: Throwable) {
            MinecraftInfo()
        }
    }

    /** Launch only through the public launcher intent Android exposes. */
    fun launch(context: Context): MinecraftLaunchResult {
        return try {
            try {
                context.packageManager.getPackageInfo(MINECRAFT_PACKAGE, 0)
            } catch (_: PackageManager.NameNotFoundException) {
                return MinecraftLaunchResult(false, MinecraftLaunchFailure.NOT_INSTALLED)
            }
            val intent = context.packageManager.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
                ?: return MinecraftLaunchResult(false, MinecraftLaunchFailure.NO_LAUNCHER_ACTIVITY)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            MinecraftLaunchResult(true)
        } catch (_: ActivityNotFoundException) {
            MinecraftLaunchResult(false, MinecraftLaunchFailure.NO_LAUNCHER_ACTIVITY)
        } catch (_: SecurityException) {
            MinecraftLaunchResult(false, MinecraftLaunchFailure.SYSTEM_REJECTED)
        } catch (_: Exception) {
            MinecraftLaunchResult(false, MinecraftLaunchFailure.SYSTEM_REJECTED)
        }
    }
}

// ---------------------------------------------------------------------------
// Frame monitor
// ---------------------------------------------------------------------------

/**
 * Measures Aether's own frame pacing with [Choreographer]. Frame samples never
 * allocate: they are pushed into the Rust ring buffer and only the once-per
 * second snapshot is serialized.
 */
class FrameMonitor {

    private val stats = NativeFrameStats(240)
    private var running = false
    private var lastFrameNanos = 0L

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (lastFrameNanos != 0L) {
                stats.push((frameTimeNanos - lastFrameNanos) / 1_000_000f)
            }
            lastFrameNanos = frameTimeNanos
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun start() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        if (!running) return
        running = false
        Choreographer.getInstance().removeFrameCallback(callback)
    }

    fun reset() = stats.reset()

    fun snapshot(): FrameSnapshot = stats.snapshot()

    fun close() {
        stop()
        stats.close()
    }
}

/** Live view-model friendly holder for device telemetry. */
class TelemetryStore {
    private val _snapshot = MutableStateFlow(DeviceSnapshot())
    val snapshot: StateFlow<DeviceSnapshot> = _snapshot.asStateFlow()

    fun publish(value: DeviceSnapshot) {
        _snapshot.value = value
    }
}
