package com.enzatech.habitos.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.R
import com.enzatech.habitos.data.backup.BackupManager
import com.enzatech.habitos.data.backup.BackupPayload
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.ThemeMode
import com.enzatech.habitos.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * ViewModel for appearance settings, planning preferences, system reliability, and JSON backup.
 */
class SettingsViewModel(
    private val settingsStore: SettingsStore,
    private val reminderScheduler: ReminderScheduler,
    private val backupManager: BackupManager,
    initialVersionName: String,
    initialReliability: ReliabilityStatus,
) : ViewModel() {
    private val reliabilityFlow = MutableStateFlow(initialReliability)
    private val pendingImportFlow = MutableStateFlow<BackupPayload?>(null)
    private val isBusyFlow = MutableStateFlow(false)
    private val versionName = initialVersionName

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events: Flow<SettingsEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsStore.settings,
        reliabilityFlow,
        pendingImportFlow,
        isBusyFlow,
    ) { settings, reliability, pendingImport, isBusy ->
        SettingsUiState(
            themeMode = settings.themeMode,
            accentKey = settings.accentKey,
            bufferMultiplier = settings.bufferMultiplier,
            reminderLeadMin = settings.reminderLeadMin,
            reliability = reliability,
            pendingImport = pendingImport,
            isBusy = isBusy,
            versionName = versionName,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState(
            reliability = initialReliability,
            versionName = initialVersionName,
        ),
    )

    fun refreshReliability(status: ReliabilityStatus) {
        reliabilityFlow.value = status
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsStore.setThemeMode(mode)
        }
    }

    fun setAccentKey(key: AccentKey) {
        viewModelScope.launch {
            settingsStore.setAccentKey(key)
        }
    }

    fun setBufferMultiplier(rawValue: Float) {
        val snapped = ((rawValue * 4f).roundToInt() / 4f).coerceIn(1.0f, 2.0f)
        viewModelScope.launch {
            settingsStore.setBufferMultiplier(snapped)
        }
    }

    fun setReminderLeadMin(minutes: Int) {
        viewModelScope.launch {
            settingsStore.setReminderLeadMin(minutes)
            reminderScheduler.rescheduleAllFuture()
        }
    }

    fun exportBackup(writeJson: suspend (String) -> Unit) {
        viewModelScope.launch {
            isBusyFlow.value = true
            val result = runCatching {
                val json = backupManager.exportToJson()
                withContext(Dispatchers.IO) { writeJson(json) }
            }
            isBusyFlow.value = false
            _events.trySend(
                SettingsEvent.GentleMessage(
                    if (result.isSuccess) R.string.settings_export_success else R.string.settings_export_error,
                ),
            )
        }
    }

    fun inspectImportBackup(readJson: suspend () -> String) {
        viewModelScope.launch {
            isBusyFlow.value = true
            val result = runCatching {
                val raw = withContext(Dispatchers.IO) { readJson() }
                backupManager.parseBackup(raw).getOrThrow()
            }
            isBusyFlow.value = false
            result.onSuccess { payload ->
                pendingImportFlow.value = payload
            }.onFailure {
                _events.trySend(SettingsEvent.GentleMessage(R.string.settings_import_invalid))
            }
        }
    }

    fun dismissImportConfirmation() {
        pendingImportFlow.value = null
    }

    fun confirmImportBackup() {
        val payload = pendingImportFlow.value ?: return
        pendingImportFlow.value = null
        viewModelScope.launch {
            isBusyFlow.value = true
            val result = runCatching {
                backupManager.restoreBackup(payload)
            }
            isBusyFlow.value = false
            _events.trySend(
                SettingsEvent.GentleMessage(
                    if (result.isSuccess) R.string.settings_import_success else R.string.settings_import_invalid,
                ),
            )
        }
    }
}
