@file:android.annotation.SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.CycleOverview
import com.renatabartashevich.purecycle.domain.model.CycleSettings
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import java.time.LocalDate
import java.time.YearMonth

internal object PreviewData {
    val today: LocalDate = LocalDate.of(2026, 6, 3)

    val sampleLogs: List<DayLog> = listOf(
        DayLog(
            LocalDate.of(2026, 5, 20),
            PeriodFlow.HEAVY,
            setOf(Symptom.CRAMPS),
            MoodLevel.LOW,
            "First day"
        ),
        DayLog(
            LocalDate.of(2026, 5, 21),
            PeriodFlow.MEDIUM,
            setOf(Symptom.FATIGUE),
            MoodLevel.NEUTRAL,
            ""
        ),
        DayLog(LocalDate.of(2026, 5, 22), PeriodFlow.LIGHT, emptySet(), MoodLevel.GOOD, ""),
        DayLog(
            LocalDate.of(2026, 6, 3),
            PeriodFlow.NONE,
            setOf(Symptom.HEADACHE, Symptom.FATIGUE),
            MoodLevel.NEUTRAL,
            "Felt tired after work"
        )
    )

    val cycleData: CycleData = CycleData(
        settings = CycleSettings(averageCycleLength = 28, averagePeriodLength = 5),
        logs = sampleLogs
    )

    val overview: CycleOverview = CycleOverview(
        cycleDay = 15,
        currentCycleStart = LocalDate.of(2026, 5, 20),
        nextPeriodStart = LocalDate.of(2026, 6, 17),
        fertileWindowStart = LocalDate.of(2026, 6, 1),
        fertileWindowEnd = LocalDate.of(2026, 6, 7),
        ovulationDay = LocalDate.of(2026, 6, 6),
        isInFertileWindow = true,
        markers = mapOf(
            LocalDate.of(2026, 5, 20) to CycleMarker(isActualPeriodDay = true),
            LocalDate.of(2026, 5, 21) to CycleMarker(isActualPeriodDay = true),
            LocalDate.of(2026, 5, 22) to CycleMarker(isActualPeriodDay = true),
            LocalDate.of(2026, 6, 3) to CycleMarker(isFertileWindow = true),
            LocalDate.of(2026, 6, 6) to CycleMarker(isFertileWindow = true, isOvulationDay = true),
            LocalDate.of(2026, 6, 17) to CycleMarker(isPredictedPeriodDay = true)
        )
    )

    val uiState: PureCycleUiState = PureCycleUiState(
        currentScreen = AppScreen.Today,
        visibleMonth = YearMonth.of(2026, 6),
        selectedDate = today,
        loggingDate = today,
        cycleData = cycleData,
        overview = overview,
        calendarMarkers = overview.markers,
        logDraft = DayLogDraft.fromLog(sampleLogs.last(), today),
        isLogDraftDirty = false,
        settingsDraft = SettingsDraft("28", "5"),
        isSettingsDraftDirty = false,
        snackbarMessage = null,
        isCalendarLog = false
    )
}


