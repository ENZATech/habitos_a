package com.enzatech.habitos.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineLogEntity
import com.enzatech.habitos.data.db.RoutineWithSteps
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.data.prefs.UserSettings
import com.enzatech.habitos.data.prefs.UserStats
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.BadDayPlanner
import com.enzatech.habitos.domain.RoutineScheduleHelper
import com.enzatech.habitos.domain.TaskCompletionHook
import com.enzatech.habitos.domain.TimelineLayoutCalculator
import com.enzatech.habitos.domain.TodaySectionPlanner
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAction
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorUiState
import com.enzatech.habitos.ui.components.taskeditor.buildTaskSavePayload
import com.enzatech.habitos.ui.components.taskeditor.reduceTaskEditorState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

private data class TodayRecoveryModalState(
    val showBadDayConfirmSheet: Boolean = false,
    val keepsMovingTask: TaskEntity? = null,
    val showKeepsMovingTimePicker: Boolean = false,
    val smallerStepTask: TaskEntity? = null,
    val customSmallerStepText: String = "",
)

/**
 * ViewModel for the Today screen: Big 3, Now/Next/Later, Timeline, and recovery tools.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val taskRepository: TaskRepository,
    private val areaRepository: AreaRepository,
    private val routineRepository: RoutineRepository,
    private val settingsStore: SettingsStore,
    private val statsStore: StatsStore,
    private val taskCompletionHook: TaskCompletionHook,
    private val onReminderTaskSaved: () -> Unit = {},
) : ViewModel() {
    private val viewMode = MutableStateFlow(TodayViewMode.LIST)
    private val isLaterExpanded = MutableStateFlow(false)
    private val editorState = MutableStateFlow<TaskEditorUiState?>(null)
    private val confettiBurstId = MutableStateFlow(0)
    private val recoveryModalState = MutableStateFlow(TodayRecoveryModalState())

    private val _events = Channel<TodayEvent>(Channel.BUFFERED)
    val events: Flow<TodayEvent> = _events.receiveAsFlow()

    private val timeFlow: StateFlow<LocalDateTime> = flow {
        while (true) {
            val now = LocalDateTime.now()
            emit(now)
            val millisToNextMinute = ((60 - now.second) * 1000L - now.nano / 1_000_000L)
                .coerceIn(1_000L, 60_000L)
            delay(millisToNextMinute)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LocalDateTime.now(),
    )

    private val dayTasksFlow: Flow<List<TaskEntity>> = timeFlow
        .map { it.toLocalDate().toEpochDay() }
        .distinctUntilChanged()
        .flatMapLatest { epochDay -> taskRepository.observeTasksForDay(epochDay) }

    private val dayRoutineLogsFlow: Flow<List<RoutineLogEntity>> = timeFlow
        .map { it.toLocalDate().toEpochDay() }
        .distinctUntilChanged()
        .flatMapLatest { epochDay -> routineRepository.observeLogsForDay(epochDay) }

    val uiState: StateFlow<TodayUiState> = combine(
        timeFlow,
        dayTasksFlow,
        areaRepository.observeAreas(),
        taskRepository.observeSubtaskCounts(),
        routineRepository.observeActiveRoutines(),
        settingsStore.settings,
        viewMode,
        isLaterExpanded,
        editorState,
        confettiBurstId,
        statsStore.stats,
        recoveryModalState,
        dayRoutineLogsFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val now = values[0] as LocalDateTime
        @Suppress("UNCHECKED_CAST")
        val dayTasks = values[1] as List<TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val areas = values[2] as List<LifeAreaEntity>
        @Suppress("UNCHECKED_CAST")
        val subtaskCounts = values[3] as Map<Long, Int>
        @Suppress("UNCHECKED_CAST")
        val routines = values[4] as List<RoutineWithSteps>
        val settings = values[5] as UserSettings
        val mode = values[6] as TodayViewMode
        val laterExpanded = values[7] as Boolean
        val editor = values[8] as TaskEditorUiState?
        val burstId = values[9] as Int
        val stats = values[10] as UserStats
        val recovery = values[11] as TodayRecoveryModalState
        @Suppress("UNCHECKED_CAST")
        val routineLogs = values[12] as List<RoutineLogEntity>

        val todayDate = now.toLocalDate()
        val epochDay = todayDate.toEpochDay()
        val minuteOfDay = now.hour * 60 + now.minute
        val areaById = areas.associateBy { it.id }
        val isBadDay = stats.badDayEpochDay == epochDay

        val baseVisible = dayTasks.filter { it.status != TaskStatus.SKIPPED }
        val visibleTasks = if (isBadDay) {
            val doneIds = baseVisible.filter { it.status == TaskStatus.DONE }.map { it.id }.toSet()
            val keptIds = BadDayPlanner.partitionForBadDay(baseVisible).kept.map { it.id }.toSet()
            baseVisible.filter { it.id in doneIds || it.id in keptIds }
        } else {
            baseVisible
        }
        val doneCount = visibleTasks.count { it.status == TaskStatus.DONE }
        val sections = TodaySectionPlanner.plan(visibleTasks, areaById, subtaskCounts, minuteOfDay)
        val timeline = TimelineLayoutCalculator.compute(visibleTasks, areaById, subtaskCounts)

        val routinesToday = routines
            .filter { item ->
                RoutineScheduleHelper.isScheduledOn(item.routine.daysMask, todayDate) &&
                    (!isBadDay || item.routine.isEssential)
            }
            .map { item ->
                TodayRoutineItem(
                    routine = item.routine,
                    area = item.routine.areaId?.let(areaById::get),
                    stepCount = item.steps.size,
                    totalMinutes = item.steps.sumOf { it.durationMin },
                )
            }
        val finishedRoutineIds = routineLogs.filter { it.finished }.map { it.routineId }.toSet()
        val allRoutinesFinishedToday = routinesToday.isNotEmpty() &&
            routinesToday.all { it.routine.id in finishedRoutineIds }

        TodayUiState(
            epochDay = epochDay,
            currentMinuteOfDay = minuteOfDay,
            viewMode = mode,
            doneCount = doneCount,
            totalCount = visibleTasks.size,
            big3 = sections.big3,
            nowTask = sections.nowTask,
            nextTask = sections.nextTask,
            laterTasks = sections.laterTasks,
            isLaterExpanded = laterExpanded,
            routinesToday = routinesToday,
            timelineLayout = timeline,
            areas = areas,
            bufferMultiplier = settings.bufferMultiplier,
            editorState = editor,
            confettiBurstId = burstId,
            isBadDay = isBadDay,
            showBadDayConfirmSheet = recovery.showBadDayConfirmSheet,
            keepsMovingTask = recovery.keepsMovingTask,
            showKeepsMovingTimePicker = recovery.showKeepsMovingTimePicker,
            smallerStepTask = recovery.smallerStepTask,
            customSmallerStepText = recovery.customSmallerStepText,
            allRoutinesFinishedToday = allRoutinesFinishedToday,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TodayUiState(),
    )

    fun setViewMode(mode: TodayViewMode) {
        viewMode.value = mode
    }

    fun toggleLaterExpanded() {
        isLaterExpanded.update { !it }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            if (task.status == TaskStatus.DONE) {
                val restored = if (task.scheduledEpochDay != null) TaskStatus.PLANNED else TaskStatus.INBOX
                taskRepository.updateTask(task.copy(status = restored, completedAtMillis = null))
            } else {
                val beforeStats = statsStore.stats.first()
                val completed = task.copy(
                    status = TaskStatus.DONE,
                    completedAtMillis = System.currentTimeMillis(),
                )
                taskRepository.updateTask(completed)
                taskCompletionHook.onTaskCompleted(completed)
                if (completed.isBig3) {
                    confettiBurstId.update { it + 1 }
                }
                val afterStats = statsStore.stats.first()
                val today = LocalDate.now().toEpochDay()
                if (beforeStats.streak == 0 &&
                    beforeStats.lastSuccessEpochDay != null &&
                    afterStats.freshStartEpochDay == today &&
                    afterStats.streak == 1
                ) {
                    _events.trySend(TodayEvent.GentleMessage(R.string.rewards_fresh_start))
                }
            }
        }
    }

    fun toggleBig3(task: TaskEntity) {
        viewModelScope.launch {
            if (task.isBig3) {
                taskRepository.updateTask(task.copy(isBig3 = false))
            } else {
                val targetDay = task.scheduledEpochDay ?: LocalDate.now().toEpochDay()
                val count = taskRepository.countBig3ForDay(targetDay, excludeTaskId = task.id)
                if (count >= 3) {
                    _events.trySend(TodayEvent.GentleMessage(R.string.editor_big3_limit))
                } else {
                    taskRepository.updateTask(task.copy(isBig3 = true))
                }
            }
        }
    }

    fun openTaskEditor(task: TaskEntity) {
        viewModelScope.launch {
            val subtasks = taskRepository.getSubtasks(task.id)
            editorState.value = TaskEditorUiState.fromTask(
                task = task,
                subtasks = subtasks,
                bufferMultiplier = uiState.value.bufferMultiplier,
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
                    editorState.update {
                        it?.copy(isBig3 = false, gentleMessageRes = R.string.editor_big3_limit)
                    }
                } else {
                    editorState.update { it?.let { state -> reduceTaskEditorState(state, action, today) } }
                }
            }
            return
        }
        editorState.update { it?.let { state -> reduceTaskEditorState(state, action, today) } }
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

    fun openBadDaySheet() {
        recoveryModalState.update { it.copy(showBadDayConfirmSheet = true) }
    }

    fun dismissBadDaySheet() {
        recoveryModalState.update { it.copy(showBadDayConfirmSheet = false) }
    }

    fun confirmBadDayMode() {
        recoveryModalState.update { it.copy(showBadDayConfirmSheet = false) }
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val todayTasks = taskRepository.getTasksForDay(today)
            val partition = BadDayPlanner.partitionForBadDay(todayTasks)
            partition.movedToTomorrow.forEach { task ->
                taskRepository.updateTask(
                    task.copy(
                        scheduledEpochDay = today + 1L,
                        isBig3 = false,
                    ),
                )
            }
            statsStore.setBadDayEpochDay(today)
        }
    }

    fun turnOffBadDayMode() {
        viewModelScope.launch {
            statsStore.setBadDayEpochDay(null)
        }
    }

    fun openKeepsMovingSheet(task: TaskEntity) {
        recoveryModalState.update {
            it.copy(keepsMovingTask = task, showKeepsMovingTimePicker = false)
        }
    }

    fun dismissKeepsMovingSheet() {
        recoveryModalState.update {
            it.copy(keepsMovingTask = null, showKeepsMovingTimePicker = false)
        }
    }

    fun openKeepsMovingSmallerStep() {
        recoveryModalState.update {
            it.copy(
                smallerStepTask = it.keepsMovingTask,
                keepsMovingTask = null,
                customSmallerStepText = "",
            )
        }
    }

    fun dismissSmallerStepSheet() {
        recoveryModalState.update {
            it.copy(smallerStepTask = null, customSmallerStepText = "")
        }
    }

    fun onCustomSmallerStepChanged(text: String) {
        recoveryModalState.update { it.copy(customSmallerStepText = text) }
    }

    fun confirmSmallerStep(title: String, durationMin: Int) {
        val trimmed = title.trim()
        val parent = recoveryModalState.value.smallerStepTask ?: return
        if (trimmed.isEmpty()) return
        recoveryModalState.update {
            it.copy(smallerStepTask = null, customSmallerStepText = "")
        }
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val subtask = TaskEntity(
                title = trimmed,
                areaId = parent.areaId,
                status = TaskStatus.PLANNED,
                scheduledEpochDay = parent.scheduledEpochDay ?: today,
                durationMin = durationMin.coerceIn(2, 5),
                parentTaskId = parent.parentTaskId ?: parent.id,
                reminderEnabled = false,
                createdAtMillis = System.currentTimeMillis(),
            )
            val newId = taskRepository.addTask(subtask)
            _events.trySend(TodayEvent.LaunchFocus(newId))
        }
    }

    fun openKeepsMovingTimePicker() {
        recoveryModalState.update {
            if (it.keepsMovingTask == null) it else it.copy(showKeepsMovingTimePicker = true)
        }
    }

    fun dismissKeepsMovingTimePicker() {
        recoveryModalState.update {
            it.copy(showKeepsMovingTimePicker = false, keepsMovingTask = null)
        }
    }

    fun confirmKeepsMovingTime(minuteOfDay: Int) {
        val task = recoveryModalState.value.keepsMovingTask ?: return
        recoveryModalState.update {
            it.copy(showKeepsMovingTimePicker = false, keepsMovingTask = null)
        }
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val updated = task.copy(
                scheduledEpochDay = today,
                startMinute = minuteOfDay.coerceIn(0, 23 * 60 + 59),
                status = TaskStatus.PLANNED,
            )
            taskRepository.updateTask(updated)
            if (updated.reminderEnabled) {
                onReminderTaskSaved()
            }
            _events.trySend(
                TodayEvent.GentleFormattedMessage(R.string.keeps_moving_time_msg, task.title),
            )
        }
    }

    fun dropKeepsMovingTask() {
        val task = recoveryModalState.value.keepsMovingTask ?: return
        recoveryModalState.update {
            it.copy(keepsMovingTask = null, showKeepsMovingTimePicker = false)
        }
        viewModelScope.launch {
            taskRepository.updateTask(task.copy(status = TaskStatus.SKIPPED, isBig3 = false))
            _events.trySend(
                TodayEvent.GentleFormattedMessage(R.string.keeps_moving_dropped_msg, task.title),
            )
        }
    }
}
