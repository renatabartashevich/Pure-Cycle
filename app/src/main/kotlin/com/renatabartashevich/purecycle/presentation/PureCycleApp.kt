@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.nav_bar.NavigationBarItemMMD
import com.mudita.mmd.components.nav_bar.NavigationBarMMD
import com.mudita.mmd.components.snackbar.SnackbarHostMMD
import com.mudita.mmd.components.snackbar.SnackbarHostStateMMD
import com.mudita.mmd.components.snackbar.SnackbarMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import com.renatabartashevich.purecycle.domain.usecase.CycleCalculator
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme
import java.time.LocalDate

@Composable
fun PureCycleApp() {
    val viewModel: PureCycleViewModel = viewModel(
        factory = PureCycleViewModel.factory(LocalContext.current.applicationContext)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AppContent(
        uiState = uiState,
        onScreenSelected = viewModel::selectScreen,
        onPreviousMonth = { viewModel.shiftMonth(-1) },
        onNextMonth = { viewModel.shiftMonth(1) },
        onSelectDate = viewModel::openDayDetails,
        onPeriodSelected = viewModel::updatePeriodFlow,
        onSymptomToggled = viewModel::toggleSymptom,
        onMoodSelected = viewModel::updateMood,
        onNotesChanged = viewModel::updateNotes,
        onClearLog = viewModel::clearLog,
        onSaveLog = viewModel::saveLog,
        onCycleLengthChanged = viewModel::updateCycleLength,
        onPeriodLengthChanged = viewModel::updatePeriodLength,
        onSaveSettings = viewModel::saveSettings,
        onSnackbarShown = viewModel::onSnackbarShown,
        onEditDay = { viewModel.openLogFor(uiState.selectedDate, isCalendarLog = true) },
        onBackToCalendar = viewModel::backToCalendar,
        onBackFromLog = viewModel::onBackFromLog
    )
}

@Composable
internal fun AppContent(
    uiState: PureCycleUiState,
    onScreenSelected: (MainScreen) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onPeriodSelected: (PeriodFlow) -> Unit,
    onSymptomToggled: (Symptom) -> Unit,
    onMoodSelected: (MoodLevel) -> Unit,
    onNotesChanged: (String) -> Unit,
    onClearLog: () -> Unit,
    onSaveLog: () -> Unit,
    onCycleLengthChanged: (String) -> Unit,
    onPeriodLengthChanged: (String) -> Unit,
    onSaveSettings: () -> Unit,
    onSnackbarShown: (Long) -> Unit,
    onEditDay: () -> Unit,
    onBackToCalendar: () -> Unit,
    onBackFromLog: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostStateMMD() }
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(uiState.snackbarMessage?.id) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message.text)
        onSnackbarShown(message.id)
    }

    LaunchedEffect(uiState.currentScreen) {
        scrollState.scrollTo(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHostMMD(hostState = snackbarHostState) { data ->
                SnackbarMMD(
                    modifier = Modifier
                        .background(color = MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    dividerColor = MaterialTheme.colorScheme.onSurface,
                    snackbarData = data,
                )
            }
        },
        topBar = {
            AppHeader(
                screen = uiState.currentScreen,
                titleOverride = when (uiState.currentScreen) {
                    AppScreen.Log -> uiState.selectedDate.format(fullDateFormatter)
                    else -> null
                },
                onBack = when (uiState.currentScreen) {
                    AppScreen.DayDetails -> onBackToCalendar
                    AppScreen.Log -> if (uiState.isCalendarLog) onBackFromLog else null
                    else -> null
                },
                actions = {
                    when (uiState.currentScreen) {
                        AppScreen.DayDetails ->
                            IconButton(onClick = onEditDay) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit day"
                                )
                            }

                        AppScreen.Log -> {
                            IconButton(onClick = onClearLog) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Edit Clear"
                                )
                            }
                            ButtonMMD(
                                onClick = onSaveLog,
                                modifier = Modifier,
                            ) {
                                Text(text = "Save")
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                        }

                        AppScreen.Settings -> {
                            ButtonMMD(
                                onClick = {
                                    focusManager.clearFocus()
                                    onSaveSettings()
                                },
                                modifier = Modifier,
                            ) {
                                Text(text = "Save")
                            }
                            Spacer(modifier = Modifier.width(16.dp))

                        }

                        else -> {}
                    }
                }
            )
        },
        bottomBar = {
            MainNavigation(
                currentScreen = uiState.currentScreen,
                onScreenSelected = onScreenSelected
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = Color.White,
        ) {
            when (uiState.currentScreen) {
                AppScreen.Log -> LogScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    draft = uiState.logDraft,
                    onPeriodSelected = onPeriodSelected,
                    onSymptomToggled = onSymptomToggled,
                    onMoodSelected = onMoodSelected,
                    onNotesChanged = onNotesChanged,
                )

                AppScreen.Settings -> SettingsScreen(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                    draft = uiState.settingsDraft,
                    onCycleLengthChanged = onCycleLengthChanged,
                    onPeriodLengthChanged = onPeriodLengthChanged,
                )

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    when (uiState.currentScreen) {
                        AppScreen.Today -> TodayScreen(
                            uiState = uiState,
                        )

                        AppScreen.Calendar -> CalendarScreen(
                            visibleMonth = uiState.visibleMonth,
                            selectedDate = uiState.selectedDate,
                            logs = uiState.cycleData.logs.associateBy { it.date },
                            markers = uiState.calendarMarkers,
                            onPreviousMonth = onPreviousMonth,
                            onNextMonth = onNextMonth,
                            onSelectDate = onSelectDate
                        )


                        AppScreen.DayDetails -> DayDetailsScreen(
                            log = uiState.cycleData.logs.find { it.date == uiState.selectedDate },
                            marker = uiState.calendarMarkers[uiState.selectedDate] ?: CycleMarker(),
                            cycleDay = CycleCalculator.cycleDayForDate(
                                uiState.selectedDate,
                                uiState.cycleData
                            ),
                            date = uiState.selectedDate.format(fullDateFormatter)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppHeader(
    screen: AppScreen,
    titleOverride: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val title = when (screen) {
        AppScreen.Today -> "Today"
        AppScreen.Calendar -> "Calendar"
        AppScreen.Log -> "Log"
        AppScreen.Settings -> "Settings"
        AppScreen.DayDetails -> "Day details"
    }
    TopAppBarMMD(
        title = {
            Text(
                text = titleOverride ?: title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null)
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
        },
        actions = actions,
        showDivider = true
    )
}

@Composable
private fun MainNavigation(
    currentScreen: AppScreen,
    onScreenSelected: (MainScreen) -> Unit
) {
    val selectedMainScreen = when (currentScreen) {
        AppScreen.Today -> MainScreen.TODAY
        AppScreen.Calendar, AppScreen.DayDetails -> MainScreen.CALENDAR
        AppScreen.Log -> MainScreen.LOG
        AppScreen.Settings -> MainScreen.SETTINGS
    }

    val items = listOf(
        NavigationItem("Today", Icons.Outlined.Home, MainScreen.TODAY),
        NavigationItem("Calendar", Icons.Outlined.CalendarToday, MainScreen.CALENDAR),
        NavigationItem("Log", Icons.Outlined.Edit, MainScreen.LOG),
        NavigationItem("Settings", Icons.Outlined.Settings, MainScreen.SETTINGS)
    )

    NavigationBarMMD(modifier = Modifier.fillMaxWidth()) {
        items.forEach { item ->
            NavigationBarItemMMD(
                selected = selectedMainScreen == item.screen,
                onClick = { onScreenSelected(item.screen) },
                icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                label = { Text(text = item.label) },
            )
        }
    }
}

private data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val screen: MainScreen
)

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 420)
@Composable
private fun MainScreenPreview() {
    PureCycleTheme {
        AppContent(
            uiState = PreviewData.uiState,
            onScreenSelected = {},
            onPreviousMonth = {},
            onNextMonth = {},
            onSelectDate = {},
            onPeriodSelected = {},
            onSymptomToggled = {},
            onMoodSelected = {},
            onNotesChanged = {},
            onClearLog = {},
            onSaveLog = {},
            onCycleLengthChanged = {},
            onPeriodLengthChanged = {},
            onSaveSettings = {},
            onSnackbarShown = {},
            onEditDay = {},
            onBackToCalendar = {},
            onBackFromLog = {}
        )
    }
}

