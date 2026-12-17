package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class TodaySectionPlannerTest {
    private val today = 20_500L

    @Test
    fun nowPicksBlockCoveringCurrentTimeElseFirstUnfinishedBig3() {
        val timedNow = TaskEntity(
            id = 1L,
            title = "Morning study",
            status = TaskStatus.PLANNED,
            isBig3 = false,
            scheduledEpochDay = today,
            startMinute = 9 * 60,
            durationMin = 60,
            createdAtMillis = 1L,
        )
        val big3Task = TaskEntity(
            id = 2L,
            title = "Priority report",
            status = TaskStatus.PLANNED,
            isBig3 = true,
            scheduledEpochDay = today,
            startMinute = null,
            createdAtMillis = 2L,
        )
        val nextTimed = TaskEntity(
            id = 3L,
            title = "Lunch walk",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 12 * 60,
            durationMin = 30,
            createdAtMillis = 3L,
        )

        val duringBlock = TodaySectionPlanner.plan(
            tasks = listOf(timedNow, big3Task, nextTimed),
            areaById = emptyMap(),
            subtaskCounts = emptyMap(),
            currentMinuteOfDay = 9 * 60 + 15,
        )
        assertEquals(1L, duringBlock.nowTask?.task?.id)
        assertEquals(3L, duringBlock.nextTask?.task?.id)
        assertEquals(listOf(2L), duringBlock.laterTasks.map { it.task.id })

        val outsideBlock = TodaySectionPlanner.plan(
            tasks = listOf(timedNow, big3Task, nextTimed),
            areaById = emptyMap(),
            subtaskCounts = emptyMap(),
            currentMinuteOfDay = 10 * 60 + 30,
        )
        assertEquals(2L, outsideBlock.nowTask?.task?.id)
        assertEquals(3L, outsideBlock.nextTask?.task?.id)
        assertEquals(listOf(1L), outsideBlock.laterTasks.map { it.task.id })
    }

    @Test
    fun big3CapsAtThreeAndSkipsSkippedTasks() {
        val tasks = (1L..5L).map { id ->
            TaskEntity(
                id = id,
                title = "Task $id",
                status = if (id == 1L) TaskStatus.SKIPPED else TaskStatus.PLANNED,
                isBig3 = true,
                scheduledEpochDay = today,
                createdAtMillis = id,
            )
        }

        val planned = TodaySectionPlanner.plan(
            tasks = tasks,
            areaById = emptyMap(),
            subtaskCounts = emptyMap(),
            currentMinuteOfDay = 8 * 60,
        )
        assertEquals(listOf(2L, 3L, 4L), planned.big3.map { it.task.id })
        assertEquals(2L, planned.nowTask?.task?.id)
        assertNull(planned.nextTask)
    }

    @Test
    fun routineScheduleHelperMatchesMondayBitZeroThroughSundayBitSix() {
        val monday = LocalDate.of(2026, 12, 14) // Monday
        assertEquals(DayOfWeek.MONDAY, monday.dayOfWeek)
        val sunday = monday.plusDays(6)
        assertEquals(DayOfWeek.SUNDAY, sunday.dayOfWeek)

        val weekdaysMask = 0b0011111 // Mon..Fri (bits 0..4)
        assertTrue(RoutineScheduleHelper.isScheduledOn(weekdaysMask, monday))
        assertTrue(RoutineScheduleHelper.isScheduledOn(weekdaysMask, monday.plusDays(4)))
        assertFalse(RoutineScheduleHelper.isScheduledOn(weekdaysMask, sunday))

        val sundayOnlyMask = 1 shl 6
        assertTrue(RoutineScheduleHelper.isScheduledOn(sundayOnlyMask, sunday))
        assertFalse(RoutineScheduleHelper.isScheduledOn(sundayOnlyMask, monday))
    }
}
