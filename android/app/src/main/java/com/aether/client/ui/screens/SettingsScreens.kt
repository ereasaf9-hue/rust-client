package com.aether.client.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.Accents
import com.aether.client.core.BackgroundStyles
import com.aether.client.core.LanguagePref
import com.aether.client.core.PerformanceModes
import com.aether.client.overlay.OverlayPermissions
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.ConfirmDialog
import com.aether.client.ui.components.DangerButton
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.SegmentedControl
import com.aether.client.ui.components.SettingRow
import com.aether.client.ui.components.ToggleRow
import com.aether.client.ui.nav.Routes
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import com.aether.client.ui.theme.parseAccent
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: AetherViewModel, onNavigate: (String) -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(strings.t("screen.settings.title"), style = MaterialTheme.typography.headlineMedium, color = AetherPalette.TextPrimary)
        Text(strings.t("screen.settings.subtitle"), style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = strings.t("settings.personalization"))
        Spacer(Modifier.height(8.dp))
        AetherCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SettingsLink(Icons.Rounded.Language, strings.t("screen.language.title"), strings.t("settings.language_value.${config.general.language}"), { onNavigate(Routes.LANGUAGE) })
            Divider()
            SettingsLink(Icons.Rounded.Palette, strings.t("screen.appearance.title"), config.appearance.accent, { onNavigate(Routes.APPEARANCE) })
            Divider()
            SettingsLink(Icons.Rounded.Tune, strings.t("screen.general.title"), strings.t("settings.general_body"), { onNavigate(Routes.GENERAL) })
        }

        Spacer(Modifier.height(16.dp))
        SectionHeader(title = strings.t("settings.features"))
        Spacer(Modifier.height(8.dp))
        AetherCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SettingsLink(Icons.Rounded.Dashboard, strings.t("screen.overlay.title"), strings.t("settings.overlay_body"), { onNavigate(Routes.OVERLAY) })
            Divider()
            SettingsLink(Icons.Rounded.Folder, strings.t("screen.profiles.title"), config.activeProfile, { onNavigate(Routes.PROFILES) })
            Divider()
            SettingsLink(Icons.Rounded.Settings, strings.t("screen.controls.title"), strings.t("settings.controls_body"), { onNavigate(Routes.CONTROLS) })
            Divider()
            SettingsLink(Icons.Rounded.AutoAwesome, strings.t("screen.performance.title"), strings.t("performance.mode.${config.performance.mode}"), { onNavigate(Routes.PERFORMANCE) })
        }

        Spacer(Modifier.height(16.dp))
        SectionHeader(title = strings.t("settings.support"))
        Spacer(Modifier.height(8.dp))
        AetherCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SettingsLink(Icons.Rounded.SystemUpdate, strings.t("screen.updates.title"), "v${vm.currentVersionName()}", { onNavigate(Routes.UPDATES) })
            Divider()
            SettingsLink(Icons.Rounded.MonitorHeart, strings.t("screen.diagnostics.title"), strings.t("settings.diagnostics_body"), { onNavigate(Routes.DIAGNOSTICS) })
            Divider()
            SettingsLink(Icons.Rounded.Badge, strings.t("screen.account.title"), strings.t("settings.account_body"), { onNavigate(Routes.ACCOUNT) })
            Divider()
            SettingsLink(Icons.Rounded.Info, strings.t("screen.about.title"), strings.t("settings.about_body"), { onNavigate(Routes.ABOUT) })
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(AetherPalette.Border.copy(alpha = 0.5f)),
    )
}

