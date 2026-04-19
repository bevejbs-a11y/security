package com.privacyfirewall.engine

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

object RiskEngine {

    // Weighting for different sensitive permissions
    private val permissionWeights = mapOf(
        android.Manifest.permission.READ_CONTACTS to 20,
        android.Manifest.permission.READ_EXTERNAL_STORAGE to 15,
        android.Manifest.permission.READ_MEDIA_IMAGES to 15,
        android.Manifest.permission.ACCESS_FINE_LOCATION to 25,
        android.Manifest.permission.ACCESS_COARSE_LOCATION to 15,
        android.Manifest.permission.CAMERA to 20,
        android.Manifest.permission.RECORD_AUDIO to 20,
        android.Manifest.permission.READ_SMS to 30,
        android.Manifest.permission.READ_CALL_LOG to 30
    )

    fun calculateRiskScore(context: Context, packageName: String): Int {
        var score = 0
        try {
            val pm = context.packageManager
            val packageInfo = pm.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            val requestedPermissions = packageInfo.requestedPermissions ?: return 0

            // Base score based on permission count
            score += requestedPermissions.size

            // Additional score for sensitive permissions
            for (permission in requestedPermissions) {
                score += permissionWeights[permission] ?: 0
            }

            // Adjust for system apps (generally trusted, but can still be data-hungry)
            val appInfo = pm.getApplicationInfo(packageName, 0)
            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp) {
                score /= 2 // Reduce score by half for system apps
            }

        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        
        return score.coerceIn(0, 100) // Normalize to 0-100 max scale for simple UI
    }

    fun getRiskLevel(score: Int): String {
        return when {
            score >= 60 -> "High Risk"
            score in 30..59 -> "Medium Risk"
            else -> "Low Risk"
        }
    }
}
