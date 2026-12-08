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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.client.AetherViewModel
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.RustClientLogo
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalStrings

@Composable
fun HomeScreen(vm: AetherViewModel, onOpenSettings: () -> Unit) {
    val strings = LocalStrings.current
    val minecraft = vm.minecraft
    var launchMessage by remember { mutableStateOf<String?>(null) }
    var launchFailed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RustClientLogo(size = 30.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.t("app.name"),
                    style = MaterialTheme.typography.titleMedium,
                    color = AetherPalette.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                )
                Text("v${vm.currentVersionName()}", style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = strings.t("nav.settings"), tint = AetherPalette.TextSecondary)
            }
        }

        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(92.dp).clip(RoundedCornerShape(28.dp)).background(AetherPalette.Surface),
            contentAlignment = Alignment.Center,
        ) {
            RustClientLogo(size = 54.dp)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = strings.t("app.name"),
            style = MaterialTheme.typography.headlineSmall,
            color = AetherPalette.TextPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AetherPalette.Surface).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (minecraft.installed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = if (minecraft.installed) AetherPalette.Success else AetherPalette.Error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = when {
                        !minecraft.installed -> strings.t("home.minecraft_missing")
                        minecraft.version != null -> "Minecraft Bedrock · ${minecraft.version}"
                        else -> strings.t("status.unknown")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = AetherPalette.TextPrimary,
                )
                Text(
                    text = strings.t("home.integration_unavailable"),
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherPalette.TextMuted,
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        PrimaryButton(
            text = strings.t("home.start_game"),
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
        Spacer(Modifier.weight(1f))
    }
}
