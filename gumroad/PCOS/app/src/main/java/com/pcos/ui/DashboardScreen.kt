package com.pcos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen() {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text(text = "Privacy Dashboard", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🔥 High Risk Apps", style = MaterialTheme.typography.titleMedium)
                Text("• Instagram → Camera + Storage")
                Text("• TikTok → Microphone")
            }
        }

        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🛡️ Privacy Score", style = MaterialTheme.typography.titleMedium)
                Text("78/100 - Good", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
