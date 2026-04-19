package com.pcos.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppProfilesScreen() {
    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text(text = "Virtual Data Profiles", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        
        AppProfileItem(appName = "Instagram", photosAccess = true, contactsAccess = false)
        AppProfileItem(appName = "TikTok", photosAccess = false, contactsAccess = false)
        AppProfileItem(appName = "Banking App", photosAccess = false, contactsAccess = false)
    }
}

@Composable
fun AppProfileItem(appName: String, photosAccess: Boolean, contactsAccess: Boolean) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(appName, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Photos Access:")
                Switch(checked = photosAccess, onCheckedChange = {})
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Contacts Access:")
                Switch(checked = contactsAccess, onCheckedChange = {})
            }
        }
    }
}
