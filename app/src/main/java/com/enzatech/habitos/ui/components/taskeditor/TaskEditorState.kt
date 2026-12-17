package com.enzatech.habitos.ui.components.taskeditor

import androidx.annotation.StringRes
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.domain.TaskDurationHelper
import java.util.UUID

data class SubtaskDraft(
    val localId: String = UUID.randomUUID().toString(),
    val existingTaskId: Long? = null,
    val title: String,
    val isDone: Boolean = false,
)

data class TaskEditorUiState(
    val taskId: Long = 0L,
    val originalStatus: TaskStatus = TaskStatus.INBOX,
    val originalCreatedAtMillis: Long = 0L,
    val originalCompletedAtMillis: Long? = null,
    val originalRolledOverCount: Int = 0,
    val originalSubtaskIds: List<Long> = emptyList(),
    val title: String = "",
    val notes: String = "",
    val areaId: Long? = null,
    val scheduledEpochDay: Long? = null,
    val startMinute: Int? = null,
    val durationMin: Int = 25,
    val estimateText: String = "",
    val travelMin: Int = 0,
    val isBig3: Boolean = false,
    val reminderEnabled: Boolean = true,
    val subtasks: List<SubtaskDraft> = emptyList(),
    val newSubtaskText: String = "",
    val bufferMultiplier: Float = 1.5f,
    @param:StringRes val gentleMessageRes: Int? = null,
) {
    val isNewTask: Boolean get() = taskId == 0L

    val bufferedPlanMin: Int?
        get() = estimateText.toIntOrNull()
            ?.takeIf { it > 0 }
            ?.let { TaskDurationHelper.computeBufferedDurationMin(it, bufferMultiplier) }

    companion object {
        fun fromTask(
            task: TaskEntity,
            subtasks: List<TaskEntity>,
            bufferMultiplier: Float,
        ): TaskEditorUiState = TaskEditorUiState(
            taskId = task.id,
            originalStatus = task.status,
            originalCreatedAtMillis = task.createdAtMillis,
            originalCompletedAtMillis = task.completedAtMillis,
            originalRolledOverCount = task.rolledOverCount,
            originalSubtaskIds = subtasks.map { it.id },
            title = task.title,
            notes = task.notes,
            areaId = task.areaId,
            scheduledEpochDay = task.scheduledEpochDay,
            startMinute = task.startMinute,
            durationMin = task.durationMin,
            estimateText = task.estimateMin?.toString().orEmpty(),
            travelMin = task.travelMin,
            isBig3 = task.isBig3,
            reminderEnabled = task.reminderEnabled,
            subtasks = subtasks.map { sub ->
                SubtaskDraft(
                    localId = "existing_${sub.id}",
                    existingTaskId = sub.id,
                    title = sub.title,
                    isDone = sub.status == TaskStatus.DONE,
                )
            },
            bufferMultiplier = bufferMultiplier,
        )

        fun forNewTask(
            scheduledEpochDay: Long? = null,
            bufferMultiplier: Float = 1.5f,
            nowMillis: Long = System.currentTimeMillis(),
        ): TaskEditorUiState = TaskEditorUiState(
            originalStatus = if (scheduledEpochDay != null) TaskStatus.PLANNED else TaskStatus.INBOX,
            originalCreatedAtMillis = nowMillis,
            scheduledEpochDay = scheduledEpochDay,
            bufferMultiplier = bufferMultiplier,
        )
    }
}

sealed interface TaskEditorAction {
    data class TitleChanged(val value: String) : TaskEditorAction
    data class NotesChanged(val value: String) : TaskEditorAction
    data class AreaSelected(val areaId: Long?) : TaskEditorAction
    data class DatePicked(val epochDay: Long?) : TaskEditorAction
    data class TimePicked(val minuteOfDay: Int?) : TaskEditorAction
    data class DurationSelected(val minutes: Int) : TaskEditorAction
    data class EstimateChanged(val text: String) : TaskEditorAction
    data object ApplyBufferedDuration : TaskEditorAction
    data class Big3Toggled(val enabled: Boolean) : TaskEditorAction
    data class ReminderToggled(val enabled: Boolean) : TaskEditorAction
    data class NewSubtaskTextChanged(val text: String) : TaskEditorAction
    data object AddSubtask : TaskEditorAction
    data class ToggleSubtask(val localId: String) : TaskEditorAction
    data class RemoveSubtask(val localId: String) : TaskEditorAction
    data object ClearGentleMessage : TaskEditorAction
}

