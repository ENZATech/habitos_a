package com.enzatech.habitos.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.enzatech.habitos.HabitOSApp
import com.enzatech.habitos.MainActivity
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.domain.ReminderKind
import com.enzatech.habitos.domain.RoutineScheduleHelper
import com.enzatech.habitos.domain.reminderRequestCode
import com.enzatech.habitos.domain.routineRequestCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * Fires task reminders, snooze/skip notification actions, and focus-completion alerts.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val app = context.applicationContext as HabitOSApp

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                Channels.ensureCreated(context)
                when (action) {
                    ACTION_REMINDER -> handleReminderAlarm(context, app, intent)
                    ACTION_SNOOZE -> handleSnooze(context, app, intent)
                    ACTION_SKIP -> handleSkip(context, app, intent)
                    ACTION_FOCUS_FINISH -> handleFocusFinish(context, intent)
                    ACTION_ROUTINE_START -> handleRoutineStart(context, app, intent)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleReminderAlarm(
        context: Context,
        app: HabitOSApp,
        intent: Intent,
    ) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId <= 0L) return
        val kindName = intent.getStringExtra(EXTRA_KIND) ?: ReminderKind.START.name
        val kind = ReminderKind.entries.firstOrNull { it.name == kindName } ?: ReminderKind.START
        val isSnooze = intent.getBooleanExtra(EXTRA_IS_SNOOZE, false)

        val task = app.container.taskRepository.getTaskById(taskId) ?: return
        if (task.status != TaskStatus.PLANNED || !task.reminderEnabled) return

        if (kind == ReminderKind.NUDGE && !isSnooze) {
            val dayStartMillis = LocalDate.now()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            val alreadyStarted = app.container.database
                .focusSessionDao()
                .hasSessionForTaskSince(taskId, dayStartMillis)
            if (alreadyStarted) return
        }

        showTaskReminderNotification(context, task, kind)
    }

    private fun handleSnooze(context: Context, app: HabitOSApp, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        cancelNotification(context, notificationId)
        if (taskId > 0L) {
            app.container.reminderScheduler.scheduleSnooze(taskId, delayMinutes = 5)
        }
    }

    private suspend fun handleSkip(context: Context, app: HabitOSApp, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        cancelNotification(context, notificationId)
        if (taskId <= 0L) return

        app.container.reminderScheduler.cancelFor(taskId)
        val task = app.container.taskRepository.getTaskById(taskId) ?: return
        if (task.status != TaskStatus.DONE) {
            app.container.taskRepository.updateTask(task.copy(status = TaskStatus.SKIPPED))
        }
    }

    private fun handleFocusFinish(context: Context, intent: Intent) {
        if (!hasNotificationPermission(context)) return
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        val plannedMin = intent.getIntExtra(EXTRA_PLANNED_MIN, 25).coerceAtLeast(1)

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            if (taskId > 0L) putExtra(MainActivity.EXTRA_FOCUS_TASK_ID, taskId)
            putExtra(MainActivity.EXTRA_NOTIFICATION_ID, FOCUS_NOTIFICATION_ID)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            FOCUS_NOTIFICATION_ID,
            contentIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, Channels.CHANNEL_FOCUS)
            .setSmallIcon(R.drawable.ic_stat_habitos)
            .setContentTitle(context.getString(R.string.reminder_focus_done_title, plannedMin))
            .setContentText(context.getString(R.string.reminder_focus_done_body))
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(FOCUS_NOTIFICATION_ID, notification)
    }

    private suspend fun handleRoutineStart(
        context: Context,
        app: HabitOSApp,
        intent: Intent,
    ) {
        val routineId = intent.getLongExtra(EXTRA_ROUTINE_ID, -1L)
        if (routineId <= 0L) return
        val item = app.container.routineRepository.getRoutineWithSteps(routineId) ?: return
        val routine = item.routine
        if (!routine.isActive || routine.startMinute == null) return

        // Schedule the next upcoming weekday trigger before posting today's reminder.
        app.container.reminderScheduler.scheduleForRoutine(routine)

        if (!RoutineScheduleHelper.isScheduledOn(routine.daysMask, LocalDate.now())) return
        if (!hasNotificationPermission(context)) return

        val notificationId = routineRequestCode(routine.id)
        val totalMin = item.steps.sumOf { it.durationMin }
        val startIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_ROUTINE_RUN_ID, routine.id)
            putExtra(MainActivity.EXTRA_NOTIFICATION_ID, notificationId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val startPending = PendingIntent.getActivity(
            context,
            31 * notificationId + 1,
            startIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, Channels.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_habitos)
            .setContentTitle(context.getString(R.string.reminder_routine_title, routine.name))
            .setContentText(context.getString(R.string.reminder_routine_body, item.steps.size, totalMin))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(startPending)
            .addAction(0, context.getString(R.string.reminder_action_start), startPending)
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(notificationId, notification)
    }

    private fun showTaskReminderNotification(
        context: Context,
        task: TaskEntity,
        kind: ReminderKind,
    ) {
        if (!hasNotificationPermission(context)) return

        val notificationId = reminderRequestCode(task.id, kind)
        val title = when (kind) {
            ReminderKind.LEAD -> context.getString(R.string.reminder_title_lead, task.title)
            ReminderKind.START -> context.getString(R.string.reminder_title_start, task.title)
            ReminderKind.NUDGE -> context.getString(R.string.reminder_title_nudge, task.title)
            ReminderKind.WRAP_UP -> context.getString(R.string.reminder_title_wrap_up)
        }
        val body = if (kind == ReminderKind.WRAP_UP) {
            context.getString(R.string.reminder_body_wrap_up, task.title)
        } else {
            context.getString(R.string.reminder_body_duration, task.durationMin)
        }

        val startIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_FOCUS_TASK_ID, task.id)
            putExtra(MainActivity.EXTRA_NOTIFICATION_ID, notificationId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val startPending = PendingIntent.getActivity(
            context,
            31 * notificationId + 1,
            startIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            31 * notificationId + 2,
            snoozeIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val skipIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_SKIP
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_NOTIFICATION_ID, notificationId)
        }
        val skipPending = PendingIntent.getBroadcast(
            context,
            31 * notificationId + 3,
            skipIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, Channels.CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_stat_habitos)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(startPending)
            .addAction(0, context.getString(R.string.reminder_action_start), startPending)
            .addAction(0, context.getString(R.string.reminder_action_snooze), snoozePending)
            .addAction(0, context.getString(R.string.reminder_action_skip), skipPending)
            .build()

        context.getSystemService(NotificationManager::class.java)
            ?.notify(notificationId, notification)
    }

    private fun cancelNotification(context: Context, notificationId: Int) {
        if (notificationId == 0) return
        context.getSystemService(NotificationManager::class.java)?.cancel(notificationId)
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

    companion object {
        const val ACTION_REMINDER = "com.enzatech.habitos.ACTION_REMINDER"
        const val ACTION_SNOOZE = "com.enzatech.habitos.ACTION_SNOOZE"
        const val ACTION_SKIP = "com.enzatech.habitos.ACTION_SKIP"
        const val ACTION_FOCUS_FINISH = "com.enzatech.habitos.ACTION_FOCUS_FINISH"
        const val ACTION_ROUTINE_START = "com.enzatech.habitos.ACTION_ROUTINE_START"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_ROUTINE_ID = "extra_routine_id"
        const val EXTRA_KIND = "extra_kind"
        const val EXTRA_IS_SNOOZE = "extra_is_snooze"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_PLANNED_MIN = "extra_planned_min"

        private const val FOCUS_NOTIFICATION_ID = 900_002
    }
}
