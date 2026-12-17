package com.enzatech.habitos.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.enzatech.habitos.HabitOSApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Reschedules all future task reminders after reboot, time change, or timezone change.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        val app = context.applicationContext as HabitOSApp

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                Channels.ensureCreated(context)
                app.container.reminderScheduler.rescheduleAllFuture()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
    }
}
