package com.enzatech.habitos.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAction
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorUiState
import com.enzatech.habitos.ui.components.taskeditor.buildTaskSavePayload
import com.enzatech.habitos.ui.components.taskeditor.reduceTaskEditorState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * ViewModel for the Inbox brain-dump screen and task editor modal.
 */
class InboxViewModel(
    private val taskRepository: TaskRepository,
    private val areaRepository: AreaRepository,
    private val settingsStore: SettingsStore,
    private val onReminderTaskSaved: () -> Unit = {},
) : ViewModel() {
    private data class DeletedSnapshot(
        val task: TaskEntity,
        val subtasks: List<TaskEntity>,
    )

    private val captureText = MutableStateFlow("")
    private val editorState = MutableStateFlow<TaskEditorUiState?>(null)
    private var lastDeleted: DeletedSnapshot? = null

    private val _events = Channel<InboxEvent>(Channel.BUFFERED)
    val events: Flow<InboxEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<InboxUiState> = combine(
        captureText,
        taskRepository.observeInboxTasks(),
        areaRepository.observeAreas(),
        taskRepository.observeSubtaskCounts(),
        settingsStore.settings,
        editorState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val text = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val tasks = values[1] as List<TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val areas = values[2] as List<com.enzatech.habitos.data.db.LifeAreaEntity>
        @Suppress("UNCHECKED_CAST")
        val subtaskCounts = values[3] as Map<Long, Int>
        val settings = values[4] as com.enzatech.habitos.data.prefs.UserSettings
        val editor = values[5] as TaskEditorUiState?

        val areaById = areas.associateBy { it.id }
        InboxUiState(
            captureText = text,
            tasks = tasks.map { task ->
                InboxTaskItem(
                    task = task,
                    area = task.areaId?.let(areaById::get),
                    subtaskCount = subtaskCounts[task.id] ?: 0,
                )
            },
            areas = areas,
            bufferMultiplier = settings.bufferMultiplier,
            editorState = editor,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = InboxUiState(),
    )

    fun onCaptureTextChanged(text: String) {
        captureText.value = text
    }

    fun submitCapture() {
        val trimmed = captureText.value.trim()
        if (trimmed.isEmpty()) return
        captureText.value = ""
        insertInboxTask(trimmed)
    }

    fun submitSpeechCapture(spokenText: String) {
        val trimmed = spokenText.trim()
        if (trimmed.isEmpty()) return
        insertInboxTask(trimmed)
    }

    private fun insertInboxTask(title: String) {
        viewModelScope.launch {
            taskRepository.addTask(
                TaskEntity(
                    title = title,
                    status = TaskStatus.INBOX,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun scheduleForToday(task: TaskEntity) {
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            taskRepository.updateTask(
                task.copy(
                    status = TaskStatus.PLANNED,
                    scheduledEpochDay = today,
                ),
            )
            _events.trySend(InboxEvent.ShowScheduledToday(task.title))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            val subtasks = taskRepository.getSubtasks(task.id)
            lastDeleted = DeletedSnapshot(task = task, subtasks = subtasks)
            taskRepository.deleteTask(task.id)
            _events.trySend(InboxEvent.ShowUndoDelete(task.title))
        }
    }

    fun undoLastDelete() {
        val snapshot = lastDeleted ?: return
        lastDeleted = null
        viewModelScope.launch {
            taskRepository.restoreTask(snapshot.task, snapshot.subtasks)
        }
    }

    fun openTaskEditor(task: TaskEntity) {
        viewModelScope.launch {
            val subtasks = taskRepository.getSubtasks(task.id)
            val multiplier = uiState.value.bufferMultiplier
            editorState.value = TaskEditorUiState.fromTask(
                task = task,
                subtasks = subtasks,
                bufferMultiplier = multiplier,
            )
        }
    }

    fun dismissTaskEditor() {
        editorState.value = null
    }

    fun onEditorAction(action: TaskEditorAction) {
        val current = editorState.value ?: return
        val today = LocalDate.now().toEpochDay()
        if (action is TaskEditorAction.Big3Toggled && action.enabled) {
            val targetDay = current.scheduledEpochDay ?: today
            viewModelScope.launch {
                val count = taskRepository.countBig3ForDay(targetDay, excludeTaskId = current.taskId)
                if (count >= 3) {
                    editorState.update { state ->
                        state?.copy(isBig3 = false, gentleMessageRes = R.string.editor_big3_limit)
                    }
                } else {
                    editorState.update { state ->
                        state?.let { reduceTaskEditorState(it, action, today) }
                    }
                }
            }
            return
        }
        editorState.update { state ->
            state?.let { reduceTaskEditorState(it, action, today) }
        }
    }

    fun saveTaskEditor() {
        val current = editorState.value ?: return
        if (current.title.isBlank()) {
            editorState.value = current.copy(gentleMessageRes = R.string.editor_title_required)
            return
        }
        viewModelScope.launch {
            val targetDay = current.scheduledEpochDay
            if (current.isBig3 && targetDay != null) {
                val count = taskRepository.countBig3ForDay(targetDay, excludeTaskId = current.taskId)
                if (count >= 3) {
                    editorState.value = current.copy(
                        isBig3 = false,
                        gentleMessageRes = R.string.editor_big3_limit,
                    )
                    return@launch
                }
            }
            val payload = buildTaskSavePayload(current, System.currentTimeMillis())
            taskRepository.saveTaskWithSubtasks(
                task = payload.task,
                subtasksToSave = payload.subtasksToSave,
                subtaskIdsToDelete = payload.subtaskIdsToDelete,
            )
            if (payload.task.reminderEnabled) {
                onReminderTaskSaved()
            }
            editorState.value = null
        }
    }
}
