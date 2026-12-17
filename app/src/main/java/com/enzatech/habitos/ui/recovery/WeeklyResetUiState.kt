package com.enzatech.habitos.ui.recovery

import androidx.annotation.StringRes
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.domain.TodayTaskItem

data class WeeklyResetUiState(
    val doneThisWeekCount: Int = 0,
    val openTasksThisWeek: List<TodayTaskItem> = emptyList(),
    val mondayTasks: List<TodayTaskItem> = emptyList(),
    val areas: List<LifeAreaEntity> = emptyList(),
    val mondayEpochDay: Long = 0L,
    val isLoading: Boolean = true,
) {
    val mondayBig3Count: Int
        get() = mondayTasks.count { it.task.isBig3 }
}

sealed interface WeeklyResetEvent {
    data class GentleMessage(@param:StringRes val messageRes: Int) : WeeklyResetEvent
}
