package com.pcos.engine

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pcos.data.AppProfile
import com.pcos.data.PcosDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PcosMonitorWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val db = PcosDatabase.getDatabase(applicationContext)
            val pm = applicationContext.packageManager
            val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)

            val profilesList = mutableListOf<AppProfile>()

            for (pkg in packages) {
                val appInfo = pkg.applicationInfo ?: continue
                val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val appName = pm.getApplicationLabel(appInfo).toString()

                val riskScore = RiskEngine.calculateRiskScore(applicationContext, pkg.packageName)

                // Only add if not already customized by user, we use IGNORE strategy in DAO for inserts
                // Or we update only the risk score and app name. For simplicity, we just initialize.
                val existing = db.pcosDao().getProfileByPackage(pkg.packageName)
                if (existing == null) {
                    val profile = AppProfile(
                        packageName = pkg.packageName,
                        appName = appName,
                        riskScore = riskScore,
                        profileName = if (riskScore > 50) "Restricted Profile" else "Default",
                        allowPhotos = riskScore < 50,
                        allowContacts = riskScore < 50,
                        isSystemApp = isSystemApp
                    )
                    profilesList.add(profile)
                }
            }

            if (profilesList.isNotEmpty()) {
                db.pcosDao().insertAllAppProfiles(profilesList)
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}
