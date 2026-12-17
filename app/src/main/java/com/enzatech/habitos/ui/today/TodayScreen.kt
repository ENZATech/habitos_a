package com.enzatech.habitos.ui.today

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.domain.TimelineBlock
import com.enzatech.habitos.domain.TimelineScheduleLayout
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.ConfettiOverlay
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAction
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorSheet
import com.enzatech.habitos.ui.components.taskeditor.TaskTimePickerDialog
import com.enzatech.habitos.ui.components.timeline.DayTimeline
import com.enzatech.habitos.ui.focus.FocusStuckSheet
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun TodayScreen(
    onOpenInbox: () -> Unit,
    onStartFocus: (Long) -> Unit,
    onRunRoutine: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = rememberAppContainer()
    val viewModel: TodayViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            TodayViewModel(
                taskRepository = it.taskRepository,
                areaRepository = it.areaRepository,
                routineRepository = it.routineRepository,
                settingsStore = it.settingsStore,
                statsStore = it.statsStore,
                taskCompletionHook = it.taskCompletionHook,
                onReminderTaskSaved = it::requestNotificationPermissionIfNeeded,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                is TodayEvent.GentleMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = context.getString(event.messageRes),
                        duration = SnackbarDuration.Short,
                    )
                }
                is TodayEvent.GentleFormattedMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = context.getString(event.messageRes, event.arg),
                        duration = SnackbarDuration.Short,
                    )
                }
                is TodayEvent.LaunchFocus -> onStartFocus(event.taskId)
            }
        }
    }

    TodayScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onViewModeChange = viewModel::setViewMode,
        onToggleComplete = viewModel::toggleTaskCompletion,
        onToggleBig3 = viewModel::toggleBig3,
        onToggleLater = viewModel::toggleLaterExpanded,
        onStartFocus = onStartFocus,
        onRunRoutine = onRunRoutine,
        onTaskClick = viewModel::openTaskEditor,
        onPickBig3FromInbox = onOpenInbox,
        onEditorAction = viewModel::onEditorAction,
        onSaveEditor = viewModel::saveTaskEditor,
        onDismissEditor = viewModel::dismissTaskEditor,
        onRoughDayClick = viewModel::openBadDaySheet,
        onConfirmBadDay = viewModel::confirmBadDayMode,
        onDismissBadDaySheet = viewModel::dismissBadDaySheet,
        onTurnOffBadDay = viewModel::turnOffBadDayMode,
        onKeepsMovingClick = viewModel::openKeepsMovingSheet,
        onDismissKeepsMoving = viewModel::dismissKeepsMovingSheet,
        onMakeSmaller = viewModel::openKeepsMovingSmallerStep,
        onPickFixedTime = viewModel::openKeepsMovingTimePicker,
        onDropTask = viewModel::dropKeepsMovingTask,
        onTimePicked = viewModel::confirmKeepsMovingTime,
        onDismissTimePicker = viewModel::dismissKeepsMovingTimePicker,
        onCustomSmallerStepChanged = viewModel::onCustomSmallerStepChanged,
        onPickSmallerStep = viewModel::confirmSmallerStep,
        onDismissSmallerStep = viewModel::dismissSmallerStepSheet,
        modifier = modifier,
    )
}

