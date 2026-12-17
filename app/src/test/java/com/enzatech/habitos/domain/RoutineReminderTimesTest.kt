package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.RoutineEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class RoutineReminderTimesTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun schedulesSameDayWhenStartTimeIsInFuture() {
        val monday = LocalDate.of(2026, 12, 14) // Monday (bit 0)
        val routine = RoutineEntity(
            id = 5L,
            name = "Morning",
            daysMask = 1 shl 0,
            startMinute = 8 * 60,
            isActive = true,
        )
        val now = ZonedDateTime.of(monday, LocalTime.of(7, 30), zone).toInstant().toEpochMilli()
        val expected = ZonedDateTime.of(monday, LocalTime.of(8, 0), zone).toInstant().toEpochMilli()

        assertEquals(expected, computeNextRoutineStartMillis(routine, now, zone))
    }

    @Test
    fun advancesToNextScheduledDayWhenTodayTimeAlreadyPassed() {
        val monday = LocalDate.of(2026, 12, 14) // Monday
        val wednesday = LocalDate.of(2026, 12, 16) // Wednesday (bit 2)
        val routine = RoutineEntity(
            id = 6L,
            name = "Workout",
            daysMask = (1 shl 0) or (1 shl 2),
            startMinute = 7 * 60,
            isActive = true,
        )
        val now = ZonedDateTime.of(monday, LocalTime.of(9, 0), zone).toInstant().toEpochMilli()
        val expected = ZonedDateTime.of(wednesday, LocalTime.of(7, 0), zone).toInstant().toEpochMilli()

        assertEquals(expected, computeNextRoutineStartMillis(routine, now, zone))
    }

    @Test
    fun inactiveOrNoStartTimeReturnsNull() {
        val routine = RoutineEntity(
            id = 7L,
            name = "Night",
            daysMask = 127,
            startMinute = null,
            isActive = true,
        )
        assertNull(computeNextRoutineStartMillis(routine, 1_000_000L, zone))
        assertNull(computeNextRoutineStartMillis(routine.copy(startMinute = 600, isActive = false), 1_000_000L, zone))
        assertNull(computeNextRoutineStartMillis(routine.copy(startMinute = 600, daysMask = 0), 1_000_000L, zone))
    }

    @Test
    fun builtInTemplatesContainExpectedStepsAndMinutes() {
        assertEquals(
            listOf("Drink water", "Wash up", "Breakfast", "Plan the day"),
            RoutineTemplates.morning.steps.map { it.first },
        )
        assertEquals(5, RoutineTemplates.morning.steps.last().second)
        assertEquals(
            listOf("Pack bag", "Phone on charger", "Brush teeth"),
            RoutineTemplates.night.steps.map { it.first },
        )
    }
}
