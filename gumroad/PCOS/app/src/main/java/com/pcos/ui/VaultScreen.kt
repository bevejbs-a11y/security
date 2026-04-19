package com.pcos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun VaultScreen() {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text(text = "Secure Data Vault", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(onClick = { /* Import Logic */ }, modifier = Modifier.fillMaxWidth()) {
            Text("Import File to Vault")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Encrypted Files:", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(text = "secret_photo_1.enc", modifier = Modifier.padding(16.dp))
        }
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(text = "bank_statement.enc", modifier = Modifier.padding(16.dp))
        }
    }
}
