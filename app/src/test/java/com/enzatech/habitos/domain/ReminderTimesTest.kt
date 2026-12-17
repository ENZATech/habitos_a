package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTimesTest {
    private val zone = ZoneId.of("UTC")
    private val day = LocalDate.of(2026, 12, 20)

    private fun millisAt(hour: Int, minute: Int): Long =
        ZonedDateTime.of(day, LocalTime.of(hour, minute), zone).toInstant().toEpochMilli()

    @Test
    fun normalCaseProducesLeadStartNudgeAndWrapUp() {
        val task = TaskEntity(
            id = 42L,
            title = "Study biology",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = day.toEpochDay(),
            startMinute = 10 * 60,
            durationMin = 45,
            travelMin = 0,
            reminderEnabled = true,
            createdAtMillis = 1L,
        )
        val settings = UserSettings(reminderLeadMin = 10)
        val now = millisAt(9, 0)

        val reminders = computeReminderTimes(task, settings, nowMillis = now, zoneId = zone)

        assertEquals(
            listOf(
                ScheduledReminder(ReminderKind.LEAD, millisAt(9, 50)),
                ScheduledReminder(ReminderKind.START, millisAt(10, 0)),
                ScheduledReminder(ReminderKind.NUDGE, millisAt(10, 10)),
                ScheduledReminder(ReminderKind.WRAP_UP, millisAt(10, 35)),
            ),
            reminders,
        )
    }

    @Test
    fun noStartTimeOrDisabledOrNotPlannedReturnsEmpty() {
        val noTime = TaskEntity(
            id = 1L,
            title = "No time",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = day.toEpochDay(),
            startMinute = null,
            reminderEnabled = true,
            createdAtMillis = 1L,
        )
        val disabled = noTime.copy(startMinute = 10 * 60, reminderEnabled = false)
        val inbox = noTime.copy(startMinute = 10 * 60, status = TaskStatus.INBOX)
        val settings = UserSettings(reminderLeadMin = 10)
        val now = millisAt(8, 0)

        assertTrue(computeReminderTimes(noTime, settings, now, zone).isEmpty())
        assertTrue(computeReminderTimes(disabled, settings, now, zone).isEmpty())
        assertTrue(computeReminderTimes(inbox, settings, now, zone).isEmpty())
    }

    @Test
    fun travelTimeOffsetsLeadEarlier() {
        val task = TaskEntity(
            id = 7L,
            title = "Dentist visit",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = day.toEpochDay(),
            startMinute = 14 * 60,
            durationMin = 30,
            travelMin = 20,
            reminderEnabled = true,
            createdAtMillis = 1L,
        )
        val settings = UserSettings(reminderLeadMin = 10)
        val reminders = computeReminderTimes(task, settings, nowMillis = millisAt(12, 0), zoneId = zone)

        val lead = reminders.first { it.kind == ReminderKind.LEAD }
        assertEquals(millisAt(13, 30), lead.triggerAtMillis)
    }

    @Test
    fun pastTimesAreSkipped() {
        val task = TaskEntity(
            id = 8L,
            title = "Review notes",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = day.toEpochDay(),
            startMinute = 10 * 60,
            durationMin = 25,
            reminderEnabled = true,
            createdAtMillis = 1L,
        )
        val settings = UserSettings(reminderLeadMin = 15)
        // Current time is 10:02: LEAD (09:45) and START (10:00) are in the past; NUDGE (10:10) and WRAP_UP (10:15) remain.
        val reminders = computeReminderTimes(task, settings, nowMillis = millisAt(10, 2), zoneId = zone)

        assertEquals(
            listOf(
                ScheduledReminder(ReminderKind.NUDGE, millisAt(10, 10)),
                ScheduledReminder(ReminderKind.WRAP_UP, millisAt(10, 15)),
            ),
            reminders,
        )
    }

    @Test
    fun requestCodesAreDeterministicAndDistinctPerKind() {
        val codes = ReminderKind.entries.map { reminderRequestCode(123L, it) }.toSet()
        assertEquals(ReminderKind.entries.size, codes.size)
        assertNotEquals(reminderRequestCode(123L, ReminderKind.START), reminderRequestCode(124L, ReminderKind.START))
    }
}
