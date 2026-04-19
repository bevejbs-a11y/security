package com.privacyradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppDetailScreen(packageName: String) {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("App Details", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Package: $packageName", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Risk Level: HIGH", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Requested Permissions:")
                Text("• Camera")
                Text("• Microphone")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = { /* Open System Settings */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Open System Settings")
        }
    }
}
