package com.example.seriestrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(primary = Color(0xFF485CA9), secondary = Color(0xFF685A8B), tertiary = Color(0xFF85516C))
private val Dark = darkColorScheme(primary = Color(0xFFBBC3FF), secondary = Color(0xFFD1BFEF), tertiary = Color(0xFFF9B0D1))
@Composable fun SeriesTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
