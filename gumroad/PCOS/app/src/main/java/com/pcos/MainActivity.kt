package com.pcos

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
import com.pcos.ui.DashboardScreen
import com.pcos.ui.VaultScreen
import com.pcos.ui.AppProfilesScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PCOSApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PCOSApp() {
    val navController = rememberNavController()
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("PCOS Privacy Layer") })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("dashboard") },
                    icon = { Text("🛡️") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("vault") },
                    icon = { Text("🔐") },
                    label = { Text("Vault") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("profiles") },
                    icon = { Text("🧪") },
                    label = { Text("Profiles") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "dashboard", modifier = Modifier.padding(innerPadding)) {
            composable("dashboard") { DashboardScreen() }
            composable("vault") { VaultScreen() }
            composable("profiles") { AppProfilesScreen() }
        }
    }
}