@Composable
fun TodayScreenContent(
    uiState: TodayUiState,
    snackbarHostState: SnackbarHostState,
    onViewModeChange: (TodayViewMode) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onToggleBig3: (TaskEntity) -> Unit,
    onToggleLater: () -> Unit,
    onStartFocus: (Long) -> Unit,
    onRunRoutine: (Long) -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onPickBig3FromInbox: () -> Unit,
    onEditorAction: (TaskEditorAction) -> Unit,
    onSaveEditor: () -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
    onRoughDayClick: () -> Unit = {},
    onConfirmBadDay: () -> Unit = {},
    onDismissBadDaySheet: () -> Unit = {},
    onTurnOffBadDay: () -> Unit = {},
    onKeepsMovingClick: (TaskEntity) -> Unit = {},
    onDismissKeepsMoving: () -> Unit = {},
    onMakeSmaller: () -> Unit = {},
    onPickFixedTime: () -> Unit = {},
    onDropTask: () -> Unit = {},
    onTimePicked: (Int) -> Unit = {},
    onDismissTimePicker: () -> Unit = {},
    onCustomSmallerStepChanged: (String) -> Unit = {},
    onPickSmallerStep: (String, Int) -> Unit = { _, _ -> },
    onDismissSmallerStep: () -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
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
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TodayHeader(
                    epochDay = uiState.epochDay,
                    doneCount = uiState.doneCount,
                    totalCount = uiState.totalCount,
                    progress = uiState.progress,
                    viewMode = uiState.viewMode,
                    onViewModeChange = onViewModeChange,
                    isBadDay = uiState.isBadDay,
                    onRoughDayClick = onRoughDayClick,
                    onTurnOffBadDay = onTurnOffBadDay,
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                when (uiState.viewMode) {
                    TodayViewMode.LIST -> TodayListContent(
                        uiState = uiState,
                        onToggleComplete = onToggleComplete,
                        onToggleBig3 = onToggleBig3,
                        onToggleLater = onToggleLater,
                        onStartFocus = onStartFocus,
                        onRunRoutine = onRunRoutine,
                        onTaskClick = onTaskClick,
                        onPickBig3FromInbox = onPickBig3FromInbox,
                        onKeepsMovingClick = onKeepsMovingClick,
                        modifier = Modifier.weight(1f),
                    )
                    TodayViewMode.TIMELINE -> DayTimeline(
                        layout = uiState.timelineLayout,
                        currentMinuteOfDay = uiState.currentMinuteOfDay,
                        showNowLine = true,
                        onBlockClick = onTaskClick,
                        emptyHintText = if (!uiState.isLoading && !uiState.hasAnyTasks) {
                            stringResource(id = R.string.today_empty_body)
                        } else {
                            null
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        ConfettiOverlay(burstTrigger = uiState.confettiBurstId)
    }

    uiState.editorState?.let { editor ->
        TaskEditorSheet(
            state = editor,
            areas = uiState.areas,
            onAction = onEditorAction,
            onSave = onSaveEditor,
            onDismiss = onDismissEditor,
        )
    }

    TodayRecoveryDialogsHost(
        uiState = uiState,
        onConfirmBadDay = onConfirmBadDay,
        onDismissBadDaySheet = onDismissBadDaySheet,
        onMakeSmaller = onMakeSmaller,
        onPickFixedTime = onPickFixedTime,
        onDropTask = onDropTask,
        onDismissKeepsMoving = onDismissKeepsMoving,
        onTimePicked = onTimePicked,
        onDismissTimePicker = onDismissTimePicker,
        onCustomSmallerStepChanged = onCustomSmallerStepChanged,
        onPickSmallerStep = onPickSmallerStep,
        onDismissSmallerStep = onDismissSmallerStep,
    )
}

@Composable
private fun TodayRecoveryDialogsHost(
    uiState: TodayUiState,
    onConfirmBadDay: () -> Unit,
    onDismissBadDaySheet: () -> Unit,
    onMakeSmaller: () -> Unit,
    onPickFixedTime: () -> Unit,
    onDropTask: () -> Unit,
    onDismissKeepsMoving: () -> Unit,
    onTimePicked: (Int) -> Unit,
    onDismissTimePicker: () -> Unit,
    onCustomSmallerStepChanged: (String) -> Unit,
    onPickSmallerStep: (String, Int) -> Unit,
    onDismissSmallerStep: () -> Unit,
) {
    if (uiState.showBadDayConfirmSheet) {
        BadDayConfirmSheet(
            onConfirm = onConfirmBadDay,
            onDismiss = onDismissBadDaySheet,
        )
    }

    val movingTask = uiState.keepsMovingTask
    if (movingTask != null && !uiState.showKeepsMovingTimePicker) {
        KeepsMovingSheet(
            taskTitle = movingTask.title,
            onMakeSmaller = onMakeSmaller,
            onPickFixedTime = onPickFixedTime,
            onDropTask = onDropTask,
            onDismiss = onDismissKeepsMoving,
        )
    }

    if (movingTask != null && uiState.showKeepsMovingTimePicker) {
        TaskTimePickerDialog(
            initialMinute = movingTask.startMinute ?: uiState.currentMinuteOfDay,
            onConfirm = onTimePicked,
            onDismiss = onDismissTimePicker,
        )
    }

    if (uiState.smallerStepTask != null) {
        FocusStuckSheet(
            customText = uiState.customSmallerStepText,
            onCustomTextChanged = onCustomSmallerStepChanged,
            onPickSuggestion = onPickSmallerStep,
            onDismiss = onDismissSmallerStep,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TodayScreenListPreview() {
    val study = LifeAreaEntity(1L, "Study", "#7C9BE8", "study", 0)
    val task1 = TaskEntity(
        id = 1L,
        title = "Finish lab report draft",
        areaId = 1L,
        status = TaskStatus.PLANNED,
        isBig3 = true,
        scheduledEpochDay = 20_500L,
        startMinute = 9 * 60,
        durationMin = 45,
        createdAtMillis = 1L,
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            TodayScreenContent(
                uiState = TodayUiState(
                    epochDay = 20_500L,
                    currentMinuteOfDay = 9 * 60 + 20,
                    doneCount = 1,
                    totalCount = 3,
                    big3 = listOf(TodayTaskItem(task1, study)),
                    nowTask = TodayTaskItem(task1, study),
                    areas = listOf(study),
                    isLoading = false,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onViewModeChange = {},
                onToggleComplete = {},
                onToggleBig3 = {},
                onToggleLater = {},
                onStartFocus = {},
                onRunRoutine = {},
                onTaskClick = {},
                onPickBig3FromInbox = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDismissEditor = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayScreenTimelinePreview() {
    val study = LifeAreaEntity(1L, "Study", "#7C9BE8", "study", 0)
    val task1 = TaskEntity(
        id = 1L,
        title = "Deep focus block",
        areaId = 1L,
        status = TaskStatus.PLANNED,
        scheduledEpochDay = 20_500L,
        startMinute = 9 * 60,
        durationMin = 60,
        createdAtMillis = 1L,
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            TodayScreenContent(
                uiState = TodayUiState(
                    epochDay = 20_500L,
                    currentMinuteOfDay = 9 * 60 + 30,
                    viewMode = TodayViewMode.TIMELINE,
                    totalCount = 1,
                    timelineLayout = TimelineScheduleLayout(
                        blocks = listOf(TimelineBlock(task1, study, 540, 600, 0, 1)),
                        unscheduled = emptyList(),
                    ),
                    isLoading = false,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onViewModeChange = {},
                onToggleComplete = {},
                onToggleBig3 = {},
                onToggleLater = {},
                onStartFocus = {},
                onRunRoutine = {},
                onTaskClick = {},
                onPickBig3FromInbox = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDismissEditor = {},
            )
        }
    }
}
