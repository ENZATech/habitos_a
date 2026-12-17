package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class BadDayPlannerTest {
    private val today = 20_510L

    @Test
    fun partitionForBadDayPrioritizesBig3UpToThreeAndMovesRest() {
        val t1 = TaskEntity(
            id = 1L,
            title = "Early chore",
            status = TaskStatus.PLANNED,
            isBig3 = false,
            scheduledEpochDay = today,
            startMinute = 8 * 60,
            createdAtMillis = 1L,
        )
        val bigA = TaskEntity(
            id = 2L,
            title = "Big A",
            status = TaskStatus.PLANNED,
            isBig3 = true,
            scheduledEpochDay = today,
            startMinute = 15 * 60,
            createdAtMillis = 2L,
        )
        val bigB = TaskEntity(
            id = 3L,
            title = "Big B",
            status = TaskStatus.PLANNED,
            isBig3 = true,
            scheduledEpochDay = today,
            startMinute = 11 * 60,
            createdAtMillis = 3L,
        )
        val t2 = TaskEntity(
            id = 4L,
            title = "Noon call",
            status = TaskStatus.PLANNED,
            isBig3 = false,
            scheduledEpochDay = today,
            startMinute = 12 * 60,
            createdAtMillis = 4L,
        )
        val doneBig = TaskEntity(
            id = 5L,
            title = "Already finished",
            status = TaskStatus.DONE,
            isBig3 = true,
            scheduledEpochDay = today,
            createdAtMillis = 5L,
        )

        val result = BadDayPlanner.partitionForBadDay(listOf(t1, bigA, bigB, t2, doneBig))

        assertEquals(listOf(3L, 2L, 1L), result.kept.map { it.id })
        assertEquals(listOf(4L), result.movedToTomorrow.map { it.id })
    }

    @Test
    fun partitionForBadDayPicksEarliestThreeByTimeWhenNoBig3() {
        val unscheduled = TaskEntity(
            id = 1L,
            title = "Loose task",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = null,
            createdAtMillis = 1L,
        )
        val afternoon = TaskEntity(
            id = 2L,
            title = "Afternoon",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 14 * 60,
            createdAtMillis = 2L,
        )
        val morning = TaskEntity(
            id = 3L,
            title = "Morning",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 9 * 60,
            createdAtMillis = 3L,
        )
        val midday = TaskEntity(
            id = 4L,
            title = "Midday",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 12 * 60,
            createdAtMillis = 4L,
        )

        val result = BadDayPlanner.partitionForBadDay(listOf(unscheduled, afternoon, morning, midday))

        assertEquals(listOf(3L, 4L, 2L), result.kept.map { it.id })
        assertEquals(listOf(1L), result.movedToTomorrow.map { it.id })
    }

    @Test
    fun partitionForBadDayKeepsAllWhenThreeOrFewerPlanned() {
        val p1 = TaskEntity(1L, "One", status = TaskStatus.PLANNED, scheduledEpochDay = today, createdAtMillis = 1L)
        val p2 = TaskEntity(2L, "Two", status = TaskStatus.PLANNED, scheduledEpochDay = today, createdAtMillis = 2L)
        val done = TaskEntity(3L, "Done", status = TaskStatus.DONE, scheduledEpochDay = today, createdAtMillis = 3L)

        val result = BadDayPlanner.partitionForBadDay(listOf(p1, p2, done))

        assertEquals(listOf(1L, 2L), result.kept.map { it.id })
        assertTrue(result.movedToTomorrow.isEmpty())
    }

    @Test
    fun weeklyResetScheduleHelperComputesNextSunday1800AndUpcomingMonday() {
        val zone = ZoneId.of("UTC")

        // Sunday at 17:00 -> same day 18:00 (1 hour)
        val sundayBefore = ZonedDateTime.of(2026, 3, 1, 17, 0, 0, 0, zone)
        assertEquals(DayOfWeek.SUNDAY, sundayBefore.dayOfWeek)
        assertEquals(Duration.ofHours(1).toMillis(), WeeklyResetScheduleHelper.millisUntilNextSunday1800(sundayBefore))

        // Sunday at 18:05 -> next Sunday 18:00 (7 days - 5 min)
        val sundayAfter = ZonedDateTime.of(2026, 3, 1, 18, 5, 0, 0, zone)
        val expectedFromAfter = Duration.ofDays(7).minusMinutes(5).toMillis()
        assertEquals(expectedFromAfter, WeeklyResetScheduleHelper.millisUntilNextSunday1800(sundayAfter))

        // Wednesday at 10:00 -> Sunday 18:00 (4 days + 8 hours)
        val wednesday = ZonedDateTime.of(2026, 2, 25, 10, 0, 0, 0, zone)
        val expectedFromWed = Duration.ofDays(4).plusHours(8).toMillis()
        assertEquals(expectedFromWed, WeeklyResetScheduleHelper.millisUntilNextSunday1800(wednesday))

        val nextMondayFromSunday = LocalDate.ofEpochDay(
            WeeklyResetScheduleHelper.upcomingMondayEpochDay(LocalDate.of(2026, 3, 1)),
        )
        assertEquals(LocalDate.of(2026, 3, 2), nextMondayFromSunday)

        val nextMondayFromMonday = LocalDate.ofEpochDay(
            WeeklyResetScheduleHelper.upcomingMondayEpochDay(LocalDate.of(2026, 3, 2)),
        )
        assertEquals(LocalDate.of(2026, 3, 9), nextMondayFromMonday)
    }
}
