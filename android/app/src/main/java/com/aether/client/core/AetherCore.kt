package com.aether.client.core

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNamingStrategy
import kotlinx.serialization.json.decodeFromJsonElement
import java.io.File

/**
 * Native entry points. Names must stay in sync with `rust/aether-jni`.
 * All methods return a single JSON envelope so the boundary stays chatty-free.
 */
internal object AetherCore {
    init {
        System.loadLibrary("aether")
    }

    @JvmStatic external fun nativeVersion(): String
    @JvmStatic external fun nativeInit(dir: String): String
    @JvmStatic external fun nativeLoad(): String
    @JvmStatic external fun nativeSave(payload: String): String
    @JvmStatic external fun nativeReset(): String
    @JvmStatic external fun nativeValidate(payload: String): String
    @JvmStatic external fun nativeImport(payload: String): String
    @JvmStatic external fun nativeExport(): String
    @JvmStatic external fun nativeProfiles(): String
    @JvmStatic external fun nativeSaveProfile(name: String): String
    @JvmStatic external fun nativeActivateProfile(name: String): String
    @JvmStatic external fun nativeDeleteProfile(name: String): String
    @JvmStatic external fun nativeHudSnap(payload: String): String
    @JvmStatic external fun nativeHudClamp(payload: String): String
    @JvmStatic external fun nativeStrings(lang: String, tr: String, en: String): String
    @JvmStatic external fun nativeResolveLocale(locale: String): String

    @JvmStatic external fun nativeFrameStatsCreate(capacity: Int): Long
    @JvmStatic external fun nativeFrameStatsPush(handle: Long, frameMs: Float): Float
    @JvmStatic external fun nativeFrameStatsSnapshot(handle: Long): String
    @JvmStatic external fun nativeFrameStatsReset(handle: Long)
    @JvmStatic external fun nativeFrameStatsDestroy(handle: Long)

    @JvmStatic external fun nativeCpsCreate(windowMs: Long): Long
    @JvmStatic external fun nativeCpsPush(handle: Long, nowMs: Long): Int
    @JvmStatic external fun nativeCpsSnapshot(handle: Long, nowMs: Long): String
    @JvmStatic external fun nativeCpsReset(handle: Long)
    @JvmStatic external fun nativeCpsDestroy(handle: Long)
}

@OptIn(ExperimentalSerializationApi::class)
val AetherJson: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
    namingStrategy = JsonNamingStrategy.SnakeCase
}

@Serializable
internal data class Envelope(
    val ok: Boolean = false,
    val error: String? = null,
    val data: JsonElement? = null,
)

@Serializable
data class CoreVersion(val core: String = "unknown", val build: String = "unknown", val schema: Int = 0)

@Serializable
data class CoreLoad(
    val config: AetherConfig = AetherConfig(),
    val warnings: List<String> = emptyList(),
    val recoveredFromBackup: Boolean = false,
    val usedDefaults: Boolean = false,
)

@Serializable
data class ProfilesInfo(val active: String = "default", val profiles: List<String> = emptyList())

@Serializable
data class Guide(val axis: String = "vertical", val position: Float = 0f)

@Serializable
data class SnapResult(val x: Float = 0f, val y: Float = 0f, val guides: List<Guide> = emptyList())

@Serializable
data class Rect(val x: Float = 0f, val y: Float = 0f, val w: Float = 0f, val h: Float = 0f)

@Serializable
data class StringsPayload(val language: String = "en", val strings: Map<String, String> = emptyMap())

@Serializable
data class FrameSnapshot(
    val instant: Float = 0f,
    val average: Float = 0f,
    val min: Float = 0f,
    @SerialName("average_frame_ms") val averageFrameMs: Float = 0f,
    @SerialName("p99_frame_ms") val p99FrameMs: Float = 0f,
    @SerialName("jank_ratio") val jankRatio: Float = 0f,
    val frames: Long = 0,
    val history: List<Float> = emptyList(),
)

@Serializable
data class CpsSnapshot(
    val cps: Int = 0,
    val peak: Int = 0,
    val total: Long = 0,
)

class CoreException(message: String) : Exception(message)

/** Unwrap `{"ok":true,"data":...}` for callers that only need the payload. */
internal fun decodeEnvelopeData(response: String): JsonElement {
    val envelope = AetherJson.decodeFromString(Envelope.serializer(), response)
    if (!envelope.ok) throw CoreException(envelope.error ?: "native call failed")
    return envelope.data ?: throw CoreException("native call returned no data")
}

/** Typed facade over the native core. All calls are synchronous and cheap. */
class Core {

    private fun decode(response: String): JsonElement {
        val envelope = try {
            AetherJson.decodeFromString(Envelope.serializer(), response)
        } catch (t: Throwable) {
            throw CoreException("native response was not JSON: ${t.message}")
        }
        if (!envelope.ok) {
            throw CoreException(envelope.error ?: "native call failed")
        }
        return envelope.data ?: throw CoreException("native call returned no data")
    }

    private inline fun <reified T> decodeAs(response: String): T =
        AetherJson.decodeFromJsonElement(decode(response))

