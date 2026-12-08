package com.aether.client.ui.nav

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aether.client.core.Strings
import com.aether.client.ui.theme.AetherPalette
import com.aether.client.ui.theme.LocalDesign

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"

    const val HOME = "home"
    const val HUD = "hud"
    const val MODULES = "modules"
    const val PERFORMANCE = "performance"
    const val SETTINGS = "settings"

    const val CONNECTION = "connection"
    const val MODULE_DETAIL = "module/{id}"
    const val CONTROLS = "controls"
    const val GYROSCOPE = "gyroscope"
    const val HOTBAR = "hotbar"
    const val PROFILES = "profiles"
    const val LANGUAGE = "settings/language"
    const val APPEARANCE = "settings/appearance"
    const val GENERAL = "settings/general"
    const val OVERLAY = "settings/overlay"
    const val ACCOUNT = "account"
    const val UPDATES = "updates"
    const val DIAGNOSTICS = "diagnostics"
    const val ABOUT = "about"

    fun module(id: String) = "module/$id"

    val topLevel = setOf(HOME, HUD, MODULES, PERFORMANCE, SETTINGS)
}

private data class NavItem(val route: String, val labelKey: String, val icon: ImageVector)

private val items = listOf(
    NavItem(Routes.HOME, "nav.home", Icons.Rounded.Home),
    NavItem(Routes.HUD, "nav.hud", Icons.Rounded.Dashboard),
    NavItem(Routes.MODULES, "nav.modules", Icons.Rounded.Layers),
    NavItem(Routes.PERFORMANCE, "nav.performance", Icons.Rounded.Speed),
    NavItem(Routes.SETTINGS, "nav.settings", Icons.Rounded.Settings),
)

@Composable
fun AetherBottomBar(
    currentRoute: String?,
    strings: Strings,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = LocalDesign.current.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(AetherPalette.Surface.copy(alpha = 0.96f))
            .border(1.dp, AetherPalette.Border, RoundedCornerShape(24.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            val tint by animateColorAsState(
                targetValue = if (selected) accent else AetherPalette.TextMuted,
                label = "navTint",
            )
            val scale by animateFloatAsState(if (selected) 1f else 0.94f, label = "navScale")
            val interaction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(interactionSource = interaction, indication = null) { onNavigate(item.route) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accent.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(item.icon, contentDescription = strings.t(item.labelKey), tint = tint, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = strings.t(item.labelKey),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = tint,
                )
            }
        }
    }
}
