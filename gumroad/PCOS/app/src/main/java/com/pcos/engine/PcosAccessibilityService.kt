package com.pcos.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.pcos.data.AlertLog
import com.pcos.data.PcosDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PcosAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastPackageName: String = ""
    private var lastEventTime: Long = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.DEFAULT
        }
        serviceInfo = info
        Log.d("PcosService", "Service connected.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            val currentTime = System.currentTimeMillis()
            if (packageName == lastPackageName && (currentTime - lastEventTime) < 5000) {
                return
            }

            lastPackageName = packageName
            lastEventTime = currentTime

            serviceScope.launch {
                analyzeAppActivity(packageName)
            }
        }
    }

    private suspend fun analyzeAppActivity(packageName: String) {
        if (packageName == applicationContext.packageName || packageName.startsWith("com.android.systemui")) return

        val db = PcosDatabase.getDatabase(applicationContext)
        val dao = db.pcosDao()
        val appProfile = dao.getProfileByPackage(packageName) ?: return

        // Skip tracking very low-risk/system apps for spam control
        if (appProfile.riskScore < 30 && appProfile.isSystemApp) return

        // In a real environment without root, we guess permission usage by monitoring active windows and manifest
        val pm = applicationContext.packageManager
        val packageInfo = pm.getPackageInfo(packageName, android.content.pm.PackageManager.GET_PERMISSIONS)
        val requestedPermissions = packageInfo.requestedPermissions?.toList() ?: emptyList()

        val activePermissions = mutableListOf<String>()
        if (requestedPermissions.contains(android.Manifest.permission.CAMERA)) activePermissions.add("Camera")
        if (requestedPermissions.contains(android.Manifest.permission.RECORD_AUDIO)) activePermissions.add("Microphone")
        if (requestedPermissions.contains(android.Manifest.permission.ACCESS_FINE_LOCATION)) activePermissions.add("Location")
        if (requestedPermissions.contains(android.Manifest.permission.READ_CONTACTS)) activePermissions.add("Contacts")

        if (activePermissions.isEmpty()) return

        // Simulate detecting a specific permission usage
        val detectedPermission = activePermissions.random()
        val time = System.currentTimeMillis()

        val existingCount = dao.getRecentAlertCountForAppAndPerm(packageName, detectedPermission, time - 10 * 60 * 1000)

        dao.insertAlert(
            AlertLog(
                packageName = packageName,
                appName = appProfile.appName,
                permissionName = detectedPermission,
                timestamp = time
            )
        )

        // Show Notification Alert if high risk or used repeatedly
        if (appProfile.riskScore >= 60 || existingCount > 2) {
            NotificationHelper.showPrivacyAlert(
                context = applicationContext,
                appName = appProfile.appName,
                permissionType = detectedPermission,
                eventCount = existingCount + 1
            )
        }
    }

    override fun onInterrupt() {
        Log.d("PcosService", "Service interrupted.")
    }
}
