package com.privacyradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.privacyradar.db.PrivacyDatabase
import com.privacyradar.risk.RiskEngine
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DashboardScreen(navController: NavController) {
    val context = LocalContext.current
    val riskEngine = remember { RiskEngine(context) }
    var privacyScore by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        riskEngine.calculateDailyExposureScore().collectLatest { score ->
            privacyScore = score
        }
    }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("Daily Privacy Score", style = MaterialTheme.typography.headlineMedium)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val scoreColor = when {
                privacyScore < 30 -> Color.Green
                privacyScore < 70 -> Color(0xFFFFA500) // Orange
                else -> Color.Red
            }
            
            Text(
                text = "$privacyScore",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = scoreColor
            )
        }
        
        Text(
            text = "Higher score = more exposure",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Top Invasive Apps", style = MaterialTheme.typography.titleMedium)
        
        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Instagram → Camera", style = MaterialTheme.typography.bodyLarge)
                Text("TikTok → Microphone", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
