package com.afrouzi.mycard.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.afrouzi.mycard.MyCardApp
import com.afrouzi.mycard.R
import com.afrouzi.mycard.data.bank.IranianBanks
import com.afrouzi.mycard.data.model.CardOwnerType
import com.afrouzi.mycard.experimental.ExperimentalFeatures
import com.afrouzi.mycard.ui.MainActivity
import kotlinx.coroutines.flow.first

class ExpiryCheckWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!ExperimentalFeatures.UI_ENABLED) return Result.success()
        val app = MyCardApp.from(applicationContext)
        val settings = app.settings.settings.first()
        if (!settings.expiryReminderEnabled) {
            cancelNotifications(applicationContext)
            return Result.success()
        }
        if (!canNotify(applicationContext)) return Result.success()

        val due = app.cards.getAll()
            .filter { it.ownerType == CardOwnerType.MINE }
            .mapNotNull { card ->
                val months = ExpiryDates.monthsUntilExpiry(card) ?: return@mapNotNull null
                if (months <= 1) card to months else null
            }

        if (due.isEmpty()) {
            cancelNotifications(applicationContext)
            return Result.success()
        }

        ensureChannel(applicationContext)
        val nm = NotificationManagerCompat.from(applicationContext)
        val open = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val lines = due.map { (card, months) ->
            val bank = IranianBanks.findById(card.bankId).nameFa
            val last4 = ExpiryDates.last4(card)
            val whenText = when {
                months < 0 -> "منقضی شده"
                months == 0 -> "این ماه"
                else -> "ماه بعد"
            }
            "$bank •••• $last4 — $whenText"
        }

        val title = if (due.size == 1) {
            "یادآوری انقضای کارت"
        } else {
            "یادآوری انقضای ${due.size} کارت"
        }
        val text = lines.first()
        val builder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_card)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.InboxStyle().also { style ->
                style.setSummaryText("بدون نمایش شماره کامل یا CVV2")
                lines.forEach(style::addLine)
            })
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setSilent(false)

        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                applicationContext,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            nm.notify(NOTIFICATION_ID, builder.build())
        }
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "card_expiry"
        const val NOTIFICATION_ID = 4101

        fun canNotify(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < 33) return true
            return ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "یادآوری انقضای کارت",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "اعلان محلی برای کارت‌هایی که این ماه یا ماه بعد منقضی می‌شوند"
            }
            nm.createNotificationChannel(channel)
        }

        fun cancelNotifications(context: Context) {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
    }
}
