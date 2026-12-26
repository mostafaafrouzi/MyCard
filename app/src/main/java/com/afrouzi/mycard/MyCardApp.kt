package com.afrouzi.mycard

import android.app.Application
import android.content.Context
import android.util.Log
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyCardApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var cards: CardRepository
        private set
    lateinit var settings: SettingsRepository
        private set
    lateinit var security: SecurityStore
        private set

    enum class Startup { Opening, Ready, Failed }

    private val _startup = MutableStateFlow(Startup.Opening)

    /** [cards], [database] and [security] may only be used once this is [Startup.Ready]. */
    val startup: StateFlow<Startup> = _startup.asStateFlow()

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        instance = this
        settings = SettingsRepository(this)
        openStorage()
    }

    /** Opens the encrypted storage. A broken key or database is reported instead of crashing on every launch. */
    fun openStorage() {
        _startup.value = Startup.Opening
        try {
            security = SecurityStore(this)
            database = DatabaseFactory.create(this, security)
            cards = CardRepository(database.cardDao())
        } catch (e: Exception) {
            Log.e(TAG, "Could not open the secure storage", e)
            _startup.value = Startup.Failed
            return
        }
        appScope.launch {
            try {
                // Room opens lazily, so open now while a failure can still be shown to the user.
                withContext(Dispatchers.IO) { database.openHelper.writableDatabase }
            } catch (e: Exception) {
                Log.e(TAG, "Could not open the database", e)
                runCatching { database.close() }
                _startup.value = Startup.Failed
                return@launch
            }
            _startup.value = Startup.Ready
            cards.repairBankIdsFromBins()
            val current = settings.settings.first()
            applyTheme(current.themeMode)
            if (current.expiryReminderEnabled && ExperimentalFeatures.UI_ENABLED) {
                ExpiryReminderScheduler.schedule(this@MyCardApp)
            }
        }
    }

    /** Erases the unreadable cards and the lock, then starts with empty storage. Only on the user's request. */
    suspend fun eraseStorageAndReopen() {
        withContext(Dispatchers.IO) {
            deleteDatabase(DatabaseFactory.ENCRYPTED_NAME)
            SecurityStore.erase(this@MyCardApp)
        }
        // The PIN is gone with the storage, so a lock left on could never be opened.
        settings.setPinEnabled(false)
        settings.setBiometricEnabled(false)
        openStorage()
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
        private const val TAG = "MyCardApp"

        lateinit var instance: MyCardApp
            private set

        fun from(context: Context): MyCardApp = context.applicationContext as MyCardApp
    }
}
