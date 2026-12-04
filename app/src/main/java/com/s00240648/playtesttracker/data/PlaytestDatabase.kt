package com.s00240648.playtesttracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Project::class, Bug::class], version = 1, exportSchema = false)
abstract class PlaytestDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun bugDao(): BugDao

    companion object {
        @Volatile
        private var Instance: PlaytestDatabase? = null

        fun getDatabase(context: Context): PlaytestDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    PlaytestDatabase::class.java,
                    "playtest_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
