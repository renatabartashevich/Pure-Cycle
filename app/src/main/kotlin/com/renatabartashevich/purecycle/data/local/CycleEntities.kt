package com.renatabartashevich.purecycle.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_settings")
data class CycleSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val averageCycleLength: Int = 28,
    val averagePeriodLength: Int = 5
)

@Entity(tableName = "day_logs")
data class DayLogEntity(
    @PrimaryKey val date: String,
    val periodFlow: String = "NONE",
    val symptoms: String = "",
    val mood: String? = null,
    val notes: String = ""
)


