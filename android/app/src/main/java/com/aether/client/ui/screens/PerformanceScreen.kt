package com.aether.client.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.PerformanceModes
import com.aether.client.core.Strings
import com.aether.client.core.thermalLevelOf
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.EmptyState
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.SegmentedControl
import com.aether.client.ui.components.StatTile
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import kotlin.math.max
import kotlin.math.roundToInt
import java.util.Locale

@Composable
fun PerformanceScreen(vm: AetherViewModel) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val device by vm.device.collectAsStateWithLifecycle()
    val frames = vm.frames
    val cps = vm.cps
    val accent = LocalDesign.current.accent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(strings.t("screen.performance.title"), style = MaterialTheme.typography.headlineMedium, color = AetherPalette.TextPrimary)
                Text(strings.t("screen.performance.subtitle"), style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)
            }
            com.aether.client.ui.components.PillChip(
                text = strings.t("performance.mode.${config.performance.mode}"),
                selected = true,
                onClick = { },
            )
        }

        Spacer(Modifier.height(16.dp))

        AetherCard(elevated = true, contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (frames.average > 0) frames.average.roundToInt().toString() else "—",
                    style = MaterialTheme.typography.displayMedium,
                    color = AetherPalette.TextPrimary,
                )
                Spacer(Modifier.width(6.dp))
                Text("FPS", style = MaterialTheme.typography.labelMedium, color = AetherPalette.TextMuted, modifier = Modifier.padding(bottom = 8.dp))
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", frames.averageFrameMs)} ms",
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherPalette.TextSecondary,
                    )
                    Text(
                        text = strings.t("performance.jank", (frames.jankRatio * 100).roundToInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (frames.jankRatio > 0.1f) AetherPalette.Warning else AetherPalette.Success,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            FrameGraph(frames.history, accent)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat(strings.t("performance.p99"), "${String.format(Locale.US, "%.1f", frames.p99FrameMs)} ms", Modifier.weight(1f))
                MiniStat(strings.t("performance.min"), "${frames.min.roundToInt()}", Modifier.weight(1f))
                MiniStat(strings.t("performance.frames"), "${frames.frames}", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(10.dp))
        InfoBanner(
            text = strings.t("performance.disclaimer"),
            tone = com.aether.client.ui.components.BannerTone.INFO,
        )

        Spacer(Modifier.height(20.dp))
        SectionHeader(title = strings.t("performance.device"))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                label = strings.t("home.ram"),
                value = "${device.ramUsedMb}",
                unit = "/ ${device.ramTotalMb} MB",
                icon = Icons.Rounded.Memory,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                label = strings.t("home.cpu"),
                value = "${device.cpuUsagePercent.roundToInt()}",
                unit = "% · ${device.cpuCores}×",
                icon = Icons.Rounded.Speed,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                label = strings.t("home.battery"),
                value = "${device.batteryPercent}",
                unit = "%",
                icon = Icons.Rounded.BatteryChargingFull,
                tint = if (device.batteryPercent < 20) AetherPalette.Warning else AetherPalette.Success,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                label = strings.t("performance.thermal"),
                value = strings.t("performance.thermal.${thermalLevelOf(device.thermalStatus).name.lowercase()}"),
                icon = Icons.Rounded.Thermostat,
                tint = if (device.thermalStatus >= 3) AetherPalette.Warning else AetherPalette.SoftViolet,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader(title = strings.t("performance.cps_test"))
        Spacer(Modifier.height(10.dp))
        AetherCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = strings.t("performance.cps_help"),
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherPalette.TextMuted,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${cps.cps}", style = MaterialTheme.typography.headlineMedium, color = accent)
                    Text(strings.t("performance.cps"), style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted)
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.10f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { vm.registerTap() }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = strings.t("performance.tap_here"),
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    strings.t("performance.peak", cps.peak, cps.total),
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                    modifier = Modifier.weight(1f),
                )
                GhostButton(text = strings.t("action.reset"), onClick = { vm.resetCps() })
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader(title = strings.t("performance.monitoring"))
        Spacer(Modifier.height(10.dp))
        AetherCard {
            SegmentedControl(
                options = listOf(
                    PerformanceModes.BALANCED to strings.t("performance.mode.balanced"),
                    PerformanceModes.PERFORMANCE to strings.t("performance.mode.performance"),
                    PerformanceModes.BATTERY_SAVER to strings.t("performance.mode.battery_saver"),
                ),
                selected = if (config.performance.mode == PerformanceModes.CUSTOM) PerformanceModes.BALANCED else config.performance.mode,
                onSelect = { vm.setPerformanceMode(it) },
            )
            Spacer(Modifier.height(14.dp))
            Row {
                Text(strings.t("performance.interval"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                Text("${config.performance.sampleIntervalMs} ms", style = MaterialTheme.typography.labelMedium, color = accent)
            }
            AetherSlider(
                value = config.performance.sampleIntervalMs.toFloat(),
                onValueChange = { value ->
                    vm.update { cfg ->
                        cfg.copy(
                            performance = cfg.performance.copy(
                                mode = PerformanceModes.CUSTOM,
                                sampleIntervalMs = value.roundToInt(),
                            ),
                        )
                    }
                },
                valueRange = 250f..5000f,
                steps = 18,
            )
            Text(
                text = strings.t("performance.interval_hint"),
                style = MaterialTheme.typography.bodySmall,
                color = AetherPalette.TextMuted,
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun FrameGraph(history: List<Float>, accent: Color) {
    val values = history.takeLast(64)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0E0917))
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(14.dp)),
    ) {
        if (values.size < 2) {
            EmptyState(
                title = "",
                message = LocalStrings.current.t("performance.collecting"),
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val maxValue = max(values.maxOrNull() ?: 60f, 60f) * 1.1f
                val stepX = size.width / (values.size - 1).coerceAtLeast(1)
                val path = Path()
                val fill = Path()
                values.forEachIndexed { index, value ->
                    val x = index * stepX
                    val y = size.height - (value / maxValue) * size.height
                    if (index == 0) {
                        path.moveTo(x, y)
                        fill.moveTo(x, size.height)
                        fill.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fill.lineTo(x, y)
                    }
                }
                fill.lineTo(size.width, size.height)
                fill.close()
                drawPath(
                    path = fill,
                    brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.28f), Color.Transparent)),
                )
                drawPath(
                    path = path,
                    color = accent,
                    style = Stroke(width = 2.2f, cap = StrokeCap.Round),
                )
                drawLine(
                    color = AetherPalette.TextMuted.copy(alpha = 0.25f),
                    start = Offset(0f, size.height * 0.5f),
                    end = Offset(size.width, size.height * 0.5f),
                    strokeWidth = 1f,
                )
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AetherPalette.SurfaceElevated)
            .padding(vertical = 8.dp, horizontal = 10.dp),
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted, fontSize = 8.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
