package com.renatabartashevich.purecycle.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {

    @Query("SELECT * FROM cycle_settings WHERE id = 1")
    fun observeSettings(): Flow<CycleSettingsEntity?>

    @Query("SELECT * FROM day_logs ORDER BY date ASC")
    fun observeLogs(): Flow<List<DayLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: CycleSettingsEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DayLogEntity)

    @Query("DELETE FROM day_logs WHERE date = :date")
    suspend fun deleteLogByDate(date: String)
}


