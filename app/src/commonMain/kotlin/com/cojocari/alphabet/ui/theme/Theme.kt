package com.cojocari.alphabet.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Cream = Color(0xFFF6EBD9) // felt linen
val Ink = Color(0xFF4A3226) // warm felt ink brown
val Sunny = Color(0xFFFFB703)

private val Colors = lightColorScheme(
    primary = Color(0xFFE4572E), // felt coral
    secondary = Sunny,
    tertiary = Color(0xFF7B4B94), // felt grape
    background = Cream,
    surface = Color(0xFFFFFBF2), // felt cream
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun AlphabetTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
