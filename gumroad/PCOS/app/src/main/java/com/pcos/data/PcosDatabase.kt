package com.pcos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AppProfile::class, AlertLog::class, VaultItem::class],
    version = 1,
    exportSchema = false
)
abstract class PcosDatabase : RoomDatabase() {

    abstract fun pcosDao(): PcosDao

    companion object {
        @Volatile
        private var INSTANCE: PcosDatabase? = null

        fun getDatabase(context: Context): PcosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PcosDatabase::class.java,
                    "pcos_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
