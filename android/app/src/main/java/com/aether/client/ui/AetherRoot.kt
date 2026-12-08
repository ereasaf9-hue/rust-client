package com.aether.client.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.aether.client.AetherViewModel
import com.aether.client.ui.components.AetherBackground
import com.aether.client.ui.nav.AetherBottomBar
import com.aether.client.ui.nav.Routes
import com.aether.client.ui.screens.AboutScreen
import com.aether.client.ui.screens.AccountScreen
import com.aether.client.ui.screens.AppearanceScreen
import com.aether.client.ui.screens.ConnectionScreen
import com.aether.client.ui.screens.ControlsScreen
import com.aether.client.ui.screens.DiagnosticsScreen
import com.aether.client.ui.screens.GeneralScreen
import com.aether.client.ui.screens.GyroscopeScreen
import com.aether.client.ui.screens.HomeScreen
import com.aether.client.ui.screens.HotbarScreen
import com.aether.client.ui.screens.HudEditorScreen
import com.aether.client.ui.screens.LanguageScreen
import com.aether.client.ui.screens.ModuleDetailScreen
import com.aether.client.ui.screens.ModulesScreen
import com.aether.client.ui.screens.OnboardingScreen
import com.aether.client.ui.screens.OverlaySettingsScreen
import com.aether.client.ui.screens.PerformanceScreen
import com.aether.client.ui.screens.ProfilesScreen
import com.aether.client.ui.screens.SettingsScreen
import com.aether.client.ui.screens.SplashScreen
import com.aether.client.ui.screens.UpdatesScreen
import com.aether.client.ui.theme.AetherTheme

@Composable
fun AetherRoot(vm: AetherViewModel, requestedRoute: String?, onRouteConsumed: () -> Unit) {
    val config by vm.config.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    AetherTheme(config, strings) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density * config.appearance.uiScale, density.fontScale),
        ) {
            AetherBackground {
                AetherNavigation(vm, requestedRoute, onRouteConsumed)
            }
        }
    }
}

@Composable
private fun AetherNavigation(vm: AetherViewModel, requestedRoute: String?, onRouteConsumed: () -> Unit) {
    val config by vm.config.collectAsStateWithLifecycle()
    val strings by vm.strings.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val startDestination = remember { Routes.SPLASH }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> vm.onVisible()
                Lifecycle.Event.ON_STOP -> vm.onHidden()
                Lifecycle.Event.ON_RESUME -> vm.syncOverlayState()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(requestedRoute) {
        val route = requestedRoute ?: return@LaunchedEffect
        if (route.isNotBlank()) {
            runCatching { navController.navigate(route) { launchSingleTop = true } }
            onRouteConsumed()
        }
    }

    val showBar = currentRoute in Routes.topLevel

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBar) {
                Box(Modifier.navigationBarsPadding()) {
                    AetherBottomBar(
                        currentRoute = currentRoute,
                        strings = strings,
                        onNavigate = { route -> navController.navigateTopLevel(route) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = if (showBar) padding.calculateBottomPadding() else 0.dp),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 14 }
            },
            exitTransition = { fadeOut(tween(140)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(140)) + slideOutHorizontally(tween(220)) { it / 14 } },
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(strings = strings) {
                    val target = if (config.general.onboardingDone) Routes.HOME else Routes.ONBOARDING
                    navController.navigate(target) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    strings = strings,
                    language = config.general.language,
                    onLanguageChange = { vm.setLanguage(it) },
                    onFinish = {
                        vm.update { it.copy(general = it.general.copy(onboardingDone = true)) }
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.HOME) {
                HomeScreen(vm) { route -> navController.navigate(route) { launchSingleTop = true } }
            }
            composable(Routes.MODULES) {
                ModulesScreen(vm) { id -> navController.navigate(Routes.module(id)) }
            }
            composable(Routes.PERFORMANCE) { PerformanceScreen(vm) }
            composable(Routes.HUD) { HudEditorScreen(vm) { navController.popBackStack() } }
            composable(Routes.SETTINGS) {
                SettingsScreen(vm) { route -> navController.navigate(route) { launchSingleTop = true } }
            }

            composable(
                route = Routes.MODULE_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                ModuleDetailScreen(vm, id) { navController.popBackStack() }
            }

            composable(Routes.CONNECTION) {
                ConnectionScreen(vm, onBack = { navController.popBackStack() }, onOverlay = { navController.navigate(Routes.OVERLAY) })
            }
            composable(Routes.CONTROLS) {
                ControlsScreen(
                    vm,
                    onBack = { navController.popBackStack() },
                    onOpenGyro = { navController.navigate(Routes.GYROSCOPE) },
                    onOpenHotbar = { navController.navigate(Routes.HOTBAR) },
                    onOpenProfiles = { navController.navigate(Routes.PROFILES) },
                )
            }
            composable(Routes.GYROSCOPE) { GyroscopeScreen(vm) { navController.popBackStack() } }
            composable(Routes.HOTBAR) { HotbarScreen(vm) { navController.popBackStack() } }
            composable(Routes.PROFILES) { ProfilesScreen(vm) { navController.popBackStack() } }
            composable(Routes.LANGUAGE) { LanguageScreen(vm) { navController.popBackStack() } }
            composable(Routes.APPEARANCE) { AppearanceScreen(vm) { navController.popBackStack() } }
            composable(Routes.GENERAL) { GeneralScreen(vm) { navController.popBackStack() } }
            composable(Routes.OVERLAY) { OverlaySettingsScreen(vm) { navController.popBackStack() } }
            composable(Routes.ACCOUNT) { AccountScreen(vm) { navController.popBackStack() } }
            composable(Routes.UPDATES) { UpdatesScreen(vm) { navController.popBackStack() } }
            composable(Routes.DIAGNOSTICS) { DiagnosticsScreen(vm) { navController.popBackStack() } }
            composable(Routes.ABOUT) { AboutScreen(vm) { navController.popBackStack() } }
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
