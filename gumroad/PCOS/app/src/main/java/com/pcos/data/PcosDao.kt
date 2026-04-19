package com.pcos.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PcosDao {
    // App Profiles
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppProfile(profile: AppProfile)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllAppProfiles(profiles: List<AppProfile>)

    @Query("SELECT * FROM app_profiles ORDER BY riskScore DESC")
    fun getAllProfilesByRisk(): Flow<List<AppProfile>>

    @Query("SELECT * FROM app_profiles WHERE packageName = :pkgName")
    suspend fun getProfileByPackage(pkgName: String): AppProfile?

    @Update
    suspend fun updateProfile(profile: AppProfile)

    // Alert Logs
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAlert(alert: AlertLog)

    @Query("SELECT * FROM alert_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllAlerts(): Flow<List<AlertLog>>

    @Query("SELECT COUNT(*) FROM alert_logs WHERE packageName = :pkgName AND permissionName = :permName AND timestamp >= :since")
    suspend fun getRecentAlertCountForAppAndPerm(pkgName: String, permName: String, since: Long): Int

    @Query("SELECT COUNT(*) FROM alert_logs WHERE timestamp >= :since AND permissionName = :permName")
    fun getAlertCountForPermissionSince(permName: String, since: Long): Flow<Int>

    // Vault Items
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: VaultItem)

    @Delete
    suspend fun deleteVaultItem(item: VaultItem)

    @Query("SELECT * FROM vault_items ORDER BY createdAt DESC")
    fun getAllVaultItems(): Flow<List<VaultItem>>

    @Query("SELECT * FROM vault_items WHERE profileTag = :tag OR profileTag = 'All'")
    fun getVaultItemsForProfile(tag: String): List<VaultItem>
}
