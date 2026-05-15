package com.jeevabindu.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object JeevaBinduColors {
    val SurgicalWhite = Color(0xFFFAFAFA)
    val CobaltBlue = Color(0xFF2563EB)
    val LightCobalt = Color(0xFFE3F2FD)
    val SlateGrey = Color(0xFF475569)
    val BorderGrey = Color(0xFF64748B)
    val EmergencyRed = Color(0xFFEF4444)
    val ReadyGreen = Color(0xFF22C55E)
    val IneligibleGrey = Color(0xFF9CA3AF)
    val WarningAmber = Color(0xFFF59E0B)
    val BloodTypeBackground = Color(0xFFFEE2E2)
    val BloodTypeText = Color(0xFF991B1B)
}

private val AppColorScheme: ColorScheme = lightColorScheme(
    primary = JeevaBinduColors.CobaltBlue,
    secondary = JeevaBinduColors.ReadyGreen,
    tertiary = JeevaBinduColors.WarningAmber,
    error = JeevaBinduColors.EmergencyRed,
    background = JeevaBinduColors.SurgicalWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = JeevaBinduColors.SlateGrey,
    onSurface = JeevaBinduColors.SlateGrey
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = JeevaBinduColors.SlateGrey
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = JeevaBinduColors.SlateGrey
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = JeevaBinduColors.SlateGrey
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.sp,
        color = Color.White
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = JeevaBinduColors.SlateGrey
    )
)

@Composable
fun JeevaBinduTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}