fun reduceTaskEditorState(
    state: TaskEditorUiState,
    action: TaskEditorAction,
    todayEpochDay: Long,
): TaskEditorUiState = when (action) {
    is TaskEditorAction.TitleChanged -> state.copy(title = action.value, gentleMessageRes = null)
    is TaskEditorAction.NotesChanged -> state.copy(notes = action.value)
    is TaskEditorAction.AreaSelected -> {
        val next = if (state.areaId == action.areaId) null else action.areaId
        state.copy(areaId = next)
    }
    is TaskEditorAction.DatePicked -> {
        if (action.epochDay == null) {
            state.copy(scheduledEpochDay = null, startMinute = null, isBig3 = false)
        } else {
            state.copy(scheduledEpochDay = action.epochDay)
        }
    }
    is TaskEditorAction.TimePicked -> {
        if (action.minuteOfDay == null) {
            state.copy(startMinute = null)
        } else {
            state.copy(
                scheduledEpochDay = state.scheduledEpochDay ?: todayEpochDay,
                startMinute = action.minuteOfDay,
            )
        }
    }
    is TaskEditorAction.DurationSelected -> state.copy(durationMin = action.minutes.coerceAtLeast(1))
    is TaskEditorAction.EstimateChanged -> {
        val digitsOnly = action.text.filter { it.isDigit() }.take(4)
        state.copy(estimateText = digitsOnly)
    }
    TaskEditorAction.ApplyBufferedDuration -> {
        val buffered = state.bufferedPlanMin
        if (buffered != null) state.copy(durationMin = buffered) else state
    }
    is TaskEditorAction.Big3Toggled -> {
        if (action.enabled) {
            state.copy(
                isBig3 = true,
                scheduledEpochDay = state.scheduledEpochDay ?: todayEpochDay,
                gentleMessageRes = null,
            )
        } else {
            state.copy(isBig3 = false, gentleMessageRes = null)
        }
    }
    is TaskEditorAction.ReminderToggled -> state.copy(reminderEnabled = action.enabled)
    is TaskEditorAction.NewSubtaskTextChanged -> state.copy(newSubtaskText = action.text)
    TaskEditorAction.AddSubtask -> {
        val trimmed = state.newSubtaskText.trim()
        if (trimmed.isEmpty()) {
            state
        } else {
            state.copy(
                subtasks = state.subtasks + SubtaskDraft(title = trimmed),
                newSubtaskText = "",
            )
        }
    }
    is TaskEditorAction.ToggleSubtask -> state.copy(
        subtasks = state.subtasks.map { sub ->
            if (sub.localId == action.localId) sub.copy(isDone = !sub.isDone) else sub
        },
    )
    is TaskEditorAction.RemoveSubtask -> state.copy(
        subtasks = state.subtasks.filterNot { it.localId == action.localId },
    )
    TaskEditorAction.ClearGentleMessage -> state.copy(gentleMessageRes = null)
}

data class PreparedTaskSave(
    val task: TaskEntity,
    val subtasksToSave: List<TaskEntity>,
    val subtaskIdsToDelete: List<Long>,
)

fun buildTaskSavePayload(state: TaskEditorUiState, nowMillis: Long): PreparedTaskSave {
    val resolvedStatus = when {
        state.originalStatus == TaskStatus.DONE -> TaskStatus.DONE
        state.scheduledEpochDay != null -> TaskStatus.PLANNED
        else -> TaskStatus.INBOX
    }
    val parent = TaskEntity(
        id = state.taskId,
        title = state.title.trim(),
        notes = state.notes.trim(),
        areaId = state.areaId,
        status = resolvedStatus,
        isBig3 = state.isBig3 && state.scheduledEpochDay != null,
        scheduledEpochDay = state.scheduledEpochDay,
        startMinute = if (state.scheduledEpochDay != null) state.startMinute else null,
        durationMin = state.durationMin.coerceAtLeast(1),
        estimateMin = state.estimateText.toIntOrNull()?.takeIf { it > 0 },
        travelMin = state.travelMin,
        parentTaskId = null,
        rolledOverCount = state.originalRolledOverCount,
        reminderEnabled = state.reminderEnabled,
        completedAtMillis = state.originalCompletedAtMillis,
        createdAtMillis = state.originalCreatedAtMillis.takeIf { it > 0L } ?: nowMillis,
    )
    val keptIds = state.subtasks.mapNotNull { it.existingTaskId }.toSet()
    val deletedIds = state.originalSubtaskIds.filterNot { it in keptIds }
    val subtasks = state.subtasks.mapIndexed { index, sub ->
        TaskEntity(
            id = sub.existingTaskId ?: 0L,
            title = sub.title.trim(),
            status = if (sub.isDone) TaskStatus.DONE else TaskStatus.PLANNED,
            parentTaskId = state.taskId,
            completedAtMillis = if (sub.isDone) nowMillis else null,
            createdAtMillis = nowMillis + index,
        )
    }
    return PreparedTaskSave(parent, subtasks, deletedIds)
}
