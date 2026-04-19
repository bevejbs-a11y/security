package com.privacyfirewall

import android.app.Application
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.privacyfirewall.engine.PermissionMonitorWorker
import java.util.concurrent.TimeUnit

class PrivacyFirewallApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Schedule background monitoring
        val workRequest = PeriodicWorkRequestBuilder<PermissionMonitorWorker>(
            repeatInterval = 1,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        ).build()
        
        WorkManager.getInstance(this).enqueue(workRequest)
    }
}
