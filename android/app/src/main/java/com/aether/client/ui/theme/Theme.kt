package com.aether.client.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aether.client.core.AetherConfig
import com.aether.client.core.Strings

data class AetherDesign(
    val accent: Color,
    val animations: Boolean,
    val glow: Boolean,
    val background: String,
)

val LocalDesign = staticCompositionLocalOf {
    AetherDesign(AetherPalette.Primary, true, true, "midnight")
}

val LocalStrings = staticCompositionLocalOf { Strings.EMPTY }
val LocalConfig = staticCompositionLocalOf { AetherConfig() }

private val AetherShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AetherTheme(config: AetherConfig, strings: Strings, content: @Composable () -> Unit) {
    val accent = parseAccent(config.appearance.accent)
    val scheme = darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = accent.copy(alpha = 0.18f),
        onPrimaryContainer = Color.White,
        secondary = AetherPalette.SoftViolet,
        onSecondary = AetherPalette.Background,
        secondaryContainer = AetherPalette.SurfaceHighlight,
        onSecondaryContainer = AetherPalette.TextPrimary,
        tertiary = AetherPalette.BrightPurple,
        background = AetherPalette.Background,
        onBackground = AetherPalette.TextPrimary,
        surface = AetherPalette.Surface,
        onSurface = AetherPalette.TextPrimary,
        surfaceVariant = AetherPalette.SurfaceElevated,
        onSurfaceVariant = AetherPalette.TextSecondary,
        outline = AetherPalette.Border,
        outlineVariant = AetherPalette.Border.copy(alpha = 0.6f),
        error = AetherPalette.Error,
        onError = Color.White,
        scrim = Color.Black,
    )

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalConfig provides config,
        LocalDesign provides AetherDesign(
            accent = accent,
            animations = config.appearance.reduceMotion.not() && config.general.animations,
            glow = config.appearance.showGlow,
            background = config.appearance.background,
        ),
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AetherTypography,
            shapes = AetherShapes,
            content = content,
        )
    }
}
