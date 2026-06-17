@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.renatabartashevich.purecycle.domain.model.CycleMarker
import com.renatabartashevich.purecycle.domain.model.DayLog
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val calendarWeekDayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

private enum class CalendarMarkerStyle {
    PERIOD,
    PREDICTED,
    OVULATION,
    FERTILE
}

private val calendarMarkerShape = RoundedCornerShape(6.dp)

@Composable
internal fun CalendarScreen(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    logs: Map<LocalDate, DayLog>,
    markers: Map<LocalDate, CycleMarker>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    val today = LocalDate.now()

    Column(modifier = Modifier.padding(top = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous month"
                )
            }
            Text(
                text = visibleMonth.format(monthFormatter),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onNextMonth) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next month"
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            calendarWeekDayLetters.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        monthCells(visibleMonth).chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        DayCell(
                            date = date,
                            isToday = date == today,
                            isSelected = date == selectedDate,
                            log = logs[date],
                            marker = markers[date] ?: CycleMarker(),
                            onClick = { onSelectDate(date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDividerMMD(thickness = 1.dp)
        Legend()
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    log: DayLog?,
    marker: CycleMarker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dayMarkers = buildList {
        if (marker.isActualPeriodDay) add(CalendarMarkerStyle.PERIOD)
        if (marker.isPredictedPeriodDay) add(CalendarMarkerStyle.PREDICTED)
        if (marker.isOvulationDay) add(CalendarMarkerStyle.OVULATION)
        if (marker.isFertileWindow) add(CalendarMarkerStyle.FERTILE)
    }
    val primaryStyle = dayMarkers.firstOrNull()

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        val frameModifier = if (isToday) {
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(1.dp)
                .border(2.dp, Color.Black, calendarMarkerShape)
                .padding(4.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(5.dp)
        }

        Column(
            modifier = frameModifier.clickable(onClick = onClick),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CalendarDayTile(
                day = date.dayOfMonth.toString(),
                style = primaryStyle,
                emphasized = isToday || isSelected,
                modifier = Modifier.fillMaxWidth()
            )

            if (!log?.notes.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(Color.Black)
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun CalendarDayTile(
    day: String,
    style: CalendarMarkerStyle?,
    emphasized: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        val tileModifier = Modifier
            .matchParentSize()
            .clip(calendarMarkerShape)

        if (style == null) {
            Box(
                modifier = tileModifier.background(Color.White)
            )
        } else {
            MarkerSwatch(
                style = style,
                modifier = tileModifier
            )
        }

        DayNumberText(
            day = day,
            emphasized = emphasized,
            inverted = style == CalendarMarkerStyle.PERIOD
        )
    }
}

@Composable
private fun DayNumberText(
    day: String,
    emphasized: Boolean,
    inverted: Boolean
) {
    val strokeWidth = with(LocalDensity.current) { 4.dp.toPx() }
    val textStyle = MaterialTheme.typography.titleMedium
    val fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Medium

    Box(contentAlignment = Alignment.Center) {
        Text(
            text = day,
            style = textStyle.copy(
                drawStyle = Stroke(width = strokeWidth)
            ),
            fontWeight = fontWeight,
            color = if (inverted) Color.Black else Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            text = day,
            style = textStyle,
            fontWeight = fontWeight,
            color = if (inverted) Color.White else Color.Black,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Legend() {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
//        Text(
//            text = "Legend",
//            style = MaterialTheme.typography.titleMedium,
//            fontWeight = FontWeight.SemiBold
//        )

        Spacer(modifier = Modifier.height(4.dp))
        listOf(
            CalendarMarkerStyle.PERIOD to "Period",
            CalendarMarkerStyle.PREDICTED to "Predicted",
            CalendarMarkerStyle.OVULATION to "Ovulation",
            CalendarMarkerStyle.FERTILE to "Fertile"
        ).chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                rowItems.forEach { (style, label) ->
                    LegendItem(
                        style = style,
                        label = label,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LegendItem(
    style: CalendarMarkerStyle,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MarkerSwatch(
            style = style,
            modifier = Modifier
                .size(18.dp)
                .clip(calendarMarkerShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MarkerSwatch(
    style: CalendarMarkerStyle,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(Color.White)
    ) {
        when (style) {
            CalendarMarkerStyle.PERIOD -> {
                drawRect(color = Color.Black)
            }

            CalendarMarkerStyle.PREDICTED -> {
                val spacing = (size.width - 3) / 5f
                var x = 1.5f
                while (x <= size.width) {
                    drawLine(
                        color = Color.Black,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Square
                    )
                    x += spacing
                }
            }

            CalendarMarkerStyle.OVULATION -> {
                val strokeWidth = 1.dp.toPx()
                val radius = (size.minDimension - (2 * strokeWidth)) / 2f
                drawCircle(
                    color = Color.Black,
                    radius = radius,
                    style = Stroke(width = strokeWidth)
                )
            }

            CalendarMarkerStyle.FERTILE -> {
                val spacing = size.width / 2.8f
                var startX = -size.height
                while (startX <= size.width) {
                    drawLine(
                        color = Color.Black,
                        start = Offset(startX, size.height),
                        end = Offset(startX + size.height, 0f),
                        strokeWidth = 1.dp.toPx(),
                        cap = StrokeCap.Square
                    )
                    startX += spacing
                }
            }
        }
    }
}

internal fun monthCells(month: YearMonth): List<LocalDate?> {
    val firstDay = month.atDay(1)
    val leadingEmptyDays = firstDay.dayOfWeek.toCalendarOffset()
    val cells = mutableListOf<LocalDate?>()
    repeat(leadingEmptyDays) { cells += null }
    for (day in 1..month.lengthOfMonth()) {
        cells += month.atDay(day)
    }
    while (cells.size % 7 != 0) {
        cells += null
    }
    return cells
}

private fun DayOfWeek.toCalendarOffset(): Int = when (this) {
    DayOfWeek.MONDAY -> 0
    DayOfWeek.TUESDAY -> 1
    DayOfWeek.WEDNESDAY -> 2
    DayOfWeek.THURSDAY -> 3
    DayOfWeek.FRIDAY -> 4
    DayOfWeek.SATURDAY -> 5
    DayOfWeek.SUNDAY -> 6
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF, widthDp = 420)
@Composable
private fun CalendarScreenPreview() {
    PureCycleTheme {
        CalendarScreen(
            visibleMonth = PreviewData.uiState.visibleMonth,
            selectedDate = PreviewData.uiState.selectedDate,
            logs = PreviewData.cycleData.logs.associateBy { it.date },
            markers = PreviewData.overview.markers,
            onPreviousMonth = {},
            onNextMonth = {},
            onSelectDate = {}
        )
    }
}


