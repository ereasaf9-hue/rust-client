package com.aether.client.ui.theme

import androidx.compose.ui.graphics.Color

/** Central color tokens for the Rust Client design system. */
object AetherPalette {
    val Primary = Color(0xFF8B5CF6)
    val BrightPurple = Color(0xFFA855F7)
    val SoftViolet = Color(0xFFA78BFA)
    val DeepViolet = Color(0xFF581C87)

    val Background = Color(0xFF0D0D12)
    val BackgroundSecondary = Color(0xFF15151D)
    val Surface = Color(0xFF1C1C27)
    val SurfaceElevated = Color(0xFF242431)
    val SurfaceHighlight = Color(0xFF30303D)

    val TextPrimary = Color(0xFFF5F5FA)
    val TextSecondary = Color(0xFF9292A3)
    val TextMuted = Color(0xFF626273)

    val Border = Color(0xFF30303D)
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)
}

/** Parses `#RRGGBB`; falls back to the Rust Client violet on invalid input. */
fun parseAccent(hex: String): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        if (cleaned.length != 6) return AetherPalette.Primary
        Color(0xFF000000 or cleaned.toLong(16))
    } catch (t: Throwable) {
        AetherPalette.Primary
    }
}

fun Color.mix(other: Color, amount: Float): Color = Color(
    red = red + (other.red - red) * amount,
    green = green + (other.green - green) * amount,
    blue = blue + (other.blue - blue) * amount,
    alpha = alpha + (other.alpha - alpha) * amount,
)

fun Color.withAlphaValue(alpha: Float): Color = copy(alpha = alpha.coerceIn(0f, 1f))
