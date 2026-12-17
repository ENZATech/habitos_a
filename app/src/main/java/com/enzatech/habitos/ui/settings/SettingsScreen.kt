package com.enzatech.habitos.ui.settings

import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.ThemeMode
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import java.time.LocalDate

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val container = rememberAppContainer()
    val viewModel: SettingsViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            SettingsViewModel(
                settingsStore = it.settingsStore,
                reminderScheduler = it.reminderScheduler,
                backupManager = it.backupManager,
                initialVersionName = SystemReliabilityHelper.readAppVersionName(context),
                initialReliability = SystemReliabilityHelper.readStatus(
                    context = context,
                    canScheduleExactAlarms = it.reminderScheduler.canScheduleExactAlarms(),
                ),
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, context, viewModel, container) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshReliability(
                    SystemReliabilityHelper.readStatus(
                        context = context,
                        canScheduleExactAlarms = container.reminderScheduler.canScheduleExactAlarms(),
                    ),
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                is SettingsEvent.GentleMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = context.getString(event.messageRes),
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup { json ->
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                    writer.write(json)
                } ?: error("Cannot open output stream")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.inspectImportBackup {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    reader.readText()
                } ?: error("Cannot open input stream")
            }
        }
    }

    SettingsScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onNavigateBack,
        onThemeSelected = viewModel::setThemeMode,
        onAccentSelected = viewModel::setAccentKey,
        onBufferChanged = viewModel::setBufferMultiplier,
        onLeadSelected = viewModel::setReminderLeadMin,
        onOpenNotifications = { SystemReliabilityHelper.openNotificationSettings(context) },
        onOpenExactAlarms = { SystemReliabilityHelper.openExactAlarmSettings(context) },
        onOpenBatteryOptimization = { SystemReliabilityHelper.openBatteryOptimizationSettings(context) },
        onExportClick = {
            exportLauncher.launch("habitos-backup-${LocalDate.now()}.json")
        },
        onImportClick = {
            importLauncher.launch(arrayOf("application/json", "*/*"))
        },
        onConfirmImport = viewModel::confirmImportBackup,
        onDismissImport = viewModel::dismissImportConfirmation,
        modifier = modifier,
    )
}

@Composable
fun SettingsScreenContent(
    uiState: SettingsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AccentKey) -> Unit,
    onBufferChanged: (Float) -> Unit,
    onLeadSelected: (Int) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenExactAlarms: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onConfirmImport: () -> Unit,
    onDismissImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = HabitOSSpacing.lg),
        ) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            SettingsHeader(onClose = onBack)
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            SettingsBody(
                uiState = uiState,
                onThemeSelected = onThemeSelected,
                onAccentSelected = onAccentSelected,
                onBufferChanged = onBufferChanged,
                onLeadSelected = onLeadSelected,
                onOpenNotifications = onOpenNotifications,
                onOpenExactAlarms = onOpenExactAlarms,
                onOpenBatteryOptimization = onOpenBatteryOptimization,
                onExportClick = onExportClick,
                onImportClick = onImportClick,
                modifier = Modifier.weight(1f),
            )
        }
    }

    uiState.pendingImport?.let { payload ->
        ImportConfirmDialog(
            payload = payload,
            onConfirm = onConfirmImport,
            onDismiss = onDismissImport,
        )
    }
}

@Composable
private fun SettingsHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(id = R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(id = R.string.settings_back_cd),
                tint = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsBody(
    uiState: SettingsUiState,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AccentKey) -> Unit,
    onBufferChanged: (Float) -> Unit,
    onLeadSelected: (Int) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenExactAlarms: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = HabitOSSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.md),
    ) {
        item(key = "appearance") {
            AppearanceSettingsCard(
                themeMode = uiState.themeMode,
                accentKey = uiState.accentKey,
                onThemeSelected = onThemeSelected,
                onAccentSelected = onAccentSelected,
            )
        }
        item(key = "planning") {
            PlanningSettingsCard(
                bufferMultiplier = uiState.bufferMultiplier,
                reminderLeadMin = uiState.reminderLeadMin,
                onBufferChanged = onBufferChanged,
                onLeadSelected = onLeadSelected,
            )
        }
        item(key = "reliability") {
            ReliableRemindersCard(
                status = uiState.reliability,
                onOpenNotifications = onOpenNotifications,
                onOpenExactAlarms = onOpenExactAlarms,
                onOpenBatteryOptimization = onOpenBatteryOptimization,
            )
        }
        item(key = "backup") {
            BackupSettingsCard(
                isBusy = uiState.isBusy,
                onExportClick = onExportClick,
                onImportClick = onImportClick,
            )
        }
        item(key = "about") {
            AboutSettingsCard(versionName = uiState.versionName)
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            SettingsScreenContent(
                uiState = SettingsUiState(
                    themeMode = ThemeMode.SYSTEM,
                    accentKey = AccentKey.INDIGO,
                    bufferMultiplier = 1.5f,
                    reminderLeadMin = 10,
                    reliability = ReliabilityStatus(
                        notificationsAllowed = true,
                        exactAlarmsAllowed = false,
                        batteryOptimizationOff = false,
                    ),
                    versionName = "0.1.0",
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onBack = {},
                onThemeSelected = {},
                onAccentSelected = {},
                onBufferChanged = {},
                onLeadSelected = {},
                onOpenNotifications = {},
                onOpenExactAlarms = {},
                onOpenBatteryOptimization = {},
                onExportClick = {},
                onImportClick = {},
                onConfirmImport = {},
                onDismissImport = {},
            )
        }
    }
}
