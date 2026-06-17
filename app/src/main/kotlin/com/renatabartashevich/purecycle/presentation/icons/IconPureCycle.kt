package com.renatabartashevich.purecycle.presentation.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val IconPureCycle: ImageVector by lazy(LazyThreadSafetyMode.NONE) {
    ImageVector.Builder(
        name = "IconPureCycle",
        defaultWidth = 42.dp,
        defaultHeight = 42.dp,
        viewportWidth = 42f,
        viewportHeight = 42f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21f, 3.36f)
            curveTo(21f, 3.36f, 31.92f, 22.68f, 31.92f, 28.56f)
            curveTo(31.92f, 31.456f, 30.77f, 34.234f, 28.722f, 36.282f)
            curveTo(26.674f, 38.33f, 23.896f, 39.48f, 21f, 39.48f)
            curveTo(18.104f, 39.48f, 15.326f, 38.33f, 13.278f, 36.282f)
            curveTo(11.231f, 34.234f, 10.08f, 31.456f, 10.08f, 28.56f)
            curveTo(10.08f, 22.68f, 21f, 3.36f, 21f, 3.36f)
            close()
        }
    }.build()
}

