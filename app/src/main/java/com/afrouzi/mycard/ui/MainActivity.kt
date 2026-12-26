package com.afrouzi.mycard.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.os.SystemClock
import android.os.VibratorManager
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.PersistableBundle
import android.os.Build
import android.view.Window
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Box
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.appcompat.app.AppCompatDelegate
import com.afrouzi.mycard.MyCardApp
import com.afrouzi.mycard.data.backup.BackupException
import com.afrouzi.mycard.data.backup.BackupManager
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.data.prefs.AppFont
import com.afrouzi.mycard.data.prefs.AppSettings
import com.afrouzi.mycard.data.prefs.DigitStyle
import com.afrouzi.mycard.data.prefs.ThemeMode
import com.afrouzi.mycard.security.AutoLockGate
import com.afrouzi.mycard.security.SecurityStore
import com.afrouzi.mycard.ui.about.AboutScreen
import com.afrouzi.mycard.ui.cards.CardFormDraft
import com.afrouzi.mycard.ui.cards.CardFormScreen
import com.afrouzi.mycard.ui.cards.CardsListScreen
import com.afrouzi.mycard.ui.components.InstagramBottomBar
import com.afrouzi.mycard.ui.components.LockSuggestionSheetContent
import com.afrouzi.mycard.ui.components.MainTab
import com.afrouzi.mycard.ui.lock.LockScreen
import com.afrouzi.mycard.ui.lock.PinSetupDialogContent
import com.afrouzi.mycard.ui.lock.lockoutMessage
import com.afrouzi.mycard.ui.settings.SettingsScreen
import com.afrouzi.mycard.ui.startup.StartupErrorScreen
import com.afrouzi.mycard.ui.theme.MyCardTheme
import com.afrouzi.mycard.ui.theme.isDark
import com.afrouzi.mycard.util.ShareFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa"))
        enableEdgeToEdge()
        applyScreenshotBlock(window, enabled = true)
        val app = MyCardApp.from(this)
        setContent {
            when (app.startup.collectAsState().value) {
                MyCardApp.Startup.Opening -> Unit
                MyCardApp.Startup.Ready -> MyCardAppRoot(app = app, activity = this)
                MyCardApp.Startup.Failed -> MyCardTheme(settings = AppSettings()) {
                    StartupErrorScreen(
                        onRetry = { app.openStorage() },
                        onErase = { lifecycleScope.launch { app.eraseStorageAndReopen() } },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyCardAppRoot(app: MyCardApp, activity: MainActivity) {
    val settings by app.settings.settings.collectAsState(
        initial = AppSettings(),
    )
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var tab by remember { mutableStateOf(MainTab.MyCards) }
    var formType by remember { mutableStateOf<CardOwnerType?>(null) }
    var formCard by remember { mutableStateOf<BankCard?>(null) }
    var formDraft by remember { mutableStateOf(CardFormDraft()) }
    val formSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var settingsReady by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(false) }
    val lockGate = remember { AutoLockGate(SystemClock::elapsedRealtime) }
    lockGate.autoLockMinutes = settings.autoLockMinutes
    val pinEnabledNow by rememberUpdatedState(settings.pinEnabled)
    var checkingPin by remember { mutableStateOf(false) }
    var lockoutSeconds by remember { mutableIntStateOf(0) }
    var lockError by remember { mutableStateOf<String?>(null) }
    var showPinSetup by remember { mutableStateOf(false) }
    var pinSetupChange by remember { mutableStateOf(false) }
    var pinSetupError by remember { mutableStateOf<String?>(null) }
    var pendingDisablePin by remember { mutableStateOf(false) }
    var disablePinInput by remember { mutableStateOf("") }
    var disablePinError by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<BankCard?>(null) }
    var backupPasswordDialog by remember { mutableStateOf(false) }
    var restoreConfirmDialog by remember { mutableStateOf(false) }
    var restorePasswordDialog by remember { mutableStateOf(false) }
    var pendingRestoreBytes by remember { mutableStateOf<ByteArray?>(null) }
    var backupPassword by remember { mutableStateOf("") }
    var backupPasswordRepeat by remember { mutableStateOf("") }
    var backupPasswordVisible by remember { mutableStateOf(false) }
    var restorePassword by remember { mutableStateOf("") }
    var restorePasswordVisible by remember { mutableStateOf(false) }
    var showLockSuggestion by remember { mutableStateOf(false) }
    var offerBiometricAfterPin by remember { mutableStateOf(false) }
    var showBiometricOffer by remember { mutableStateOf(false) }
    val lockSuggestionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        val s = app.settings.settings.first()
        unlocked = !s.pinEnabled
        settingsReady = true
    }

    LaunchedEffect(settings.pinEnabled) {
        if (!settingsReady) return@LaunchedEffect
        if (!settings.pinEnabled) {
            unlocked = true
        }
    }

    LaunchedEffect(settings.blockScreenshots) {
        applyScreenshotBlock(activity.window, settings.blockScreenshots)
    }

    // The activity handles theme changes itself, so the system bar icons must be updated here.
    val dark = settings.themeMode.isDark()
    LaunchedEffect(dark) {
        val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val mustLock = when (event) {
                Lifecycle.Event.ON_STOP -> lockGate.onStop()
                Lifecycle.Event.ON_START -> lockGate.onStart()
                Lifecycle.Event.ON_RESUME -> {
                    lockGate.onResume()
                    false
                }
                else -> false
            }
            if (mustLock && pinEnabledNow) {
                unlocked = false
                lockError = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val myCards by app.cards.observe(CardOwnerType.MINE).collectAsState(initial = emptyList())
    val otherCards by app.cards.observe(CardOwnerType.OTHERS).collectAsState(initial = emptyList())

    val biometricAvailable = remember {
        BiometricManager.from(activity).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK,
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        scope.launch {
            if (granted) {
                app.settings.setExpiryReminderEnabled(true)
                com.afrouzi.mycard.reminders.ExpiryReminderScheduler.schedule(activity)
                snackbar.showSnackbar("یادآوری انقضا فعال شد")
            } else {
                app.settings.setExpiryReminderEnabled(false)
                snackbar.showSnackbar("برای یادآوری انقضا، اجازه اعلان را در تنظیمات سیستم بدهید")
            }
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        val password = backupPassword
        backupPassword = ""
        backupPasswordRepeat = ""
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val message = try {
                val cards = app.cards.getAll()
                val currentSettings = app.settings.settings.first()
                withContext(Dispatchers.IO) {
                    val bytes = BackupManager.export(cards, currentSettings, password)
                    // "wt" truncates: leftovers of a longer file being replaced would corrupt the backup.
                    val output = activity.contentResolver.openOutputStream(uri, "wt")
                        ?: throw IOException("The provider returned no stream")
                    output.use { it.write(bytes) }
                }
                "بکاپ رمزگذاری‌شده ذخیره شد"
            } catch (e: BackupException) {
                e.message
            } catch (e: Exception) {
                "بکاپ ذخیره نشد. دوباره تلاش کنید یا محل دیگری را انتخاب کنید"
            }
            snackbar.showSnackbar(message)
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) {
                    activity.contentResolver.openInputStream(uri)?.use { BackupManager.read(it) }
                        ?: throw IOException("The provider returned no stream")
                }
                when {
                    !BackupManager.isMyCardFile(bytes) ->
                        snackbar.showSnackbar("این فایل متعلق به کارت من نیست")
                    !BackupManager.isPasswordProtected(bytes) ->
                        snackbar.showSnackbar("این فایل رمز ندارد و قابل بازگردانی نیست")
                    else -> {
                        pendingRestoreBytes = bytes
                        restorePasswordDialog = true
                    }
                }
            } catch (e: Exception) {
                snackbar.showSnackbar("فایل خوانده نشد. دوباره تلاش کنید")
            }
        }
    }

    fun vibrateCopy() {
        try {
            val effect = VibrationEffect.createOneShot(28, 80)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                activity.getSystemService(VibratorManager::class.java)
                    ?.defaultVibrator
                    ?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val v = activity.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(effect)
            }
        } catch (_: Exception) {
        }
    }

    fun copy(value: String, label: String) {
        val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        cm.setPrimaryClip(clip)
        Toast.makeText(activity, "$label کپی شد", Toast.LENGTH_SHORT).show()
        if (com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED && settings.hapticOnCopy) {
            vibrateCopy()
        }
    }

    fun vibrateError() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = activity.getSystemService(VibratorManager::class.java)
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE),
                )
            } else {
                @Suppress("DEPRECATION")
                val v = activity.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(60)
                }
            }
        } catch (_: Exception) {
        }
    }

    /** Checks a PIN off the main thread; [onWrong] gets the message to show. */
    fun checkPin(pin: String, onCorrect: suspend () -> Unit, onWrong: (String) -> Unit) {
        if (checkingPin) return
        // Too short to be a PIN, so it should not use up an attempt.
        if (pin.length < 4) return onWrong("پین نادرست است")
        checkingPin = true
        scope.launch {
            val result = try {
                withContext(Dispatchers.Default) { app.security.tryPin(pin) }
            } finally {
                checkingPin = false
            }
            when (result) {
                SecurityStore.PinResult.Correct -> onCorrect()
                SecurityStore.PinResult.Wrong -> {
                    vibrateError()
                    onWrong("پین نادرست است")
                }
                is SecurityStore.PinResult.LockedOut -> {
                    vibrateError()
                    onWrong(lockoutMessage(secondsCeil(result.remainingMs)))
                }
            }
        }
    }

    fun startLockSetup() {
        showLockSuggestion = false
        pinSetupChange = false
        pinSetupError = null
        offerBiometricAfterPin = true
        showPinSetup = true
    }

    /** Opens another app, which the phone may not have. */
    fun leaveTo(missingAppMessage: String, open: () -> Unit) {
        try {
            open()
            lockGate.expectExternalTrip()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(activity, missingAppMessage, Toast.LENGTH_LONG).show()
        }
    }

    fun openExternalUrl(url: String) = leaveTo("مرورگری برای باز کردن این نشانی پیدا نشد") {
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun share(card: BankCard) = leaveTo("برنامه‌ای برای اشتراک‌گذاری پیدا نشد") {
        val text = ShareFormatter.build(card)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        activity.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
    }

    fun showBiometric() {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    app.security.clearPinFailures()
                    unlocked = true
                    lockError = null
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    lockError = errString.toString()
                }
            },
        )
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("ورود به کارت من")
                .setSubtitle("اثر انگشت یا زیست‌سنجی دستگاه")
                .setNegativeButtonText("استفاده از پین")
                .build(),
        )
    }

    MyCardTheme(settings = settings) {
        if (!settingsReady) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@MyCardTheme
        }

        BackHandler(enabled = formType != null) {
            formType = null
            formCard = null
            formDraft = CardFormDraft()
        }

        if (settings.pinEnabled && !unlocked) {
            LaunchedEffect(checkingPin) {
                if (checkingPin) return@LaunchedEffect
                do {
                    lockoutSeconds = secondsCeil(app.security.lockoutRemainingMs())
                    // The countdown replaces the error; don't bring the stale one back afterwards.
                    if (lockoutSeconds > 0) lockError = null
                    delay(500)
                } while (lockoutSeconds > 0)
            }
            LockScreen(
                biometricEnabled = settings.biometricEnabled && biometricAvailable,
                error = lockError,
                pinLength = remember { app.security.pinLength() },
                lockoutSeconds = lockoutSeconds,
                checking = checkingPin,
                onSubmitPin = { pin ->
                    lockError = null
                    checkPin(
                        pin = pin,
                        onCorrect = {
                            // The app may have been left while the PIN was being checked.
                            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                                unlocked = true
                            }
                        },
                        onWrong = { lockError = it },
                    )
                },
                onBiometric = { showBiometric() },
            )
            LaunchedEffect(Unit) {
                if (settings.biometricEnabled && biometricAvailable) {
                    // Locking happens while stopped, and the prompt refuses to open until resumed.
                    lifecycleOwner.lifecycle.withResumed { showBiometric() }
                }
            }
            return@MyCardTheme
        }

        val showLockBanner = !settings.pinEnabled &&
            !settings.lockBannerDismissed &&
            (myCards.isNotEmpty() || otherCards.isNotEmpty())

        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                InstagramBottomBar(
                    selected = tab,
                    onSelect = { tab = it },
                    onAdd = {
                        val type = when (tab) {
                            MainTab.Others -> CardOwnerType.OTHERS
                            else -> CardOwnerType.MINE
                        }
                        if (tab == MainTab.Settings || tab == MainTab.About) {
                            tab = MainTab.MyCards
                        }
                        formCard = null
                        formDraft = CardFormDraft()
                        formType = type
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                when (tab) {

                        MainTab.MyCards -> CardsListScreen(
                            title = "کارت‌های من",
                            emptyText = "هنوز کارتی ثبت نشده",
                            cards = myCards,
                            onAdd = {
                                formCard = null
                                formDraft = CardFormDraft()
                                formType = CardOwnerType.MINE
                            },
                            onCopy = { v, l -> copy(v, l) },
                            onShare = { share(it) },
                            onEdit = {
                                formCard = it
                                formDraft = CardFormDraft.from(it)
                                formType = CardOwnerType.MINE
                            },
                            onDelete = { pendingDelete = it },
                            onReorder = { ordered ->
                                scope.launch { app.cards.reorder(ordered.map { it.id }) }
                            },
                            compact = com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED &&
                                settings.compactCardList,
                            groupByBank = com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED &&
                                settings.groupByBankEnabled,
                            showLockBanner = showLockBanner,
                            onEnableLock = { startLockSetup() },
                            onDismissLockBanner = {
                                scope.launch { app.settings.setLockBannerDismissed(true) }
                            },
                        )

                        MainTab.Others -> CardsListScreen(
                            title = "کارت‌های دیگران",
                            emptyText = "هنوز کارت دیگری ثبت نشده",
                            cards = otherCards,
                            onAdd = {
                                formCard = null
                                formDraft = CardFormDraft()
                                formType = CardOwnerType.OTHERS
                            },
                            onCopy = { v, l -> copy(v, l) },
                            onShare = { share(it) },
                            onEdit = {
                                formCard = it
                                formDraft = CardFormDraft.from(it)
                                formType = CardOwnerType.OTHERS
                            },
                            onDelete = { pendingDelete = it },
                            onReorder = { ordered ->
                                scope.launch { app.cards.reorder(ordered.map { it.id }) }
                            },
                            compact = com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED &&
                                settings.compactCardList,
                            groupByBank = com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED &&
                                settings.groupByBankEnabled,
                            showLockBanner = showLockBanner,
                            onEnableLock = { startLockSetup() },
                            onDismissLockBanner = {
                                scope.launch { app.settings.setLockBannerDismissed(true) }
                            },
                        )

                        MainTab.Settings -> SettingsScreen(
                            settings = settings,
                            biometricAvailable = biometricAvailable,
                            onTheme = {
                                scope.launch {
                                    app.settings.setTheme(it)
                                    app.applyTheme(it)
                                }
                            },
                            onFont = { scope.launch { app.settings.setFont(it) } },
                            onGeneralDigits = { scope.launch { app.settings.setGeneralDigits(it) } },
                            onCardDigits = { scope.launch { app.settings.setCardDigits(it) } },
                            onTogglePin = { enabled ->
                                if (enabled) {
                                    if (!app.security.hasPin()) {
                                        pinSetupChange = false
                                        showPinSetup = true
                                    } else {
                                        scope.launch { app.settings.setPinEnabled(true) }
                                    }
                                } else {
                                    disablePinInput = ""
                                    disablePinError = null
                                    pendingDisablePin = true
                                }
                            },
                            onChangePin = {
                                pinSetupChange = true
                                showPinSetup = true
                            },
                            onToggleBiometric = { enabled ->
                                scope.launch { app.settings.setBiometricEnabled(enabled) }
                            },
                            onAutoLockMinutes = { minutes ->
                                scope.launch { app.settings.setAutoLockMinutes(minutes) }
                            },
                            onToggleBlockScreenshots = { enabled ->
                                scope.launch { app.settings.setBlockScreenshots(enabled) }
                            },
                            onToggleExpiryReminder = { enabled ->
                                if (enabled) {
                                    if (com.afrouzi.mycard.reminders.ExpiryCheckWorker.canNotify(activity)) {
                                        scope.launch {
                                            app.settings.setExpiryReminderEnabled(true)
                                            com.afrouzi.mycard.reminders.ExpiryReminderScheduler.schedule(activity)
                                            snackbar.showSnackbar("یادآوری انقضا فعال شد")
                                        }
                                    } else if (Build.VERSION.SDK_INT >= 33) {
                                        notifPermissionLauncher.launch(
                                            android.Manifest.permission.POST_NOTIFICATIONS,
                                        )
                                    } else {
                                        scope.launch {
                                            app.settings.setExpiryReminderEnabled(true)
                                            com.afrouzi.mycard.reminders.ExpiryReminderScheduler.schedule(activity)
                                        }
                                    }
                                } else {
                                    scope.launch {
                                        app.settings.setExpiryReminderEnabled(false)
                                        com.afrouzi.mycard.reminders.ExpiryReminderScheduler.cancel(activity)
                                    }
                                }
                            },
                            onToggleGroupByBank = { enabled ->
                                scope.launch { app.settings.setGroupByBankEnabled(enabled) }
                            },
                            onToggleCompactList = { enabled ->
                                scope.launch { app.settings.setCompactCardList(enabled) }
                            },
                            onToggleHapticOnCopy = { enabled ->
                                scope.launch { app.settings.setHapticOnCopy(enabled) }
                            },
                            onBackup = { backupPasswordDialog = true },
                            onRestore = {
                                restoreConfirmDialog = true
                            },
                        )

                        MainTab.About -> AboutScreen(onOpenUrl = { openExternalUrl(it) })
                }
            }
        }


        formType?.let { type ->
            ModalBottomSheet(
                onDismissRequest = {
                    formType = null
                    formCard = null
                    formDraft = CardFormDraft()
                },
                sheetState = formSheetState,
            ) {
                CardFormScreen(
                    ownerType = type,
                    draft = formDraft,
                    onDraftChange = { formDraft = it },
                    onCancel = {
                        formType = null
                        formCard = null
                        formDraft = CardFormDraft()
                    },
                    onSave = { card, onError ->
                        scope.launch {
                            val result = try {
                                app.cards.save(card)
                            } catch (e: SQLiteException) {
                                Result.failure(IllegalStateException("کارت ذخیره نشد. دوباره تلاش کنید"))
                            }
                            if (result.isSuccess) {
                                formType = null
                                formCard = null
                                formDraft = CardFormDraft()
                                tab = if (card.ownerType == CardOwnerType.MINE) MainTab.MyCards else MainTab.Others
                                if (!settings.pinEnabled && !settings.lockPromptShown) {
                                    app.settings.setLockPromptShown(true)
                                    showLockSuggestion = true
                                } else {
                                    snackbar.showSnackbar("ذخیره شد")
                                }
                            } else {
                                onError(result.exceptionOrNull()?.message ?: "خطا")
                            }
                        }
                    },
                )
            }
        }

        if (showLockSuggestion) {
            ModalBottomSheet(
                onDismissRequest = { showLockSuggestion = false },
                sheetState = lockSuggestionSheetState,
            ) {
                LockSuggestionSheetContent(
                    onEnable = { startLockSetup() },
                    onLater = { showLockSuggestion = false },
                )
            }
        }

        if (showBiometricOffer) {
            AlertDialog(
                onDismissRequest = { showBiometricOffer = false },
                title = { Text("ورود با اثر انگشت") },
                text = {
                    Text("می‌خواهی به‌جای وارد کردن پین، با اثر انگشت وارد شوی؟ پین همچنان به‌عنوان راه دوم فعال می‌ماند.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        showBiometricOffer = false
                        scope.launch {
                            app.settings.setBiometricEnabled(true)
                            snackbar.showSnackbar("ورود با اثر انگشت فعال شد")
                        }
                    }) { Text("فعال‌سازی") }
                },
                dismissButton = {
                    TextButton(onClick = { showBiometricOffer = false }) { Text("نه، فقط پین") }
                },
            )
        }

        pendingDelete?.let { card ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = { Text("حذف کارت") },
                text = { Text("آیا مایل به حذف این کارت هستید؟") },
                confirmButton = {
                    TextButton(onClick = {
                        scope.launch {
                            app.cards.delete(card)
                            pendingDelete = null
                            snackbar.showSnackbar("کارت حذف شد")
                        }
                    }) { Text("بله") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) { Text("خیر") }
                },
            )
        }

        if (showPinSetup) {
            Dialog(
                onDismissRequest = {
                    showPinSetup = false
                    offerBiometricAfterPin = false
                },
            ) {
                Surface(shape = MaterialTheme.shapes.large, tonalElevation = 6.dp) {
                PinSetupDialogContent(
                    isChange = pinSetupChange,
                    error = pinSetupError,
                    onCancel = {
                        showPinSetup = false
                        pinSetupError = null
                        offerBiometricAfterPin = false
                    },
                    onConfirm = { current, newPin ->
                        suspend fun saveNewPin() {
                            withContext(Dispatchers.Default) { app.security.setPin(newPin) }
                            val offerBiometric = offerBiometricAfterPin &&
                                biometricAvailable &&
                                !settings.biometricEnabled
                            offerBiometricAfterPin = false
                            app.settings.setPinEnabled(true)
                            showPinSetup = false
                            pinSetupError = null
                            if (offerBiometric) {
                                showBiometricOffer = true
                            } else {
                                snackbar.showSnackbar("پین ذخیره شد")
                            }
                        }
                        if (pinSetupChange) {
                            checkPin(
                                pin = current.orEmpty(),
                                onCorrect = { saveNewPin() },
                                onWrong = { pinSetupError = it },
                            )
                        } else {
                            scope.launch { saveNewPin() }
                        }
                    },
                )
                }

            }
        }

        if (backupPasswordDialog) {
            val tooShort = backupPassword.length < BackupManager.MIN_PASSWORD_LENGTH
            val mismatch = backupPasswordRepeat.isNotEmpty() && backupPassword != backupPasswordRepeat
            val canContinue = !tooShort && backupPassword == backupPasswordRepeat

            fun closeBackupDialog() {
                backupPasswordDialog = false
                backupPassword = ""
                backupPasswordRepeat = ""
                backupPasswordVisible = false
            }

            AlertDialog(
                onDismissRequest = { closeBackupDialog() },
                title = { Text("رمز فایل پشتیبان") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "فایل پشتیبان شامل شماره کارت‌ها و CVV2 است، پس حتماً با رمز ساخته می‌شود.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        PasswordField(
                            value = backupPassword,
                            onValueChange = { backupPassword = it },
                            label = "رمز (حداقل ${BackupManager.MIN_PASSWORD_LENGTH} نویسه)",
                            visible = backupPasswordVisible,
                            onToggleVisible = { backupPasswordVisible = !backupPasswordVisible },
                        )
                        PasswordField(
                            value = backupPasswordRepeat,
                            onValueChange = { backupPasswordRepeat = it },
                            label = "تکرار رمز",
                            visible = backupPasswordVisible,
                            onToggleVisible = { backupPasswordVisible = !backupPasswordVisible },
                            isError = mismatch,
                        )
                        if (mismatch) {
                            Text(
                                "تکرار رمز مطابقت ندارد",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text(
                            "این رمز را جایی امن نگه دارید. اگر فراموش شود، هیچ راهی برای باز کردن فایل وجود ندارد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = canContinue,
                        onClick = {
                            backupPasswordDialog = false
                            backupPasswordVisible = false
                            val name = "mycard-backup-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}.mycard"
                            leaveTo(NO_FILE_PICKER) { createBackupLauncher.launch(name) }
                        },
                    ) { Text("ادامه") }
                },
                dismissButton = {
                    TextButton(onClick = { closeBackupDialog() }) { Text("انصراف") }
                },
            )
        }


        if (pendingDisablePin) {
            AlertDialog(
                onDismissRequest = { pendingDisablePin = false },
                title = { Text("غیرفعال‌سازی پین") },
                text = {
                    Column {
                        Text("برای خاموش کردن قفل، پین فعلی را وارد کنید.")
                        androidx.compose.material3.OutlinedTextField(
                            value = disablePinInput,
                            onValueChange = { disablePinInput = com.afrouzi.mycard.util.CardFormat.onlyDigits(it).take(8) },
                            label = { Text("پین") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        disablePinError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        checkPin(
                            pin = disablePinInput,
                            onCorrect = {
                                app.settings.setPinEnabled(false)
                                app.settings.setBiometricEnabled(false)
                                app.security.clearPin()
                                pendingDisablePin = false
                                disablePinInput = ""
                                unlocked = true
                                snackbar.showSnackbar("قفل پین غیرفعال شد")
                            },
                            onWrong = { disablePinError = it },
                        )
                    }) { Text("تأیید") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDisablePin = false }) { Text("انصراف") }
                },
            )
        }

        if (restoreConfirmDialog) {
            AlertDialog(
                onDismissRequest = { restoreConfirmDialog = false },
                title = { Text("بازگردانی بکاپ") },
                text = { Text("همه کارت‌های فعلی حذف و با محتوای فایل جایگزین می‌شوند. ادامه می‌دهید؟") },
                confirmButton = {
                    TextButton(onClick = {
                        restoreConfirmDialog = false
                        leaveTo(NO_FILE_PICKER) {
                            openBackupLauncher.launch(arrayOf("*/*", "application/octet-stream"))
                        }
                    }) { Text("ادامه") }
                },
                dismissButton = {
                    TextButton(onClick = { restoreConfirmDialog = false }) { Text("انصراف") }
                },
            )
        }

        if (restorePasswordDialog) {
            fun closeRestoreDialog() {
                restorePasswordDialog = false
                pendingRestoreBytes = null
                restorePassword = ""
                restorePasswordVisible = false
            }

            AlertDialog(
                onDismissRequest = { closeRestoreDialog() },
                title = { Text("رمز فایل پشتیبان") },
                text = {
                    PasswordField(
                        value = restorePassword,
                        onValueChange = { restorePassword = it },
                        label = "رمز فایل",
                        visible = restorePasswordVisible,
                        onToggleVisible = { restorePasswordVisible = !restorePasswordVisible },
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = restorePassword.isNotBlank(),
                        onClick = {
                            val bytes = pendingRestoreBytes
                            val password = restorePassword
                            closeRestoreDialog()
                            if (bytes != null) {
                                scope.launch {
                                    try {
                                        restoreBackup(app, bytes, password, snackbar)
                                    } catch (e: BackupException) {
                                        snackbar.showSnackbar(e.message)
                                    } catch (e: Exception) {
                                        snackbar.showSnackbar("بازگردانی انجام نشد")
                                    }
                                }
                            }
                        },
                    ) { Text("بازگردانی") }
                },
                dismissButton = {
                    TextButton(onClick = { closeRestoreDialog() }) { Text("انصراف") }
                },
            )
        }
    }
}

