package com.aether.client.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aether.client.core.AetherConfig
import com.aether.client.core.Availability
import com.aether.client.core.ModuleDef
import com.aether.client.core.ModuleState
import com.aether.client.core.Strings
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import com.aether.client.ui.theme.withAlphaValue

// ---------------------------------------------------------------------------
// Background
// ---------------------------------------------------------------------------

@Composable
fun AetherBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val design = LocalDesign.current
    val style = design.background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        AetherPalette.Background,
                        if (style == "nebula") Color(0xFF160A28) else AetherPalette.BackgroundSecondary,
                        AetherPalette.Background,
                    ),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val accent = design.accent
            val radius = size.width * 0.95f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = if (design.glow) 0.16f else 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.12f, -size.height * 0.04f),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(size.width * 0.12f, -size.height * 0.04f),
            )
            if (style != "minimal") {
                val r2 = size.width * 0.7f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.95f, size.height * 0.55f),
                        radius = r2,
                    ),
                    radius = r2,
                    center = Offset(size.width * 0.95f, size.height * 0.55f),
                )
            }
        }
        content()
    }
}

// ---------------------------------------------------------------------------
// Logo
// ---------------------------------------------------------------------------

@Composable
fun RustClientLogo(size: Dp = 40.dp, tint: Color = Color.White, modifier: Modifier = Modifier) {
    val accent = LocalDesign.current.accent
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val scale = w / 108f
        val mark = Path().apply {
            moveTo(26f * scale, 18f * scale)
            lineTo(61f * scale, 18f * scale)
            cubicTo(81f * scale, 18f * scale, 92f * scale, 28f * scale, 92f * scale, 45f * scale)
            cubicTo(92f * scale, 58f * scale, 85f * scale, 67f * scale, 72f * scale, 71f * scale)
            lineTo(94f * scale, 90f * scale)
            lineTo(68f * scale, 90f * scale)
            lineTo(49f * scale, 73f * scale)
            lineTo(45f * scale, 73f * scale)
            lineTo(45f * scale, 90f * scale)
            lineTo(26f * scale, 90f * scale)
            close()
        }
        val counter = Path().apply {
            moveTo(45f * scale, 34f * scale)
            lineTo(60f * scale, 34f * scale)
            cubicTo(68f * scale, 34f * scale, 73f * scale, 37f * scale, 73f * scale, 45f * scale)
            cubicTo(73f * scale, 53f * scale, 68f * scale, 57f * scale, 60f * scale, 57f * scale)
            lineTo(45f * scale, 57f * scale)
            close()
        }
        drawPath(path = Path.combine(PathOperation.Difference, mark, counter), color = tint)
        drawLine(
            color = accent,
            start = Offset(26f * scale, 99f * scale),
            end = Offset(83f * scale, 99f * scale),
            strokeWidth = 4f * scale,
        )
    }
}

// ---------------------------------------------------------------------------
// Cards and sections
// ---------------------------------------------------------------------------

@Composable
fun AetherCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevated: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    borderColor: Color = AetherPalette.Border,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    val base = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(if (elevated) AetherPalette.SurfaceElevated else AetherPalette.Surface)
        .border(1.dp, borderColor, shape)

    val clickable = if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (pressed) 0.985f else 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "cardPress",
        )
        base.scale(scale).clickable(interactionSource = interaction, indication = null, onClick = onClick)
    } else {
        base
    }

    Column(modifier = clickable.padding(contentPadding), content = content)
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AetherPalette.TextMuted,
                letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherPalette.TextMuted,
                )
            }
        }
        trailing?.invoke(this)
    }
}

// ---------------------------------------------------------------------------
// Top bar / scaffold
// ---------------------------------------------------------------------------

@Composable
fun AetherTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (onBack != null) 6.dp else 20.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Rounded.ArrowBackIosNew,
                    contentDescription = null,
                    tint = AetherPalette.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(2.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = AetherPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        actions?.invoke(this)
    }
}

@Composable
fun ScreenColumn(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AetherTopBar(title = title, subtitle = subtitle, onBack = onBack, actions = actions)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit,
) {
    val accent = LocalDesign.current.accent
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.97f else 1f, label = "press")

    Box(
        modifier = modifier
            .height(52.dp)
            .scale(scale)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(accent, accent.copy(red = (accent.red + 0.06f).coerceAtMost(1f))))
                } else {
                    Brush.horizontalGradient(listOf(AetherPalette.SurfaceHighlight, AetherPalette.SurfaceHighlight))
                },
            )
            .clickable(interactionSource = interaction, indication = null, enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) Color.White else AetherPalette.TextMuted,
            )
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .border(1.dp, AetherPalette.Border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = AetherPalette.TextSecondary, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) AetherPalette.TextSecondary else AetherPalette.TextMuted,
        )
    }
}

@Composable
fun DangerButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(AetherPalette.Error.copy(alpha = 0.12f))
            .border(1.dp, AetherPalette.Error.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = AetherPalette.Error)
    }
}

// ---------------------------------------------------------------------------
// Controls
// ---------------------------------------------------------------------------

@Composable
fun AetherSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val accent = LocalDesign.current.accent
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = accent,
            uncheckedThumbColor = AetherPalette.TextMuted,
            uncheckedTrackColor = AetherPalette.SurfaceHighlight,
            uncheckedBorderColor = AetherPalette.Border,
            disabledCheckedTrackColor = accent.copy(alpha = 0.4f),
            disabledUncheckedTrackColor = AetherPalette.Surface,
        ),
    )
}

