package com.privacyfirewall.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.privacyfirewall.viewmodel.PrivacyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafeDataModeScreen(viewModel: PrivacyViewModel, navController: NavController) {

    // Dummy mock data for simulation context
    val fakeContacts = listOf(
        "John Doe - 555-0101",
        "Jane Smith - 555-0102",
        "Pizza Delivery - 555-0199",
        "Alice Wonder - 555-0234"
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Safe Data Mode (Simulation)") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("What is Safe Data Mode?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "This screen simulates an isolated sandbox environment. " +
                        "If you could feed specific apps fake data instead of your real contacts, " +
                        "this is what they would see. Note: We don't intercept system data as it breaks Android security, " +
                        "but this demonstrates the concept of 'zero trust' within our app scope."
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Simulated Fake Contacts List:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn {
                items(fakeContacts) { contact ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(contact, modifier = Modifier.padding(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Simulated Storage View:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Folder is completely empty.", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
