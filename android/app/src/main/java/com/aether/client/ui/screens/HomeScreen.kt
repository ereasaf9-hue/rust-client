package com.aether.client.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.client.AetherViewModel
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.RustClientLogo
import com.aether.client.ui.nav.Routes
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalStrings

@Composable
fun HomeScreen(vm: AetherViewModel, onNavigate: (String) -> Unit) {
    val strings = LocalStrings.current
    val minecraft = vm.minecraft
    var launchMessage by remember { mutableStateOf<String?>(null) }
    var launchFailed by remember { mutableStateOf(false) }
    val overlayPermission = vm.canDrawOverlays()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RustClientLogo(size = 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.t("app.name"),
                    style = MaterialTheme.typography.titleLarge,
                    color = AetherPalette.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )
                Text(
                    text = "v${vm.currentVersionName()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                )
            }
        }

        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(AetherPalette.Surface),
            contentAlignment = Alignment.Center,
        ) {
            RustClientLogo(size = 50.dp)
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = strings.t("home.minecraft"),
            style = MaterialTheme.typography.titleLarge,
            color = AetherPalette.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            val statusColor = if (minecraft.installed) AetherPalette.Success else AetherPalette.Error
            Icon(
                imageVector = if (minecraft.installed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = when {
                    !minecraft.installed -> strings.t("home.minecraft_missing")
                    minecraft.version != null -> "Minecraft Bedrock · ${minecraft.version}"
                    else -> strings.t("status.unknown")
                },
                style = MaterialTheme.typography.bodySmall,
                color = AetherPalette.TextSecondary,
            )
        }
        Spacer(Modifier.height(26.dp))
        PrimaryButton(
            text = strings.t("home.start_game"),
            icon = Icons.Rounded.Layers,
            modifier = Modifier.fillMaxWidth(),
            enabled = minecraft.installed,
            onClick = {
                val result = vm.launchMinecraft()
                launchFailed = !result.launched
                launchMessage = strings.t(vm.launchMessageKey(result))
            },
        )
        if (launchMessage != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = launchMessage.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (launchFailed) AetherPalette.Error else AetherPalette.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AetherPalette.Surface)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = if (overlayPermission) AetherPalette.Success else AetherPalette.TextMuted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.t("overlay.enabled"),
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherPalette.TextPrimary,
                )
                Text(
                    text = if (overlayPermission) strings.t("overlay.permission_granted") else strings.t("overlay.permission_missing"),
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                )
            }
            TextButton(onClick = { onNavigate(Routes.OVERLAY) }) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(strings.t("overlay.manage"))
            }
        }
        Spacer(Modifier.weight(1f))
    }
}
