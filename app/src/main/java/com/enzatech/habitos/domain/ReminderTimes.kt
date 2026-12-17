package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.UserSettings
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class ReminderKind {
    LEAD,
    START,
    NUDGE,
    WRAP_UP,
}

data class ScheduledReminder(
    val kind: ReminderKind,
    val triggerAtMillis: Long,
)

fun reminderRequestCode(taskId: Long, kind: ReminderKind): Int =
    31 * taskId.hashCode() + kind.ordinal

/**
 * Pure computation of reminder trigger timestamps for [task] given [settings].
 * Skips tasks without a start time, disabled reminders, non-PLANNED tasks, and past times.
 */
fun computeReminderTimes(
    task: TaskEntity,
    settings: UserSettings,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): List<ScheduledReminder> {
    if (!task.reminderEnabled || task.status != TaskStatus.PLANNED) return emptyList()
    val epochDay = task.scheduledEpochDay ?: return emptyList()
    val startMinute = task.startMinute ?: return emptyList()

    val date = LocalDate.ofEpochDay(epochDay)
    val startTime = LocalTime.of(
        (startMinute / 60).coerceIn(0, 23),
        (startMinute % 60).coerceIn(0, 59),
    )
    val startZdt = ZonedDateTime.of(date, startTime, zoneId)
    val startMillis = startZdt.toInstant().toEpochMilli()
    val durationMin = task.durationMin.coerceAtLeast(1)

    val candidates = mutableListOf<ScheduledReminder>()
    val leadOffsetMin = settings.reminderLeadMin.coerceAtLeast(0) + task.travelMin.coerceAtLeast(0)
    if (leadOffsetMin > 0) {
        candidates.add(
            ScheduledReminder(
                kind = ReminderKind.LEAD,
                triggerAtMillis = startZdt.minusMinutes(leadOffsetMin.toLong()).toInstant().toEpochMilli(),
            ),
        )
    }
    candidates.add(ScheduledReminder(kind = ReminderKind.START, triggerAtMillis = startMillis))
    candidates.add(
        ScheduledReminder(
            kind = ReminderKind.NUDGE,
            triggerAtMillis = startZdt.plusMinutes(10L).toInstant().toEpochMilli(),
        ),
    )
    if (durationMin > 10) {
        val wrapUpMillis = startZdt
            .plusMinutes(durationMin.toLong())
            .minusMinutes(10L)
            .toInstant()
            .toEpochMilli()
        if (wrapUpMillis > startMillis) {
            candidates.add(ScheduledReminder(kind = ReminderKind.WRAP_UP, triggerAtMillis = wrapUpMillis))
        }
    }

    return candidates
        .filter { it.triggerAtMillis > nowMillis }
        .sortedBy { it.triggerAtMillis }
}
