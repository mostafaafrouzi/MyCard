package com.afrouzi.mycard.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("mycard_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val font = stringPreferencesKey("font")
        val generalDigits = stringPreferencesKey("general_digits")
        val cardDigits = stringPreferencesKey("card_digits")
        val pinEnabled = booleanPreferencesKey("pin_enabled")
        val biometricEnabled = booleanPreferencesKey("biometric_enabled")
        val autoLockMinutes = intPreferencesKey("auto_lock_minutes")
        val blockScreenshots = booleanPreferencesKey("block_screenshots")
        val expiryReminder = booleanPreferencesKey("exp_expiry_reminder")
        val groupByBank = booleanPreferencesKey("exp_group_by_bank")
        val compactList = booleanPreferencesKey("exp_compact_list")
        val hapticOnCopy = booleanPreferencesKey("exp_haptic_on_copy")
        val lockPromptShown = booleanPreferencesKey("lock_prompt_shown")
        val lockBannerDismissed = booleanPreferencesKey("lock_banner_dismissed")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.theme] ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM),
            font = runCatching { AppFont.valueOf(p[Keys.font] ?: AppFont.IRAN_YEKAN.name) }
                .getOrDefault(AppFont.IRAN_YEKAN),
            generalDigits = runCatching {
                DigitStyle.valueOf(p[Keys.generalDigits] ?: DigitStyle.PERSIAN.name)
            }.getOrDefault(DigitStyle.PERSIAN),
            cardNumberDigits = runCatching {
                DigitStyle.valueOf(p[Keys.cardDigits] ?: DigitStyle.ENGLISH.name)
            }.getOrDefault(DigitStyle.ENGLISH),
            pinEnabled = p[Keys.pinEnabled] ?: false,
            biometricEnabled = p[Keys.biometricEnabled] ?: false,
            autoLockMinutes = AutoLock.clamp(p[Keys.autoLockMinutes] ?: 0),
            blockScreenshots = p[Keys.blockScreenshots] ?: true,
            expiryReminderEnabled = p[Keys.expiryReminder] ?: false,
            groupByBankEnabled = p[Keys.groupByBank] ?: false,
            compactCardList = p[Keys.compactList] ?: false,
            hapticOnCopy = p[Keys.hapticOnCopy] ?: true,
            lockPromptShown = p[Keys.lockPromptShown] ?: false,
            lockBannerDismissed = p[Keys.lockBannerDismissed] ?: false,
        )
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.theme] = mode.name }
    }

    suspend fun setFont(font: AppFont) {
        context.dataStore.edit { it[Keys.font] = font.name }
    }

    suspend fun setGeneralDigits(style: DigitStyle) {
        context.dataStore.edit { it[Keys.generalDigits] = style.name }
    }

    suspend fun setCardDigits(style: DigitStyle) {
        context.dataStore.edit { it[Keys.cardDigits] = style.name }
    }

    suspend fun setPinEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.pinEnabled] = enabled }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.biometricEnabled] = enabled }
    }

    suspend fun setAutoLockMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.autoLockMinutes] = AutoLock.clamp(minutes) }
    }

    suspend fun setBlockScreenshots(enabled: Boolean) {
        context.dataStore.edit { it[Keys.blockScreenshots] = enabled }
    }

    suspend fun setExpiryReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.expiryReminder] = enabled }
    }

    suspend fun setGroupByBankEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.groupByBank] = enabled }
    }

    suspend fun setCompactCardList(enabled: Boolean) {
        context.dataStore.edit { it[Keys.compactList] = enabled }
    }

    suspend fun setHapticOnCopy(enabled: Boolean) {
        context.dataStore.edit { it[Keys.hapticOnCopy] = enabled }
    }

    suspend fun setLockPromptShown(shown: Boolean) {
        context.dataStore.edit { it[Keys.lockPromptShown] = shown }
    }

    suspend fun setLockBannerDismissed(dismissed: Boolean) {
        context.dataStore.edit { it[Keys.lockBannerDismissed] = dismissed }
    }
}
