package com.renatabartashevich.purecycle.data.repository

import com.renatabartashevich.purecycle.data.local.CycleDao
import com.renatabartashevich.purecycle.data.local.CycleSettingsEntity
import com.renatabartashevich.purecycle.data.local.DayLogEntity
import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleSettings
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import com.renatabartashevich.purecycle.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class CycleRepositoryImpl(
    private val cycleDao: CycleDao
) : CycleRepository {

    override fun observeCycleData(): Flow<CycleData> = combine(
        cycleDao.observeSettings(),
        cycleDao.observeLogs()
    ) { settings, logs ->
        CycleData(
            settings = settings?.toDomain() ?: CycleSettings(),
            logs = logs.mapNotNull { it.toDomain() }
        )
    }

    override suspend fun upsertLog(dayLog: DayLog) {
        if (dayLog.hasContent) {
            cycleDao.upsertLog(dayLog.toEntity())
        } else {
            cycleDao.deleteLogByDate(dayLog.date.toString())
        }
    }

    override suspend fun updateSettings(settings: CycleSettings) {
        cycleDao.upsertSettings(
            CycleSettingsEntity(
                averageCycleLength = settings.averageCycleLength,
                averagePeriodLength = settings.averagePeriodLength
            )
        )
    }
}

private fun CycleSettingsEntity.toDomain(): CycleSettings = CycleSettings(
    averageCycleLength = averageCycleLength,
    averagePeriodLength = averagePeriodLength
)

private fun DayLogEntity.toDomain(): DayLog? = runCatching {
    DayLog(
        date = LocalDate.parse(date),
        periodFlow = PeriodFlow.valueOf(periodFlow),
        symptoms = symptoms
            .split(',')
            .filter { it.isNotBlank() }
            .map { Symptom.valueOf(it) }
            .toSet(),
        mood = mood?.let(MoodLevel::valueOf),
        notes = notes
    )
}.getOrNull()

private fun DayLog.toEntity(): DayLogEntity = DayLogEntity(
    date = date.toString(),
    periodFlow = periodFlow.name,
    symptoms = symptoms.map { it.name }.sorted().joinToString(","),
    mood = mood?.name,
    notes = notes
)