@Composable
private fun SettingsLink(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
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
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = AetherPalette.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = AetherPalette.TextMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsPage(title: String, subtitle: String?, onBack: () -> Unit, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(title = title, subtitle = subtitle, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Language
// ---------------------------------------------------------------------------

@Composable
fun LanguageScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val accent = LocalDesign.current.accent

    SettingsPage(strings.t("screen.language.title"), strings.t("screen.language.subtitle"), onBack) {
        InfoBanner(
            text = strings.t("language.detection_body"),
            tone = com.aether.client.ui.components.BannerTone.INFO,
        )
        Spacer(Modifier.height(16.dp))
        SegmentedControl(
            options = listOf(
                LanguagePref.SYSTEM to strings.t("language.system"),
                LanguagePref.TURKISH to "Türkçe",
                LanguagePref.ENGLISH to "English",
            ),
            selected = config.general.language,
            onSelect = { vm.setLanguage(it) },
        )
        Spacer(Modifier.height(16.dp))
        AetherCard {
            SettingRow(
                title = strings.t("language.current"),
                subtitle = strings.t("language.device", vm.deviceTag),
                trailing = {
                    com.aether.client.ui.components.ValueBadge(
                        text = if (strings.isTurkish) "Türkçe" else "English",
                        color = accent,
                    )
                },
            )
            SettingRow(
                title = strings.t("language.az_note_title"),
                subtitle = strings.t("language.az_note"),
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}

// ---------------------------------------------------------------------------
// Appearance
// ---------------------------------------------------------------------------

@Composable
fun AppearanceScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val appearance = config.appearance
    val accent = LocalDesign.current.accent

    SettingsPage(strings.t("screen.appearance.title"), strings.t("screen.appearance.subtitle"), onBack) {
        SectionHeader(title = strings.t("appearance.accent"))
        Spacer(Modifier.height(10.dp))
        AetherCard {
            Accents.all.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    row.forEach { hex ->
                        val color = parseAccent(hex)
                        val selected = appearance.accent.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f))))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) Color.White else AetherPalette.Border,
                                    shape = CircleShape,
                                )
                                .clickable { vm.setAccent(hex) },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Box(Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                            }
                        }
                    }
                    repeat(4 - row.size) { Spacer(Modifier.size(44.dp)) }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = strings.t("appearance.scale"))
        Spacer(Modifier.height(8.dp))
        AetherCard {
            Row {
                Text(strings.t("appearance.ui_scale"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                Text("${(appearance.uiScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
            }
            AetherSlider(
                value = appearance.uiScale,
                onValueChange = { v -> vm.update { it.copy(appearance = it.appearance.copy(uiScale = v)) } },
                valueRange = 0.85f..1.15f,
                steps = 5,
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = strings.t("appearance.background"))
        Spacer(Modifier.height(8.dp))
        SegmentedControl(
            options = listOf(
                BackgroundStyles.MIDNIGHT to strings.t("option.midnight"),
                BackgroundStyles.NEBULA to strings.t("option.nebula"),
                BackgroundStyles.MINIMAL to strings.t("option.minimal"),
            ),
            selected = appearance.background,
            onSelect = { v -> vm.update { it.copy(appearance = it.appearance.copy(background = v)) } },
        )

        Spacer(Modifier.height(18.dp))
        AetherCard {
            ToggleRow(
                title = strings.t("appearance.glow"),
                subtitle = strings.t("appearance.glow_body"),
                checked = appearance.showGlow,
                onCheckedChange = { v -> vm.update { it.copy(appearance = it.appearance.copy(showGlow = v)) } },
            )
            ToggleRow(
                title = strings.t("appearance.reduce_motion"),
                subtitle = strings.t("appearance.reduce_motion_body"),
                checked = appearance.reduceMotion,
                onCheckedChange = { v -> vm.update { it.copy(appearance = it.appearance.copy(reduceMotion = v)) } },
            )
            ToggleRow(
                title = strings.t("appearance.compact"),
                checked = appearance.compactLists,
                onCheckedChange = { v -> vm.update { it.copy(appearance = it.appearance.copy(compactLists = v)) } },
            )
        }
        Spacer(Modifier.height(28.dp))
    }
}

// ---------------------------------------------------------------------------
// General
// ---------------------------------------------------------------------------

@Composable
fun GeneralScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val general = config.general
    var confirmReset by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    SettingsPage(strings.t("screen.general.title"), strings.t("screen.general.subtitle"), onBack) {
        AetherCard {
            ToggleRow(
                title = strings.t("general.notifications"),
                subtitle = strings.t("general.notifications_body"),
                icon = Icons.Rounded.Notifications,
                checked = general.notifications,
                onCheckedChange = { v -> vm.update { it.copy(general = it.general.copy(notifications = v)) } },
            )
            ToggleRow(
                title = strings.t("general.haptics"),
                icon = Icons.Rounded.Vibration,
                checked = general.haptics,
                onCheckedChange = { v -> vm.update { it.copy(general = it.general.copy(haptics = v)) } },
            )
            ToggleRow(
                title = strings.t("general.animations"),
                icon = Icons.Rounded.AutoAwesome,
                checked = general.animations,
                onCheckedChange = { v -> vm.update { it.copy(general = it.general.copy(animations = v)) } },
            )
            ToggleRow(
                title = strings.t("general.launch_prompt"),
                subtitle = strings.t("general.launch_prompt_body"),
                checked = general.launchMinecraftPrompt,
                onCheckedChange = { v -> vm.update { it.copy(general = it.general.copy(launchMinecraftPrompt = v)) } },
            )
            ToggleRow(
                title = strings.t("general.keep_awake"),
                checked = config.performance.keepScreenOn,
                onCheckedChange = { v -> vm.update { it.copy(performance = it.performance.copy(keepScreenOn = v)) } },
            )
            ToggleRow(
                title = strings.t("general.logging"),
                subtitle = strings.t("general.logging_body"),
                checked = config.performance.diagnosticLogging,
                onCheckedChange = { v -> vm.update { it.copy(performance = it.performance.copy(diagnosticLogging = v)) } },
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = strings.t("general.danger"))
        Spacer(Modifier.height(8.dp))
        DangerButton(
            text = strings.t("general.reset_all"),
            modifier = Modifier.fillMaxWidth(),
            onClick = { confirmReset = true },
        )
        if (message != null) {
            Spacer(Modifier.height(10.dp))
            Text(message!!, style = MaterialTheme.typography.bodySmall, color = AetherPalette.Success)
        }
        Spacer(Modifier.height(28.dp))
    }

    if (confirmReset) {
        ConfirmDialog(
            title = strings.t("general.reset_all"),
            message = strings.t("general.reset_all_body"),
            confirmLabel = strings.t("action.reset"),
            dismissLabel = strings.t("action.cancel"),
            destructive = true,
            onConfirm = {
                vm.resetAll { ok -> message = if (ok) strings.t("general.reset_done") else strings.t("error.generic") }
                confirmReset = false
            },
            onDismiss = { confirmReset = false },
        )
    }
}

// ---------------------------------------------------------------------------
// Overlay
// ---------------------------------------------------------------------------

@Composable
fun OverlaySettingsScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val config by vm.config.collectAsStateWithLifecycle()
    val overlay = config.overlay
    val accent = LocalDesign.current.accent
    var permissionGranted by remember { mutableStateOf(vm.canDrawOverlays()) }
    var message by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        permissionGranted = vm.canDrawOverlays()
        if (permissionGranted) {
            vm.update { it.copy(overlay = it.overlay.copy(enabled = true, hidden = false)) }
            vm.startOverlay()
        }
    }

    SettingsPage(strings.t("screen.overlay.title"), strings.t("screen.overlay.subtitle"), onBack) {
        InfoBanner(
            text = strings.t("overlay.explain_body"),
            tone = com.aether.client.ui.components.BannerTone.INFO,
            title = strings.t("overlay.explain_title"),
        )

        Spacer(Modifier.height(16.dp))
        AetherCard(elevated = true) {
            ToggleRow(
                title = strings.t("overlay.enabled"),
                subtitle = when {
                    overlay.enabled && vm.overlayRunning -> strings.t("overlay.running")
                    overlay.enabled && !permissionGranted -> strings.t("overlay.permission_missing")
                    else -> strings.t("overlay.stopped")
                },
                icon = Icons.Rounded.Dashboard,
                checked = overlay.enabled && vm.overlayRunning,
                onCheckedChange = { want ->
                    if (want) {
                        if (!permissionGranted) {
                            permissionLauncher.launch(OverlayPermissions.settingsIntent(context))
                        } else {
                            vm.update { it.copy(overlay = it.overlay.copy(enabled = true, hidden = false)) }
                            val started = vm.startOverlay()
                            message = if (started) strings.t("overlay.started") else strings.t("overlay.permission_missing")
                        }
                    } else {
                        vm.update { it.copy(overlay = it.overlay.copy(enabled = false, hidden = false)) }
                        vm.stopOverlay()
                    }
                },
            )
            if (message != null) {
                Text(message!!, style = MaterialTheme.typography.bodySmall, color = accent, modifier = Modifier.padding(bottom = 6.dp))
            }
            ToggleRow(
                title = strings.t("overlay.hidden"),
                subtitle = strings.t("overlay.hidden_body"),
                checked = overlay.hidden,
                enabled = overlay.enabled,
                onCheckedChange = { v ->
                    vm.update { it.copy(overlay = it.overlay.copy(hidden = v)) }
                    if (!v) vm.startOverlay()
                },
            )
            ToggleRow(
                title = strings.t("overlay.haptics"),
                checked = overlay.haptics,
                onCheckedChange = { v -> vm.update { it.copy(overlay = it.overlay.copy(haptics = v)) } },
            )
            ToggleRow(
                title = strings.t("overlay.auto_attach"),
                subtitle = strings.t("overlay.auto_attach_body"),
                checked = overlay.autoAttach,
                onCheckedChange = { v -> vm.update { it.copy(overlay = it.overlay.copy(autoAttach = v)) } },
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionHeader(title = strings.t("overlay.appearance"))
        Spacer(Modifier.height(8.dp))
        AetherCard {
            Row {
                Text(strings.t("overlay.size"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                Text("${overlay.buttonSizeDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = accent)
            }
            AetherSlider(
                value = overlay.buttonSizeDp,
                onValueChange = { v -> vm.update { it.copy(overlay = it.overlay.copy(buttonSizeDp = v)) } },
                valueRange = 40f..72f,
                steps = 7,
            )
            Row {
                Text(strings.t("overlay.opacity"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                Text("${(overlay.opacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
            }
            AetherSlider(
                value = overlay.opacity,
                onValueChange = { v -> vm.update { it.copy(overlay = it.overlay.copy(opacity = v)) } },
                valueRange = 0.3f..1f,
                steps = 6,
            )
            Row {
                Text(strings.t("overlay.panel_scale"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                Text("${(overlay.panelScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = accent)
            }
            AetherSlider(
                value = overlay.panelScale,
                onValueChange = { v -> vm.update { it.copy(overlay = it.overlay.copy(panelScale = v)) } },
                valueRange = 0.85f..1.15f,
                steps = 5,
            )
            Spacer(Modifier.height(6.dp))
            com.aether.client.ui.components.GhostButton(
                text = strings.t("overlay.reset_position"),
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.update { it.copy(overlay = it.overlay.copy(positionX = 0.88f, positionY = 0.42f)) } },
            )
        }

        Spacer(Modifier.height(14.dp))
        InfoBanner(
            text = strings.t("overlay.limitations_body"),
            tone = com.aether.client.ui.components.BannerTone.WARNING,
            title = strings.t("overlay.limitations_title"),
        )
        Spacer(Modifier.height(28.dp))
    }
}
