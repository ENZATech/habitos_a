package com.enzatech.habitos.ui.focus

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.FocusStatus
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.repo.FocusRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.FocusCompletionHook
import com.enzatech.habitos.domain.FocusTimerCalculator
import com.enzatech.habitos.domain.TaskCompletionHook
import com.enzatech.habitos.notifications.ReminderScheduler
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

/**
 * ViewModel for full-screen Focus mode backed by system-clock timestamps in Room.
 */
class FocusViewModel(
    private val taskId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val focusRepository: FocusRepository,
    private val taskCompletionHook: TaskCompletionHook,
    private val focusCompletionHook: FocusCompletionHook,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    private companion object {
        const val KEY_ACTIVE_SESSION_ID = "activeSessionId"
        const val KEY_IS_BREAK = "isBreak"
    }

    private val sessionMutex = Mutex()
    private val currentTask = MutableStateFlow<TaskEntity?>(null)
    private val currentSession = MutableStateFlow<FocusSessionEntity?>(null)
    private val nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val isBreakFlow = MutableStateFlow(savedStateHandle.get<Boolean>(KEY_IS_BREAK) ?: false)
    private val showStuckSheet = MutableStateFlow(false)
    private val customStepText = MutableStateFlow("")

    private val _events = Channel<FocusEvent>(Channel.BUFFERED)
    val events: Flow<FocusEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<FocusUiState> = combine(
        currentTask,
        currentSession,
        nowMillis,
        isBreakFlow,
        showStuckSheet,
        customStepText,
    ) { values ->
        val task = values[0] as TaskEntity?
        val session = values[1] as FocusSessionEntity?
        val now = values[2] as Long
        val isBreak = values[3] as Boolean
        val stuckOpen = values[4] as Boolean
        val customStep = values[5] as String

        if (session == null) {
            FocusUiState(
                title = task?.title.orEmpty(),
                isBreak = isBreak,
                phase = FocusPhase.LOADING,
            )
        } else {
            val remaining = FocusTimerCalculator.computeRemainingMs(session, now)
            val phase = when (session.status) {
                FocusStatus.RUNNING -> if (remaining <= 0L) FocusPhase.FINISHED else FocusPhase.RUNNING
                FocusStatus.PAUSED -> FocusPhase.PAUSED
                FocusStatus.DONE, FocusStatus.ABANDONED -> FocusPhase.FINISHED
            }
            FocusUiState(
                title = if (isBreak) "" else task?.title.orEmpty(),
                plannedMin = session.plannedMin,
                remainingMs = remaining,
                formattedTime = FocusTimerCalculator.formatMmSs(remaining),
                phase = phase,
                isBreak = isBreak,
                showStuckSheet = stuckOpen,
                customStepText = customStep,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = FocusUiState(),
    )

    init {
        viewModelScope.launch {
            restoreOrStartSession()
        }
        viewModelScope.launch {
            while (isActive) {
                delay(250L)
                syncClock()
            }
        }
    }

    private suspend fun restoreOrStartSession() = sessionMutex.withLock {
        val loadedTask = if (taskId > 0L) taskRepository.getTaskById(taskId) else null
        currentTask.value = loadedTask
        val now = System.currentTimeMillis()
        nowMillis.value = now

        val savedSessionId = savedStateHandle.get<Long>(KEY_ACTIVE_SESSION_ID)
        val savedSession = savedSessionId?.let { focusRepository.getSessionById(it) }
        if (savedSession != null) {
            attachRestoredSession(savedSession, now)
            return@withLock
        }

        val active = focusRepository.getActiveSession()
        if (active != null && (active.taskId == loadedTask?.id || (isBreakFlow.value && active.taskId == null))) {
            savedStateHandle[KEY_ACTIVE_SESSION_ID] = active.id
            attachRestoredSession(active, now)
            return@withLock
        }

        if (active != null) {
            focusRepository.updateSession(active.copy(status = FocusStatus.ABANDONED))
        }

        val plannedMin = (loadedTask?.durationMin ?: 25).coerceAtLeast(1)
        val fresh = FocusSessionEntity(
            taskId = loadedTask?.id,
            startedAtMillis = now,
            plannedMin = plannedMin,
            endAtMillis = now + plannedMin * FocusTimerCalculator.MILLIS_PER_MINUTE,
            status = FocusStatus.RUNNING,
        )
        val newId = focusRepository.startSession(fresh)
        val persisted = fresh.copy(id = newId)
        savedStateHandle[KEY_ACTIVE_SESSION_ID] = newId
        savedStateHandle[KEY_IS_BREAK] = false
        isBreakFlow.value = false
        currentSession.value = persisted
        reminderScheduler.scheduleFocusFinishAlarm(
            taskId = persisted.taskId,
            triggerAtMillis = persisted.endAtMillis,
            plannedMin = persisted.plannedMin,
        )
    }

    private suspend fun attachRestoredSession(session: FocusSessionEntity, now: Long) {
        if (FocusTimerCalculator.isSessionExpired(session, now)) {
            val done = session.copy(status = FocusStatus.DONE)
            focusRepository.updateSession(done)
            if (!isBreakFlow.value) {
                focusCompletionHook.onFocusCompleted(done)
            }
            currentSession.value = done
        } else {
            currentSession.value = session
            if (session.status == FocusStatus.RUNNING) {
                reminderScheduler.scheduleFocusFinishAlarm(
                    taskId = session.taskId,
                    triggerAtMillis = session.endAtMillis,
                    plannedMin = session.plannedMin,
                )
            }
        }
    }

    private suspend fun syncClock() = sessionMutex.withLock {
        val session = currentSession.value ?: return@withLock
        if (session.status != FocusStatus.RUNNING) return@withLock
        val now = System.currentTimeMillis()
        nowMillis.value = now
        if (FocusTimerCalculator.isSessionExpired(session, now)) {
            val done = session.copy(status = FocusStatus.DONE)
            focusRepository.updateSession(done)
            if (!isBreakFlow.value) {
                focusCompletionHook.onFocusCompleted(done)
            }
            currentSession.value = done
        }
    }

    fun togglePauseResume() {
        viewModelScope.launch {
            sessionMutex.withLock {
                val session = currentSession.value ?: return@withLock
                val now = System.currentTimeMillis()
                nowMillis.value = now
                val updated = when (session.status) {
                    FocusStatus.RUNNING -> FocusTimerCalculator.pauseSession(session, now)
                    FocusStatus.PAUSED -> FocusTimerCalculator.resumeSession(session, now)
                    FocusStatus.DONE, FocusStatus.ABANDONED -> return@withLock
                }
                focusRepository.updateSession(updated)
                currentSession.value = updated
                if (updated.status == FocusStatus.RUNNING) {
                    reminderScheduler.scheduleFocusFinishAlarm(
                        taskId = updated.taskId,
                        triggerAtMillis = updated.endAtMillis,
                        plannedMin = updated.plannedMin,
                    )
                } else {
                    reminderScheduler.cancelFocusFinishAlarm()
                }
            }
        }
    }

    fun addFiveMinutes() {
        viewModelScope.launch {
            sessionMutex.withLock {
                val session = currentSession.value ?: return@withLock
                val now = System.currentTimeMillis()
                nowMillis.value = now
                val updated = FocusTimerCalculator.addMinutes(session, 5, now)
                if (updated != session) {
                    focusRepository.updateSession(updated)
                    currentSession.value = updated
                    if (updated.status == FocusStatus.RUNNING) {
                        reminderScheduler.scheduleFocusFinishAlarm(
                            taskId = updated.taskId,
                            triggerAtMillis = updated.endAtMillis,
                            plannedMin = updated.plannedMin,
                        )
                    }
                }
            }
        }
    }

    fun markDone() {
        viewModelScope.launch {
            sessionMutex.withLock {
                reminderScheduler.cancelFocusFinishAlarm()
                val session = currentSession.value
                if (session != null && session.status != FocusStatus.DONE) {
                    val doneSession = session.copy(status = FocusStatus.DONE)
                    focusRepository.updateSession(doneSession)
                    currentSession.value = doneSession
                }
                if (!isBreakFlow.value) {
                    currentTask.value?.let { task ->
                        if (task.status != TaskStatus.DONE) {
                            val completedTask = task.copy(
                                status = TaskStatus.DONE,
                                completedAtMillis = System.currentTimeMillis(),
                            )
                            taskRepository.updateTask(completedTask)
                            taskCompletionHook.onTaskCompleted(completedTask)
                        }
                    }
                }
            }
            _events.trySend(FocusEvent.NavigateBack)
        }
    }

    fun openStuckSheet() {
        showStuckSheet.value = true
    }

    fun dismissStuckSheet() {
        showStuckSheet.value = false
    }

    fun onCustomStepTextChanged(text: String) {
        customStepText.value = text
    }

    fun startSmallerStep(title: String, durationMin: Int) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        showStuckSheet.value = false
        customStepText.value = ""

        viewModelScope.launch {
            val newTaskId = sessionMutex.withLock {
                reminderScheduler.cancelFocusFinishAlarm()
                val session = currentSession.value
                if (session != null &&
                    (session.status == FocusStatus.RUNNING || session.status == FocusStatus.PAUSED)
                ) {
                    focusRepository.updateSession(session.copy(status = FocusStatus.ABANDONED))
                }
                val parent = currentTask.value
                val rootParentId = parent?.parentTaskId ?: parent?.id
                val today = LocalDate.now().toEpochDay()
                val subtask = TaskEntity(
                    title = trimmed,
                    areaId = parent?.areaId,
                    status = TaskStatus.PLANNED,
                    scheduledEpochDay = parent?.scheduledEpochDay ?: today,
                    durationMin = durationMin.coerceIn(2, 5),
                    parentTaskId = rootParentId,
                    reminderEnabled = false,
                    createdAtMillis = System.currentTimeMillis(),
                )
                taskRepository.addTask(subtask)
            }
            _events.trySend(FocusEvent.NavigateToTask(newTaskId))
        }
    }

    fun startBreak() {
        viewModelScope.launch {
            sessionMutex.withLock {
                val now = System.currentTimeMillis()
                nowMillis.value = now
                val breakSession = FocusSessionEntity(
                    taskId = null,
                    startedAtMillis = now,
                    plannedMin = 5,
                    endAtMillis = now + 5 * FocusTimerCalculator.MILLIS_PER_MINUTE,
                    status = FocusStatus.RUNNING,
                )
                val newId = focusRepository.startSession(breakSession)
                savedStateHandle[KEY_ACTIVE_SESSION_ID] = newId
                savedStateHandle[KEY_IS_BREAK] = true
                isBreakFlow.value = true
                currentSession.value = breakSession.copy(id = newId)
                reminderScheduler.scheduleFocusFinishAlarm(
                    taskId = null,
                    triggerAtMillis = breakSession.endAtMillis,
                    plannedMin = 5,
                )
            }
        }
    }

    fun goToNextTask() {
        viewModelScope.launch {
            val today = LocalDate.now().toEpochDay()
            val candidates = taskRepository.getTasksForDay(today)
            val next = candidates
                .filter { it.id != taskId && it.status == TaskStatus.PLANNED }
                .sortedWith(
                    compareByDescending<TaskEntity> { it.isBig3 }
                        .thenBy { it.startMinute ?: Int.MAX_VALUE }
                        .thenBy { it.createdAtMillis },
                )
                .firstOrNull()
            if (next != null) {
                _events.trySend(FocusEvent.NavigateToTask(next.id))
            } else {
                _events.trySend(FocusEvent.NavigateBack)
            }
        }
    }
}
