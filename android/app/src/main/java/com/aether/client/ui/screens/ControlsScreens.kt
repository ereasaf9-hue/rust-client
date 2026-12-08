package com.aether.client.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.stringValue
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.PillChip
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.SegmentedControl
import com.aether.client.ui.components.ToggleRow
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import java.util.Locale

@Composable
fun ControlsScreen(vm: AetherViewModel, onBack: () -> Unit, onOpenGyro: () -> Unit, onOpenHotbar: () -> Unit, onOpenProfiles: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val controls = config.controls
    val accent = LocalDesign.current.accent

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.controls.title"),
            subtitle = strings.t("screen.controls.subtitle"),
            onBack = onBack,
            actions = {
                com.aether.client.ui.components.GhostButton(
                    text = strings.t("controls.profiles"),
                    onClick = onOpenProfiles,
                )
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            InfoBanner(
                text = strings.t("controls.scope_note"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
            )

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("controls.presets"))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("low" to 0.6f, "medium" to 1f, "high" to 1.6f).forEach { (key, value) ->
                    PillChip(
                        text = strings.t("controls.preset.$key"),
                        selected = abs(controls.sensitivity - value) < 0.05f,
                        onClick = {
                            vm.update {
                                it.copy(
                                    controls = it.controls.copy(
                                        sensitivity = value,
                                        horizontalSensitivity = value,
                                        verticalSensitivity = value,
                                        activePreset = key,
                                    ),
                                )
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            AetherCard {
                SliderRow(
                    label = strings.t("controls.sensitivity"),
                    value = controls.sensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(sensitivity = v, activePreset = "custom")) } },
                )
                SliderRow(
                    label = strings.t("controls.horizontal"),
                    value = controls.horizontalSensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(horizontalSensitivity = v, activePreset = "custom")) } },
                )
                SliderRow(
                    label = strings.t("controls.vertical"),
                    value = controls.verticalSensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(verticalSensitivity = v, activePreset = "custom")) } },
                )
                SliderRow(
                    label = strings.t("controls.dead_zone"),
                    value = controls.deadZone,
                    range = 0f..0.4f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(deadZone = v)) } },
                    format = { "${(it * 100).roundToInt()}%" },
                )
                ToggleRow(
                    title = strings.t("controls.invert_x"),
                    checked = controls.invertX,
                    onCheckedChange = { v -> vm.update { it.copy(controls = it.controls.copy(invertX = v)) } },
                )
                ToggleRow(
                    title = strings.t("controls.invert_y"),
                    checked = controls.invertY,
                    onCheckedChange = { v -> vm.update { it.copy(controls = it.controls.copy(invertY = v)) } },
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("controls.layout"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                Text(strings.t("controls.layout_choice"), style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary)
                Spacer(Modifier.height(8.dp))
                SegmentedControl(
                    options = listOf(
                        "classic" to strings.t("option.classic"),
                        "compact" to strings.t("option.compact"),
                        "split" to strings.t("option.split"),
                    ),
                    selected = config.modules["touch_layout"]?.settings?.stringValue("layout", "classic") ?: "classic",
                    onSelect = { vm.updateModuleSetting("touch_layout", "layout", it) },
                )
                Spacer(Modifier.height(14.dp))
                SliderRow(
                    label = strings.t("controls.button_size"),
                    value = controls.buttonSize,
                    range = 0.6f..1.6f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(buttonSize = v)) } },
                    format = { "${(it * 100).roundToInt()}%" },
                )
                SliderRow(
                    label = strings.t("controls.button_opacity"),
                    value = controls.buttonOpacity,
                    range = 0.2f..1f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(buttonOpacity = v)) } },
                    format = { "${(it * 100).roundToInt()}%" },
                )
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(strings.t("controls.gyro"), modifier = Modifier.weight(1f), onClick = onOpenGyro)
                GhostButton(strings.t("controls.hotbar"), modifier = Modifier.weight(1f), onClick = onOpenHotbar)
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    format: (Float) -> String = { "${(it * 100).roundToInt()}%" },
) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
            Text(format(value), style = MaterialTheme.typography.labelMedium, color = LocalDesign.current.accent)
        }
        AetherSlider(value = value, onValueChange = onChange, valueRange = range)
    }
}

// ---------------------------------------------------------------------------
// Gyroscope
// ---------------------------------------------------------------------------

