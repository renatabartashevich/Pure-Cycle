@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.radio_button.RadioButtonMMD
import com.renatabartashevich.purecycle.domain.model.MoodLevel
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.domain.model.Symptom
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun LogScreen(
    modifier: Modifier = Modifier,
    draft: DayLogDraft,
    onPeriodSelected: (PeriodFlow) -> Unit,
    onSymptomToggled: (Symptom) -> Unit,
    onMoodSelected: (MoodLevel) -> Unit,
    onNotesChanged: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val notesItemIndex = 3

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            SelectionGroup(
                title = "Period",
                options = PeriodFlow.entries.map { flow ->
                    LogSelectableOption(
                        label = flow.label,
                        selected = draft.periodFlow == flow,
                        onClick = { onPeriodSelected(flow) }
                    )
                }
            )
            DashedHorizontalDivider(modifier = Modifier.fillMaxWidth().padding(top = 20.dp))
        }

        item {
            ChecklistSection(
                options = Symptom.entries.map { symptom ->
                    LogChecklistOption(
                        label = symptom.label,
                        checked = symptom in draft.symptoms,
                        onCheckedChange = { onSymptomToggled(symptom) }
                    )
                }
            )

            DashedHorizontalDivider(modifier = Modifier.fillMaxWidth().padding(top = 20.dp))
        }

        item {
            SelectionGroup(
                title = "Mood",
                options = MoodLevel.entries.map { mood ->
                    LogSelectableOption(
                        label = mood.label,
                        selected = draft.mood == mood,
                        onClick = { onMoodSelected(mood) }
                    )
                }
            )
            DashedHorizontalDivider(modifier = Modifier.fillMaxWidth().padding(top = 20.dp))
        }

        item {
            Column(
                modifier = Modifier.imePadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedTextField(
                    value = draft.notes,
                    onValueChange = onNotesChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                scope.launch {
                                    listState.animateScrollToItem(notesItemIndex)
                                    delay(250)
                                    listState.animateScrollToItem(notesItemIndex)
                                }
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    minLines = 4,
                    placeholder = { Text("Optional notes") },
                    colors = monochromeTextFieldColors()
                )
            }
        }
    }
}

@Composable
private fun SelectionGroup(
    title: String,
    options: List<LogSelectableOption>
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEach { option ->
                RadioFlowOption(
                    label = option.label,
                    selected = option.selected,
                    onClick = option.onClick,
                )
            }

        }
    }
}

@Composable
private fun RadioFlowOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RadioButtonMMD(
            selected = selected,
            onClick = null,
        )
        Text(text = label)
    }
}

@Composable
private fun ChecklistSection(
    options: List<LogChecklistOption>
) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "Symptoms",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                NavigationButton(
                    label = option.label,
                    selected = option.checked,
                    onClick = { option.onCheckedChange() },
                )
            }
        }
    }
}

private data class LogSelectableOption(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit
)

private data class LogChecklistOption(
    val label: String,
    val checked: Boolean,
    val onCheckedChange: () -> Unit
)

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun LogScreenPreview() {
    PureCycleTheme {
        LogScreen(
            modifier = Modifier,
            draft = PreviewData.uiState.logDraft,
            onPeriodSelected = {},
            onSymptomToggled = {},
            onMoodSelected = {},
            onNotesChanged = {},
        )
    }
}


