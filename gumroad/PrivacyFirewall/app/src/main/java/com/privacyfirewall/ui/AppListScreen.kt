package com.privacyfirewall.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.privacyfirewall.data.AppMetadata
import com.privacyfirewall.engine.RiskEngine
import com.privacyfirewall.viewmodel.PrivacyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(viewModel: PrivacyViewModel, navController: NavController) {
    val apps by viewModel.appsByRisk.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("App Privacy Monitor") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Text("Back")
            }
        }) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(apps) { app ->
                AppRiskItem(app = app, onClick = { /* Navigate to detail */ })
            }
        }
    }
}

@Composable
fun AppRiskItem(app: AppMetadata, onClick: () -> Unit) {
    val context = LocalContext.current
    val riskLevel = RiskEngine.getRiskLevel(app.riskScore)
    val riskColor = when (riskLevel) {
        "High Risk" -> Color.Red
        "Medium Risk" -> Color(0xFFFFA500)
        else -> Color.Green
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(app.appName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(app.packageName, style = MaterialTheme.typography.bodySmall)
                Text("Permissions Requested: ${app.permissionCount}")
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text("Score: ${app.riskScore}", fontWeight = FontWeight.Bold, color = riskColor)
                Text(riskLevel, color = riskColor)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${app.packageName}")
                    }
                    context.startActivity(intent)
                }) {
                    Text("Revoke")
                }
            }
        }
    }
}
