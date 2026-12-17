package com.enzatech.habitos.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineLogEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.domain.FocusTimerCalculator
import com.enzatech.habitos.domain.RoutineCompletionHook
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
 * ViewModel for full-screen one-step-at-a-time routine runner with RoutineLog persistence.
 */
class RoutineRunViewModel(
    private val routineId: Long,
    private val routineRepository: RoutineRepository,
    private val routineCompletionHook: RoutineCompletionHook,
) : ViewModel() {
    private val mutex = Mutex()
    private val routineFlow = MutableStateFlow<RoutineEntity?>(null)
    private val stepsFlow = MutableStateFlow<List<RoutineStepEntity>>(emptyList())
    private val stepIndexFlow = MutableStateFlow(0)
    private val stepEndAtMillisFlow = MutableStateFlow(0L)
    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val isFinishedFlow = MutableStateFlow(false)
    private val confettiBurstIdFlow = MutableStateFlow(0)
    private val isLoadedFlow = MutableStateFlow(false)

    private var logId: Long = 0L
    private var logEpochDay: Long = LocalDate.now().toEpochDay()
    private var handledStepIds: Set<Long> = emptySet()

    private val _events = Channel<RoutineRunEvent>(Channel.BUFFERED)
    val events: Flow<RoutineRunEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<RoutineRunUiState> = combine(
        routineFlow,
        stepsFlow,
        stepIndexFlow,
        stepEndAtMillisFlow,
        nowMillisFlow,
        isFinishedFlow,
        confettiBurstIdFlow,
        isLoadedFlow,
    ) { values ->
        val routine = values[0] as RoutineEntity?
        @Suppress("UNCHECKED_CAST")
        val steps = values[1] as List<RoutineStepEntity>
        val stepIndex = values[2] as Int
        val endAt = values[3] as Long
        val now = values[4] as Long
        val finished = values[5] as Boolean
        val confetti = values[6] as Int
        val loaded = values[7] as Boolean

        val remaining = (endAt - now).coerceAtLeast(0L)
        RoutineRunUiState(
            routineName = routine?.name.orEmpty(),
            steps = steps,
            currentStepIndex = stepIndex,
            remainingMs = remaining,
            formattedTime = FocusTimerCalculator.formatMmSs(remaining),
            isFinished = finished,
            confettiBurstId = confetti,
            isLoading = !loaded,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = RoutineRunUiState(),
    )

    init {
        viewModelScope.launch {
            initializeRun()
        }
        viewModelScope.launch {
            while (isActive) {
                delay(250L)
                nowMillisFlow.value = System.currentTimeMillis()
            }
        }
    }

    private suspend fun initializeRun() = mutex.withLock {
        val loaded = routineRepository.getRoutineWithSteps(routineId)
        if (loaded == null || loaded.steps.isEmpty()) {
            isLoadedFlow.value = true
            _events.trySend(RoutineRunEvent.NavigateBack)
            return@withLock
        }

        val today = LocalDate.now().toEpochDay()
        logEpochDay = today
        val existingLog = routineRepository.getLogForDay(routineId, today)
        logId = existingLog?.id ?: 0L

        val steps = loaded.steps
        routineFlow.value = loaded.routine
        stepsFlow.value = steps

        if (existingLog != null && !existingLog.finished) {
            val savedIds = existingLog.completedStepIds
                .split(',')
                .mapNotNull { it.trim().toLongOrNull() }
                .toSet()
            val resumeIndex = steps.indexOfFirst { it.id !in savedIds }
            if (resumeIndex >= 0) {
                handledStepIds = savedIds
                startStepAt(steps, resumeIndex)
            } else {
                handledStepIds = savedIds
                isFinishedFlow.value = true
            }
        } else {
            handledStepIds = emptySet()
            if (existingLog != null && existingLog.finished) {
                logId = routineRepository.saveLog(
                    existingLog.copy(completedStepIds = "", finished = false),
                )
            }
            startStepAt(steps, 0)
        }
        isLoadedFlow.value = true
    }

    private fun startStepAt(steps: List<RoutineStepEntity>, index: Int) {
        val step = steps.getOrNull(index) ?: return
        val now = System.currentTimeMillis()
        nowMillisFlow.value = now
        stepIndexFlow.value = index
        stepEndAtMillisFlow.value = now + step.durationMin.coerceAtLeast(1) * FocusTimerCalculator.MILLIS_PER_MINUTE
    }

    fun doneStep() {
        advanceStep(awardCompletionIfFinished = true)
    }

    fun skipStep() {
        advanceStep(awardCompletionIfFinished = true)
    }

    private fun advanceStep(awardCompletionIfFinished: Boolean) {
        viewModelScope.launch {
            mutex.withLock {
                val steps = stepsFlow.value
                val index = stepIndexFlow.value
                val current = steps.getOrNull(index) ?: return@withLock
                val routine = routineFlow.value ?: return@withLock

                val updatedIds = handledStepIds + current.id
                val isLastStep = index >= steps.lastIndex
                handledStepIds = updatedIds

                logId = routineRepository.saveLog(
                    RoutineLogEntity(
                        id = logId,
                        routineId = routine.id,
                        epochDay = logEpochDay,
                        completedStepIds = updatedIds.joinToString(","),
                        finished = isLastStep,
                    ),
                )

                if (isLastStep) {
                    isFinishedFlow.value = true
                    confettiBurstIdFlow.value = confettiBurstIdFlow.value + 1
                    if (awardCompletionIfFinished) {
                        routineCompletionHook.onRoutineCompleted(routine)
                    }
                } else {
                    startStepAt(steps, index + 1)
                }
            }
        }
    }

    fun goBack() {
        viewModelScope.launch {
            mutex.withLock {
                val steps = stepsFlow.value
                val index = stepIndexFlow.value
                val routine = routineFlow.value
                if (index <= 0 || routine == null) {
                    _events.trySend(RoutineRunEvent.NavigateBack)
                    return@withLock
                }
                val prevIndex = index - 1
                val prevStep = steps[prevIndex]
                val updatedIds = handledStepIds - prevStep.id
                handledStepIds = updatedIds
                logId = routineRepository.saveLog(
                    RoutineLogEntity(
                        id = logId,
                        routineId = routine.id,
                        epochDay = logEpochDay,
                        completedStepIds = updatedIds.joinToString(","),
                        finished = false,
                    ),
                )
                startStepAt(steps, prevIndex)
            }
        }
    }
}
