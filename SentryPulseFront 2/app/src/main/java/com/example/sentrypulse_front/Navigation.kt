package com.example.sentrypulse_front

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sentrypulse_front.ui.screens.*
import com.example.sentrypulse_front.viewmodel.*

object Routes {
    const val LOGIN = "login"
    const val BIOMETRIC = "biometric"
    const val DASHBOARD = "dashboard"
    const val ALERTS = "alerts"
    const val SECRETS = "secrets"
    const val PIPELINE = "pipeline"
    const val DEPENDENCIES = "dependencies"
    const val DOCKER = "docker"
    const val IP_CHECK = "ip_check"
    const val SETTINGS = "settings"
    const val SCAN_SECRET = "scan/secret"
    const val SCAN_CVE = "scan/cve"
    const val SCAN_CICD = "scan/cicd"
    const val SCAN_DOCKER = "scan/docker"
    const val SCAN_IP = "scan/ip"
}

@Composable
fun SentryPulseNavGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val token by authViewModel.savedToken.collectAsState()

    val startDestination = if (token != null) Routes.BIOMETRIC else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.BIOMETRIC) {
            BiometricScreen(
                onSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.BIOMETRIC) { inclusive = true }
                    }
                },
                onFallbackToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.BIOMETRIC) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onNavigate = { route -> navController.navigate(route) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.ALERTS) {
            AlertsScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SECRETS) {
            SecretsScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PIPELINE) {
            PipelineScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DEPENDENCIES) {
            DependenciesScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DOCKER) {
            DockerScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.IP_CHECK) {
            IpCheckScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel(),
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SCAN_SECRET) {
            SecretScanScreen(viewModel = viewModel(), onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_CVE) {
            CveScanScreen(viewModel = viewModel(), onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_CICD) {
            CiCdScanScreen(viewModel = viewModel(), onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_DOCKER) {
            DockerScanScreen(viewModel = viewModel(), onBack = { navController.popBackStack() })
        }
        composable(Routes.SCAN_IP) {
            IpMonitorScreen(viewModel = viewModel(), onBack = { navController.popBackStack() })
        }

    }
}
