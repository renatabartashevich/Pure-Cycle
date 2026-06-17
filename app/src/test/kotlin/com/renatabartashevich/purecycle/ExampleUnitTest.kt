package com.renatabartashevich.purecycle

import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleSettings
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import com.renatabartashevich.purecycle.domain.usecase.CycleCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExampleUnitTest {

    @Test
    fun cycleOverview_usesLoggedPeriodStartForPredictions() {
        val cycleData = CycleData(
            settings = CycleSettings(averageCycleLength = 28, averagePeriodLength = 5),
            logs = listOf(
                DayLog(LocalDate.of(2026, 5, 1), PeriodFlow.HEAVY),
                DayLog(LocalDate.of(2026, 5, 2), PeriodFlow.MEDIUM),
                DayLog(LocalDate.of(2026, 5, 3), PeriodFlow.LIGHT)
            )
        )

        val overview = CycleCalculator.buildOverview(
            cycleData = cycleData,
            today = LocalDate.of(2026, 5, 14),
            rangeStart = LocalDate.of(2026, 5, 1),
            rangeEnd = LocalDate.of(2026, 6, 30)
        )

        assertEquals(14, overview.cycleDay)
        assertEquals(LocalDate.of(2026, 5, 29), overview.nextPeriodStart)
        assertTrue(overview.isInFertileWindow)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 29)).isPredictedPeriodDay)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 15)).isOvulationDay)
    }

    @Test
    fun cycleOverview_marksPredictedOvulationAndFertileWindowInPastMonths() {
        val cycleData = CycleData(
            settings = CycleSettings(averageCycleLength = 28, averagePeriodLength = 5),
            logs = listOf(
                DayLog(LocalDate.of(2026, 5, 1), PeriodFlow.HEAVY),
                DayLog(LocalDate.of(2026, 5, 2), PeriodFlow.MEDIUM),
                DayLog(LocalDate.of(2026, 5, 3), PeriodFlow.LIGHT)
            )
        )

        val overview = CycleCalculator.buildOverview(
            cycleData = cycleData,
            today = LocalDate.of(2026, 6, 10),
            rangeStart = LocalDate.of(2026, 4, 1),
            rangeEnd = LocalDate.of(2026, 4, 30)
        )

        assertTrue(overview.markers.getValue(LocalDate.of(2026, 4, 17)).isOvulationDay)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 4, 12)).isFertileWindow)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 4, 18)).isFertileWindow)
    }

    @Test
    fun cycleOverview_marksPredictionsBetweenTwoActualStarts() {
        val cycleData = CycleData(
            settings = CycleSettings(averageCycleLength = 28, averagePeriodLength = 5),
            logs = listOf(
                DayLog(LocalDate.of(2026, 5, 1), PeriodFlow.HEAVY),
                DayLog(LocalDate.of(2026, 5, 2), PeriodFlow.MEDIUM),
                DayLog(LocalDate.of(2026, 5, 3), PeriodFlow.LIGHT),
                DayLog(LocalDate.of(2026, 5, 4), PeriodFlow.LIGHT),
                DayLog(LocalDate.of(2026, 5, 5), PeriodFlow.LIGHT),
                DayLog(LocalDate.of(2026, 7, 1), PeriodFlow.HEAVY)
            )
        )

        val overview = CycleCalculator.buildOverview(
            cycleData = cycleData,
            today = LocalDate.of(2026, 6, 10),
            rangeStart = LocalDate.of(2026, 5, 1),
            rangeEnd = LocalDate.of(2026, 5, 31)
        )

        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 15)).isOvulationDay)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 10)).isFertileWindow)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 16)).isFertileWindow)
        assertTrue(overview.markers.getValue(LocalDate.of(2026, 5, 29)).isPredictedPeriodDay)
    }

    @Test
    fun cycleDayForFutureDate_usesPredictedCycleStarts() {
        val cycleData = CycleData(
            settings = CycleSettings(averageCycleLength = 30, averagePeriodLength = 4),
            logs = listOf(
                DayLog(LocalDate.of(2026, 1, 10), PeriodFlow.HEAVY),
                DayLog(LocalDate.of(2026, 1, 11), PeriodFlow.MEDIUM)
            )
        )

        val cycleDay = CycleCalculator.cycleDayForDate(
            date = LocalDate.of(2026, 2, 15),
            cycleData = cycleData
        )

        assertEquals(7, cycleDay)
    }
}

