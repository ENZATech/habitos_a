package com.enzatech.habitos.ui.routines

import com.enzatech.habitos.data.db.RoutineStepEntity

data class RoutineRunUiState(
    val routineName: String = "",
    val steps: List<RoutineStepEntity> = emptyList(),
    val currentStepIndex: Int = 0,
    val remainingMs: Long = 0L,
    val formattedTime: String = "00:00",
    val isFinished: Boolean = false,
    val confettiBurstId: Int = 0,
    val isLoading: Boolean = true,
) {
    val currentStep: RoutineStepEntity?
        get() = steps.getOrNull(currentStepIndex)

    val stepDurationMin: Int
        get() = (currentStep?.durationMin ?: 1).coerceAtLeast(1)

    val progress: Float
        get() {
            val totalMs = (stepDurationMin * 60_000L).toFloat()
            return (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f)
        }
}

sealed interface RoutineRunEvent {
    data object NavigateBack : RoutineRunEvent
}
