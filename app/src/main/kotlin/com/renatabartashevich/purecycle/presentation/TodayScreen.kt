@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.renatabartashevich.purecycle.presentation.icons.IconPureCycle
import com.renatabartashevich.purecycle.ui.theme.PureCycleTheme
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun TodayScreen(
    uiState: PureCycleUiState,
) {
    val today = LocalDate.now()
    val cycleLength = uiState.cycleData.settings.averageCycleLength.coerceAtLeast(15)
    val nextPeriodText = uiState.overview.nextPeriodStart?.format(shortDateFormatter) ?: "—"
    val daysUntil = uiState.overview.nextPeriodStart
        ?.let { ChronoUnit.DAYS.between(today, it).coerceAtLeast(0) }
        ?: -1

    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        CycleGauge(
            cycleDay = uiState.overview.cycleDay,
            cycleLength = cycleLength,
            isInFertileWindow = uiState.overview.isInFertileWindow,
            isPeriodDay = uiState.overview.markers[today].let {
                it != null && (it.isActualPeriodDay || it.isPredictedPeriodDay)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )
        DashedHorizontalDivider(modifier = Modifier.fillMaxWidth(), strokeWidth = 1.dp)

        Spacer(modifier = Modifier.height(28.dp))

        Metrics(
            nextPeriod = nextPeriodText,
            daysUntil = daysUntil,
            averageCycle = "${cycleLength}d avg"
        )
    }
}

@Composable
private fun CycleGauge(
    cycleDay: Int?,
    cycleLength: Int,
    isInFertileWindow: Boolean,
    isPeriodDay: Boolean,
    modifier: Modifier = Modifier
) {
    val safeCycleLength = cycleLength.coerceAtLeast(15)
    val clampedCycleDay = cycleDay?.coerceIn(1, safeCycleLength)
    val startAngle = 130f
    val sweepAngle = 280f
    val endAngle = startAngle + sweepAngle
    val progressSweep = if (clampedCycleDay == null) {
        0f
    } else {
        sweepAngle * (clampedCycleDay - 1).toFloat() / (safeCycleLength - 1).coerceAtLeast(1)
    }
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.bodyMedium
    val horizontalInsetPx = with(density) { 4.dp.toPx() }
    val startLabel = "Day 1"
    val endLabel = "Day $safeCycleLength"
    val startLabelLayout = textMeasurer.measure(
        text = startLabel,
        style = labelStyle
    )
    BoxWithConstraints(
        modifier = modifier.aspectRatio(1.3f),
        contentAlignment = Alignment.Center
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val radius = minOf(widthPx, heightPx) / 2f
        val centerX = widthPx / 2f

        fun labelOffset(angleDegrees: Float, labelWidth: Int): IntOffset {
            val angleRadians = Math.toRadians(angleDegrees.toDouble())
            val anchorX = centerX + cos(angleRadians).toFloat() * radius
            val rawX = anchorX - (labelWidth / 2f)
            val clampedX = rawX.coerceIn(
                horizontalInsetPx,
                (widthPx - labelWidth - horizontalInsetPx).coerceAtLeast(horizontalInsetPx)
            )
            return IntOffset(clampedX.roundToInt(), 0)
        }

        Canvas(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = 8.dp)
        ) {
            val trackInnerWidth = with(density) { 2.dp.toPx() }
            val progressStrokeWidth = with(density) { 6.dp.toPx() }
            val radius = size.minDimension / 2f
            val arcTopLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2, radius * 2)

            drawArc(
                color = Color.Black,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = trackInnerWidth, cap = StrokeCap.Round)
            )

            if (clampedCycleDay != null) {
                val startAngleRadians = Math.toRadians(startAngle.toDouble())
                val startDotRadius = progressStrokeWidth * 0.45f
                val startDotCenter = Offset(
                    x = (center.x + cos(startAngleRadians) * radius).toFloat(),
                    y = (center.y + sin(startAngleRadians) * radius).toFloat()
                )

                drawCircle(
                    color = Color.Black,
                    radius = startDotRadius,
                    center = startDotCenter
                )
            }

            if (clampedCycleDay != null) {
                drawArc(
                    color = Color.Black,
                    startAngle = startAngle,
                    sweepAngle = progressSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = progressStrokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Text(
            text = startLabel,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset {
                    labelOffset(
                        angleDegrees = startAngle,
                        labelWidth = 2 * startLabelLayout.size.width,
                    )
                },
            style = labelStyle,
            fontWeight = FontWeight.Normal
        )

        Text(
            text = endLabel,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset {
                    labelOffset(
                        angleDegrees = endAngle,
                        labelWidth = 0,
                    )
                },
            style = labelStyle,
            fontWeight = FontWeight.Normal,
        )
        if (isPeriodDay) {
            Icon(
                imageVector = IconPureCycle,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = clampedCycleDay?.toString() ?: "–",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cycle day",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = if (isInFertileWindow) "Fertile window" else "",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun Metrics(
    nextPeriod: String,
    daysUntil: Long,
    averageCycle: String
) {
    val daysUntilText = when {
        daysUntil < 0 -> "—"
        daysUntil == 0L -> "today"
        daysUntil == 1L -> "tomorrow"
        else -> "in $daysUntil days"
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = "Next period",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = nextPeriod,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                text = daysUntilText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "•",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = averageCycle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }
    }
}



@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun TodayScreenPreview() {
    PureCycleTheme {
        TodayScreen(
            uiState = PreviewData.uiState,
        )
    }
}

