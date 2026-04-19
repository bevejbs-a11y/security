package com.privacyradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.privacyradar.ui.DashboardScreen
import com.privacyradar.ui.TimelineScreen
import com.privacyradar.ui.AppDetailScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PrivacyRadarApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyRadarApp() {
    val navController = rememberNavController()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Privacy Radar 👁️") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("dashboard") },
                    icon = { Text("📊") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("timeline") },
                    icon = { Text("⏱️") },
                    label = { Text("Timeline") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "dashboard", modifier = Modifier.padding(innerPadding)) {
            composable("dashboard") { DashboardScreen(navController) }
            composable("timeline") { TimelineScreen() }
            composable("app_detail/{packageName}") { backStackEntry ->
                AppDetailScreen(backStackEntry.arguments?.getString("packageName") ?: "")
            }
        }
    }
}
