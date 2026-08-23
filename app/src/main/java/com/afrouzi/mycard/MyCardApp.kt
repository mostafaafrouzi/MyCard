package com.afrouzi.mycard

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.afrouzi.mycard.data.CardRepository
import com.afrouzi.mycard.data.db.AppDatabase
import com.afrouzi.mycard.data.db.DatabaseFactory
import com.afrouzi.mycard.data.prefs.SettingsRepository
import com.afrouzi.mycard.data.prefs.ThemeMode
import com.afrouzi.mycard.experimental.ExperimentalFeatures
import com.afrouzi.mycard.reminders.ExpiryReminderScheduler
import com.afrouzi.mycard.security.SecurityStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MyCardApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var cards: CardRepository
        private set
    lateinit var settings: SettingsRepository
        private set
    lateinit var security: SecurityStore
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        instance = this
        security = SecurityStore(this)
        database = DatabaseFactory.create(this, security)
        cards = CardRepository(database.cardDao())
        settings = SettingsRepository(this)
        appScope.launch {
            cards.repairBankIdsFromBins()
            val current = settings.settings.first()
            applyTheme(current.themeMode)
            if (current.expiryReminderEnabled && ExperimentalFeatures.UI_ENABLED) {
                ExpiryReminderScheduler.schedule(this@MyCardApp)
            }
        }
    }

    fun applyTheme(mode: ThemeMode) {
        AppCompatDelegate.setDefaultNightMode(
            when (mode) {
                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            },
        )
    }

    companion object {
        lateinit var instance: MyCardApp
            private set

        fun from(context: Context): MyCardApp = context.applicationContext as MyCardApp
    }
}
