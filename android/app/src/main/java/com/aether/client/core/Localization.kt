package com.aether.client.core

import android.content.Context

/**
 * Immutable string catalog. Values come from `assets/i18n/strings-<lang>.json`
 * and are parsed by the Rust core, so both platforms share one implementation
 * of locale resolution and one validation path.
 */
class Strings(
    val language: String,
    private val map: Map<String, String>,
) {
    val isTurkish: Boolean get() = language == "tr"

    fun t(key: String): String = map[key] ?: key

    fun t(key: String, vararg args: Any?): String {
        var out = t(key)
        args.forEachIndexed { index, arg ->
            out = out.replace("{$index}", arg?.toString() ?: "")
        }
        return out
    }

    fun has(key: String): Boolean = map.containsKey(key)

    companion object {
        val EMPTY = Strings("en", emptyMap())
    }
}

object Localization {

    private const val TR_ASSET = "i18n/strings-tr.json"
    private const val EN_ASSET = "i18n/strings-en.json"

    fun readAsset(context: Context, path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    /** Resolve the active catalog: manual preference wins, then the device tag. */
    fun resolve(core: Core, preference: String, deviceTag: String): String = when (preference) {
        LanguagePref.TURKISH -> "tr"
        LanguagePref.ENGLISH -> "en"
        else -> core.resolveLocale(deviceTag).ifBlank { "en" }
    }

    fun load(context: Context, core: Core, preference: String, deviceTag: String): Strings {
        val language = resolve(core, preference, deviceTag)
        val tr = readAsset(context, TR_ASSET)
        val en = readAsset(context, EN_ASSET)
        val payload = core.strings(language, tr, en)
        return Strings(payload.language, payload.strings)
    }
}
