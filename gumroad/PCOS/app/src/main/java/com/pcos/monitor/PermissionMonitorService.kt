package com.pcos.monitor

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.pcos.notifications.NotificationEngine

class PermissionMonitorService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            // Example logic: Monitor if a high-risk app comes to foreground
            if (isHighRiskApp(packageName)) {
                Log.d("PermissionMonitor", "High risk app launched: $packageName")
                // Normally here we would check active permission requests (Camera, Location)
                val engine = NotificationEngine(applicationContext)
                engine.sendPrivacyAlert("High-risk app launched", "$packageName is active.")
            }
        }
    }

    override fun onInterrupt() {
        // Service interrupted
    }

    private fun isHighRiskApp(packageName: String): Boolean {
        val highRiskApps = listOf("com.instagram.android", "com.zhiliaoapp.musically")
        return highRiskApps.contains(packageName)
    }
}
