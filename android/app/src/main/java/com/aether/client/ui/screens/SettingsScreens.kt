package com.aether.client.ui.screens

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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.Accents
import com.aether.client.core.BackgroundStyles
import com.aether.client.core.LanguagePref
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.ConfirmDialog
import com.aether.client.ui.components.DangerButton
import com.aether.client.ui.components.InfoBanner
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
            SettingsLink(Icons.Rounded.Palette, strings.t("screen.appearance.title"), strings.t("settings.appearance_body"), { onNavigate(Routes.APPEARANCE) })
            Divider()
            SettingsLink(Icons.Rounded.Tune, strings.t("screen.general.title"), strings.t("settings.general_body"), { onNavigate(Routes.GENERAL) })
        }

        Spacer(Modifier.height(16.dp))
        SectionHeader(title = strings.t("settings.support"))
        Spacer(Modifier.height(8.dp))
        AetherCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            SettingsLink(Icons.Rounded.SystemUpdate, strings.t("screen.updates.title"), "v${vm.currentVersionName()}", { onNavigate(Routes.UPDATES) })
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
    var confirmReset by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    SettingsPage(strings.t("screen.general.title"), strings.t("screen.general.subtitle"), onBack) {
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
