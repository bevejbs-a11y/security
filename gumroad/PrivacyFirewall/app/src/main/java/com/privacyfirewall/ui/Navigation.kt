package com.privacyfirewall.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.privacyfirewall.viewmodel.PrivacyViewModel

@Composable
fun AppNavigation(viewModel: PrivacyViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(viewModel, navController)
        }
        composable("appList") {
            AppListScreen(viewModel, navController)
        }
        composable("vault") {
            VaultScreen(viewModel, navController)
        }
        composable("alerts") {
            AlertsScreen(viewModel, navController)
        }
        composable("safeMode") {
            SafeDataModeScreen(viewModel, navController)
        }
    }
}
