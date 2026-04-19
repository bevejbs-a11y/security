package com.privacyradar.risk

import android.content.Context
import com.privacyradar.db.PrivacyDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class RiskEngine(private val context: Context) {
    private val db = PrivacyDatabase.getDatabase(context)

    // Calculate an overall Daily Privacy Score (0-100)
    // Higher score means higher exposure.
    fun calculateDailyExposureScore(): Flow<Int> {
        return db.timelineEventDao().getAllEvents().map { events ->
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterday = calendar.timeInMillis

            val recentEvents = events.filter { it.timestamp >= yesterday }
            
            var score = 0
            recentEvents.forEach { event ->
                score += if (event.isHighRisk) 5 else 1
            }

            // Cap at 100
            if (score > 100) 100 else score
        }
    }

    fun calculateAppRiskScore(events: List<com.privacyradar.db.TimelineEvent>): String {
        if (events.isEmpty()) return "Low Risk"
        
        var highRiskCount = 0
        events.forEach { if (it.isHighRisk) highRiskCount++ }

        return when {
            highRiskCount > 10 -> "High Risk"
            highRiskCount > 3 -> "Medium Risk"
            else -> "Low Risk"
        }
    }
}
