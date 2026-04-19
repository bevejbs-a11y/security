package com.privacyfirewall.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.privacyfirewall.data.AppDatabase
import com.privacyfirewall.data.AppMetadata
import com.privacyfirewall.data.VaultItem
import com.privacyfirewall.security.CryptoManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrivacyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.privacyDao()
    private val cryptoManager = CryptoManager()

    val appsByRisk: StateFlow<List<AppMetadata>> = dao.getAllAppsByRisk()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultItems: StateFlow<List<VaultItem>> = dao.getAllVaultItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentAlerts: StateFlow<List<com.privacyfirewall.data.AlertLog>> = dao.getAllAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live counts for today (last 24h)
    private val oneDayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000
    val cameraUsageToday = dao.getAlertCountForPermissionSince("Camera", oneDayAgo)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val micUsageToday = dao.getAlertCountForPermissionSince("Microphone", oneDayAgo)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun encryptAndStoreItem(title: String, type: String, rawData: ByteArray) {
        viewModelScope.launch {
            val (encrypted, iv) = cryptoManager.encryptBytes(rawData)
            val vaultItem = VaultItem(
                title = title,
                itemType = type,
                encryptedData = encrypted,
                initializationVector = iv,
                createdAt = System.currentTimeMillis()
            )
            dao.insertVaultItem(vaultItem)
        }
    }

    fun decryptItem(item: VaultItem): ByteArray {
        return cryptoManager.decryptBytes(item.encryptedData, item.initializationVector)
    }

    fun deleteVaultItem(item: VaultItem) {
        viewModelScope.launch {
            dao.deleteVaultItem(item)
        }
    }
}
