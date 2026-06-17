@file:android.annotation.SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.renatabartashevich.purecycle.data.local.PureCycleDatabase
import com.renatabartashevich.purecycle.data.repository.CycleRepositoryImpl
import com.renatabartashevich.purecycle.domain.model.CycleData
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.CycleOverview
import com.renatabartashevich.purecycle.domain.model.CycleSettings
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import com.renatabartashevich.purecycle.domain.repository.CycleRepository
import com.renatabartashevich.purecycle.domain.usecase.CycleCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class PureCycleViewModel(
    private val repository: CycleRepository,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState(todayProvider()))
    val uiState: StateFlow<PureCycleUiState> = _uiState.asStateFlow()

    private var cycleData: CycleData = CycleData()
    private var nextSnackbarMessageId: Long = 0L

    init {
        viewModelScope.launch {
            repository.observeCycleData().collect { data ->
                cycleData = data
                _uiState.update { currentState ->
                    currentState.refreshWith(data, todayProvider())
                }
            }
        }
    }

    fun selectScreen(screen: MainScreen) {
        _uiState.update { state ->
            val updated = when (screen) {
                MainScreen.TODAY -> state.copy(currentScreen = AppScreen.Today)
                MainScreen.CALENDAR -> state.copy(currentScreen = AppScreen.Calendar)
                MainScreen.LOG -> state.openLogFor(date = todayProvider(), isCalendarLog = false)
                MainScreen.SETTINGS -> state.copy(currentScreen = AppScreen.Settings)
            }
            updated.refreshWith(cycleData, todayProvider())
        }
    }

    fun shiftMonth(offset: Long) {
        _uiState.update { state ->
            state.copy(visibleMonth = state.visibleMonth.plusMonths(offset))
                .refreshWith(cycleData, todayProvider())
        }
    }

    fun openDayDetails(date: LocalDate) {
        _uiState.update { state ->
            state.copy(
                currentScreen = AppScreen.DayDetails,
                selectedDate = date
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun openLogFor(date: LocalDate = todayProvider(), isCalendarLog: Boolean) {
        _uiState.update { state ->
            state.openLogFor(date, isCalendarLog)
                .refreshWith(cycleData, todayProvider())
        }
    }

    fun backToCalendar() {
        _uiState.update { state ->
            state.copy(currentScreen = AppScreen.Calendar)
                .refreshWith(cycleData, todayProvider())
        }
    }

    fun onBackFromLog() {
        val logToSave = _uiState.value.logDraft.toDayLog()
        val isCalendarLog = _uiState.value.isCalendarLog
        viewModelScope.launch {
            _uiState.update { state ->
                val targetScreen = if (!isCalendarLog) AppScreen.Today else AppScreen.DayDetails
                state.copy(
                    currentScreen = targetScreen,
                    selectedDate = logToSave.date,
                    isLogDraftDirty = false
                ).refreshWith(cycleData, todayProvider())
            }
        }
    }

    fun updatePeriodFlow(flow: PeriodFlow) {
        _uiState.update { state ->
            state.copy(
                logDraft = state.logDraft.copy(periodFlow = flow),
                isLogDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun toggleSymptom(symptom: Symptom) {
        _uiState.update { state ->
            val updatedSymptoms = state.logDraft.symptoms.toMutableSet().apply {
                if (contains(symptom)) remove(symptom) else add(symptom)
            }
            state.copy(
                logDraft = state.logDraft.copy(symptoms = updatedSymptoms),
                isLogDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun updateMood(mood: MoodLevel) {
        _uiState.update { state ->
            val updatedMood = if (state.logDraft.mood == mood) null else mood
            state.copy(
                logDraft = state.logDraft.copy(mood = updatedMood),
                isLogDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun updateNotes(notes: String) {
        _uiState.update { state ->
            state.copy(
                logDraft = state.logDraft.copy(notes = notes),
                isLogDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun updateCycleLength(text: String) {
        _uiState.update { state ->
            state.copy(
                settingsDraft = state.settingsDraft.copy(cycleLengthText = text.filter(Char::isDigit)),
                isSettingsDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun updatePeriodLength(text: String) {
        _uiState.update { state ->
            state.copy(
                settingsDraft = state.settingsDraft.copy(periodLengthText = text.filter(Char::isDigit)),
                isSettingsDraftDirty = true
            ).refreshWith(cycleData, todayProvider())
        }
    }

    fun saveLog() {
        val logToSave = _uiState.value.logDraft.toDayLog()
        val isCalendarLog = _uiState.value.isCalendarLog
        viewModelScope.launch {
            repository.upsertLog(logToSave)
            _uiState.update { state ->
                val targetScreen = if (!isCalendarLog) AppScreen.Today else AppScreen.DayDetails
                state.copy(
                    currentScreen = targetScreen,
                    selectedDate = logToSave.date,
                    isLogDraftDirty = false
                ).refreshWith(cycleData, todayProvider())
            }
        }
    }

    fun clearLog() {
        val clearedLog = DayLog(date = _uiState.value.logDraft.date)
        val isCalendarLog = _uiState.value.isCalendarLog
        viewModelScope.launch {
            repository.upsertLog(clearedLog)
            _uiState.update { state ->
                val targetScreen = if (!isCalendarLog) AppScreen.Today else AppScreen.DayDetails
                state.copy(
                    currentScreen = targetScreen,
                    selectedDate = clearedLog.date,
                    isLogDraftDirty = false,
                    logDraft = DayLogDraft(date = clearedLog.date)
                ).refreshWith(cycleData, todayProvider())
            }
        }
    }

    fun saveSettings() {
        val settings = sanitizeSettings(_uiState.value.settingsDraft)
        viewModelScope.launch {
            repository.updateSettings(settings)
            _uiState.update { state ->
                state.copy(
                    isSettingsDraftDirty = false,
                    settingsDraft = SettingsDraft(
                        cycleLengthText = settings.averageCycleLength.toString(),
                        periodLengthText = settings.averagePeriodLength.toString()
                    ),
                    snackbarMessage = SnackbarMessage(
                        id = ++nextSnackbarMessageId,
                        text = "Settings saved"
                    )
                ).refreshWith(cycleData, todayProvider())
            }
        }
    }

    fun onSnackbarShown(messageId: Long) {
        _uiState.update { state ->
            if (state.snackbarMessage?.id == messageId) {
                state.copy(snackbarMessage = null)
            } else {
                state
            }
        }
    }

    private fun sanitizeSettings(draft: SettingsDraft): CycleSettings {
        val cycleLength = draft.cycleLengthText.toIntOrNull()?.coerceIn(15, 45) ?: 28
        val periodLength = draft.periodLengthText.toIntOrNull()?.coerceIn(1, 10) ?: 5
        return CycleSettings(
            averageCycleLength = cycleLength.coerceAtLeast(periodLength + 5),
            averagePeriodLength = periodLength
        )
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = PureCycleDatabase.getInstance(context.applicationContext)
                    val repository = CycleRepositoryImpl(database.cycleDao())
                    return PureCycleViewModel(repository = repository) as T
                }
            }
    }
}

enum class MainScreen {
    TODAY,
    CALENDAR,
    LOG,
    SETTINGS
}

enum class AppScreen {
    Today,
    Calendar,
    Log,
    Settings,
    DayDetails
}

data class DayLogDraft(
    val date: LocalDate,
    val periodFlow: PeriodFlow = PeriodFlow.NONE,
    val symptoms: Set<Symptom> = emptySet(),
    val mood: MoodLevel? = null,
    val notes: String = ""
) {
    fun toDayLog(): DayLog = DayLog(
        date = date,
        periodFlow = periodFlow,
        symptoms = symptoms,
        mood = mood,
        notes = notes.trim()
    )

    companion object {
        fun fromLog(dayLog: DayLog?, date: LocalDate): DayLogDraft = DayLogDraft(
            date = date,
            periodFlow = dayLog?.periodFlow ?: PeriodFlow.NONE,
            symptoms = dayLog?.symptoms ?: emptySet(),
            mood = dayLog?.mood,
            notes = dayLog?.notes ?: ""
        )
    }
}

data class SettingsDraft(
    val cycleLengthText: String = "28",
    val periodLengthText: String = "5"
)

data class SnackbarMessage(
    val id: Long,
    val text: String
)

data class PureCycleUiState(
    val currentScreen: AppScreen,
    val visibleMonth: YearMonth,
    val selectedDate: LocalDate,
    val loggingDate: LocalDate,
    val cycleData: CycleData,
    val overview: CycleOverview,
    val calendarMarkers: Map<LocalDate, CycleMarker>,
    val logDraft: DayLogDraft,
    val isLogDraftDirty: Boolean,
    val isCalendarLog: Boolean,
    val settingsDraft: SettingsDraft,
    val isSettingsDraftDirty: Boolean,
    val snackbarMessage: SnackbarMessage? = null
) {
    fun openLogFor(date: LocalDate, isCalendarLog: Boolean): PureCycleUiState = copy(
        currentScreen = AppScreen.Log,
        loggingDate = date,
        selectedDate = date,
        logDraft = DayLogDraft.fromLog(cycleData.logs.find { it.date == date }, date),
        isLogDraftDirty = false,
        isCalendarLog = isCalendarLog
    )

    fun refreshWith(
        updatedData: CycleData,
        today: LocalDate
    ): PureCycleUiState {
        val monthStart = visibleMonth.atDay(1)
        val monthEnd = visibleMonth.atEndOfMonth()
        val refreshedOverview = CycleCalculator.buildOverview(
            cycleData = updatedData,
            today = today,
            rangeStart = monthStart.minusMonths(1),
            rangeEnd = monthEnd.plusMonths(2)
        )
        val refreshedLogDraft = if (isLogDraftDirty) {
            logDraft
        } else {
            DayLogDraft.fromLog(updatedData.logs.find { it.date == loggingDate }, loggingDate)
        }
        val refreshedSettingsDraft = if (isSettingsDraftDirty) {
            settingsDraft
        } else {
            SettingsDraft(
                cycleLengthText = updatedData.settings.averageCycleLength.toString(),
                periodLengthText = updatedData.settings.averagePeriodLength.toString()
            )
        }

        return copy(
            cycleData = updatedData,
            overview = refreshedOverview,
            calendarMarkers = refreshedOverview.markers.filterKeys { date ->
                !date.isBefore(monthStart) && !date.isAfter(monthEnd)
            },
            logDraft = refreshedLogDraft,
            settingsDraft = refreshedSettingsDraft
        )
    }
}

private fun initialState(today: LocalDate): PureCycleUiState = PureCycleUiState(
    currentScreen = AppScreen.Today,
    visibleMonth = YearMonth.from(today),
    selectedDate = today,
    loggingDate = today,
    cycleData = CycleData(),
    overview = CycleOverview(),
    calendarMarkers = emptyMap(),
    logDraft = DayLogDraft(date = today),
    isLogDraftDirty = false,
    settingsDraft = SettingsDraft(),
    isSettingsDraftDirty = false,
    snackbarMessage = null,
    isCalendarLog = false
)


