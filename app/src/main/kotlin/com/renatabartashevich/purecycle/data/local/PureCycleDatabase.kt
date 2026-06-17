package com.renatabartashevich.purecycle.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CycleSettingsEntity::class, DayLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PureCycleDatabase : RoomDatabase() {

    abstract fun cycleDao(): CycleDao

    companion object {
        @Volatile
        private var INSTANCE: PureCycleDatabase? = null

        fun getInstance(context: Context): PureCycleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PureCycleDatabase::class.java,
                    "pure_cycle.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}