private const val NO_FILE_PICKER = "برنامه‌ای برای انتخاب فایل روی گوشی پیدا نشد"

private fun secondsCeil(ms: Long): Int = ((ms + 999) / 1000).toInt()

private suspend fun restoreBackup(
    app: MyCardApp,
    bytes: ByteArray,
    password: String,
    snackbar: SnackbarHostState,
) {
    val payload = withContext(Dispatchers.IO) { BackupManager.import(bytes, password) }
    withContext(Dispatchers.IO) { app.cards.replaceAll(payload.cards) }
    app.settings.setTheme(payload.settings.themeMode)
    app.settings.setFont(payload.settings.font)
    app.settings.setGeneralDigits(payload.settings.generalDigits)
    app.settings.setCardDigits(payload.settings.cardNumberDigits)
    app.settings.setExpiryReminderEnabled(payload.settings.expiryReminderEnabled)
    app.settings.setGroupByBankEnabled(payload.settings.groupByBankEnabled)
    app.settings.setCompactCardList(payload.settings.compactCardList)
    app.settings.setHapticOnCopy(payload.settings.hapticOnCopy)
    app.settings.setBlockScreenshots(payload.settings.blockScreenshots)
    app.settings.setAutoLockMinutes(payload.settings.autoLockMinutes)
    app.applyTheme(payload.settings.themeMode)
    if (payload.settings.expiryReminderEnabled &&
        com.afrouzi.mycard.experimental.ExperimentalFeatures.UI_ENABLED
    ) {
        com.afrouzi.mycard.reminders.ExpiryReminderScheduler.schedule(app)
    } else {
        com.afrouzi.mycard.reminders.ExpiryReminderScheduler.cancel(app)
    }
    snackbar.showSnackbar("بازگردانی انجام شد")
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "پنهان کردن رمز" else "نمایش رمز",
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun applyScreenshotBlock(window: Window, enabled: Boolean) {
    if (enabled) {
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE,
        )
    } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}
