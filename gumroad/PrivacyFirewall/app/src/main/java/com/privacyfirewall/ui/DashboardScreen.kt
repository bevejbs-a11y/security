package com.privacyfirewall.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.privacyfirewall.engine.RiskEngine
import com.privacyfirewall.viewmodel.PrivacyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: PrivacyViewModel, navController: NavController) {
    val apps by viewModel.appsByRisk.collectAsState()
    val cameraUsage by viewModel.cameraUsageToday.collectAsState()
    val micUsage by viewModel.micUsageToday.collectAsState()
    val alerts by viewModel.recentAlerts.collectAsState()

    val highRiskCount = apps.count { RiskEngine.getRiskLevel(it.riskScore) == "High Risk" }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Privacy Firewall Pro") }) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Privacy Score Summary", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("High Risk Apps: $highRiskCount", fontWeight = FontWeight.Bold, color = Color.Red)
                        Text("Total Apps Monitored: ${apps.size}")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("📊 Today's Privacy Summary", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Camera Used: $cameraUsage times")
                        Text("Microphone Used: $micUsage times")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { navController.navigate("appList") }) {
                        Text("App Controls")
                    }
                    Button(onClick = { navController.navigate("alerts") }) {
                        Text("Live Alerts")
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { navController.navigate("vault") }, modifier = Modifier.padding(top=8.dp)) {
                        Text("Secure Vault")
                    }
                    Button(onClick = { navController.navigate("safeMode") }, modifier = Modifier.padding(top=8.dp)) {
                        Text("Safe Data Mode")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("🔥 Top High Risk Apps", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(apps.take(5)) { app ->
                AppRiskItem(app = app, onClick = { /* Expand functionality for detail view */ })
            }
        }
    }
}
