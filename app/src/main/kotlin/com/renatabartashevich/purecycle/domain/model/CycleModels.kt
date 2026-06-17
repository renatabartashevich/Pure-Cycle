package com.renatabartashevich.purecycle.domain.model

import java.time.LocalDate

enum class PeriodFlow(val label: String) {
    NONE("None"),
    LIGHT("Light"),
    MEDIUM("Medium"),
    HEAVY("Heavy")
}

enum class MoodLevel(val label: String) {
    LOW("Low"),
    NEUTRAL("Neutral"),
    GOOD("Good")
}

enum class Symptom(val label: String) {
    CRAMPS("Cramps"),
    HEADACHE("Headache"),
    FATIGUE("Fatigue"),
    MOOD_CHANGES("Mood changes"),
    BREAST_TENDERNESS("Breast tenderness")
}

data class DayLog(
    val date: LocalDate,
    val periodFlow: PeriodFlow = PeriodFlow.NONE,
    val symptoms: Set<Symptom> = emptySet(),
    val mood: MoodLevel? = null,
    val notes: String = ""
) {
    val isPeriodDay: Boolean = periodFlow != PeriodFlow.NONE
    val hasContent: Boolean =
        isPeriodDay || symptoms.isNotEmpty() || mood != null || notes.isNotBlank()
}

data class CycleSettings(
    val averageCycleLength: Int = 28,
    val averagePeriodLength: Int = 5
)

data class CycleData(
    val settings: CycleSettings = CycleSettings(),
    val logs: List<DayLog> = emptyList()
)

data class CycleMarker(
    val isActualPeriodDay: Boolean = false,
    val isPredictedPeriodDay: Boolean = false,
    val isFertileWindow: Boolean = false,
    val isOvulationDay: Boolean = false
)

data class CycleOverview(
    val cycleDay: Int? = null,
    val currentCycleStart: LocalDate? = null,
    val nextPeriodStart: LocalDate? = null,
    val fertileWindowStart: LocalDate? = null,
    val fertileWindowEnd: LocalDate? = null,
    val ovulationDay: LocalDate? = null,
    val isInFertileWindow: Boolean = false,
    val markers: Map<LocalDate, CycleMarker> = emptyMap()
)


