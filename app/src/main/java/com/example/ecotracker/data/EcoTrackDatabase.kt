package com.example.ecotracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ActivityLog::class, Challenge::class],
    version = 1,
    exportSchema = false,
)
abstract class EcoTrackDatabase : RoomDatabase() {

    abstract fun activityLogDao(): ActivityLogDao
    abstract fun challengeDao(): ChallengeDao

    companion object {
        @Volatile
        private var instance: EcoTrackDatabase? = null

        fun getDatabase(context: Context): EcoTrackDatabase {
            return instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    EcoTrackDatabase::class.java,
                    "ecotrack_database",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
