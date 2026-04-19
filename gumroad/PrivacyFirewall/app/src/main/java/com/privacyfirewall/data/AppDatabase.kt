package com.privacyfirewall.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AppMetadata::class, PermissionLog::class, VaultItem::class, AlertLog::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun privacyDao(): PrivacyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "privacy_firewall_db"
                )
                .fallbackToDestructiveMigration() // added for schema updates
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
