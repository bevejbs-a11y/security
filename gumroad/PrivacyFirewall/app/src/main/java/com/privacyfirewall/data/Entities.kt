package com.privacyfirewall.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_metadata")
data class AppMetadata(
    @PrimaryKey val packageName: String,
    val appName: String,
    val riskScore: Int,
    val isSystemApp: Boolean,
    val permissionCount: Int,
    val hasStorageAccess: Boolean,
    val hasLocationAccess: Boolean,
    val hasCameraAccess: Boolean,
    val hasMicAccess: Boolean,
    val hasContactsAccess: Boolean
)

@Entity(tableName = "permission_logs")
data class PermissionLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val permissionName: String,
    val accessTime: Long,
    val accessType: String // e.g., "Background", "Foreground"
)

@Entity(tableName = "alert_logs")
data class AlertLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val permissionName: String,
    val timestamp: Long
)

@Entity(tableName = "vault_items")
data class VaultItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val itemType: String, // "Contact", "Photo", "Document"
    val encryptedData: ByteArray,
    val initializationVector: ByteArray,
    val createdAt: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as VaultItem

        if (id != other.id) return false
        if (title != other.title) return false
        if (itemType != other.itemType) return false
        if (!encryptedData.contentEquals(other.encryptedData)) return false
        if (!initializationVector.contentEquals(other.initializationVector)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + itemType.hashCode()
        result = 31 * result + encryptedData.contentHashCode()
        result = 31 * result + initializationVector.contentHashCode()
        return result
    }
}
