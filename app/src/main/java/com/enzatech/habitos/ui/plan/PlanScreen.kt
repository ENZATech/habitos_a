package com.enzatech.habitos.ui.plan

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.domain.TimelineBlock
import com.enzatech.habitos.domain.TimelineScheduleLayout
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAction
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorSheet
import com.enzatech.habitos.ui.components.timeline.DayTimeline
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun PlanScreen(
    modifier: Modifier = Modifier,
    onOpenWeeklyReset: () -> Unit = {},
) {
    val container = rememberAppContainer()
    val viewModel: PlanViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            PlanViewModel(
                taskRepository = it.taskRepository,
                areaRepository = it.areaRepository,
                settingsStore = it.settingsStore,
                onReminderTaskSaved = it::requestNotificationPermissionIfNeeded,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val message = when (event) {
                is PlanEvent.GentleMessage -> context.getString(event.messageRes)
                is PlanEvent.MovedToTomorrow -> context.getString(
                    R.string.plan_moved_tomorrow_msg,
                    event.title,
                )
                is PlanEvent.MovedToSlot -> {
                    val timeLabel = TaskDurationHelper.formatMinuteOfDay(event.startMinute)
                    if (event.sameDay) {
                        context.getString(R.string.plan_moved_slot_same_day_msg, event.title, timeLabel)
                    } else {
                        val dayLabel = TaskDurationHelper.formatEpochDay(event.epochDay)
                        context.getString(
                            R.string.plan_moved_slot_other_day_msg,
                            event.title,
                            dayLabel,
                            timeLabel,
                        )
                    }
                }
            }
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    PlanScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSelectDay = viewModel::selectDay,
        onWeekOffsetChanged = viewModel::onWeekOffsetChanged,
        onJumpToToday = viewModel::jumpToToday,
        onScheduleClick = viewModel::openNewTaskEditor,
        onTaskClick = viewModel::openEditTaskEditor,
        onTaskLongPress = viewModel::openBlockMenu,
        onDismissMenu = viewModel::dismissBlockMenu,
        onMoveToTomorrow = viewModel::moveToTomorrow,
        onMoveToNextFreeSlot = viewModel::moveToNextFreeSlot,
        onEditorAction = viewModel::onEditorAction,
        onSaveEditor = viewModel::saveTaskEditor,
        onDismissEditor = viewModel::dismissTaskEditor,
        onOpenWeeklyReset = onOpenWeeklyReset,
        modifier = modifier,
    )
}

@Composable
fun PlanScreenContent(
    uiState: PlanUiState,
    snackbarHostState: SnackbarHostState,
    onSelectDay: (Long) -> Unit,
    onWeekOffsetChanged: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onScheduleClick: () -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onTaskLongPress: (TaskEntity) -> Unit,
    onDismissMenu: () -> Unit,
    onMoveToTomorrow: (TaskEntity) -> Unit,
    onMoveToNextFreeSlot: (TaskEntity) -> Unit,
    onEditorAction: (TaskEditorAction) -> Unit,
    onSaveEditor: () -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenWeeklyReset: () -> Unit = {},
) {
    val scheduleFabCd = stringResource(id = R.string.plan_schedule_fab_cd)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onScheduleClick,
                shape = HabitOSShapeTokens.Button,
                containerColor = HabitOSTheme.colors.primary,
                contentColor = HabitOSTheme.colors.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp,
                ),
                icon = { Icon(imageVector = Icons.Outlined.Add, contentDescription = null) },
                text = { Text(text = stringResource(id = R.string.plan_schedule_fab)) },
                modifier = Modifier.semantics { this.contentDescription = scheduleFabCd },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = HabitOSSpacing.lg),
        ) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            PlanWeekStrip(
                todayEpochDay = uiState.todayEpochDay,
                selectedEpochDay = uiState.selectedEpochDay,
                weekStartEpochDay = uiState.weekStartEpochDay,
                daysWithTasks = uiState.daysWithTasks,
                onSelectDay = onSelectDay,
                onWeekOffsetChanged = onWeekOffsetChanged,
                onJumpToToday = onJumpToToday,
                onOpenWeeklyReset = onOpenWeeklyReset,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            DayTimeline(
                layout = uiState.timelineLayout,
                currentMinuteOfDay = uiState.currentMinuteOfDay,
                showNowLine = uiState.selectedEpochDay == uiState.todayEpochDay,
                onBlockClick = onTaskClick,
                onBlockLongPress = onTaskLongPress,
                menuTaskId = uiState.menuTaskId,
                onDismissMenu = onDismissMenu,
                blockMenuContent = { task ->
                    DropdownMenuItem(
                        text = { Text(text = stringResource(id = R.string.plan_move_tomorrow)) },
                        onClick = { onMoveToTomorrow(task) },
                    )
                    DropdownMenuItem(
                        text = { Text(text = stringResource(id = R.string.plan_move_next_slot)) },
                        onClick = { onMoveToNextFreeSlot(task) },
                    )
                },
                unscheduledTitle = stringResource(id = R.string.plan_unscheduled_section),
                emptyHintText = if (!uiState.isLoading) {
                    stringResource(id = R.string.plan_empty_day_hint)
                } else {
                    null
                },
                modifier = Modifier.weight(1f),
            )
        }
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
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlanScreenPreview() {
    val today = 20_500L
    val study = LifeAreaEntity(1L, "Study", "#7C9BE8", "study", 0)
    val health = LifeAreaEntity(2L, "Health", "#4FAE87", "health", 1)
    val block1 = TaskEntity(
        id = 1L,
        title = "Study notes",
        areaId = 1L,
        status = TaskStatus.PLANNED,
        scheduledEpochDay = today,
        startMinute = 9 * 60,
        durationMin = 60,
        createdAtMillis = 1L,
    )
    val block2 = TaskEntity(
        id = 2L,
        title = "Quick stretch",
        areaId = 2L,
        status = TaskStatus.PLANNED,
        scheduledEpochDay = today,
        startMinute = 9 * 60 + 30,
        durationMin = 30,
        createdAtMillis = 2L,
    )
    val loose = TaskEntity(
        id = 3L,
        title = "Call pharmacy",
        areaId = 2L,
        status = TaskStatus.PLANNED,
        scheduledEpochDay = today,
        createdAtMillis = 3L,
    )

    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            PlanScreenContent(
                uiState = PlanUiState(
                    todayEpochDay = today,
                    selectedEpochDay = today,
                    daysWithTasks = setOf(today, today + 2L),
                    timelineLayout = TimelineScheduleLayout(
                        blocks = listOf(
                            TimelineBlock(block1, study, 540, 600, 0, 2),
                            TimelineBlock(block2, health, 570, 600, 1, 2),
                        ),
                        unscheduled = listOf(TodayTaskItem(loose, health)),
                    ),
                    areas = listOf(study, health),
                    isLoading = false,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onSelectDay = {},
                onWeekOffsetChanged = {},
                onJumpToToday = {},
                onScheduleClick = {},
                onTaskClick = {},
                onTaskLongPress = {},
                onDismissMenu = {},
                onMoveToTomorrow = {},
                onMoveToNextFreeSlot = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDismissEditor = {},
            )
        }
    }
}
