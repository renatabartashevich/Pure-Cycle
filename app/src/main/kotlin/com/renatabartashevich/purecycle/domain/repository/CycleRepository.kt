package com.renatabartashevich.purecycle.domain.repository

import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleSettings
import com.renatabartashevich.purecycle.domain.model.DayLog
import kotlinx.coroutines.flow.Flow

interface CycleRepository {
    fun observeCycleData(): Flow<CycleData>

    suspend fun upsertLog(dayLog: DayLog)

    suspend fun updateSettings(settings: CycleSettings)
}


