package com.enzatech.habitos.ui.onboarding

data class OnboardingUiState(
    val pageCount: Int = 3,
    val currentPage: Int = 0,
    val isCompleting: Boolean = false,
)

sealed interface OnboardingEvent {
    data object RequestNotificationPermissionThenFinish : OnboardingEvent
    data object FinishImmediately : OnboardingEvent
}
