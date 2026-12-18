package com.example.seriestrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF4354A4), onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E4FF), secondary = Color(0xFF625B83),
    tertiary = Color(0xFF8A4F69), background = Color(0xFFF7F7FC),
    surface = Color(0xFFF7F7FC), surfaceVariant = Color(0xFFE5E6F1)
)
private val Dark = darkColorScheme(
    primary = Color(0xFFBDC5FF), onPrimary = Color(0xFF15255F),
    primaryContainer = Color(0xFF303F87), secondary = Color(0xFFCBC3ED),
    tertiary = Color(0xFFFFB0CE), background = Color(0xFF11121B),
    surface = Color(0xFF11121B), surfaceVariant = Color(0xFF444653)
)
@Composable fun SeriesTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
