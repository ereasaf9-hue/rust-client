package com.aether.client.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.core.Guide
import com.aether.client.core.HudElement
import com.aether.client.core.HudLayout
import com.aether.client.core.Rect
import com.aether.client.core.Strings
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherSlider
import com.aether.client.ui.components.AetherSwitch
import com.aether.client.ui.components.ConfirmDialog
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.PillChip
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.ToggleRow
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import kotlin.math.roundToInt

private const val CANVAS_W = 360f
private const val CANVAS_H = 780f

@Composable
fun HudEditorScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val layout = config.hud
    val accent = LocalDesign.current.accent

    var selectedId by remember { mutableStateOf<String?>(null) }
    var dragRect by remember { mutableStateOf<Pair<String, Rect>?>(null) }
    var guides by remember { mutableStateOf<List<Guide>>(emptyList()) }
    var showAdd by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    val selected = layout.elements.firstOrNull { it.id == selectedId }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.hud.title"),
            subtitle = strings.t("screen.hud.subtitle"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.t("hud.add"), tint = accent)
                }
                IconButton(onClick = { confirmReset = true }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = strings.t("action.reset"), tint = AetherPalette.TextSecondary)
                }
                DropdownMenu(expanded = showAdd, onDismissRequest = { showAdd = false }) {
                    listOf("fps", "cps", "coords", "keystrokes", "crosshair", "text").forEach { kind ->
                        DropdownMenuItem(
                            text = { Text(strings.t("hud.kind.$kind")) },
                            onClick = {
                                selectedId = vm.addHudElement(kind)
                                showAdd = false
                            },
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            InfoBanner(
                text = strings.t("hud.preview_note"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
            )

            Spacer(Modifier.height(14.dp))

            HudCanvas(
                layout = layout,
                strings = strings,
                selectedId = selectedId,
                dragRect = dragRect,
                guides = guides,
                onSelect = { selectedId = it },
                onDragStart = { element ->
                    selectedId = element.id
                    dragRect = element.id to Rect(element.x, element.y, element.w, element.h)
                },
                onDrag = { element, dx, dy ->
                    val current = dragRect?.takeIf { it.first == element.id }?.second
                        ?: Rect(element.x, element.y, element.w, element.h)
                    val proposedX = current.x + dx
                    val proposedY = current.y + dy
                    val snapped = vm.core.snap(
                        layout, element.id,
                        proposedX.coerceIn(0f, CANVAS_W - element.w),
                        proposedY.coerceIn(0f, CANVAS_H - element.h),
                        element.w, element.h,
                    )
                    dragRect = element.id to Rect(snapped.x, snapped.y, element.w, element.h)
                    guides = snapped.guides
                },
                onDragEnd = { element ->
                    val rect = dragRect?.takeIf { it.first == element.id }?.second
                    if (rect != null) vm.setHudRect(element.id, rect.x, rect.y, rect.w, rect.h)
                    dragRect = null
                    guides = emptyList()
                },
            )

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(strings.t("hud.grid"), layout.snap, { vm.updateHud { it.copy(snap = !it.snap) } })
                PillChip(strings.t("hud.guides"), layout.guides, { vm.updateHud { it.copy(guides = !it.guides) } })
                PillChip(
                    text = "${layout.elements.count { it.visible }}/${layout.elements.size}",
                    selected = false,
                    onClick = { },
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(title = strings.t("hud.master"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                LabeledSlider(
                    label = strings.t("hud.master_scale"),
                    value = layout.masterScale,
                    range = 0.5f..1.8f,
                    valueText = "${(layout.masterScale * 100).roundToInt()}%",
                ) { vm.updateHud { l -> l.copy(masterScale = it) } }
                LabeledSlider(
                    label = strings.t("hud.master_opacity"),
                    value = layout.masterOpacity,
                    range = 0.2f..1f,
                    valueText = "${(layout.masterOpacity * 100).roundToInt()}%",
                ) { vm.updateHud { l -> l.copy(masterOpacity = it) } }
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(title = strings.t("hud.elements"))
            Spacer(Modifier.height(8.dp))
            layout.elements.forEach { element ->
                ElementRow(
                    element = element,
                    strings = strings,
                    selected = element.id == selectedId,
                    onClick = { selectedId = element.id },
                    onVisibility = { vm.toggleHudVisibility(element.id) },
                )
            }

            if (selected != null) {
                Spacer(Modifier.height(18.dp))
                SectionHeader(title = strings.t("hud.selected"))
                Spacer(Modifier.height(8.dp))
                AetherCard(elevated = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.t("hud.kind.${selected.kind}"),
                            style = MaterialTheme.typography.titleLarge,
                            color = AetherPalette.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { vm.updateHudElement(selected.id) { it.copy(locked = !it.locked) } }) {
                            Icon(
                                if (selected.locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = AetherPalette.TextSecondary,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        IconButton(onClick = {
                            vm.removeHudElement(selected.id)
                            selectedId = null
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.t("action.delete"), tint = AetherPalette.Error, modifier = Modifier.size(17.dp))
                        }
                    }

                    LabeledSlider(
                        label = strings.t("hud.opacity"),
                        value = selected.opacity,
                        range = 0.1f..1f,
                        valueText = "${(selected.opacity * 100).roundToInt()}%",
                    ) { vm.updateHudElement(selected.id) { e -> e.copy(opacity = it) } }

                    LabeledSlider(
                        label = strings.t("hud.scale"),
                        value = selected.scale,
                        range = 0.5f..2f,
                        valueText = "${(selected.scale * 100).roundToInt()}%",
                    ) { vm.updateHudElement(selected.id) { e -> e.copy(scale = it) } }

                    LabeledSlider(
                        label = strings.t("hud.text_size"),
                        value = selected.textSize,
                        range = 8f..32f,
                        valueText = "${selected.textSize.roundToInt()} sp",
                    ) { vm.updateHudElement(selected.id) { e -> e.copy(textSize = it) } }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GhostButton(strings.t("hud.to_front"), onClick = { vm.bringToFront(selected.id) })
                        GhostButton(strings.t("hud.to_back"), onClick = { vm.sendToBack(selected.id) })
                    }
                    Spacer(Modifier.height(8.dp))
                    ToggleRow(
                        title = strings.t("hud.visible"),
                        checked = selected.visible,
                        onCheckedChange = { vm.toggleHudVisibility(selected.id) },
                    )
                }
            } else {
                Spacer(Modifier.height(14.dp))
                InfoBanner(text = strings.t("hud.select_hint"), tone = com.aether.client.ui.components.BannerTone.INFO)
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (confirmReset) {
        ConfirmDialog(
            title = strings.t("hud.reset_title"),
            message = strings.t("hud.reset_body"),
            confirmLabel = strings.t("action.reset"),
            dismissLabel = strings.t("action.cancel"),
            destructive = true,
            onConfirm = {
                vm.resetHud()
                selectedId = null
                confirmReset = false
            },
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun HudCanvas(
    layout: HudLayout,
    strings: Strings,
    selectedId: String?,
    dragRect: Pair<String, Rect>?,
    guides: List<Guide>,
    onSelect: (String?) -> Unit,
    onDragStart: (HudElement) -> Unit,
    onDrag: (HudElement, Float, Float) -> Unit,
    onDragEnd: (HudElement) -> Unit,
) {
    val accent = LocalDesign.current.accent
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(CANVAS_W / CANVAS_H)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF101A14), Color(0xFF0A120E), Color(0xFF131A22)),
                ),
            ),
    ) {
        val k = maxWidth.value / CANVAS_W
        val kPx = with(density) { (k.dp).toPx() }

        // Subtle "game" horizon so the preview reads as a viewport, not a form.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF1B2A20), Color(0xFF0B1410)),
                    startY = 0f,
                    endY = size.height * 0.62f,
                ),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF101820), Color(0xFF080C10)),
                    startY = size.height * 0.62f,
                    endY = size.height,
                ),
                topLeft = Offset(0f, size.height * 0.62f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.38f),
            )
            if (layout.snap) {
                val step = layout.grid * kPx
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.White.copy(alpha = 0.045f), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.White.copy(alpha = 0.045f), Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            }
            guides.forEach { guide ->
                if (guide.axis == "vertical") {
                    drawLine(accent.copy(alpha = 0.75f), Offset(guide.position * kPx, 0f), Offset(guide.position * kPx, size.height), 1.5f)
                } else {
                    drawLine(accent.copy(alpha = 0.75f), Offset(0f, guide.position * kPx), Offset(size.width, guide.position * kPx), 1.5f)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onSelect(null) } },
        )

        layout.elements.sortedBy { it.layer }.forEach { element ->
            val live = dragRect?.takeIf { it.first == element.id }?.second
            val x = live?.x ?: element.x
            val y = live?.y ?: element.y
            val w = live?.w ?: element.w
            val h = live?.h ?: element.h
            val isSelected = element.id == selectedId
            val scale = element.scale * layout.masterScale
            val alpha = (element.opacity * layout.masterOpacity).coerceIn(0.1f, 1f)

            Box(
                modifier = Modifier
                    .offset(x = (x * k).dp, y = (y * k).dp)
                    .size(width = (w * k * scale).dp, height = (h * k * scale).dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (isSelected) accent.copy(alpha = 0.18f)
                        else Color.Black.copy(alpha = 0.22f * alpha),
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 0.5.dp,
                        color = if (isSelected) accent else Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(4.dp),
                    )
                    .then(
                        if (!element.locked) {
                            Modifier.pointerInput(element.id, layout) {
                                detectDragGestures(
                                    onDragStart = { onDragStart(element) },
                                    onDragEnd = { onDragEnd(element) },
                                    onDragCancel = { onDragEnd(element) },
                                ) { change, dragAmount ->
                                    change.consume()
                                    onDrag(element, dragAmount.x / kPx, dragAmount.y / kPx)
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = if (element.visible) previewLabel(element, strings) else "—",
                    color = Color.White.copy(alpha = if (element.visible) alpha else 0.3f),
                    fontSize = (element.textSize * scale * 0.62f).sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }
    }
}

private fun previewLabel(element: HudElement, strings: Strings): String = when (element.kind) {
    "fps" -> "FPS 120"
    "cps" -> "CPS 8"
    "coords" -> "X 0 Y 64 Z 0"
    "keystrokes" -> "W A S D"
    "crosshair" -> "+"
    "health" -> "♥ ♥ ♥ ♥ ♥"
    "text" -> element.label.ifBlank { strings.t("hud.kind.text") }
    else -> strings.t("hud.kind.${element.kind}")
}

@Composable
private fun ElementRow(
    element: HudElement,
    strings: Strings,
    selected: Boolean,
    onClick: () -> Unit,
    onVisibility: () -> Unit,
) {
    val accent = LocalDesign.current.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.12f) else AetherPalette.Surface)
            .border(1.dp, if (selected) accent.copy(alpha = 0.4f) else AetherPalette.Border, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Rounded.CenterFocusStrong,
            contentDescription = null,
            tint = if (element.visible) accent else AetherPalette.TextMuted,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            strings.t("hud.kind.${element.kind}"),
            style = MaterialTheme.typography.titleSmall,
            color = AetherPalette.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            "${element.x.roundToInt()}, ${element.y.roundToInt()}",
            style = MaterialTheme.typography.labelSmall,
            color = AetherPalette.TextMuted,
        )
        Spacer(Modifier.width(8.dp))
        AetherSwitch(checked = element.visible, onCheckedChange = { onVisibility() })
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onChange: (Float) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextSecondary, modifier = Modifier.weight(1f))
        Text(valueText, style = MaterialTheme.typography.labelMedium, color = LocalDesign.current.accent)
    }
    AetherSlider(value = value, onValueChange = onChange, valueRange = range)
}
