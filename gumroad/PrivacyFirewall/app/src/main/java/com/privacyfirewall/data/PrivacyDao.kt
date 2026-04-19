package com.privacyfirewall.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PrivacyDao {
    // App Metadata
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppMetadata(app: AppMetadata)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAppMetadata(apps: List<AppMetadata>)

    @Query("SELECT * FROM app_metadata ORDER BY riskScore DESC")
    fun getAllAppsByRisk(): Flow<List<AppMetadata>>

    @Query("SELECT * FROM app_metadata WHERE packageName = :pkgName")
    suspend fun getAppByPackage(pkgName: String): AppMetadata?

    // Permission Logs
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLog(log: PermissionLog)

    @Query("SELECT * FROM permission_logs ORDER BY accessTime DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<PermissionLog>>

    @Query("SELECT * FROM permission_logs WHERE packageName = :pkgName ORDER BY accessTime DESC")
    fun getLogsForApp(pkgName: String): Flow<List<PermissionLog>>

    @Query("SELECT COUNT(*) FROM permission_logs WHERE accessTime >= :since")
    fun getLogCountSince(since: Long): Flow<Int>

    // Alert Logs
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAlert(alert: AlertLog)

    @Query("SELECT * FROM alert_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllAlerts(): Flow<List<AlertLog>>

    @Query("SELECT COUNT(*) FROM alert_logs WHERE packageName = :pkgName AND permissionName = :permName AND timestamp >= :since")
    suspend fun getRecentAlertCountForAppAndPerm(pkgName: String, permName: String, since: Long): Int

    @Query("SELECT COUNT(*) FROM alert_logs WHERE timestamp >= :since AND permissionName = :permName")
    fun getAlertCountForPermissionSince(permName: String, since: Long): Flow<Int>

    // Vault
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: VaultItem)

    @Delete
    suspend fun deleteVaultItem(item: VaultItem)

    @Query("SELECT * FROM vault_items ORDER BY createdAt DESC")
    fun getAllVaultItems(): Flow<List<VaultItem>>
}
