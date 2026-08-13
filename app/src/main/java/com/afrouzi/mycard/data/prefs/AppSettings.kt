package com.afrouzi.mycard.data.prefs

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class AppFont { IRAN_YEKAN, IRAN_SANS }
enum class DigitStyle { PERSIAN, ENGLISH }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val font: AppFont = AppFont.IRAN_YEKAN,
    val generalDigits: DigitStyle = DigitStyle.PERSIAN,
    val cardNumberDigits: DigitStyle = DigitStyle.ENGLISH,
    val pinEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val expiryReminderEnabled: Boolean = false,
    val groupByBankEnabled: Boolean = false,
    val compactCardList: Boolean = false,
    val hapticOnCopy: Boolean = true,
    /** One-time sheet offering app lock, shown after the user saves their first card. */
    val lockPromptShown: Boolean = false,
    /** Banner above the card list, kept until the user enables a lock or closes it. */
    val lockBannerDismissed: Boolean = false,
)