    fun version(): CoreVersion = decodeAs(AetherCore.nativeVersion())

    fun init(filesDir: File): CoreLoad {
        val payload = AetherCore.nativeInit(filesDir.absolutePath)
        return decodeAs(payload)
    }

    fun load(): CoreLoad = decodeAs(AetherCore.nativeLoad())

    fun save(config: AetherConfig) {
        decode(AetherCore.nativeSave(AetherJson.encodeToString(AetherConfig.serializer(), config)))
    }

    fun reset(): AetherConfig = decodeAs(AetherCore.nativeReset())

    fun validate(raw: String): AetherConfig {
        // The core answers {"valid":true,"config":{...}} so validation can report
        // a warning list later without changing the envelope shape.
        val data = decode(AetherCore.nativeValidate(raw)) as? kotlinx.serialization.json.JsonObject
            ?: throw CoreException("validate returned no object")
        val config = data["config"] ?: throw CoreException("validate returned no config")
        return AetherJson.decodeFromJsonElement(AetherConfig.serializer(), config)
    }

    fun import(raw: String): AetherConfig = decodeAs(AetherCore.nativeImport(raw))

    fun export(): String {
        val data = decode(AetherCore.nativeExport())
        return data.toString().let { _ ->
            (data as? kotlinx.serialization.json.JsonObject)
                ?.get("json")
                ?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
                ?: throw CoreException("export failed")
        }
    }

    fun profiles(): ProfilesInfo = decodeAs(AetherCore.nativeProfiles())

    fun saveProfile(name: String): String {
        val data = decode(AetherCore.nativeSaveProfile(name))
        return (data as? kotlinx.serialization.json.JsonObject)
            ?.get("name")
            ?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content }
            ?: name
    }

    fun activateProfile(name: String): AetherConfig = decodeAs(AetherCore.nativeActivateProfile(name))

    fun deleteProfile(name: String) {
        decode(AetherCore.nativeDeleteProfile(name))
    }

    fun snap(layout: HudLayout, id: String, x: Float, y: Float, w: Float, h: Float, threshold: Float = 6f): SnapResult {
        val request = buildString {
            append("{\"layout\":")
            append(AetherJson.encodeToString(HudLayout.serializer(), layout))
            append(",\"id\":\"").append(id.replace("\"", ""))
            append("\",\"x\":").append(x)
            append(",\"y\":").append(y)
            append(",\"w\":").append(w)
            append(",\"h\":").append(h)
            append(",\"threshold\":").append(threshold)
            append('}')
        }
        return decodeAs(AetherCore.nativeHudSnap(request))
    }

    fun clamp(x: Float, y: Float, w: Float, h: Float): Rect {
        val request = "{\"x\":$x,\"y\":$y,\"w\":$w,\"h\":$h}"
        return decodeAs(AetherCore.nativeHudClamp(request))
    }

    fun strings(language: String, turkish: String, english: String): StringsPayload =
        decodeAs(AetherCore.nativeStrings(language, turkish, english))

    fun resolveLocale(tag: String): String = AetherCore.nativeResolveLocale(tag)
}

/** Native-backed frame statistics. One handle per monitor, destroyed on close. */
class NativeFrameStats(capacity: Int = 180) : AutoCloseable {
    private var handle: Long = AetherCore.nativeFrameStatsCreate(capacity)

    fun push(frameMs: Float): Float =
        if (handle > 0) AetherCore.nativeFrameStatsPush(handle, frameMs) else 0f

    fun snapshot(): FrameSnapshot =
        if (handle > 0) {
            try {
                AetherJson.decodeFromJsonElement(
                    FrameSnapshot.serializer(),
                    decodeEnvelopeData(AetherCore.nativeFrameStatsSnapshot(handle)),
                )
            } catch (t: Throwable) {
                FrameSnapshot()
            }
        } else {
            FrameSnapshot()
        }

    fun reset() {
        if (handle > 0) AetherCore.nativeFrameStatsReset(handle)
    }

    override fun close() {
        if (handle > 0) {
            AetherCore.nativeFrameStatsDestroy(handle)
            handle = 0
        }
    }
}

/** Native-backed CPS counter with a sliding window. */
class NativeCpsCounter(windowMs: Long = 1000) : AutoCloseable {
    private var handle: Long = AetherCore.nativeCpsCreate(windowMs)

    fun push(nowMs: Long): Int =
        if (handle > 0) AetherCore.nativeCpsPush(handle, nowMs) else 0

    fun snapshot(nowMs: Long): CpsSnapshot =
        if (handle > 0) {
            try {
                AetherJson.decodeFromJsonElement(
                    CpsSnapshot.serializer(),
                    decodeEnvelopeData(AetherCore.nativeCpsSnapshot(handle, nowMs)),
                )
            } catch (t: Throwable) {
                CpsSnapshot()
            }
        } else {
            CpsSnapshot()
        }

    fun reset() {
        if (handle > 0) AetherCore.nativeCpsReset(handle)
    }

    override fun close() {
        if (handle > 0) {
            AetherCore.nativeCpsDestroy(handle)
            handle = 0
        }
    }
}
