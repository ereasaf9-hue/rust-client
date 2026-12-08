package com.aether.client.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The single source of truth for Aether's palette. Screens never invent colors;
 * everything is derived from these tokens plus the user's accent choice.
 */
object AetherPalette {
    val Primary = Color(0xFF9333EA)
    val BrightPurple = Color(0xFFA855F7)
    val SoftViolet = Color(0xFFC084FC)
    val DeepViolet = Color(0xFF581C87)

    val Background = Color(0xFF080610)
    val BackgroundSecondary = Color(0xFF100B19)
    val Surface = Color(0xFF171020)
    val SurfaceElevated = Color(0xFF21172E)
    val SurfaceHighlight = Color(0xFF2B1D3C)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB9A9CB)
    val TextMuted = Color(0xFF81728F)

    val Border = Color(0xFF332443)
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFEF4444)
}

/** Parses `#RRGGBB`; falls back to the Aether violet on anything unexpected. */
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
