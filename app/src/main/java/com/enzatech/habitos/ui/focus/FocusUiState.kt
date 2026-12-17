package com.enzatech.habitos.ui.focus

enum class FocusPhase {
    LOADING,
    RUNNING,
    PAUSED,
    FINISHED,
}

data class FocusUiState(
    val title: String = "",
    val plannedMin: Int = 25,
    val remainingMs: Long = 25 * 60_000L,
    val formattedTime: String = "25:00",
    val phase: FocusPhase = FocusPhase.LOADING,
    val isBreak: Boolean = false,
    val showStuckSheet: Boolean = false,
    val customStepText: String = "",
) {
    val progress: Float
        get() {
            val totalMs = (plannedMin.coerceAtLeast(1) * 60_000L).toFloat()
            return (remainingMs.toFloat() / totalMs).coerceIn(0f, 1f)
        }
}

sealed interface FocusEvent {
    data object NavigateBack : FocusEvent
    data class NavigateToTask(val taskId: Long) : FocusEvent
}
