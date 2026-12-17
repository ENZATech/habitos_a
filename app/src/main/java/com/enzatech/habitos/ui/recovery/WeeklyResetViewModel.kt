package com.enzatech.habitos.ui.recovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.domain.WeeklyResetScheduleHelper
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * ViewModel for the Weekly Reset flow: week wins, open task triage, and Monday Big 3.
 */
class WeeklyResetViewModel(
    private val taskRepository: TaskRepository,
    areaRepository: AreaRepository,
) : ViewModel() {
    private val today = LocalDate.now()
    private val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    private val weekStartEpochDay = weekStart.toEpochDay()
    private val weekEndEpochDay = weekStart.plusDays(6L).toEpochDay()
    private val mondayEpochDay = WeeklyResetScheduleHelper.upcomingMondayEpochDay(today)

    private val _events = Channel<WeeklyResetEvent>(Channel.BUFFERED)
    val events: Flow<WeeklyResetEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<WeeklyResetUiState> = combine(
        taskRepository.observeTasksInRange(weekStartEpochDay, weekEndEpochDay),
        taskRepository.observeTasksForDay(mondayEpochDay),
        areaRepository.observeAreas(),
    ) { weekTasks, mondayRaw, areas ->
        val areaById = areas.associateBy { it.id }
        val topWeekTasks = weekTasks.filter { it.parentTaskId == null }
        val doneCount = topWeekTasks.count { it.status == TaskStatus.DONE }

        val openTasks = topWeekTasks
            .filter { it.status == TaskStatus.PLANNED }
            .sortedWith(
                compareBy<TaskEntity> { it.scheduledEpochDay ?: Long.MAX_VALUE }
                    .thenBy { it.startMinute ?: Int.MAX_VALUE }
                    .thenBy { it.createdAtMillis },
            )
            .map { task ->
                TodayTaskItem(
                    task = task,
                    area = task.areaId?.let(areaById::get),
                )
            }

        val mondayTasks = mondayRaw
            .filter { it.parentTaskId == null && it.status != TaskStatus.SKIPPED }
            .sortedWith(
                compareBy<TaskEntity> { it.startMinute ?: Int.MAX_VALUE }
                    .thenBy { it.createdAtMillis },
            )
            .map { task ->
                TodayTaskItem(
                    task = task,
                    area = task.areaId?.let(areaById::get),
                )
            }

        WeeklyResetUiState(
            doneThisWeekCount = doneCount,
            openTasksThisWeek = openTasks,
            mondayTasks = mondayTasks,
            areas = areas,
            mondayEpochDay = mondayEpochDay,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = WeeklyResetUiState(mondayEpochDay = mondayEpochDay),
    )

    fun keepForNextWeek(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.updateTask(
                task.copy(
                    scheduledEpochDay = mondayEpochDay,
                    startMinute = null,
                    status = TaskStatus.PLANNED,
                    isBig3 = false,
                ),
            )
        }
    }

    fun dropTask(task: TaskEntity) {
        viewModelScope.launch {
            taskRepository.updateTask(
                task.copy(
                    status = TaskStatus.SKIPPED,
                    isBig3 = false,
                ),
            )
        }
    }

    fun toggleMondayBig3(task: TaskEntity) {
        viewModelScope.launch {
            if (task.isBig3) {
                taskRepository.updateTask(task.copy(isBig3 = false))
            } else {
                val count = taskRepository.countBig3ForDay(mondayEpochDay, excludeTaskId = task.id)
                if (count >= 3) {
                    _events.trySend(WeeklyResetEvent.GentleMessage(R.string.editor_big3_limit))
                } else {
                    taskRepository.updateTask(task.copy(isBig3 = true))
                }
            }
        }
    }
}