@Composable
fun GyroscopeScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val config by vm.config.collectAsStateWithLifecycle()
    val controls = config.controls
    val accent = LocalDesign.current.accent

    var available by remember { mutableStateOf(false) }
    var pitch by remember { mutableStateOf(0f) }
    var roll by remember { mutableStateOf(0f) }
    var yaw by remember { mutableStateOf(0f) }
    var offsetPitch by remember { mutableStateOf(0f) }
    var offsetRoll by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        available = sensor != null
        val rotation = FloatArray(9)
        val orientation = FloatArray(3)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                SensorManager.getOrientation(rotation, orientation)
                pitch = Math.toDegrees(orientation[1].toDouble()).toFloat()
                roll = Math.toDegrees(orientation[2].toDouble()).toFloat()
                yaw = Math.toDegrees(orientation[0].toDouble()).toFloat()
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { manager.unregisterListener(listener) }
    }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.gyro.title"),
            subtitle = strings.t("screen.gyro.subtitle"),
            onBack = onBack,
            actions = {
                com.aether.client.ui.components.AetherSwitch(
                    checked = controls.gyroEnabled,
                    onCheckedChange = { v -> vm.update { it.copy(controls = it.controls.copy(gyroEnabled = v)) } },
                )
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            if (!available) {
                InfoBanner(
                    text = strings.t("gyro.no_sensor"),
                    tone = com.aether.client.ui.components.BannerTone.WARNING,
                )
            } else {
                AetherCard(elevated = true) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.6f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0E0917)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = minOf(cx, cy) * 0.8f
                            drawCircle(Color.White.copy(alpha = 0.06f), radius, Offset(cx, cy))
                            drawCircle(Color.White.copy(alpha = 0.10f), radius * 0.66f, Offset(cx, cy))
                            drawCircle(accent.copy(alpha = 0.25f), radius * 0.33f, Offset(cx, cy))
                            drawLine(Color.White.copy(alpha = 0.12f), Offset(cx - radius, cy), Offset(cx + radius, cy), 1f)
                            drawLine(Color.White.copy(alpha = 0.12f), Offset(cx, cy - radius), Offset(cx, cy + radius), 1f)

                            val normalizedRoll = ((roll - offsetRoll) / 45f).coerceIn(-1f, 1f)
                            val normalizedPitch = ((pitch - offsetPitch) / 45f).coerceIn(-1f, 1f)
                            val dotX = cx + normalizedRoll * radius * 0.8f
                            val dotY = cy - normalizedPitch * radius * 0.8f
                            drawLine(accent.copy(alpha = 0.35f), Offset(cx, cy), Offset(dotX, dotY), 2f)
                            drawCircle(accent, 10f, Offset(dotX, dotY))
                            drawCircle(Color.White, 4f, Offset(dotX, dotY))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AxisValue("PITCH", String.format(Locale.US, "%.1f°", pitch - offsetPitch), Modifier.weight(1f))
                        AxisValue("ROLL", String.format(Locale.US, "%.1f°", roll - offsetRoll), Modifier.weight(1f))
                        AxisValue("YAW", String.format(Locale.US, "%.1f°", yaw), Modifier.weight(1f))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            AetherCard {
                SliderRow(
                    label = strings.t("gyro.sensitivity"),
                    value = controls.sensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(sensitivity = v)) } },
                )
                SliderRow(
                    label = strings.t("gyro.horizontal"),
                    value = controls.horizontalSensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(horizontalSensitivity = v)) } },
                )
                SliderRow(
                    label = strings.t("gyro.vertical"),
                    value = controls.verticalSensitivity,
                    range = 0.1f..3f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(verticalSensitivity = v)) } },
                )
                SliderRow(
                    label = strings.t("gyro.dead_zone"),
                    value = controls.deadZone,
                    range = 0f..0.4f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(deadZone = v)) } },
                )
                SliderRow(
                    label = strings.t("gyro.smoothing"),
                    value = controls.smoothing,
                    range = 0f..1f,
                    onChange = { v -> vm.update { it.copy(controls = it.controls.copy(smoothing = v)) } },
                )
                ToggleRow(
                    title = strings.t("gyro.invert_x"),
                    checked = controls.invertX,
                    onCheckedChange = { v -> vm.update { it.copy(controls = it.controls.copy(invertX = v)) } },
                )
                ToggleRow(
                    title = strings.t("gyro.invert_y"),
                    checked = controls.invertY,
                    onCheckedChange = { v -> vm.update { it.copy(controls = it.controls.copy(invertY = v)) } },
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(
                    text = strings.t("gyro.calibrate"),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        offsetPitch = pitch
                        offsetRoll = roll
                    },
                )
                GhostButton(
                    text = strings.t("gyro.reset"),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        offsetPitch = 0f
                        offsetRoll = 0f
                        vm.update { it.copy(controls = it.controls.copy(sensitivity = 1f, horizontalSensitivity = 1f, verticalSensitivity = 1f, smoothing = 0.2f, deadZone = 0.05f)) }
                    },
                )
            }

            Spacer(Modifier.height(14.dp))
            InfoBanner(
                text = strings.t("gyro.scope_note"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun AxisValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AetherPalette.SurfaceElevated)
            .padding(vertical = 8.dp, horizontal = 10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted, fontSize = 8.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

// ---------------------------------------------------------------------------
// Hotbar shortcuts
// ---------------------------------------------------------------------------

private val hotbarPresets = mapOf(
    "default" to listOf("Sword", "Pickaxe", "Axe", "Shovel", "Blocks", "Bow", "Food", "Potion", "Torch"),
    "pvp" to listOf("Sword", "Gap", "Pearl", "Bow", "Potion", "Blocks", "Axe", "Rod", "Pickaxe"),
    "build" to listOf("Blocks", "Slab", "Stairs", "Door", "Torch", "Axe", "Shovel", "Pickaxe", "Water"),
    "farm" to listOf("Hoe", "Seeds", "Bone", "Bucket", "Axe", "Food", "Blocks", "Sword", "Torch"),
)

@Composable
fun HotbarScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val settings = config.modules["hotbar_shortcuts"]?.settings ?: emptyMap()
    val accent = LocalDesign.current.accent
    var editing by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }

    val slots = (1..9).map { settings.stringValue("slot$it", hotbarPresets.getValue("default")[it - 1]) }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.hotbar.title"),
            subtitle = strings.t("screen.hotbar.subtitle"),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            InfoBanner(
                text = strings.t("hotbar.scope_note"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
            )

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("hotbar.presets"))
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                hotbarPresets.keys.forEach { key ->
                    PillChip(
                        text = strings.t("hotbar.preset.$key"),
                        selected = settings.stringValue("preset", "default") == key,
                        onClick = {
                            val preset = hotbarPresets.getValue(key)
                            preset.forEachIndexed { index, label ->
                                vm.updateModuleSetting("hotbar_shortcuts", "slot${index + 1}", label)
                            }
                            vm.updateModuleSetting("hotbar_shortcuts", "preset", key)
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            AetherCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slots.chunked(3).forEachIndexed { rowIndex, row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEachIndexed { columnIndex, label ->
                                val index = rowIndex * 3 + columnIndex + 1
                                SlotTile(
                                    index = index,
                                    label = label,
                                    accent = accent,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        editing = index
                                        draft = label
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            ToggleRow(
                title = strings.t("hotbar.labels"),
                checked = settings.stringValue("labels", "true") != "false",
                onCheckedChange = { vm.updateModuleSetting("hotbar_shortcuts", "labels", it) },
            )

            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = strings.t("hotbar.save_profile"),
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.repo.scheduleSave(vm.config.value) },
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    if (editing != null) {
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = AetherPalette.SurfaceElevated,
            title = { Text(strings.t("hotbar.slot_title", editing!!), style = MaterialTheme.typography.titleLarge, color = AetherPalette.TextPrimary) },
            text = {
                androidx.compose.foundation.text.BasicTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 12) draft = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = AetherPalette.TextPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AetherPalette.Surface)
                        .border(1.dp, AetherPalette.Border, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val index = editing ?: return@TextButton
                    vm.updateModuleSetting("hotbar_shortcuts", "slot$index", draft)
                    editing = null
                }) { Text(strings.t("action.save"), color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text(strings.t("action.cancel"), color = AetherPalette.TextMuted) }
            },
        )
    }
}

@Composable
private fun SlotTile(index: Int, label: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
            .background(AetherPalette.SurfaceElevated)
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("$index", style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted)
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = AetherPalette.TextPrimary,
            maxLines = 1,
        )
        Icon(Icons.Rounded.Pin, contentDescription = null, tint = accent.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
    }
}
