package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SimulationEntity::class], version = 1, exportSchema = false)
abstract class LifeSandboxDatabase : RoomDatabase() {

    abstract fun simulationDao(): SimulationDao

    companion object {
        @Volatile
        private var INSTANCE: LifeSandboxDatabase? = null

        fun getDatabase(context: Context): LifeSandboxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LifeSandboxDatabase::class.java,
                    "lifesandbox_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
