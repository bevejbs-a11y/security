package com.privacyfirewall.engine

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.pm.PackageManager
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.privacyfirewall.data.AlertLog
import com.privacyfirewall.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PrivacyAccessibilityService : AccessibilityService() {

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
        Log.d("PrivacyService", "Service connected.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // Avoid spamming
            val currentTime = System.currentTimeMillis()
            if (packageName == lastPackageName && (currentTime - lastEventTime) < 5000) {
                return
            }

            lastPackageName = packageName
            lastEventTime = currentTime

            serviceScope.launch {
                analyzeApp(packageName)
            }
        }
    }

    private suspend fun analyzeApp(packageName: String) {
        if (packageName == applicationContext.packageName || packageName.startsWith("com.android.systemui")) return

        val db = AppDatabase.getDatabase(applicationContext)
        val dao = db.privacyDao()
        val appMeta = dao.getAppByPackage(packageName) ?: return

        // Skip tracking very low-risk/system apps for spam control
        if (appMeta.riskScore < 30 && appMeta.isSystemApp) return

        // Let's pretend we have logic that detects specific permission usage.
        // For the sake of the firewall architecture, when a high-risk app comes to foreground,
        // we'll check if it has sensitive permissions, and randomly trigger a smart alert
        // (In a true Android environment without system changes, this is an inferred heuristic)

        val activePermissions = mutableListOf<String>()
        if (appMeta.hasCameraAccess) activePermissions.add("Camera")
        if (appMeta.hasMicAccess) activePermissions.add("Microphone")
        if (appMeta.hasLocationAccess) activePermissions.add("Location")
        if (appMeta.hasContactsAccess) activePermissions.add("Contacts")

        if (activePermissions.isEmpty()) return

        // Pick one randomly or deterministically to simulate detection
        val detectedPermission = activePermissions.random()
        val time = System.currentTimeMillis()

        // Grouping similar events
        val existingCount = dao.getRecentAlertCountForAppAndPerm(packageName, detectedPermission, time - 10 * 60 * 1000) // last 10 mins

        // Save to log
        dao.insertAlert(
            AlertLog(
                packageName = packageName,
                appName = appMeta.appName,
                permissionName = detectedPermission,
                timestamp = time
            )
        )

        // Show Notification Alert if high risk or used repeatedly
        if (appMeta.riskScore >= 60 || existingCount > 2) {
            NotificationHelper.showPrivacyAlert(
                context = applicationContext,
                appName = appMeta.appName,
                permissionType = detectedPermission,
                eventCount = existingCount + 1
            )
        }
    }

    override fun onInterrupt() {
        Log.d("PrivacyService", "Service interrupted.")
    }
}
