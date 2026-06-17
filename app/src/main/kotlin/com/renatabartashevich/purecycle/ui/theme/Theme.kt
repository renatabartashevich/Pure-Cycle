package com.renatabartashevich.purecycle.ui.theme

import androidx.compose.runtime.Composable
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.eInkColorScheme


@Composable
fun PureCycleTheme(
    content: @Composable () -> Unit
) {
    ThemeMMD(
        colorScheme = eInkColorScheme,
        typography = Typography,
        content = content
    )
}

