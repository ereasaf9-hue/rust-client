package com.aether.client.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aether.client.AetherViewModel
import com.aether.client.ui.components.AetherBackground
import com.aether.client.ui.nav.Routes
import com.aether.client.ui.screens.AboutScreen
import com.aether.client.ui.screens.AppearanceScreen
import com.aether.client.ui.screens.GeneralScreen
import com.aether.client.ui.screens.HomeScreen
import com.aether.client.ui.screens.LanguageScreen
import com.aether.client.ui.screens.SettingsScreen
import com.aether.client.ui.screens.SplashScreen
import com.aether.client.ui.screens.UpdatesScreen
import com.aether.client.ui.theme.AetherTheme

@Composable
fun AetherRoot(vm: AetherViewModel) {
    val config by vm.config.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    AetherTheme(config, strings) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density * config.appearance.uiScale, density.fontScale),
        ) {
            AetherBackground {
                AetherNavigation(vm)
            }
        }
    }
}

@Composable
private fun AetherNavigation(vm: AetherViewModel) {
    val strings by vm.strings.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> vm.onVisible()
                Lifecycle.Event.ON_STOP -> vm.onHidden()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 14 } },
        exitTransition = { fadeOut(tween(140)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = { fadeOut(tween(140)) + slideOutHorizontally(tween(220)) { it / 14 } },
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(strings) {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }
        composable(Routes.HOME) {
            HomeScreen(vm) {
                navController.navigate(Routes.SETTINGS) { launchSingleTop = true }
            }
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(vm) { route -> navController.navigate(route) { launchSingleTop = true } }
        }
        composable(Routes.LANGUAGE) { LanguageScreen(vm) { navController.popBackStack() } }
        composable(Routes.APPEARANCE) { AppearanceScreen(vm) { navController.popBackStack() } }
        composable(Routes.GENERAL) { GeneralScreen(vm) { navController.popBackStack() } }
        composable(Routes.UPDATES) { UpdatesScreen(vm) { navController.popBackStack() } }
        composable(Routes.ABOUT) { AboutScreen(vm) { navController.popBackStack() } }
    }
}
