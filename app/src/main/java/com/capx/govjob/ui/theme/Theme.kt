package com.capx.govjob.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val NeoColorScheme = lightColorScheme(
    primary = NeoInk,
    onPrimary = NeoWhite,
    secondary = NeoYellow,
    onSecondary = NeoInk,
    background = NeoCream,
    onBackground = NeoInk,
    surface = NeoWhite,
    onSurface = NeoInk,
    error = NeoRed,
    onError = NeoWhite
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeoColorScheme,
        typography = Typography,
        content = content
    )
}