@Composable
fun AetherSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    valueText: String? = null,
    enabled: Boolean = true,
) {
    val accent = LocalDesign.current.accent
    Column(modifier.fillMaxWidth()) {
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = AetherPalette.SurfaceHighlight,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
                disabledActiveTrackColor = accent.copy(alpha = 0.3f),
            ),
        )
    }
}

@Composable
fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AetherPalette.SurfaceHighlight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = AetherPalette.TextSecondary, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)
            }
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    SettingRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        modifier = modifier,
        trailing = {
            AetherSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        },
    )
}

@Composable
fun PillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: ImageVector? = null,
) {
    val accent = LocalDesign.current.accent
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.18f) else AetherPalette.Surface,
        animationSpec = tween(160),
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) accent else AetherPalette.TextSecondary,
        animationSpec = tween(160),
        label = "chipFg",
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, if (selected) accent.copy(alpha = 0.55f) else AetherPalette.Border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Icon(leading, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}

@Composable
fun SegmentedControl(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalDesign.current.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AetherPalette.Surface)
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) accent.copy(alpha = 0.22f) else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) accent else AetherPalette.TextMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Data display
// ---------------------------------------------------------------------------

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    icon: ImageVector? = null,
    tint: Color = AetherPalette.SoftViolet,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(AetherPalette.Surface)
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AetherPalette.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = AetherPalette.TextPrimary)
            if (unit != null) {
                Spacer(Modifier.width(3.dp))
                Text(unit, style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted)
            }
        }
    }
}

@Composable
fun InfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: BannerTone = BannerTone.INFO,
    title: String? = null,
) {
    val (bg, fg) = when (tone) {
        BannerTone.INFO -> AetherPalette.SurfaceElevated to AetherPalette.TextSecondary
        BannerTone.WARNING -> AetherPalette.Warning.copy(alpha = 0.10f) to AetherPalette.Warning
        BannerTone.ERROR -> AetherPalette.Error.copy(alpha = 0.10f) to AetherPalette.Error
        BannerTone.SUCCESS -> AetherPalette.Success.copy(alpha = 0.10f) to AetherPalette.Success
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        if (title != null) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = fg)
            Spacer(Modifier.height(4.dp))
        }
        Text(text, style = MaterialTheme.typography.bodySmall, color = fg)
    }
}

enum class BannerTone { INFO, WARNING, ERROR, SUCCESS }

@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(8.dp).clip(CircleShape).background(color))
}

// ---------------------------------------------------------------------------
// Module card
// ---------------------------------------------------------------------------

@Composable
fun ModuleCard(
    module: ModuleDef,
    state: ModuleState,
    strings: Strings,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalDesign.current.accent
    val available = module.availability != Availability.UNAVAILABLE
    val shape = MaterialTheme.shapes.large
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AetherPalette.Surface)
            .border(
                1.dp,
                if (state.enabled) accent.copy(alpha = 0.45f) else AetherPalette.Border,
                shape,
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (state.enabled) accent.copy(alpha = 0.20f) else AetherPalette.SurfaceHighlight),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = strings.t(module.nameKey).take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = if (state.enabled) accent else AetherPalette.TextMuted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strings.t(module.nameKey),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (available) AetherPalette.TextPrimary else AetherPalette.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (state.favorite) {
                    Spacer(Modifier.width(6.dp))
                    Text("★", color = AetherPalette.Warning, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = strings.t(module.descKey),
                style = MaterialTheme.typography.bodySmall,
                color = AetherPalette.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (available) {
            AetherSwitch(checked = state.enabled, onCheckedChange = onToggle)
        } else {
            Text(
                text = strings.t("status.unavailable"),
                style = MaterialTheme.typography.labelSmall,
                color = AetherPalette.TextMuted,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// States
// ---------------------------------------------------------------------------

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AetherPalette.SurfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = AetherPalette.TextMuted, modifier = Modifier.size(26.dp))
            } else {
                RustClientLogo(size = 30.dp, tint = AetherPalette.TextMuted)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = AetherPalette.TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodySmall,
            color = AetherPalette.TextMuted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            GhostButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun LoadingState(label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            color = LocalDesign.current.accent,
            strokeWidth = 2.5.dp,
        )
        Spacer(Modifier.height(14.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AetherPalette.SurfaceElevated,
        titleContentColor = AetherPalette.TextPrimary,
        textContentColor = AetherPalette.TextSecondary,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    confirmLabel,
                    color = if (destructive) AetherPalette.Error else LocalDesign.current.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = AetherPalette.TextMuted)
            }
        },
    )
}

@Composable
fun ValueBadge(text: String, modifier: Modifier = Modifier, color: Color = AetherPalette.TextSecondary) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AetherPalette.SurfaceHighlight)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
fun AnimatedValue(value: String, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = value,
        label = "value",
        modifier = modifier,
    ) { text ->
        Text(text, style = MaterialTheme.typography.headlineSmall, color = AetherPalette.TextPrimary)
    }
}

@Composable
fun IconAction(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String? = null,
    tint: Color = AetherPalette.TextSecondary,
) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
    }
}
