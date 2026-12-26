package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.local.LedgerDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.ReminderConfigEntity
import com.example.data.model.RoastIntensity
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

object ReminderScheduler {
    const val CHANNEL_ID = "ledger_reminders"
    private const val WORK_NAME = "ledger_periodic_reminder"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }

    fun syncSchedule(context: Context, config: ReminderConfigEntity) {
        val wm = WorkManager.getInstance(context)
        if (!config.enabled) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        ensureNotificationChannel(context)
        val intervalDays = config.frequencyDays.coerceAtLeast(1).toLong()
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, config.hour.coerceIn(0, 23))
            set(Calendar.MINUTE, config.minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val initialDelayMs = (next.timeInMillis - now.timeInMillis).coerceAtLeast(TimeUnit.MINUTES.toMillis(15))

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(intervalDays, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun isInQuietHours(hour: Int, quietStart: Int, quietEnd: Int): Boolean {
        return if (quietStart == quietEnd) {
            false
        } else if (quietStart < quietEnd) {
            hour in quietStart until quietEnd
        } else {
            hour >= quietStart || hour < quietEnd
        }
    }
}

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = LedgerDatabase.getInstance(applicationContext)
        val config = db.ledgerDao().getReminderConfigOnce() ?: return Result.success()
        if (!config.enabled) return Result.success()

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (ReminderScheduler.isInQuietHours(hour, config.quietStartHour, config.quietEndHour)) {
            return Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val settings = PreferencesManager(applicationContext).settingsFlow.first()
        val (title, body) = when {
            settings.discreetMode -> "Focus Ledger" to "Time for a quick check-in whenever you have a moment."
            settings.roastIntensity == RoastIntensity.GENTLE -> "Quick check-in?" to "Your ledger is open whenever you'd like to log today—no pressure."
            settings.roastIntensity == RoastIntensity.UNHINGED -> "The eyes are watching" to "Not a threat, just a gentle theatrical nudge to seal today's check-in."
            else -> "Ledger check-in" to "Back when you're ready. Even a 10-second log beats ghosting your own charts."
        }

        ReminderScheduler.ensureNotificationChannel(applicationContext)
        val launchIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            1001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.notify(1001, notification)
        return Result.success()
    }
}
