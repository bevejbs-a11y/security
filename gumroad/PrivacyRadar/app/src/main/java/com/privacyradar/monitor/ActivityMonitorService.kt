package com.privacyradar.monitor

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.privacyradar.db.PrivacyDatabase
import com.privacyradar.db.TimelineEvent
import com.privacyradar.notifications.AlertSystem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ActivityMonitorService : AccessibilityService() {

    private val db by lazy { PrivacyDatabase.getDatabase(applicationContext) }
    private val alertSystem by lazy { AlertSystem(applicationContext) }
    
    // Simplification: We simulate permission detection based on known app behaviors 
    // when they enter the foreground, since reading actual active permissions 
    // requires root or AppOpsManager reflection which is discouraged.
    private val highRiskApps = mapOf(
        "com.instagram.android" to "Camera",
        "com.zhiliaoapp.musically" to "Microphone",
        "com.facebook.katana" to "Location"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            if (highRiskApps.containsKey(packageName)) {
                val permission = highRiskApps[packageName]!!
                Log.d("ActivityMonitor", "High risk app launched: $packageName, potentially using $permission")
                
                // Alert the user
                alertSystem.sendExposureAlert(packageName, permission)

                // Log to timeline database
                CoroutineScope(Dispatchers.IO).launch {
                    val timelineEvent = TimelineEvent(
                        packageName = packageName,
                        appName = getAppName(packageName),
                        permissionUsed = permission,
                        timestamp = System.currentTimeMillis(),
                        isHighRisk = true
                    )
                    db.timelineEventDao().insertEvent(timelineEvent)
                }
            }
        }
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    private fun getAppName(packageName: String): String {
        return try {
            val pm = applicationContext.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName
        }
    }
}
