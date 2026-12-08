package com.aether.client.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aether.client.AetherViewModel
import com.aether.client.BuildConfig
import com.aether.client.core.Compatibility
import com.aether.client.Diagnostic
import com.aether.client.core.ReleaseInfo
import com.aether.client.core.UpdateChecker
import com.aether.client.overlay.OverlayPermissions
import com.aether.client.ui.components.AetherCard
import com.aether.client.ui.components.AetherLogo
import com.aether.client.ui.components.ConfirmDialog
import com.aether.client.ui.components.DangerButton
import com.aether.client.ui.components.EmptyState
import com.aether.client.ui.components.GhostButton
import com.aether.client.ui.components.InfoBanner
import com.aether.client.ui.components.LoadingState
import com.aether.client.ui.components.PrimaryButton
import com.aether.client.ui.components.SectionHeader
import com.aether.client.ui.components.SettingRow
import com.aether.client.ui.components.ValueBadge
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign
import com.aether.client.ui.theme.LocalStrings
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------------------------------------------------------------------------
// Connection
// ---------------------------------------------------------------------------

@Composable
fun ConnectionScreen(vm: AetherViewModel, onBack: () -> Unit, onOverlay: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val minecraft = vm.minecraft
    val overlayOk = vm.canDrawOverlays()
    var message by remember { mutableStateOf<String?>(null) }
    val accent = LocalDesign.current.accent

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.connection.title"),
            subtitle = strings.t("screen.connection.subtitle"),
            onBack = onBack,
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
                            .background(accent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("MC", style = MaterialTheme.typography.titleLarge, color = accent)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Minecraft Bedrock",
                            style = MaterialTheme.typography.titleLarge,
                            color = AetherPalette.TextPrimary,
                        )
                        Text(
                            minecraft.version?.let { "v$it" } ?: strings.t("connection.not_installed"),
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherPalette.TextMuted,
                        )
                    }
                    ValueBadge(
                        text = strings.t("status.${minecraft.compatibility.name.lowercase()}"),
                        color = when (minecraft.compatibility) {
                            Compatibility.SUPPORTED -> AetherPalette.Success
                            Compatibility.BELOW_TARGET -> AetherPalette.Warning
                            Compatibility.UNKNOWN -> AetherPalette.TextMuted
                            Compatibility.NOT_INSTALLED -> AetherPalette.Error
                        },
                    )
                }

                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = strings.t("connection.launch"),
                    icon = Icons.Rounded.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = minecraft.installed,
                    onClick = {
                        val ok = vm.launchMinecraft()
                        message = if (ok) strings.t("home.launched") else strings.t("error.launch_failed")
                    },
                )
                if (message != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(message!!, style = MaterialTheme.typography.bodySmall, color = accent)
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("connection.compat"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                CompatRow(strings.t("connection.target"), "1.26.60+")
                CompatRow(strings.t("connection.detected"), minecraft.version ?: "—")
                CompatRow(strings.t("connection.arch"), "arm64-v8a")
                CompatRow(strings.t("connection.integration"), strings.t("connection.integration_none"))
            }

            Spacer(Modifier.height(14.dp))
            InfoBanner(
                text = strings.t("connection.integration_body"),
                tone = com.aether.client.ui.components.BannerTone.WARNING,
                title = strings.t("connection.integration_title"),
            )

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("connection.overlay"))
            Spacer(Modifier.height(8.dp))
            AetherCard(onClick = onOverlay) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (overlayOk) AetherPalette.Success else AetherPalette.Error),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (overlayOk) strings.t("connection.overlay_granted") else strings.t("connection.overlay_denied"),
                            style = MaterialTheme.typography.titleMedium,
                            color = AetherPalette.TextPrimary,
                        )
                        Text(
                            strings.t("connection.overlay_body"),
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherPalette.TextMuted,
                        )
                    }
                    if (!overlayOk) {
                        GhostButton(
                            text = strings.t("connection.grant"),
                            onClick = {
                                runCatching { context.startActivity(OverlayPermissions.settingsIntent(context)) }
                            },
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("connection.account"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                SettingRow(
                    title = strings.t("connection.ms_title"),
                    subtitle = strings.t("connection.ms_body"),
                    trailing = { ValueBadge(strings.t("status.unavailable")) },
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("connection.troubleshoot"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                listOf("t1", "t2", "t3", "t4").forEach { key ->
                    Row(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text("•", color = accent, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            strings.t("connection.troubleshoot.$key"),
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherPalette.TextSecondary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun CompatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AetherPalette.TextMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall, color = AetherPalette.TextSecondary)
    }
}

// ---------------------------------------------------------------------------
// Profiles
// ---------------------------------------------------------------------------

@Composable
fun ProfilesScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val config by vm.config.collectAsStateWithLifecycle()
    var profiles by remember { mutableStateOf<List<String>>(listOf(config.activeProfile)) }
    var createDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    suspend fun refresh() {
        profiles = runCatching { vm.repo.profiles().profiles }.getOrDefault(listOf(config.activeProfile))
    }

    androidx.compose.runtime.LaunchedEffect(Unit) { refresh() }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                vm.repo.exportJson().onSuccess { json ->
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    }.onSuccess { message = strings.t("profiles.exported") }
                        .onFailure { message = strings.t("error.generic") }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (raw == null) {
                    message = strings.t("error.generic")
                } else {
                    vm.repo.importJson(raw)
                        .onSuccess {
                            refresh()
                            message = strings.t("profiles.imported")
                        }
                        .onFailure { message = strings.t("profiles.import_invalid") }
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.profiles.title"),
            subtitle = strings.t("screen.profiles.subtitle"),
            onBack = onBack,
            actions = {
                TextButton(onClick = { createDialog = true }) {
                    Text(strings.t("profiles.new"), color = LocalDesign.current.accent)
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            profiles.forEach { name ->
                val active = name == config.activeProfile
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) LocalDesign.current.accent.copy(alpha = 0.12f) else AetherPalette.Surface)
                        .border(
                            1.dp,
                            if (active) LocalDesign.current.accent.copy(alpha = 0.45f) else AetherPalette.Border,
                            RoundedCornerShape(16.dp),
                        )
                        .clickable {
                            scope.launch {
                                vm.repo.activateProfile(name)
                                    .onSuccess { message = strings.t("profiles.activated") }
                                    .onFailure { message = strings.t("error.generic") }
                            }
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AetherPalette.SurfaceHighlight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(name, style = MaterialTheme.typography.titleMedium, color = AetherPalette.TextPrimary, modifier = Modifier.weight(1f))
                    if (active) {
                        ValueBadge(strings.t("profiles.active"), color = LocalDesign.current.accent)
                    } else {
                        TextButton(onClick = { deleteTarget = name }) {
                            Text(strings.t("action.delete"), color = AetherPalette.TextMuted)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostButton(
                    text = strings.t("profiles.export"),
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Download,
                    onClick = { exportLauncher.launch("aether-${config.activeProfile}.json") },
                )
                GhostButton(
                    text = strings.t("profiles.import"),
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Folder,
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                )
            }

            if (message != null) {
                Spacer(Modifier.height(12.dp))
                Text(message!!, style = MaterialTheme.typography.bodySmall, color = LocalDesign.current.accent)
            }

            Spacer(Modifier.height(18.dp))
            InfoBanner(
                text = strings.t("profiles.backup_body"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
                title = strings.t("profiles.backup_title"),
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    if (createDialog) {
        AlertDialog(
            onDismissRequest = { createDialog = false },
            containerColor = AetherPalette.SurfaceElevated,
            title = { Text(strings.t("profiles.new"), color = AetherPalette.TextPrimary) },
            text = {
                BasicTextField(
                    value = newName,
                    onValueChange = { if (it.length <= 32) newName = it },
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
                    scope.launch {
                        vm.repo.saveProfile(newName.ifBlank { strings.t("profiles.untitled") })
                            .onSuccess {
                                refresh()
                                message = strings.t("profiles.saved")
                            }
                            .onFailure { message = it.message }
                        createDialog = false
                        newName = ""
                    }
                }) { Text(strings.t("action.save"), color = LocalDesign.current.accent) }
            },
            dismissButton = {
                TextButton(onClick = { createDialog = false }) { Text(strings.t("action.cancel"), color = AetherPalette.TextMuted) }
            },
        )
    }

    if (deleteTarget != null) {
        ConfirmDialog(
            title = strings.t("profiles.delete_title"),
            message = strings.t("profiles.delete_body", deleteTarget!!),
            confirmLabel = strings.t("action.delete"),
            dismissLabel = strings.t("action.cancel"),
            destructive = true,
            onConfirm = {
                val target = deleteTarget
                scope.launch {
                    if (target != null) vm.repo.deleteProfile(target)
                    refresh()
                    message = strings.t("profiles.deleted")
                }
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

// ---------------------------------------------------------------------------
// Account
// ---------------------------------------------------------------------------

@Composable
fun AccountScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val config by vm.config.collectAsStateWithLifecycle()
    val accent = LocalDesign.current.accent
    var confirmWipe by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.account.title"),
            subtitle = strings.t("screen.account.subtitle"),
            onBack = onBack,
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
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(config.activeProfile.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = accent)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(config.activeProfile, style = MaterialTheme.typography.titleLarge, color = AetherPalette.TextPrimary)
                        Text(strings.t("account.local_only"), style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            InfoBanner(
                text = strings.t("account.ms_body"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
                title = strings.t("account.ms_title"),
            )

            Spacer(Modifier.height(16.dp))
            SectionHeader(title = strings.t("account.data"))
            Spacer(Modifier.height(8.dp))
            AetherCard {
                SettingRow(
                    title = strings.t("account.storage"),
                    subtitle = strings.t("account.storage_body"),
                    trailing = { ValueBadge(strings.t("account.local")) },
                )
                SettingRow(
                    title = strings.t("account.privacy"),
                    subtitle = strings.t("account.privacy_body"),
                )
            }

            Spacer(Modifier.height(18.dp))
            DangerButton(
                text = strings.t("account.delete"),
                modifier = Modifier.fillMaxWidth(),
                onClick = { confirmWipe = true },
            )
            if (message != null) {
                Spacer(Modifier.height(10.dp))
                Text(message!!, style = MaterialTheme.typography.bodySmall, color = AetherPalette.Success)
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    if (confirmWipe) {
        ConfirmDialog(
            title = strings.t("account.delete"),
            message = strings.t("account.delete_body"),
            confirmLabel = strings.t("action.delete"),
            dismissLabel = strings.t("action.cancel"),
            destructive = true,
            onConfirm = {
                vm.resetAll { ok -> message = if (ok) strings.t("account.deleted") else strings.t("error.generic") }
                confirmWipe = false
            },
            onDismiss = { confirmWipe = false },
        )
    }
}

// ---------------------------------------------------------------------------
// Updates
// ---------------------------------------------------------------------------

@Composable
fun UpdatesScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var checked by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.updates.title"),
            subtitle = strings.t("screen.updates.subtitle"),
            onBack = onBack,
            actions = {
                com.aether.client.ui.components.IconAction(Icons.Rounded.Refresh, onClick = {
                    if (!checking) {
                        checking = true
                        error = null
                        scope.launch {
                            vm.checkUpdates()
                                .onSuccess { release = it }
                        .onFailure { error = it.message }
                            checking = false
                            checked = true
                        }
                    }
                })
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
                    AetherLogo(size = 42.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(strings.t("updates.current"), style = MaterialTheme.typography.labelSmall, color = AetherPalette.TextMuted)
                        Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.headlineSmall, color = AetherPalette.TextPrimary)
                    }
                    ValueBadge(strings.t("updates.channel_stable"), color = AetherPalette.Success)
                }
            }

            Spacer(Modifier.height(16.dp))

            when {
                checking -> LoadingState(label = strings.t("updates.checking"))
                error != null -> InfoBanner(
                    text = strings.t("updates.error_body", error!!),
                    tone = com.aether.client.ui.components.BannerTone.ERROR,
                    title = strings.t("updates.error"),
                )
                release != null -> {
                    val info = release!!
                    val newer = UpdateChecker.isNewer(info.tag, BuildConfig.VERSION_NAME)
                    AetherCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = info.tag.ifBlank { "—" },
                                style = MaterialTheme.typography.titleLarge,
                                color = AetherPalette.TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            ValueBadge(
                                text = if (newer) strings.t("updates.available") else strings.t("updates.latest"),
                                color = if (newer) AetherPalette.Warning else AetherPalette.Success,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = info.publishedAt.take(10),
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherPalette.TextMuted,
                        )
                        if (info.notes.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = info.notes.take(600),
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherPalette.TextSecondary,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton(
                            text = strings.t("updates.open_release"),
                            icon = Icons.Rounded.OpenInNew,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(info.url.ifBlank { "https://github.com/${UpdateChecker.REPO}/releases" }))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            },
                        )
                    }
                }
                checked -> EmptyState(
                    title = strings.t("updates.none"),
                    message = strings.t("updates.none_body"),
                    actionLabel = strings.t("updates.check"),
                    onAction = { },
                )
                else -> InfoBanner(
                    text = strings.t("updates.intro"),
                    tone = com.aether.client.ui.components.BannerTone.INFO,
                )
            }

            if (!checking && checked.not()) {
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = strings.t("updates.check"),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        checking = true
                        scope.launch {
                            vm.checkUpdates()
                                .onSuccess { release = it }
                                .onFailure { error = it.message }
                            checking = false
                            checked = true
                        }
                    },
                )
            }

            Spacer(Modifier.height(20.dp))
            InfoBanner(
                text = strings.t("updates.repo_body"),
                tone = com.aether.client.ui.components.BannerTone.INFO,
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Diagnostics
// ---------------------------------------------------------------------------

@Composable
fun DiagnosticsScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var running by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<Diagnostic>>(emptyList()) }

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.diagnostics.title"),
            subtitle = strings.t("screen.diagnostics.subtitle"),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            PrimaryButton(
                text = if (running) strings.t("diagnostics.running") else strings.t("diagnostics.run"),
                icon = Icons.Rounded.Science,
                loading = running,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (!running) {
                        running = true
                        scope.launch {
                            results = vm.runDiagnostics()
                            running = false
                        }
                    }
                },
            )

            Spacer(Modifier.height(16.dp))
            if (results.isEmpty() && !running) {
                EmptyState(
                    title = strings.t("diagnostics.empty"),
                    message = strings.t("diagnostics.empty_body"),
                    icon = Icons.Rounded.Science,
                )
            } else {
                results.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AetherPalette.Surface)
                            .border(1.dp, AetherPalette.Border, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (item.ok) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                            contentDescription = null,
                            tint = if (item.ok) AetherPalette.Success else AetherPalette.Warning,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(strings.t(item.labelKey), style = MaterialTheme.typography.titleSmall, color = AetherPalette.TextPrimary)
                            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = AetherPalette.TextMuted)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                GhostButton(
                    text = strings.t("diagnostics.copy"),
                    icon = Icons.Rounded.ContentCopy,
                    onClick = {
                        val report = buildString {
                            appendLine("Aether Client ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                            appendLine("Device: ${vm.device.value.manufacturer} ${vm.device.value.model} · Android ${vm.device.value.androidRelease} (API ${vm.device.value.sdk})")
                            appendLine("Date: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
                            results.forEach { appendLine("${if (it.ok) "[OK]" else "[!!]"} ${it.id}: ${it.detail}") }
                        }
                        clipboard.setText(AnnotatedString(report))
                    },
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// About
// ---------------------------------------------------------------------------

@Composable
fun AboutScreen(vm: AetherViewModel, onBack: () -> Unit) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val accent = LocalDesign.current.accent
    val device by vm.device.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        com.aether.client.ui.components.AetherTopBar(
            title = strings.t("screen.about.title"),
            subtitle = strings.t("screen.about.subtitle"),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                AetherLogo(size = 54.dp)
            }
            Spacer(Modifier.height(16.dp))
            Text("AETHER CLIENT", style = MaterialTheme.typography.headlineMedium, letterSpacing = 6.sp, color = AetherPalette.TextPrimary)
            Spacer(Modifier.height(4.dp))
            Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = AetherPalette.TextMuted)

            Spacer(Modifier.height(24.dp))
            AetherCard {
                SettingRow(strings.t("about.engine"), trailing = { ValueBadge("Rust ${vm.coreVersion.core}") })
                SettingRow(strings.t("about.schema"), trailing = { ValueBadge("v${vm.coreVersion.schema}") })
                SettingRow(strings.t("about.platform"), trailing = { ValueBadge("Android ${device.androidRelease}") })
                SettingRow(strings.t("about.abi"), trailing = { ValueBadge("arm64-v8a") })
            }

            Spacer(Modifier.height(14.dp))
            AetherCard {
                Text(
                    strings.t("about.description"),
                    style = MaterialTheme.typography.bodySmall,
                    color = AetherPalette.TextSecondary,
                )
            }

            Spacer(Modifier.height(14.dp))
            GhostButton(
                text = strings.t("about.github"),
                icon = Icons.Rounded.OpenInNew,
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${UpdateChecker.REPO}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }
                },
            )

            Spacer(Modifier.height(20.dp))
            Text(
                strings.t("about.legal"),
                style = MaterialTheme.typography.labelSmall,
                color = AetherPalette.TextMuted,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}
