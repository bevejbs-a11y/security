package com.pcos.monitor

import android.app.usage.UsageStatsManager
import android.content.Context
import java.util.Calendar

class UsageStatsHelper(private val context: Context) {

    fun getTopAppsByUsage(): List<String> {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val usageStats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, startTime, endTime
        )

        return usageStats
            .sortedByDescending { it.totalTimeInForeground }
            .take(5)
            .map { it.packageName }
    }
}
