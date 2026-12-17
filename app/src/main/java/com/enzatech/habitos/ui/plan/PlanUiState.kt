package com.enzatech.habitos.ui.plan

import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.domain.NextFreeSlotFinder
import com.enzatech.habitos.domain.TimelineScheduleLayout
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorUiState
import java.time.LocalDate

data class PlanUiState(
    val todayEpochDay: Long = LocalDate.now().toEpochDay(),
    val selectedEpochDay: Long = LocalDate.now().toEpochDay(),
    val weekStartEpochDay: Long = NextFreeSlotFinder.weekStartEpochDay(LocalDate.now().toEpochDay()),
    val currentMinuteOfDay: Int = 9 * 60,
    val daysWithTasks: Set<Long> = emptySet(),
    val timelineLayout: TimelineScheduleLayout = TimelineScheduleLayout(emptyList(), emptyList()),
    val areas: List<LifeAreaEntity> = emptyList(),
    val bufferMultiplier: Float = 1.5f,
    val editorState: TaskEditorUiState? = null,
    val menuTaskId: Long? = null,
    val isLoading: Boolean = true,
)

sealed interface PlanEvent {
    data class GentleMessage(val messageRes: Int) : PlanEvent
    data class MovedToTomorrow(val title: String) : PlanEvent
    data class MovedToSlot(
        val title: String,
        val epochDay: Long,
        val startMinute: Int,
        val sameDay: Boolean,
    ) : PlanEvent
}
