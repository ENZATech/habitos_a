package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RolloverUseCaseTest {
    private val today = 20_510L

    @Test
    fun applyRolloverMovesPastPlannedClearsStartTimeAndIncrementsCounter() {
        val yesterdayTask = TaskEntity(
            id = 1L,
            title = "Pay rent",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today - 1L,
            startMinute = 10 * 60,
            rolledOverCount = 2,
            createdAtMillis = 1L,
        )
        val olderTask = TaskEntity(
            id = 2L,
            title = "Call dentist",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today - 4L,
            startMinute = null,
            rolledOverCount = 0,
            createdAtMillis = 2L,
        )

        val rolled = RolloverUseCase.applyRollover(listOf(yesterdayTask, olderTask), today)

        assertEquals(2, rolled.size)
        assertEquals(today, rolled[0].scheduledEpochDay)
        assertNull(rolled[0].startMinute)
        assertEquals(3, rolled[0].rolledOverCount)

        assertEquals(today, rolled[1].scheduledEpochDay)
        assertNull(rolled[1].startMinute)
        assertEquals(1, rolled[1].rolledOverCount)
    }

    @Test
    fun applyRolloverLeavesDoneSkippedInboxSubtasksTodayAndFutureUntouched() {
        val doneYesterday = TaskEntity(
            id = 10L,
            title = "Done yesterday",
            status = TaskStatus.DONE,
            scheduledEpochDay = today - 1L,
            startMinute = 9 * 60,
            rolledOverCount = 1,
            createdAtMillis = 1L,
        )
        val skippedYesterday = TaskEntity(
            id = 11L,
            title = "Skipped yesterday",
            status = TaskStatus.SKIPPED,
            scheduledEpochDay = today - 2L,
            createdAtMillis = 2L,
        )
        val inboxTask = TaskEntity(
            id = 12L,
            title = "Inbox idea",
            status = TaskStatus.INBOX,
            scheduledEpochDay = null,
            createdAtMillis = 3L,
        )
        val todayTask = TaskEntity(
            id = 13L,
            title = "Today task",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 14 * 60,
            createdAtMillis = 4L,
        )
        val tomorrowTask = TaskEntity(
            id = 14L,
            title = "Tomorrow task",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today + 1L,
            startMinute = 11 * 60,
            createdAtMillis = 5L,
        )
        val subtask = TaskEntity(
            id = 15L,
            title = "Step 1",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today - 1L,
            parentTaskId = 10L,
            createdAtMillis = 6L,
        )

        val rolled = RolloverUseCase.applyRollover(
            listOf(doneYesterday, skippedYesterday, inboxTask, todayTask, tomorrowTask, subtask),
            today,
        )

        assertTrue(rolled.isEmpty())
    }
}
