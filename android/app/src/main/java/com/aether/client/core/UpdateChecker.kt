package com.aether.client.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tag: String,
    val name: String,
    val url: String,
    val publishedAt: String,
    val notes: String,
    val apkUrl: String?,
)

/**
 * Reads public release metadata from the project's GitHub repository.
 * No credentials are embedded; the request is an anonymous, read-only GET.
 */
object UpdateChecker {

    const val REPO = "ereasaf9-hue/aether-client"
    private const val API = "https://api.github.com/repos/$REPO/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    fun check(): Result<ReleaseInfo> = runCatching {
        val connection = (URL(API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "AetherClient-Android")
        }
        try {
            if (connection.responseCode != 200) {
                throw IllegalStateException("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(json.parseToJsonElement(body) as JsonObject)
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(obj: JsonObject): ReleaseInfo {
        val assets = obj["assets"] as? JsonArray
        val apk = assets
            ?.mapNotNull { it as? JsonObject }
            ?.firstOrNull { (it["name"]?.jsonPrimitive?.content ?: "").endsWith(".apk") }
            ?.get("browser_download_url")?.jsonPrimitive?.content
        return ReleaseInfo(
            tag = obj["tag_name"]?.jsonPrimitive?.content ?: "",
            name = obj["name"]?.jsonPrimitive?.content ?: "",
            url = obj["html_url"]?.jsonPrimitive?.content ?: "",
            publishedAt = obj["published_at"]?.jsonPrimitive?.content ?: "",
            notes = obj["body"]?.jsonPrimitive?.content ?: "",
            apkUrl = apk,
        )
    }

    /** Numeric comparison of `1.0.0` style tags. */
    fun isNewer(remote: String, local: String): Boolean {
        val a = remote.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        val b = local.trim().removePrefix("v").split('.').mapNotNull { it.toIntOrNull() }
        return MinecraftProbe.compare(a, b) > 0
    }
}
