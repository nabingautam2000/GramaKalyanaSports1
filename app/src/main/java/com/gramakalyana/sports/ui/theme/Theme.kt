package com.gramakalyana.sports.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ─── Color Palette (High Contrast – readable in bright outdoor sunlight) ─────

val ScoreGreen = Color(0xFF00E676)        // Live scores
val ScoreYellow = Color(0xFFFFD600)       // Highlights / Man of Match
val ScoreRed = Color(0xFFFF1744)          // Team 2 / alerts
val ScoreBlue = Color(0xFF2979FF)         // Team 1
val DarkBackground = Color(0xFF0A0A0A)    // Main bg
val SurfaceDark = Color(0xFF1A1A2E)       // Card bg
val SurfaceVariant = Color(0xFF16213E)    // Secondary card
val OnSurface = Color(0xFFFFFFFF)         // Text
val OnSurfaceVariant = Color(0xFFB0B0B0)  // Secondary text
val LivePulse = Color(0xFFFF4444)         // LIVE badge

private val DarkColorScheme = darkColorScheme(
    primary = ScoreGreen,
    onPrimary = Color.Black,
    secondary = ScoreYellow,
    onSecondary = Color.Black,
    tertiary = ScoreBlue,
    background = DarkBackground,
    surface = SurfaceDark,
    onBackground = OnSurface,
    onSurface = OnSurface,
    error = ScoreRed,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
)

@Composable
fun GramaKalyanaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography(
            displayLarge = TextStyle(
                fontWeight = FontWeight.Black,
                fontSize = 72.sp,
                color = OnSurface,
                letterSpacing = (-2).sp
            ),
            displayMedium = TextStyle(
                fontWeight = FontWeight.Black,
                fontSize = 48.sp,
                color = OnSurface
            ),
            headlineLarge = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = OnSurface
            ),
            headlineMedium = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = OnSurface
            ),
            titleLarge = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = OnSurface
            ),
            bodyLarge = TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = OnSurface
            ),
            bodyMedium = TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = OnSurfaceVariant
            ),
            labelLarge = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        ),
        content = content
    )
}
