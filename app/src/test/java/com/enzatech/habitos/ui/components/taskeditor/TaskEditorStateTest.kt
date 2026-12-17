package com.enzatech.habitos.ui.components.taskeditor

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskEditorStateTest {
    private val today = 20_500L

    @Test
    fun applyBufferedDurationUsesEstimateAndMultiplier() {
        val initial = TaskEditorUiState.forNewTask(bufferMultiplier = 1.5f)
        val withEstimate = reduceTaskEditorState(
            initial,
            TaskEditorAction.EstimateChanged("15"),
            today,
        )
        assertEquals(25, withEstimate.bufferedPlanMin)

        val applied = reduceTaskEditorState(
            withEstimate,
            TaskEditorAction.ApplyBufferedDuration,
            today,
        )
        assertEquals(25, applied.durationMin)
    }

    @Test
    fun pickingDateTransitionsInboxTaskToPlannedOnSave() {
        val inboxTask = TaskEntity(
            id = 10L,
            title = "Write essay outline",
            status = TaskStatus.INBOX,
            createdAtMillis = 1_000L,
        )
        var state = TaskEditorUiState.fromTask(inboxTask, emptyList(), 1.5f)
        state = reduceTaskEditorState(state, TaskEditorAction.DatePicked(today), today)
        state = reduceTaskEditorState(state, TaskEditorAction.TimePicked(9 * 60 + 30), today)

        val payload = buildTaskSavePayload(state, nowMillis = 2_000L)
        assertEquals(TaskStatus.PLANNED, payload.task.status)
        assertEquals(today, payload.task.scheduledEpochDay)
        assertEquals(9 * 60 + 30, payload.task.startMinute)
    }

    @Test
    fun clearingDateResetsToInboxAndClearsTimeAndBig3() {
        var state = TaskEditorUiState.forNewTask(scheduledEpochDay = today)
        state = reduceTaskEditorState(state, TaskEditorAction.TitleChanged("Call dentist"), today)
        state = reduceTaskEditorState(state, TaskEditorAction.TimePicked(600), today)
        state = reduceTaskEditorState(state, TaskEditorAction.Big3Toggled(true), today)
        assertTrue(state.isBig3)

        state = reduceTaskEditorState(state, TaskEditorAction.DatePicked(null), today)
        assertNull(state.scheduledEpochDay)
        assertNull(state.startMinute)
        assertFalse(state.isBig3)

        val payload = buildTaskSavePayload(state, nowMillis = 2_000L)
        assertEquals(TaskStatus.INBOX, payload.task.status)
    }

    @Test
    fun subtasksCanBeAddedToggledAndRemoved() {
        val existingSub = TaskEntity(
            id = 55L,
            title = "Existing step",
            status = TaskStatus.PLANNED,
            parentTaskId = 7L,
            createdAtMillis = 500L,
        )
        val parent = TaskEntity(
            id = 7L,
            title = "Clean desk",
            status = TaskStatus.INBOX,
            createdAtMillis = 400L,
        )
        var state = TaskEditorUiState.fromTask(parent, listOf(existingSub), 1.5f)
        state = reduceTaskEditorState(state, TaskEditorAction.NewSubtaskTextChanged("Recycle paper"), today)
        state = reduceTaskEditorState(state, TaskEditorAction.AddSubtask, today)
        assertEquals(2, state.subtasks.size)
        assertEquals("", state.newSubtaskText)

        state = reduceTaskEditorState(state, TaskEditorAction.ToggleSubtask(state.subtasks[1].localId), today)
        state = reduceTaskEditorState(state, TaskEditorAction.RemoveSubtask(state.subtasks[0].localId), today)

        val payload = buildTaskSavePayload(state, nowMillis = 3_000L)
        assertEquals(listOf(55L), payload.subtaskIdsToDelete)
        assertEquals(1, payload.subtasksToSave.size)
        assertEquals("Recycle paper", payload.subtasksToSave[0].title)
        assertEquals(TaskStatus.DONE, payload.subtasksToSave[0].status)
    }
}
