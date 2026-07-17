package com.studycentre.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Indigo40,
    secondary = Teal40,
    tertiary = Amber40,
    background = BackgroundLight
)

private val DarkColors = darkColorScheme(
    primary = Indigo80,
    secondary = Teal40,
    tertiary = Amber40
)

@Composable
fun StudyCentreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
