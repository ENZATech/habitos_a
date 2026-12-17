package com.enzatech.habitos.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.enzatech.habitos.data.db.RoutineDao
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.TaskDao
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.domain.ReminderKind
import com.enzatech.habitos.domain.computeNextRoutineStartMillis
import com.enzatech.habitos.domain.computeReminderTimes
import com.enzatech.habitos.domain.reminderRequestCode
import com.enzatech.habitos.domain.routineRequestCode
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Schedules and cancels exact or inexact local reminders via [AlarmManager].
 */
class ReminderScheduler(
    private val context: Context,
    private val taskDao: TaskDao,
    private val routineDao: RoutineDao,
    private val settingsStore: SettingsStore,
) {
    private val alarmManager: AlarmManager? = context.getSystemService(AlarmManager::class.java)

    fun canScheduleExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }

    suspend fun scheduleFor(task: TaskEntity) {
        if (task.id <= 0L || task.parentTaskId != null) return
        cancelFor(task.id)
        val settings = settingsStore.settings.first()
        val reminders = computeReminderTimes(task = task, settings = settings)
        reminders.forEach { reminder ->
            val pendingIntent = buildReminderPendingIntent(
                taskId = task.id,
                kind = reminder.kind,
                isSnooze = false,
                flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            if (pendingIntent != null) {
                scheduleAlarm(reminder.triggerAtMillis, pendingIntent)
            }
        }
    }

    fun cancelFor(taskId: Long) {
        if (taskId <= 0L) return
        val manager = alarmManager ?: return
        ReminderKind.entries.forEach { kind ->
            val pending = buildReminderPendingIntent(
                taskId = taskId,
                kind = kind,
                isSnooze = false,
                flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
            )
            if (pending != null) {
                manager.cancel(pending)
                pending.cancel()
            }
        }
    }

    fun scheduleSnooze(taskId: Long, delayMinutes: Int = 5) {
        if (taskId <= 0L) return
        val triggerAt = System.currentTimeMillis() + delayMinutes.coerceAtLeast(1) * 60_000L
        val pending = buildReminderPendingIntent(
            taskId = taskId,
            kind = ReminderKind.START,
            isSnooze = true,
            flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        ) ?: return
        scheduleAlarm(triggerAt, pending)
    }

    fun scheduleFocusFinishAlarm(taskId: Long?, triggerAtMillis: Long, plannedMin: Int) {
        if (triggerAtMillis <= System.currentTimeMillis()) return
        val pending = buildFocusFinishPendingIntent(
            taskId = taskId,
            plannedMin = plannedMin,
            flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        ) ?: return
        scheduleAlarm(triggerAtMillis, pending)
    }

    fun cancelFocusFinishAlarm() {
        val manager = alarmManager ?: return
        val pending = buildFocusFinishPendingIntent(
            taskId = null,
            plannedMin = 0,
            flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
        )
        if (pending != null) {
            manager.cancel(pending)
            pending.cancel()
        }
    }

    fun scheduleForRoutine(routine: RoutineEntity) {
        if (routine.id <= 0L) return
        cancelForRoutine(routine.id)
        val triggerAt = computeNextRoutineStartMillis(routine) ?: return
        val pending = buildRoutinePendingIntent(
            routineId = routine.id,
            flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        ) ?: return
        scheduleAlarm(triggerAt, pending)
    }

    fun cancelForRoutine(routineId: Long) {
        if (routineId <= 0L) return
        val manager = alarmManager ?: return
        val pending = buildRoutinePendingIntent(
            routineId = routineId,
            flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
        )
        if (pending != null) {
            manager.cancel(pending)
            pending.cancel()
        }
    }

    suspend fun rescheduleAllFuture() {
        val today = LocalDate.now().toEpochDay()
        val tasks = taskDao.getFuturePlannedTasksWithReminders(today)
        tasks.forEach { scheduleFor(it) }
        val routines = routineDao.getAllRoutines()
        routines.filter { it.isActive && it.startMinute != null }.forEach { scheduleForRoutine(it) }
    }

    private fun scheduleAlarm(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        val manager = alarmManager ?: return
        if (canScheduleExactAlarms()) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                return
            } catch (_: SecurityException) {
                // Fall back to inexact alarm if exact-alarm capability changed mid-call.
            }
        }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    private fun buildReminderPendingIntent(
        taskId: Long,
        kind: ReminderKind,
        isSnooze: Boolean,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMINDER
            putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId)
            putExtra(ReminderReceiver.EXTRA_KIND, kind.name)
            putExtra(ReminderReceiver.EXTRA_IS_SNOOZE, isSnooze)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderRequestCode(taskId, kind),
            intent,
            flags,
        )
    }

    private fun buildFocusFinishPendingIntent(
        taskId: Long?,
        plannedMin: Int,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_FOCUS_FINISH
            putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId ?: -1L)
            putExtra(ReminderReceiver.EXTRA_PLANNED_MIN, plannedMin)
        }
        return PendingIntent.getBroadcast(
            context,
            FOCUS_FINISH_REQUEST_CODE,
            intent,
            flags,
        )
    }

    private fun buildRoutinePendingIntent(
        routineId: Long,
        flags: Int,
    ): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_ROUTINE_START
            putExtra(ReminderReceiver.EXTRA_ROUTINE_ID, routineId)
        }
        return PendingIntent.getBroadcast(
            context,
            routineRequestCode(routineId),
            intent,
            flags,
        )
    }

    private companion object {
        const val FOCUS_FINISH_REQUEST_CODE = 900_001
    }
}
