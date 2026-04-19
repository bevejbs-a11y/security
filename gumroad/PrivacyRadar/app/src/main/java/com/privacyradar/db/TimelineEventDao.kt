package com.privacyradar.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TimelineEventDao {
    @Insert
    suspend fun insertEvent(event: TimelineEvent)

    @Query("SELECT * FROM timeline_events ORDER BY timestamp DESC")
    fun getAllEvents(): Flow<List<TimelineEvent>>

    @Query("SELECT * FROM timeline_events ORDER BY timestamp DESC LIMIT 10")
    fun getRecentEvents(): Flow<List<TimelineEvent>>

    @Query("SELECT * FROM timeline_events WHERE packageName = :packageName ORDER BY timestamp DESC")
    fun getEventsForApp(packageName: String): Flow<List<TimelineEvent>>

    @Query("SELECT COUNT(*) FROM timeline_events WHERE timestamp >= :since")
    suspend fun getEventCountSince(since: Long): Int
}
