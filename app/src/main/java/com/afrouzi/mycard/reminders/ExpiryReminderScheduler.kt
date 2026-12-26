package com.afrouzi.mycard.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ExpiryReminderScheduler {
    private const val UNIQUE = "mycard-expiry-check"

    fun schedule(context: Context) {
        val wm = WorkManager.getInstance(context.applicationContext)
        val periodic = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(1, TimeUnit.DAYS)
            .build()
        wm.enqueueUniquePeriodicWork(UNIQUE, ExistingPeriodicWorkPolicy.UPDATE, periodic)
        wm.enqueue(OneTimeWorkRequestBuilder<ExpiryCheckWorker>().build())
    }

    fun cancel(context: Context) {
        val wm = WorkManager.getInstance(context.applicationContext)
        wm.cancelUniqueWork(UNIQUE)
        ExpiryCheckWorker.cancelNotifications(context)
        // Turning reminders back on should tell the user where things stand.
        ExpiryNotices.Store(context).save(emptySet())
    }
}
