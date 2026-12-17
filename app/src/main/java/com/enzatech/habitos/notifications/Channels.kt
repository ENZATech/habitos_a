package com.enzatech.habitos.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.enzatech.habitos.R

/**
 * Registers HabitOS notification channels (`reminders`, `focus`, `summary`).
 */
object Channels {
    const val CHANNEL_REMINDERS = "reminders"
    const val CHANNEL_FOCUS = "focus"
    const val CHANNEL_SUMMARY = "summary"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val reminders = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.channel_reminders_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.channel_reminders_desc)
            enableVibration(true)
        }
        val focus = NotificationChannel(
            CHANNEL_FOCUS,
            context.getString(R.string.channel_focus_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.channel_focus_desc)
            enableVibration(true)
        }
        val summary = NotificationChannel(
            CHANNEL_SUMMARY,
            context.getString(R.string.channel_summary_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.channel_summary_desc)
        }
        manager.createNotificationChannels(listOf(reminders, focus, summary))
    }
}
