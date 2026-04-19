package com.privacyradar.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timeline_events")
data class TimelineEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val appName: String,
    val permissionUsed: String,
    val timestamp: Long,
    val isHighRisk: Boolean
)
