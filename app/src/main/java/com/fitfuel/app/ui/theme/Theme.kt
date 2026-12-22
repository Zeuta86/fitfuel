package com.fitfuel.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B0F14)
val SurfaceDark = Color(0xFF141B24)
val SurfaceElevated = Color(0xFF1C2633)
val BorderDark = Color(0xFF273244)

val AccentLime = Color(0xFFA3E635)
val AccentLimeDim = Color(0xFF2A3B12)
val AccentProtein = Color(0xFF38BDF8)
val AccentCarbs = Color(0xFFF59E0B)
val AccentFat = Color(0xFFFB7185)
val DangerRed = Color(0xFFEF4444)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

private val FitFuelColorScheme = darkColorScheme(
    primary = AccentLime,
    onPrimary = Color(0xFF0F172A),
    secondary = AccentProtein,
    onSecondary = Color(0xFF0F172A),
    tertiary = AccentCarbs,
    onTertiary = Color(0xFF0F172A),
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderDark,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun FitFuelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitFuelColorScheme,
        content = content
    )
}
