package com.afrouzi.mycard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.afrouzi.mycard.data.prefs.AppSettings
import com.afrouzi.mycard.data.prefs.DigitStyle
import com.afrouzi.mycard.data.prefs.ThemeMode

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
val LocalUiFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Default }
val LocalLatinDigitFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Default }
val LocalCardNumberFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    background = Color(0xFFF4F6FA),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    outline = Color(0xFF94A3B8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF042F2E),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF422006),
    background = Color(0xFF0B1220),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1F2937),
    outline = Color(0xFF64748B),
)

@Composable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
}

@Composable
fun MyCardTheme(
    settings: AppSettings,
    content: @Composable () -> Unit,
) {
    val dark = settings.themeMode.isDark()
    val colors = if (dark) DarkColors else LightColors
    val uiFamily = uiFontFamily(settings.font, settings.generalDigits)
    val latinFamily = latinDigitFamily(settings.font)
    val cardFamily = cardNumberFamily(settings.font, settings.cardNumberDigits)
    CompositionLocalProvider(
        LocalAppSettings provides settings,
        LocalUiFontFamily provides uiFamily,
        LocalLatinDigitFamily provides latinFamily,
        LocalCardNumberFamily provides cardFamily,
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = appTypography(uiFamily),
            content = content,
        )
    }
}

fun DigitStyle.isPersian(): Boolean = this == DigitStyle.PERSIAN
