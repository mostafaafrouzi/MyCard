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
    /** Minutes to wait after leaving the app before lock. 0 means lock immediately. */
    val autoLockMinutes: Int = 0,
    /** When true, screenshots and recents-screen previews are blocked. */
    val blockScreenshots: Boolean = true,
    val expiryReminderEnabled: Boolean = false,
    val groupByBankEnabled: Boolean = false,
    val compactCardList: Boolean = false,
    val hapticOnCopy: Boolean = true,
    /** One-time sheet offering app lock, shown after the user saves their first card. */
    val lockPromptShown: Boolean = false,
    /** Banner above the card list, kept until the user enables a lock or closes it. */
    val lockBannerDismissed: Boolean = false,
)

object AutoLock {
    val PRESETS = listOf(0, 1, 5, 10, 15, 30)
    const val CUSTOM_MIN = 1
    const val CUSTOM_MAX = 60

    fun clamp(minutes: Int): Int = when {
        minutes <= 0 -> 0
        else -> minutes.coerceIn(CUSTOM_MIN, CUSTOM_MAX)
    }

    fun isPreset(minutes: Int): Boolean = minutes in PRESETS

    fun labelFa(minutes: Int): String = when (minutes) {
        0 -> "فوری"
        1 -> "۱ دقیقه"
        5 -> "۵ دقیقه"
        10 -> "۱۰ دقیقه"
        15 -> "۱۵ دقیقه"
        30 -> "۳۰ دقیقه"
        else -> "$minutes دقیقه"
    }
}
