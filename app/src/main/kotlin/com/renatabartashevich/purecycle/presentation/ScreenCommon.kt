@file:SuppressLint("NewApi")

package com.renatabartashevich.purecycle.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.chips.FilterChipMMD
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val fullDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH)
internal val shortDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
internal val monthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH)

@Composable
internal fun NavigationButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChipMMD(
        modifier = modifier,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Black else FontWeight.Medium
            )
        },
        leadingIcon = {
            if (selected) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = null)
            }
        },
        onClick = onClick,
        selected = selected,
    )
}


@Composable
internal fun monochromeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedBorderColor = Color.Black,
    unfocusedBorderColor = Color.Black,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    cursorColor = Color.Black,
    focusedLabelColor = Color.Black,
    unfocusedLabelColor = Color.Black,
    focusedPlaceholderColor = Color.Black,
    unfocusedPlaceholderColor = Color.Black,
    focusedSuffixColor = Color.Black,
    unfocusedSuffixColor = Color.Black
)

@Composable
fun DashedHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    strokeWidth: Dp = 1.dp,
    dashWidth: Dp = 2.dp,
    gapWidth: Dp = 2.dp,
) {
    Canvas(
        modifier = modifier
            .height(strokeWidth),
    ) {
        val dashPathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(dashWidth.toPx(), gapWidth.toPx()),
            phase = 0f,
        )

        val startX = 0f
        val startY = size.height / 2
        val endX = size.width
        val endY = size.height / 2

        drawLine(
            color = color,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = strokeWidth.toPx(),
            pathEffect = dashPathEffect,
        )
    }
}

