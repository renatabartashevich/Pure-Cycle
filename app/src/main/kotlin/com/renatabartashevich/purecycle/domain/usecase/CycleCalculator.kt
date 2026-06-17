@file:android.annotation.SuppressLint("NewApi")

package com.renatabartashevich.purecycle.domain.usecase

import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.CycleOverview
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object CycleCalculator {

    fun buildOverview(
        cycleData: CycleData,
        today: LocalDate = LocalDate.now(),
        rangeStart: LocalDate = today.minusMonths(12),
        rangeEnd: LocalDate = today.plusMonths(12)
    ): CycleOverview {
        val projection = buildProjection(cycleData, rangeStart, rangeEnd)
        val currentCycleStart = projection.cycleStarts.filter { !it.isAfter(today) }.maxOrNull()
        val nextPeriodStart = projection.periodStarts.filter { it.isAfter(today) }.minOrNull()
        val cycleDay = currentCycleStart?.let { ChronoUnit.DAYS.between(it, today).toInt() + 1 }
        val fertileWindow =
            projection.fertileWindows.entries.firstOrNull { (_, window) -> today in window }

        return CycleOverview(
            cycleDay = cycleDay,
            currentCycleStart = currentCycleStart,
            nextPeriodStart = nextPeriodStart,
            fertileWindowStart = fertileWindow?.value?.start,
            fertileWindowEnd = fertileWindow?.value?.endInclusive,
            ovulationDay = projection.ovulationDays.firstOrNull { day ->
                fertileWindow?.value?.contains(day) == true && day == projection.ovulationDays.find { it in fertileWindow.value }
            } ?: projection.ovulationDays.firstOrNull { it == today },
            isInFertileWindow = fertileWindow != null,
            markers = projection.markers
        )
    }

    fun cycleDayForDate(
        date: LocalDate,
        cycleData: CycleData
    ): Int? {
        val projection = buildProjection(
            cycleData,
            rangeStart = date.minusYears(1),
            rangeEnd = date.plusYears(1)
        )
        val currentCycleStart =
            projection.cycleStarts.filter { !it.isAfter(date) }.maxOrNull() ?: return null
        return ChronoUnit.DAYS.between(currentCycleStart, date).toInt() + 1
    }

    private fun buildProjection(
        cycleData: CycleData,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ): CycleProjection {
        val settings = cycleData.settings
        val sortedLogs = cycleData.logs.sortedBy { it.date }
        val actualPeriodDays = sortedLogs.filter { it.isPeriodDay }.map { it.date }.toSet()
        val actualStarts = extractPeriodStarts(actualPeriodDays)
        val predictedStarts = buildPredictedStarts(
            actualStarts = actualStarts,
            cycleLength = settings.averageCycleLength,
            rangeStart = rangeStart,
            rangeEnd = rangeEnd.plusDays(settings.averageCycleLength.toLong())
        )
        val allStarts = (actualStarts + predictedStarts).sorted()
        val actualStartSet = actualStarts.toSet()
        val predictedPeriodDays = mutableSetOf<LocalDate>()
        val fertileWindowDays = mutableSetOf<LocalDate>()
        val ovulationDays = mutableSetOf<LocalDate>()
        val fertileWindows = linkedMapOf<LocalDate, ClosedRange<LocalDate>>()

        val cycleBoundaries = buildList {
            addAll(actualStarts)
            addAll(predictedStarts)
        }.sorted()

        cycleBoundaries.forEachIndexed { index, start ->
            val nextStart = cycleBoundaries.getOrNull(index + 1)
            if (nextStart != null) {
                val ovulationDay = nextStart.minusDays(14)
                val fertileStart = ovulationDay.minusDays(5)
                val fertileEnd = ovulationDay.plusDays(1)
                if (!fertileEnd.isBefore(rangeStart) && !fertileStart.isAfter(rangeEnd)) {
                    fertileWindows[start] = fertileStart..fertileEnd
                    addDateRange(fertileStart, fertileEnd, fertileWindowDays, rangeStart, rangeEnd)
                    if (!ovulationDay.isBefore(rangeStart) && !ovulationDay.isAfter(rangeEnd)) {
                        ovulationDays += ovulationDay
                    }
                }
            }

            if (start in actualStartSet) {
                return@forEachIndexed
            }

            addDateRange(
                start,
                start.plusDays(settings.averagePeriodLength.toLong() - 1),
                predictedPeriodDays,
                rangeStart,
                rangeEnd
            )
        }

        val markers = buildMap {
            putAll(actualPeriodDays.associateWith { CycleMarker(isActualPeriodDay = true) })
            predictedPeriodDays.forEach { date ->
                val current = get(date) ?: CycleMarker()
                put(date, current.copy(isPredictedPeriodDay = !current.isActualPeriodDay))
            }
            fertileWindowDays.forEach { date ->
                val current = get(date) ?: CycleMarker()
                put(date, current.copy(isFertileWindow = true))
            }
            ovulationDays.forEach { date ->
                val current = get(date) ?: CycleMarker()
                put(date, current.copy(isOvulationDay = true))
            }
        }

        return CycleProjection(
            cycleStarts = allStarts,
            periodStarts = (actualStarts + predictedStarts).sorted(),
            markers = markers,
            fertileWindows = fertileWindows,
            ovulationDays = ovulationDays
        )
    }

    private fun extractPeriodStarts(actualPeriodDays: Set<LocalDate>): List<LocalDate> {
        val sortedDays = actualPeriodDays.sorted()
        if (sortedDays.isEmpty()) return emptyList()

        return sortedDays.filterIndexed { index, date ->
            index == 0 || sortedDays[index - 1].plusDays(1) != date
        }
    }

    private fun buildPredictedStarts(
        actualStarts: List<LocalDate>,
        cycleLength: Int,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ): List<LocalDate> {
        if (actualStarts.isEmpty()) return emptyList()

        val predictedStarts = linkedSetOf<LocalDate>()
        val cycleLengthDays = cycleLength.toLong()

        var previous = actualStarts.first().minusDays(cycleLengthDays)
        while (!previous.isBefore(rangeStart)) {
            predictedStarts += previous
            previous = previous.minusDays(cycleLengthDays)
        }

        actualStarts.zipWithNext().forEach { (currentActualStart, nextActualStart) ->
            var predicted = currentActualStart.plusDays(cycleLengthDays)
            while (
                predicted.isBefore(nextActualStart) &&
                ChronoUnit.DAYS.between(predicted, nextActualStart) >= cycleLengthDays / 2
            ) {
                predictedStarts += predicted
                predicted = predicted.plusDays(cycleLengthDays)
            }
        }

        var next = actualStarts.last().plusDays(cycleLengthDays)
        while (!next.isAfter(rangeEnd)) {
            predictedStarts += next
            next = next.plusDays(cycleLengthDays)
        }

        return predictedStarts.sorted()
    }

    private fun addDateRange(
        start: LocalDate,
        end: LocalDate,
        target: MutableSet<LocalDate>,
        rangeStart: LocalDate,
        rangeEnd: LocalDate
    ) {
        var current = start
        while (!current.isAfter(end)) {
            if (!current.isBefore(rangeStart) && !current.isAfter(rangeEnd)) {
                target += current
            }
            current = current.plusDays(1)
        }
    }

    private data class CycleProjection(
        val cycleStarts: List<LocalDate>,
        val periodStarts: List<LocalDate>,
        val markers: Map<LocalDate, CycleMarker>,
        val fertileWindows: Map<LocalDate, ClosedRange<LocalDate>>,
        val ovulationDays: Set<LocalDate>
    )
}


