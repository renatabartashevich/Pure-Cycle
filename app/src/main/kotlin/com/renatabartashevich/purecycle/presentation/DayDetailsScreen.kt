@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.domain.model.PeriodFlow
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme

@Composable
internal fun DayDetailsScreen(
    log: DayLog?,
    date: String,
    marker: CycleMarker,
    cycleDay: Int?,
) {
    Column(
        modifier = Modifier.padding(top = 16.dp)
    ) {

        Text(
            text = date,
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            Text(
                text = (cycleDay?.let { "Cycle day $it" } ?: "Cycle day unavailable").uppercase(),
                style = MaterialTheme.typography.labelLarge
            )
            if (marker.isFertileWindow) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "•",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Fertile window".uppercase(),
                    style = MaterialTheme.typography.labelLarge
                )
            }

        }

        if (log?.periodFlow != null) {
            Spacer(modifier = Modifier.height(16.dp))
            PeriodBlock(log)
        }
        if (log?.symptoms != null) {
            Spacer(modifier = Modifier.height(16.dp))
            StatusBlock(
                title = "Symptoms",
                value = log.symptoms.joinToString { it.label }.ifBlank { "None" }
            )
        }
        if (log?.mood != null) {
            Spacer(modifier = Modifier.height(16.dp))
            StatusBlock(
                title = "Mood",
                value = log.mood.label
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        StatusBlock(
            title = "Ovulation",
            value = if (marker.isOvulationDay) "Predicted" else "No",
            withDivider = !log?.notes.isNullOrBlank()
        )
        if (!log?.notes.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            StatusBlock(
                title = "Notes",
                value = log.notes,
                withDivider = false
            )
        }
    }
}

@Composable
private fun PeriodBlock(log: DayLog) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val value = when (log.periodFlow) {
            PeriodFlow.NONE -> 0
            PeriodFlow.LIGHT -> 1
            PeriodFlow.MEDIUM -> 2
            PeriodFlow.HEAVY -> 3
        }
        Text(
            text = "Period",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(4) { idx ->
                PeriodFlowSegment(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp),
                    selected = idx < value
                )
                if (idx < 3) {
                    Spacer(modifier = Modifier.width(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(18.dp))
            Text(
                text = log.periodFlow.label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        DashedHorizontalDivider(modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun PeriodFlowSegment(
    modifier: Modifier = Modifier,
    selected: Boolean,
) {
    val shape = RoundedCornerShape(percent = 50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) Color.Black else Color.White)
            .border(
                width = 1.dp,
                color = Color.Black,
                shape = shape
            )
    )
}

@Composable
private fun StatusBlock(title: String, value: String, withDivider: Boolean = true) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Normal
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))
        if (withDivider) {
            DashedHorizontalDivider(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun DayDetailsScreenPreview() {
    PureCycleTheme {
        DayDetailsScreen(
            log = PreviewData.sampleLogs.last(),
            marker = PreviewData.overview.markers[PreviewData.today] ?: CycleMarker(),
            cycleDay = PreviewData.overview.cycleDay,
            date = PreviewData.today.format(fullDateFormatter)
        )
    }
}


