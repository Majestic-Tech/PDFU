package com.pdfu.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepBlack = Color(0xFF121212)
val NeonGreen = Color(0xFF00FF00)
val DarkGray = Color(0xFF1E1E1E)

private val DarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    secondary = NeonGreen,
    tertiary = NeonGreen,
    background = DeepBlack,
    surface = DarkGray,
    onPrimary = DeepBlack,
    onSecondary = DeepBlack,
    onTertiary = DeepBlack,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun PDFuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
