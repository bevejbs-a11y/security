package com.privacyfirewall.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.privacyfirewall.viewmodel.PrivacyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(viewModel: PrivacyViewModel, navController: NavController) {
    val items by viewModel.vaultItems.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var textInput by remember { mutableStateOf(TextFieldValue("")) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Secure Vault") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(items) { item ->
                Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text("Type: ${item.itemType}")
                        Text("Created: ${java.util.Date(item.createdAt)}")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = {
                                val decrypted = viewModel.decryptItem(item)
                                // In a real app, display this securely
                                println("Decrypted: ${String(decrypted)}")
                            }) {
                                Text("Decrypt to Log")
                            }
                            TextButton(onClick = { viewModel.deleteVaultItem(item) }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Add to Vault") },
                text = {
                    TextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        label = { Text("Secret Text/Note") }
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.encryptAndStoreItem(
                            title = "Secure Note",
                            type = "Text",
                            rawData = textInput.text.toByteArray()
                        )
                        showDialog = false
                        textInput = TextFieldValue("")
                    }) {
                        Text("Save & Encrypt")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
