package com.privacyfirewall.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.privacyfirewall.viewmodel.PrivacyViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(viewModel: PrivacyViewModel, navController: NavController) {
    val alerts by viewModel.recentAlerts.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Live Privacy Alerts") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }) }
    ) { padding ->
        if (alerts.isEmpty()) {
            Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No recent alerts. You are safe!")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(alerts) { alert ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(alert.appName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("Accessed: ${alert.permissionName}")
                            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())
                            Text("Time: ${sdf.format(Date(alert.timestamp))}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
