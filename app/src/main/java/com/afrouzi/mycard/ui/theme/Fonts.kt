package com.afrouzi.mycard.ui.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import com.afrouzi.mycard.R
import com.afrouzi.mycard.data.prefs.AppFont
import com.afrouzi.mycard.data.prefs.DigitStyle

/**
 * IRANYekanX / IRANSansX Eco include Regular (400) and Bold (700) only.
 * Extra named weights are mapped to those two files so Compose never
 * synthesizes a fake outline (the usual cause of ugly Persian type).
 *
 * FaNum files remap ASCII 0-9 to Persian glyphs; stored data stays ASCII.
 */
private fun ecoFamily(regular: Int, bold: Int): FontFamily = FontFamily(
    Font(regular, FontWeight.Thin),
    Font(regular, FontWeight.ExtraLight),
    Font(regular, FontWeight.Light),
    Font(regular, FontWeight.Normal),
    Font(regular, FontWeight.Medium),
    Font(bold, FontWeight.SemiBold),
    Font(bold, FontWeight.Bold),
    Font(bold, FontWeight.ExtraBold),
    Font(bold, FontWeight.Black),
)

private val YekanX = ecoFamily(R.font.iran_yekan_x_regular, R.font.iran_yekan_x_bold)
private val YekanXFaNum = ecoFamily(R.font.iran_yekan_x_fanum_regular, R.font.iran_yekan_x_fanum_bold)
private val SansX = ecoFamily(R.font.iran_sans_x_regular, R.font.iran_sans_x_bold)
private val SansXFaNum = ecoFamily(R.font.iran_sans_x_fanum_regular, R.font.iran_sans_x_fanum_bold)

fun latinDigitFamily(font: AppFont): FontFamily = when (font) {
    AppFont.IRAN_YEKAN -> YekanX
    AppFont.IRAN_SANS -> SansX
}

fun uiFontFamily(font: AppFont, digits: DigitStyle): FontFamily = when (font) {
    AppFont.IRAN_YEKAN -> if (digits == DigitStyle.PERSIAN) YekanXFaNum else YekanX
    AppFont.IRAN_SANS -> if (digits == DigitStyle.PERSIAN) SansXFaNum else SansX
}

fun cardNumberFamily(font: AppFont, digits: DigitStyle): FontFamily =
    uiFontFamily(font, digits)

private val PersianLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

@Suppress("DEPRECATION")
private val NoFontPadding = PlatformTextStyle(includeFontPadding = false)

private fun TextStyle.withAppFont(family: FontFamily, weight: FontWeight): TextStyle = copy(
    fontFamily = family,
    fontWeight = weight,
    letterSpacing = 0.sp,
    platformStyle = NoFontPadding,
    lineHeightStyle = PersianLineHeight,
)

fun appTypography(family: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 34.sp,
            lineHeight = 44.sp,
        ),
        displayMedium = base.displayMedium.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 28.sp,
            lineHeight = 36.sp,
        ),
        displaySmall = base.displaySmall.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 24.sp,
            lineHeight = 32.sp,
        ),
        headlineLarge = base.headlineLarge.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 26.sp,
            lineHeight = 34.sp,
        ),
        headlineMedium = base.headlineMedium.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 22.sp,
            lineHeight = 30.sp,
        ),
        headlineSmall = base.headlineSmall.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 20.sp,
            lineHeight = 28.sp,
        ),
        titleLarge = base.titleLarge.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 18.sp,
            lineHeight = 26.sp,
        ),
        titleMedium = base.titleMedium.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 16.sp,
            lineHeight = 24.sp,
        ),
        titleSmall = base.titleSmall.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = base.bodyLarge.withAppFont(family, FontWeight.Normal).copy(
            fontSize = 16.sp,
            lineHeight = 28.sp,
        ),
        bodyMedium = base.bodyMedium.withAppFont(family, FontWeight.Normal).copy(
            fontSize = 15.sp,
            lineHeight = 26.sp,
        ),
        bodySmall = base.bodySmall.withAppFont(family, FontWeight.Normal).copy(
            fontSize = 13.sp,
            lineHeight = 22.sp,
        ),
        labelLarge = base.labelLarge.withAppFont(family, FontWeight.Bold).copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        labelMedium = base.labelMedium.withAppFont(family, FontWeight.Normal).copy(
            fontSize = 12.sp,
            lineHeight = 18.sp,
        ),
        labelSmall = base.labelSmall.withAppFont(family, FontWeight.Normal).copy(
            fontSize = 11.sp,
            lineHeight = 16.sp,
        ),
    )
}

fun AppFont.displayNameFa(): String = when (this) {
    AppFont.IRAN_YEKAN -> "ایران‌یکان X"
    AppFont.IRAN_SANS -> "ایران‌سنس X"
}

fun AppFont.displayHintFa(): String = when (this) {
    AppFont.IRAN_YEKAN -> "هندسی و کمینه‌گرا؛ مناسب عنوان و رابط کاربری"
    AppFont.IRAN_SANS -> "خوانا و رسمی؛ مناسب متن‌های طولانی‌تر"
}
