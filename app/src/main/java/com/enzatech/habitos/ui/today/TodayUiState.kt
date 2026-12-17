package com.enzatech.habitos.ui.today

import androidx.annotation.StringRes
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.domain.TimelineScheduleLayout
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorUiState
import java.time.LocalDate

enum class TodayViewMode {
    LIST,
    TIMELINE,
}

data class TodayRoutineItem(
    val routine: RoutineEntity,
    val area: LifeAreaEntity? = null,
    val stepCount: Int,
    val totalMinutes: Int,
)

data class TodayUiState(
    val epochDay: Long = LocalDate.now().toEpochDay(),
    val currentMinuteOfDay: Int = 9 * 60,
    val viewMode: TodayViewMode = TodayViewMode.LIST,
    val doneCount: Int = 0,
    val totalCount: Int = 0,
    val big3: List<TodayTaskItem> = emptyList(),
    val nowTask: TodayTaskItem? = null,
    val nextTask: TodayTaskItem? = null,
    val laterTasks: List<TodayTaskItem> = emptyList(),
    val isLaterExpanded: Boolean = false,
    val routinesToday: List<TodayRoutineItem> = emptyList(),
    val timelineLayout: TimelineScheduleLayout = TimelineScheduleLayout(emptyList(), emptyList()),
    val areas: List<LifeAreaEntity> = emptyList(),
    val bufferMultiplier: Float = 1.5f,
    val editorState: TaskEditorUiState? = null,
    val confettiBurstId: Int = 0,
    val isBadDay: Boolean = false,
    val showBadDayConfirmSheet: Boolean = false,
    val keepsMovingTask: TaskEntity? = null,
    val showKeepsMovingTimePicker: Boolean = false,
    val smallerStepTask: TaskEntity? = null,
    val customSmallerStepText: String = "",
    val allRoutinesFinishedToday: Boolean = false,
    val isLoading: Boolean = true,
) {
    val progress: Float
        get() = if (totalCount <= 0) 0f else doneCount.toFloat() / totalCount.toFloat()

    val hasAnyTasks: Boolean
        get() = totalCount > 0

    val isAllDoneForToday: Boolean
        get() = (totalCount > 0 && doneCount == totalCount) ||
            (totalCount == 0 && routinesToday.isNotEmpty() && allRoutinesFinishedToday)
}

sealed interface TodayEvent {
    data class GentleMessage(@param:StringRes val messageRes: Int) : TodayEvent
    data class GentleFormattedMessage(
        @param:StringRes val messageRes: Int,
        val arg: String,
    ) : TodayEvent
    data class LaunchFocus(val taskId: Long) : TodayEvent
}
