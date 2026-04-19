package com.privacyradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.privacyradar.db.PrivacyDatabase
import com.privacyradar.db.TimelineEvent
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimelineScreen() {
    val context = LocalContext.current
    val db = remember { PrivacyDatabase.getDatabase(context) }
    var events by remember { mutableStateOf(emptyList<TimelineEvent>()) }

    LaunchedEffect(Unit) {
        db.timelineEventDao().getRecentEvents().collectLatest { recentEvents ->
            events = recentEvents
        }
    }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text("Exposure Timeline", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (events.isEmpty()) {
            Text("No recent exposures detected.")
        } else {
            LazyColumn {
                items(events) { event ->
                    TimelineItem(event)
                }
            }
        }
    }
}

@Composable
fun TimelineItem(event: TimelineEvent) {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val timeString = sdf.format(Date(event.timestamp))

    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(text = timeString, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            Column(modifier = Modifier.weight(3f)) {
                Text(text = event.appName, style = MaterialTheme.typography.titleSmall)
                Text(text = "Accessed ${event.permissionUsed}", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
