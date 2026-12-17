package com.enzatech.habitos.work

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.enzatech.habitos.MainActivity
import com.enzatech.habitos.R
import com.enzatech.habitos.notifications.Channels

/**
 * Weekly Sunday 18:00 local-time WorkManager job posting a calm reset prompt.
 */
class WeeklyResetWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        if (!hasNotificationPermission(applicationContext)) return Result.success()
        Channels.ensureCreated(applicationContext)

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_OPEN_WEEKLY_RESET, true)
            putExtra(MainActivity.EXTRA_NOTIFICATION_ID, WEEKLY_RESET_NOTIFICATION_ID)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            WEEKLY_RESET_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(applicationContext, Channels.CHANNEL_SUMMARY)
            .setSmallIcon(R.drawable.ic_stat_habitos)
            .setContentTitle(applicationContext.getString(R.string.weekly_reset_notif_title))
            .setContentText(applicationContext.getString(R.string.weekly_reset_notif_body))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        applicationContext.getSystemService(NotificationManager::class.java)
            ?.notify(WEEKLY_RESET_NOTIFICATION_ID, notification)

        return Result.success()
    }

    private fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    private companion object {
        const val WEEKLY_RESET_NOTIFICATION_ID = 900_050
    }
}
