package com.example.sondra.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sondra.presentation.screens.auth.AuthScreen
import com.example.sondra.presentation.screens.detail.RecordingDetailScreen
import com.example.sondra.presentation.screens.home.HomeScreen
import com.example.sondra.presentation.screens.paywall.PaywallReason
import com.example.sondra.presentation.screens.paywall.PaywallScreen
import com.example.sondra.presentation.screens.recording.RecordingScreen
import com.example.sondra.presentation.screens.recording.RecordingViewModel
import com.example.sondra.presentation.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Recording : Screen("recording")
    object Detail : Screen("detail/{recordingId}") {
        fun createRoute(recordingId: String) = "detail/$recordingId"
    }
    object Settings : Screen("settings")
    object Paywall : Screen("paywall?reason={reason}") {
        fun createRoute(reason: PaywallReason = PaywallReason.UPGRADE) = "paywall?reason=${reason.name}"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Auth.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRecording = { navController.navigate(Screen.Recording.route) },
                onNavigateToDetail = { recordingId ->
                    navController.navigate(Screen.Detail.createRoute(recordingId))
                },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(Screen.Recording.route) {
            val viewModel: RecordingViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            LaunchedEffect(uiState.navigateToPaywall) {
                if (uiState.navigateToPaywall) {
                    viewModel.paywallNavigated()
                    navController.navigate(Screen.Paywall.createRoute(PaywallReason.QUOTA_REACHED))
                }
            }

            RecordingScreen(
                onRecordingComplete = { recordingId ->
                    navController.navigate(Screen.Detail.createRoute(recordingId)) {
                        popUpTo(Screen.Recording.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("recordingId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recordingId = backStackEntry.arguments?.getString("recordingId") ?: return@composable
            RecordingDetailScreen(
                recordingId = recordingId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPaywall = { navController.navigate(Screen.Paywall.createRoute()) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onSignedOut = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToPaywall = {
                    navController.navigate(Screen.Paywall.createRoute())
                }
            )
        }

        composable(
            route = Screen.Paywall.route,
            arguments = listOf(
                navArgument("reason") {
                    type = NavType.StringType
                    defaultValue = PaywallReason.UPGRADE.name
                }
            )
        ) { backStackEntry ->
            val reasonStr = backStackEntry.arguments?.getString("reason") ?: PaywallReason.UPGRADE.name
            val reason = runCatching { PaywallReason.valueOf(reasonStr) }.getOrDefault(PaywallReason.UPGRADE)
            PaywallScreen(
                reason = reason,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
