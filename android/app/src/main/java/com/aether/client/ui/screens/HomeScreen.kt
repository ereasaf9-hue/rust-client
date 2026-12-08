package com.aether.client.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.Availability
import com.aether.client.core.Compatibility
import com.aether.client.core.ModuleCatalog
import com.aether.client.core.ModuleState
import com.aether.client.core.Strings
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherLogo
import com.aether.client.ui.components.AetherSwitch
import com.aether.client.ui.components.EmptyState
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.PillChip
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.StatTile
import com.aether.client.ui.nav.Routes
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import com.aether.client.ui.theme.withAlphaValue
import java.util.Locale

@Composable
fun HomeScreen(vm: AetherViewModel, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val device by vm.device.collectAsStateWithLifecycle()
    val minecraft = vm.minecraft
    val accent = LocalDesign.current.accent
    var message by remember { mutableStateOf<String?>(null) }

    val enabledModules = ModuleCatalog.all.filter { config.modules[it.id]?.enabled == true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AetherLogo(size = 30.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.t("app.name"),
                    style = MaterialTheme.typography.titleLarge,
                    color = AetherPalette.TextPrimary,
                )
                Text(
                    text = "v${vm.currentVersionName()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                )
            }
            IconButton(onClick = { onNavigate(Routes.UPDATES) }) {
                Icon(Icons.Rounded.BatteryChargingFull, contentDescription = strings.t("screen.updates.title"), tint = AetherPalette.TextSecondary, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = { onNavigate(Routes.SETTINGS) }) {
                Icon(Icons.Rounded.Settings, contentDescription = strings.t("nav.settings"), tint = AetherPalette.TextSecondary, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(18.dp))

        // ------------------------------------------------------------ hero
        AetherCard(elevated = true, contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    strings.t("home.minecraft").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.weight(1f))
                StatusBadge(
                    text = when (minecraft.compatibility) {
                        Compatibility.SUPPORTED -> strings.t("status.supported")
                        Compatibility.BELOW_TARGET -> strings.t("status.below_target")
                        Compatibility.UNKNOWN -> strings.t("status.unknown")
                        Compatibility.NOT_INSTALLED -> strings.t("status.not_installed")
                    },
                    color = when (minecraft.compatibility) {
                        Compatibility.SUPPORTED -> AetherPalette.Success
                        Compatibility.BELOW_TARGET -> AetherPalette.Warning
                        Compatibility.UNKNOWN -> AetherPalette.TextMuted
                        Compatibility.NOT_INSTALLED -> AetherPalette.Error
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (minecraft.installed) "Minecraft Bedrock" else strings.t("home.minecraft_missing"),
                style = MaterialTheme.typography.headlineSmall,
                color = AetherPalette.TextPrimary,
            )
            Text(
                text = minecraft.version?.let { "v$it" } ?: strings.t("home.minecraft_missing_body"),
                style = MaterialTheme.typography.bodySmall,
                color = AetherPalette.TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Dashboard, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = strings.t("home.overlay"),
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherPalette.TextPrimary,
                    )
                    Text(
                        text = when {
                            !config.overlay.enabled -> strings.t("home.overlay_off")
                            !vm.canDrawOverlays() -> strings.t("home.overlay_permission")
                            else -> strings.t("home.overlay_on")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherPalette.TextMuted,
                    )
                }
                AetherSwitch(
                    checked = config.overlay.enabled && vm.overlayRunning,
                    onCheckedChange = { want ->
                        if (!want) {
                            vm.update { it.copy(overlay = it.overlay.copy(enabled = false, hidden = false)) }
                            vm.stopOverlay()
                        } else {
                            onNavigate(Routes.OVERLAY)
                        }
                    },
                )
            }

            Spacer(Modifier.height(16.dp))

            PrimaryButton(
                text = if (minecraft.installed) strings.t("home.start_game") else strings.t("home.install_first"),
                icon = Icons.Rounded.PlayArrow,
                modifier = Modifier.fillMaxWidth(),
                enabled = minecraft.installed,
                onClick = {
                    val launched = vm.launchMinecraft()
                    message = if (launched) {
                        if (vm.overlayRunning) strings.t("home.launched_with_overlay") else strings.t("home.launched")
                    } else {
                        strings.t("error.launch_failed")
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
            GhostButton(
                text = strings.t("home.connection"),
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Tune,
                onClick = { onNavigate(Routes.CONNECTION) },
            )

            if (message != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = strings.t("home.stats"))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                label = strings.t("home.device"),
                value = device.model.ifBlank { "—" },
                icon = Icons.Rounded.PhoneAndroid,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                label = strings.t("home.android"),
                value = device.androidRelease.ifBlank { "—" },
                unit = "API ${device.sdk}",
                icon = Icons.Rounded.Memory,
                modifier = Modifier.weight(1f),
            )
        }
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
                value = "${device.cpuUsagePercent.toInt()}",
                unit = "%",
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
                label = strings.t("home.temperature"),
                value = String.format(Locale.US, "%.1f", device.batteryTempC),
                unit = "°C",
                icon = Icons.Rounded.Thermostat,
                tint = if (device.batteryTempC > 42) AetherPalette.Warning else AetherPalette.SoftViolet,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = strings.t("home.quick"))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(Icons.Rounded.Dashboard, strings.t("nav.hud"), Modifier.weight(1f)) { onNavigate(Routes.HUD) }
            QuickAction(Icons.Rounded.Layers, strings.t("nav.modules"), Modifier.weight(1f)) { onNavigate(Routes.MODULES) }
            QuickAction(Icons.Rounded.Speed, strings.t("nav.performance"), Modifier.weight(1f)) { onNavigate(Routes.PERFORMANCE) }
            QuickAction(Icons.Rounded.Tune, strings.t("nav.controls"), Modifier.weight(1f)) { onNavigate(Routes.CONTROLS) }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(
            title = strings.t("home.active_modules"),
            trailing = {
                Text(
                    text = "${enabledModules.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
            },
        )
        Spacer(Modifier.height(10.dp))
        if (enabledModules.isEmpty()) {
            AetherCard {
                EmptyState(
                    title = strings.t("home.no_modules"),
                    message = strings.t("home.no_modules_body"),
                    actionLabel = strings.t("home.browse"),
                    onAction = { onNavigate(Routes.MODULES) },
                )
            }
        } else {
            AetherCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)) {
                enabledModules.take(5).forEach { module ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (module.availability == Availability.ACTIVE) AetherPalette.Success else AetherPalette.Warning),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.t(module.nameKey),
                            style = MaterialTheme.typography.titleMedium,
                            color = AetherPalette.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        AetherSwitch(
                            checked = true,
                            onCheckedChange = { vm.setModuleEnabled(module.id, it) },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SectionHeader(title = strings.t("home.profile"))
        Spacer(Modifier.height(10.dp))
        AetherCard(onClick = { onNavigate(Routes.PROFILES) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = config.activeProfile.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = config.activeProfile,
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherPalette.TextPrimary,
                    )
                    Text(
                        text = strings.t("home.profile_body"),
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherPalette.TextMuted,
                    )
                }
                PillChip(text = strings.t("home.change"), selected = false, onClick = { onNavigate(Routes.PROFILES) })
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun StatusBadge(text: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.withAlphaValue(0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val accent = LocalDesign.current.accent
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(AetherPalette.Surface)
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = AetherPalette.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
