package com.enzatech.habitos.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.data.prefs.SettingsStore
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the 3-screen first-run onboarding flow and initial permission request.
 */
class OnboardingViewModel(
    private val settingsStore: SettingsStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _events = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events: Flow<OnboardingEvent> = _events.receiveAsFlow()

    fun onPageSettled(page: Int) {
        _uiState.update { it.copy(currentPage = page.coerceIn(0, it.pageCount - 1)) }
    }

    fun requestFinish(shouldAskNotifications: Boolean) {
        if (_uiState.value.isCompleting) return
        _uiState.update { it.copy(isCompleting = true) }
        if (shouldAskNotifications) {
            _events.trySend(OnboardingEvent.RequestNotificationPermissionThenFinish)
        } else {
            _events.trySend(OnboardingEvent.FinishImmediately)
        }
    }

    fun markFinished(askedNotifications: Boolean) {
        viewModelScope.launch {
            if (askedNotifications) {
                settingsStore.setReminderPermissionAsked(true)
            }
            settingsStore.setOnboardingDone(true)
        }
    }
}
