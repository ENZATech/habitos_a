package com.enzatech.habitos.ui.plan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.UserSettings
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.NextFreeSlotFinder
import com.enzatech.habitos.domain.TimelineLayoutCalculator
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * ViewModel for the weekly Plan tab: week strip, day timeline, scheduling, and block moves.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlanViewModel(
    private val taskRepository: TaskRepository,
    private val areaRepository: AreaRepository,
    private val settingsStore: SettingsStore,
    private val onReminderTaskSaved: () -> Unit = {},
) : ViewModel() {
    private val selectedEpochDay = MutableStateFlow(LocalDate.now().toEpochDay())
    private val editorState = MutableStateFlow<TaskEditorUiState?>(null)
    private val menuTaskId = MutableStateFlow<Long?>(null)

    private val _events = Channel<PlanEvent>(Channel.BUFFERED)
    val events: Flow<PlanEvent> = _events.receiveAsFlow()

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

    private val weekWindowTasksFlow: Flow<List<TaskEntity>> = selectedEpochDay
        .map { NextFreeSlotFinder.weekStartEpochDay(it) }
        .distinctUntilChanged()
        .flatMapLatest { weekStart ->
            taskRepository.observeTasksInRange(weekStart - 7L, weekStart + 13L)
        }

    private val selectedDayTasksFlow: Flow<List<TaskEntity>> = selectedEpochDay
        .flatMapLatest { epochDay -> taskRepository.observeTasksForDay(epochDay) }

    val uiState: StateFlow<PlanUiState> = combine(
        timeFlow,
        selectedEpochDay,
        weekWindowTasksFlow,
        selectedDayTasksFlow,
        areaRepository.observeAreas(),
        taskRepository.observeSubtaskCounts(),
        settingsStore.settings,
        editorState,
        menuTaskId,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val now = values[0] as LocalDateTime
        val selectedDay = values[1] as Long
        @Suppress("UNCHECKED_CAST")
        val weekTasks = values[2] as List<TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val dayTasks = values[3] as List<TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val areas = values[4] as List<LifeAreaEntity>
        @Suppress("UNCHECKED_CAST")
        val subtaskCounts = values[5] as Map<Long, Int>
        val settings = values[6] as UserSettings
        val editor = values[7] as TaskEditorUiState?
        val activeMenuTaskId = values[8] as Long?

        val todayEpoch = now.toLocalDate().toEpochDay()
        val minuteOfDay = now.hour * 60 + now.minute
        val areaById = areas.associateBy { it.id }

        val daysWithTasks = weekTasks
            .asSequence()
            .filter { it.status != TaskStatus.SKIPPED && it.scheduledEpochDay != null }
            .mapNotNull { it.scheduledEpochDay }
            .toSet()

        val layout = TimelineLayoutCalculator.compute(
            tasks = dayTasks,
            areaById = areaById,
            subtaskCounts = subtaskCounts,
        )

        PlanUiState(
            todayEpochDay = todayEpoch,
            selectedEpochDay = selectedDay,
            weekStartEpochDay = NextFreeSlotFinder.weekStartEpochDay(selectedDay),
            currentMinuteOfDay = minuteOfDay,
            daysWithTasks = daysWithTasks,
            timelineLayout = layout,
            areas = areas,
            bufferMultiplier = settings.bufferMultiplier,
            editorState = editor,
            menuTaskId = activeMenuTaskId,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlanUiState(),
    )

    fun selectDay(epochDay: Long) {
        selectedEpochDay.value = epochDay
        menuTaskId.value = null
    }

    fun onWeekOffsetChanged(offsetWeeksFromToday: Int) {
        val today = LocalDate.now().toEpochDay()
        val currentWeekStart = NextFreeSlotFinder.weekStartEpochDay(selectedEpochDay.value)
        val targetWeekStart = NextFreeSlotFinder.weekStartEpochDay(today) + offsetWeeksFromToday * 7L
        if (currentWeekStart != targetWeekStart) {
            val dayOfWeekOffset = (selectedEpochDay.value - currentWeekStart).coerceIn(0L, 6L)
            selectedEpochDay.value = targetWeekStart + dayOfWeekOffset
            menuTaskId.value = null
        }
    }

    fun jumpToToday() {
        selectedEpochDay.value = LocalDate.now().toEpochDay()
        menuTaskId.value = null
    }

    fun openNewTaskEditor() {
        editorState.value = TaskEditorUiState.forNewTask(
            scheduledEpochDay = selectedEpochDay.value,
            bufferMultiplier = uiState.value.bufferMultiplier,
        )
    }

    fun openEditTaskEditor(task: TaskEntity) {
        menuTaskId.value = null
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
            val targetDay = current.scheduledEpochDay ?: selectedEpochDay.value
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

    fun openBlockMenu(task: TaskEntity) {
        menuTaskId.value = task.id
    }

    fun dismissBlockMenu() {
        menuTaskId.value = null
    }

    fun moveToTomorrow(task: TaskEntity) {
        menuTaskId.value = null
        viewModelScope.launch {
            val tomorrow = LocalDate.now().plusDays(1).toEpochDay()
            taskRepository.updateTask(
                task.copy(
                    status = TaskStatus.PLANNED,
                    scheduledEpochDay = tomorrow,
                ),
            )
            _events.trySend(PlanEvent.MovedToTomorrow(task.title))
        }
    }

    fun moveToNextFreeSlot(task: TaskEntity) {
        menuTaskId.value = null
        viewModelScope.launch {
            val now = LocalDateTime.now()
            val today = now.toLocalDate().toEpochDay()
            val currentMinute = now.hour * 60 + now.minute
            val startDay = selectedEpochDay.value
            val upcomingTasks = taskRepository.getTasksInRange(startDay, startDay + 14L)
            val tasksByDay = upcomingTasks
                .filter { it.scheduledEpochDay != null }
                .groupBy { it.scheduledEpochDay!! }

            val slot = NextFreeSlotFinder.findNextFreeSlot(
                durationMin = task.durationMin,
                startEpochDay = startDay,
                todayEpochDay = today,
                currentMinuteOfDay = currentMinute,
                tasksByDay = tasksByDay,
                excludeTaskId = task.id,
            )
            if (slot == null) {
                _events.trySend(PlanEvent.GentleMessage(R.string.plan_no_free_slot_msg))
                return@launch
            }
            taskRepository.updateTask(
                task.copy(
                    status = TaskStatus.PLANNED,
                    scheduledEpochDay = slot.epochDay,
                    startMinute = slot.startMinute,
                ),
            )
            _events.trySend(
                PlanEvent.MovedToSlot(
                    title = task.title,
                    epochDay = slot.epochDay,
                    startMinute = slot.startMinute,
                    sameDay = slot.epochDay == startDay,
                ),
            )
        }
    }
}
