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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.Availability
import com.aether.client.core.ChoiceSetting
import com.aether.client.core.ModuleCatalog
import com.aether.client.core.ModuleCategory
import com.aether.client.core.ModuleDef
import com.aether.client.core.PerfImpact
import com.aether.client.core.SettingDef
import com.aether.client.core.SliderSetting
import com.aether.client.core.ToggleSetting
import com.aether.client.core.floatValue
import com.aether.client.core.stringValue
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.ConfirmDialog
import com.aether.client.ui.components.DangerButton
import com.aether.client.ui.components.EmptyState
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.ModuleCard
import com.aether.client.ui.components.PillChip
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.SegmentedControl
import com.aether.client.ui.components.ToggleRow
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import kotlin.math.roundToInt

@Composable
fun ModulesScreen(vm: AetherViewModel, onOpenModule: (String) -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<ModuleCategory?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var sortEnabledFirst by remember { mutableStateOf(true) }
    var confirmReset by remember { mutableStateOf(false) }

    val modules = remember(query, category, favoritesOnly, sortEnabledFirst, config.modules, strings) {
        val base = ModuleCatalog.search(query, strings)
            .filter { category == null || it.category == category }
            .filter { !favoritesOnly || config.modules[it.id]?.favorite == true }
        if (sortEnabledFirst) base.sortedByDescending { config.modules[it.id]?.enabled == true } else base
    }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.modules.title"),
            subtitle = strings.t("screen.modules.count", modules.size),
            actions = {
                IconButton(onClick = { confirmReset = true }) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = strings.t("modules.reset_all"), tint = AetherPalette.TextSecondary)
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = strings.t("modules.search"),
            )

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(strings.t("modules.all"), category == null, onClick = { category = null })
                PillChip(strings.t("modules.hud"), category == ModuleCategory.HUD, onClick = { category = ModuleCategory.HUD })
                PillChip(strings.t("modules.controls"), category == ModuleCategory.CONTROLS, onClick = { category = ModuleCategory.CONTROLS })
                PillChip(strings.t("modules.visual"), category == ModuleCategory.VISUAL, onClick = { category = ModuleCategory.VISUAL })
                PillChip(strings.t("modules.utility"), category == ModuleCategory.UTILITY, onClick = { category = ModuleCategory.UTILITY })
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(
                    text = strings.t("modules.favorites"),
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = !favoritesOnly },
                    leading = if (favoritesOnly) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                )
                PillChip(
                    text = strings.t("modules.enabled_first"),
                    selected = sortEnabledFirst,
                    onClick = { sortEnabledFirst = !sortEnabledFirst },
                )
            }

            Spacer(Modifier.height(14.dp))

            if (modules.isEmpty()) {
                EmptyState(
                    title = strings.t("modules.empty"),
                    message = strings.t("modules.empty_body"),
                    icon = Icons.Rounded.Search,
                    actionLabel = strings.t("action.clear"),
                    onAction = {
                        query = ""
                        category = null
                        favoritesOnly = false
                    },
                )
            } else {
                modules.forEach { module ->
                    ModuleCard(
                        module = module,
                        state = config.modules[module.id] ?: com.aether.client.core.ModuleState(),
                        strings = strings,
                        onToggle = { vm.setModuleEnabled(module.id, it) },
                        onClick = { onOpenModule(module.id) },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    if (confirmReset) {
        ConfirmDialog(
            title = strings.t("modules.reset_all"),
            message = strings.t("modules.reset_all_body"),
            confirmLabel = strings.t("action.reset"),
            dismissLabel = strings.t("action.cancel"),
            destructive = true,
            onConfirm = {
                vm.resetAllModules()
                confirmReset = false
            },
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    val accent = LocalDesign.current.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AetherPalette.Surface)
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = AetherPalette.TextMuted, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextMuted)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = AetherPalette.TextPrimary, fontSize = 14.sp),
                cursorBrush = SolidColor(accent),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun ModuleDetailScreen(vm: AetherViewModel, moduleId: String, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val module = ModuleCatalog.find(moduleId)
    val accent = LocalDesign.current.accent

    if (module == null) {
        Column(Modifier.fillMaxSize()) {
            com.aether.client.ui.components.AetherTopBar(
                title = strings.t("modules.empty"),
                onBack = onBack,
            )
            EmptyState(
                title = strings.t("modules.not_found"),
                message = strings.t("modules.not_found_body"),
                actionLabel = strings.t("action.back"),
                onAction = onBack,
            )
        }
        return
    }

    val state = config.modules[module.id] ?: com.aether.client.core.ModuleState()

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t(module.nameKey),
            subtitle = strings.t("modules.category.${module.category.key}"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavorite(module.id) }) {
                    Icon(
                        if (state.favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = strings.t("modules.favorite"),
                        tint = if (state.favorite) AetherPalette.Warning else AetherPalette.TextSecondary,
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            AetherCard(elevated = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = strings.t(module.nameKey).take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.t(module.nameKey),
                            style = MaterialTheme.typography.headlineSmall,
                            color = AetherPalette.TextPrimary,
                        )
                        Text(
                            strings.t(module.descKey),
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherPalette.TextMuted,
                        )
                    }
                    com.aether.client.ui.components.AetherSwitch(
                        checked = state.enabled,
                        onCheckedChange = { vm.setModuleEnabled(module.id, it) },
                        enabled = module.availability != Availability.UNAVAILABLE,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            InfoBanner(
                text = when (module.availability) {
                    Availability.ACTIVE -> strings.t("modules.active_body")
                    Availability.PREVIEW -> strings.t("modules.preview_body")
                    Availability.UNAVAILABLE -> strings.t("module.${module.id}.reason")
                },
                tone = when (module.availability) {
                    Availability.ACTIVE -> com.aether.client.ui.components.BannerTone.SUCCESS
                    Availability.PREVIEW -> com.aether.client.ui.components.BannerTone.INFO
                    Availability.UNAVAILABLE -> com.aether.client.ui.components.BannerTone.WARNING
                },
                title = strings.t("modules.status.${module.availability.name.lowercase()}"),
            )

            Spacer(Modifier.height(18.dp))
            SectionHeader(title = strings.t("modules.compatibility"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                DetailRow(strings.t("modules.impact"), strings.t("modules.impact.${module.impact.name.lowercase()}"))
                DetailRow(strings.t("modules.category"), strings.t("modules.category.${module.category.key}"))
                DetailRow(strings.t("modules.scope"), strings.t("modules.scope.${module.availability.name.lowercase()}"))
            }

            if (module.settings.isNotEmpty() && module.availability != Availability.UNAVAILABLE) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(title = strings.t("modules.settings"))
                Spacer(Modifier.height(8.dp))
                AetherCard {
                    module.settings.forEach { setting ->
                        SettingControl(
                            setting = setting,
                            value = state.settings[setting.key],
                            strings = strings,
                            onChange = { vm.updateModuleSetting(module.id, setting.key, it) },
                        )
                    }
                }
            } else if (module.availability == Availability.UNAVAILABLE) {
                Spacer(Modifier.height(18.dp))
                AetherCard {
                    EmptyState(
                        title = strings.t("modules.settings_unavailable"),
                        message = strings.t("module.${module.id}.reason"),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            DangerButton(
                text = strings.t("modules.reset"),
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.resetModule(module.id) },
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = AetherPalette.TextSecondary)
    }
}

@Composable
private fun SettingControl(
    setting: SettingDef,
    value: kotlinx.serialization.json.JsonElement?,
    strings: com.aether.client.core.Strings,
    onChange: (kotlinx.serialization.json.JsonElement) -> Unit,
) {
    when (setting) {
        is ToggleSetting -> {
            val current = (value as? kotlinx.serialization.json.JsonPrimitive)
                ?.let { runCatching { it.content.toBoolean() }.getOrDefault(setting.default) }
                ?: setting.default
            ToggleRow(
                title = strings.t(setting.labelKey),
                checked = current,
                onCheckedChange = { onChange(kotlinx.serialization.json.JsonPrimitive(it)) },
            )
        }

        is SliderSetting -> {
            val map = mapOfNotNull(value?.let { setting.key to it })
            val current = map.floatValue(setting.key, setting.default)
            Column(Modifier.padding(vertical = 6.dp)) {
                Row {
                    Text(strings.t(setting.labelKey), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
                    Text(
                        "${current.roundToInt()}${setting.unit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalDesign.current.accent,
                    )
                }
                AetherSlider(
                    value = current,
                    onValueChange = { onChange(kotlinx.serialization.json.JsonPrimitive(it)) },
                    valueRange = setting.min..setting.max,
                    steps = setting.steps,
                )
            }
        }

        is ChoiceSetting -> {
            val current = (value as? kotlinx.serialization.json.JsonPrimitive)?.content ?: setting.default
            Column(Modifier.padding(vertical = 8.dp)) {
                Text(strings.t(setting.labelKey), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary)
                Spacer(Modifier.height(8.dp))
                SegmentedControl(
                    options = setting.options.map { it to strings.t("option.$it") },
                    selected = current,
                    onSelect = { onChange(kotlinx.serialization.json.JsonPrimitive(it)) },
                )
            }
        }
    }
}

private fun mapOfNotNull(pair: Pair<String, kotlinx.serialization.json.JsonElement>?): Map<String, kotlinx.serialization.json.JsonElement> =
    if (pair == null) emptyMap() else mapOf(pair)
