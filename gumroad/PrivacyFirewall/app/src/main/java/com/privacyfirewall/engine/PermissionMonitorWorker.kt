package com.privacyfirewall.engine

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.privacyfirewall.data.AppDatabase
import com.privacyfirewall.data.AppMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PermissionMonitorWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getDatabase(applicationContext)
            val pm = applicationContext.packageManager
            val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)

            val appMetadataList = mutableListOf<AppMetadata>()

            for (pkg in packages) {
                val appInfo = pkg.applicationInfo ?: continue
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                val appName = pm.getApplicationLabel(appInfo).toString()
                val requestedPermissions = pkg.requestedPermissions?.toList() ?: emptyList()

                // Calculate risk score
                val riskScore = RiskEngine.calculateRiskScore(applicationContext, pkg.packageName)

                // Check specific sensitive permissions
                val hasStorageAccess = requestedPermissions.contains(android.Manifest.permission.READ_EXTERNAL_STORAGE) ||
                        requestedPermissions.contains(android.Manifest.permission.READ_MEDIA_IMAGES)
                val hasLocationAccess = requestedPermissions.contains(android.Manifest.permission.ACCESS_FINE_LOCATION) ||
                        requestedPermissions.contains(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                val hasCameraAccess = requestedPermissions.contains(android.Manifest.permission.CAMERA)
                val hasMicAccess = requestedPermissions.contains(android.Manifest.permission.RECORD_AUDIO)
                val hasContactsAccess = requestedPermissions.contains(android.Manifest.permission.READ_CONTACTS)

                val appMetadata = AppMetadata(
                    packageName = pkg.packageName,
                    appName = appName,
                    riskScore = riskScore,
                    isSystemApp = isSystemApp,
                    permissionCount = requestedPermissions.size,
                    hasStorageAccess = hasStorageAccess,
                    hasLocationAccess = hasLocationAccess,
                    hasCameraAccess = hasCameraAccess,
                    hasMicAccess = hasMicAccess,
                    hasContactsAccess = hasContactsAccess
                )

                appMetadataList.add(appMetadata)
            }

            db.privacyDao().insertAllAppMetadata(appMetadataList)

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}
