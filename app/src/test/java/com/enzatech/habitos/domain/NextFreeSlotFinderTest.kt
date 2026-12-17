package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class NextFreeSlotFinderTest {
    private val today = 20_500L

    @Test
    fun findsFirstGapStartingFromRoundedNowWhenToday() {
        val morningBlock = TaskEntity(
            id = 1L,
            title = "Morning study",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 9 * 60,
            durationMin = 60,
            createdAtMillis = 1L,
        )
        val afternoonBlock = TaskEntity(
            id = 2L,
            title = "Gym",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 11 * 60,
            durationMin = 60,
            createdAtMillis = 2L,
        )

        val result = NextFreeSlotFinder.findNextFreeSlot(
            durationMin = 45,
            startEpochDay = today,
            todayEpochDay = today,
            currentMinuteOfDay = 9 * 60 + 22,
            tasksByDay = mapOf(today to listOf(morningBlock, afternoonBlock)),
            excludeTaskId = 99L,
        )

        // 09:22 rounds to 09:25, blocked until 10:00, gap 10:00..11:00 fits 45 min
        assertEquals(FreeSlotResult(epochDay = today, startMinute = 10 * 60), result)
    }

    @Test
    fun skipsTooNarrowGapAndIgnoresDoneOrSkippedTasks() {
        val activeBlock = TaskEntity(
            id = 1L,
            title = "Call",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 6 * 60 + 15,
            durationMin = 30,
            createdAtMillis = 1L,
        )
        val doneBlock = TaskEntity(
            id = 2L,
            title = "Done",
            status = TaskStatus.DONE,
            scheduledEpochDay = today,
            startMinute = 7 * 60,
            durationMin = 60,
            createdAtMillis = 2L,
        )

        val futureDay = today + 2L
        val result = NextFreeSlotFinder.findNextFreeSlot(
            durationMin = 30,
            startEpochDay = futureDay,
            todayEpochDay = today,
            currentMinuteOfDay = 15 * 60,
            tasksByDay = mapOf(futureDay to listOf(activeBlock.copy(scheduledEpochDay = futureDay), doneBlock)),
            excludeTaskId = 99L,
        )

        // 06:00..06:15 is only 15 min (< 30), so slot starts after 06:45
        assertEquals(FreeSlotResult(epochDay = futureDay, startMinute = 6 * 60 + 45), result)
    }

    @Test
    fun spillsOverToNextDayAtSixAmWhenTargetDayIsFull() {
        val allDay = TaskEntity(
            id = 1L,
            title = "Busy",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 6 * 60,
            durationMin = 17 * 60,
            createdAtMillis = 1L,
        )

        val result = NextFreeSlotFinder.findNextFreeSlot(
            durationMin = 25,
            startEpochDay = today,
            todayEpochDay = today,
            currentMinuteOfDay = 8 * 60,
            tasksByDay = mapOf(today to listOf(allDay)),
            excludeTaskId = 99L,
        )

        assertEquals(FreeSlotResult(epochDay = today + 1L, startMinute = 6 * 60), result)
    }

    @Test
    fun weekStartEpochDayAlwaysReturnsMonday() {
        val monday = LocalDate.of(2026, 12, 14)
        for (offset in 0L..6L) {
            val day = monday.plusDays(offset)
            val resolved = LocalDate.ofEpochDay(NextFreeSlotFinder.weekStartEpochDay(day.toEpochDay()))
            assertEquals(DayOfWeek.MONDAY, resolved.dayOfWeek)
            assertEquals(monday, resolved)
        }
    }
}
