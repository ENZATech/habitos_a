package com.enzatech.habitos.ui.inbox

import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorUiState

data class InboxTaskItem(
    val task: TaskEntity,
    val area: LifeAreaEntity? = null,
    val subtaskCount: Int = 0,
)

data class InboxUiState(
    val captureText: String = "",
    val tasks: List<InboxTaskItem> = emptyList(),
    val areas: List<LifeAreaEntity> = emptyList(),
    val bufferMultiplier: Float = 1.5f,
    val editorState: TaskEditorUiState? = null,
    val isLoading: Boolean = true,
)

sealed interface InboxEvent {
    data class ShowUndoDelete(val title: String) : InboxEvent
    data class ShowScheduledToday(val title: String) : InboxEvent
}
