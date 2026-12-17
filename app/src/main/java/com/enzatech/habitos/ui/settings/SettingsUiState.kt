package com.enzatech.habitos.ui.settings

import androidx.annotation.StringRes
import com.enzatech.habitos.data.backup.BackupPayload
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.ThemeMode

data class ReliabilityStatus(
    val notificationsAllowed: Boolean = true,
    val exactAlarmsAllowed: Boolean = true,
    val batteryOptimizationOff: Boolean = true,
)

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentKey: AccentKey = AccentKey.INDIGO,
    val bufferMultiplier: Float = 1.5f,
    val reminderLeadMin: Int = 10,
    val reliability: ReliabilityStatus = ReliabilityStatus(),
    val pendingImport: BackupPayload? = null,
    val isBusy: Boolean = false,
    val versionName: String = "0.1.0",
)

sealed interface SettingsEvent {
    data class GentleMessage(@param:StringRes val messageRes: Int) : SettingsEvent
}
