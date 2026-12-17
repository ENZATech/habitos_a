package com.enzatech.habitos.ui.recovery

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor

@Composable
fun WeeklyResetScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = rememberAppContainer()
    val viewModel: WeeklyResetViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            WeeklyResetViewModel(
                taskRepository = it.taskRepository,
                areaRepository = it.areaRepository,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                is WeeklyResetEvent.GentleMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = context.getString(event.messageRes),
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    WeeklyResetScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onKeepForNextWeek = viewModel::keepForNextWeek,
        onDropTask = viewModel::dropTask,
        onToggleMondayBig3 = viewModel::toggleMondayBig3,
        onDone = onNavigateBack,
        modifier = modifier,
    )
}

@Composable
fun WeeklyResetScreenContent(
    uiState: WeeklyResetUiState,
    snackbarHostState: SnackbarHostState,
    onKeepForNextWeek: (TaskEntity) -> Unit,
    onDropTask: (TaskEntity) -> Unit,
    onToggleMondayBig3: (TaskEntity) -> Unit,
    onDone: () -> Unit,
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
            WeeklyResetHeader(onClose = onDone)
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            WeeklyResetBody(
                uiState = uiState,
                onKeepForNextWeek = onKeepForNextWeek,
                onDropTask = onDropTask,
                onToggleMondayBig3 = onToggleMondayBig3,
                onDone = onDone,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WeeklyResetHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(id = R.string.weekly_reset_title),
            style = MaterialTheme.typography.headlineLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(id = R.string.weekly_reset_back_cd),
                tint = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WeeklyResetBody(
    uiState: WeeklyResetUiState,
    onKeepForNextWeek: (TaskEntity) -> Unit,
    onDropTask: (TaskEntity) -> Unit,
    onToggleMondayBig3: (TaskEntity) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = HabitOSSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
    ) {
        item(key = "summary") {
            WeeklyDoneSummaryCard(doneCount = uiState.doneThisWeekCount)
        }
        item(key = "open_header") {
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            Text(
                text = stringResource(id = R.string.weekly_reset_open_title),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
        }
        if (uiState.openTasksThisWeek.isEmpty() && !uiState.isLoading) {
            item(key = "open_empty") {
                QuietEmptyCard(text = stringResource(id = R.string.weekly_reset_open_empty))
            }
        } else {
            items(items = uiState.openTasksThisWeek, key = { "open_${it.task.id}" }) { item ->
                WeeklyOpenTaskCard(
                    item = item,
                    onKeep = { onKeepForNextWeek(item.task) },
                    onDrop = { onDropTask(item.task) },
                )
            }
        }
        item(key = "monday_header") {
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.weekly_reset_monday_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = HabitOSTheme.colors.onSurface,
                )
                Text(
                    text = "${uiState.mondayBig3Count}/3",
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.primary,
                )
            }
        }
        if (uiState.mondayTasks.isEmpty() && !uiState.isLoading) {
            item(key = "monday_empty") {
                QuietEmptyCard(text = stringResource(id = R.string.weekly_reset_monday_empty))
            }
        } else {
            items(items = uiState.mondayTasks, key = { "monday_${it.task.id}" }) { item ->
                WeeklyMondayTaskCard(
                    item = item,
                    onToggleBig3 = { onToggleMondayBig3(item.task) },
                )
            }
        }
        item(key = "done_button") {
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            BigButton(
                text = stringResource(id = R.string.weekly_reset_done_btn),
                onClick = onDone,
            )
        }
    }
}

@Composable
private fun WeeklyDoneSummaryCard(doneCount: Int) {
    Surface(
        shape = HabitOSShapeTokens.Card,
        color = HabitOSTheme.colors.success.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, HabitOSTheme.colors.success.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(HabitOSSpacing.lg)) {
            Text(
                text = stringResource(id = R.string.weekly_reset_done_count, doneCount),
                style = MaterialTheme.typography.headlineMedium,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = stringResource(id = R.string.weekly_reset_done_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun QuietEmptyCard(text: String) {
    HabitOSCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun WeeklyOpenTaskCard(
    item: TodayTaskItem,
    onKeep: () -> Unit,
    onDrop: () -> Unit,
) {
    val task = item.task
    HabitOSCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
        ) {
            item.area?.let { area ->
                AreaChip(
                    label = area.name,
                    accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                )
            }
            Text(
                text = stringResource(id = R.string.inbox_duration_short, task.durationMin),
                style = MaterialTheme.typography.labelMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
            task.scheduledEpochDay?.let { day ->
                Text(
                    text = TaskDurationHelper.formatEpochDay(day),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = onDrop,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.weekly_reset_drop),
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(HabitOSSpacing.xs))
            OutlinedButton(
                onClick = onKeep,
                shape = HabitOSShapeTokens.Button,
                border = BorderStroke(1.dp, HabitOSTheme.colors.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = HabitOSTheme.colors.primary,
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.weekly_reset_keep),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun WeeklyMondayTaskCard(
    item: TodayTaskItem,
    onToggleBig3: () -> Unit,
) {
    val task = item.task
    val starCd = stringResource(
        id = if (task.isBig3) R.string.today_unstar_cd else R.string.today_star_cd,
        task.title,
    )
    HabitOSCard(
        onClick = onToggleBig3,
        contentDescription = starCd,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = HabitOSTheme.colors.onSurface,
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                ) {
                    item.area?.let { area ->
                        AreaChip(
                            label = area.name,
                            accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.inbox_duration_short, task.durationMin),
                        style = MaterialTheme.typography.labelMedium,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onToggleBig3) {
                Icon(
                    imageVector = if (task.isBig3) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = starCd,
                    tint = if (task.isBig3) {
                        HabitOSTheme.colors.warning
                    } else {
                        HabitOSTheme.colors.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WeeklyResetScreenPreview() {
    val study = LifeAreaEntity(1L, "Study", "#7C9BE8", "study", 0)
    val openTask = TaskEntity(
        id = 1L,
        title = "Review biology flashcards",
        areaId = 1L,
        status = TaskStatus.PLANNED,
        scheduledEpochDay = 20_500L,
        durationMin = 25,
        createdAtMillis = 1L,
    )
    val mondayTask = TaskEntity(
        id = 2L,
        title = "Email advisor",
        areaId = 1L,
        status = TaskStatus.PLANNED,
        isBig3 = true,
        scheduledEpochDay = 20_504L,
        durationMin = 15,
        createdAtMillis = 2L,
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            WeeklyResetScreenContent(
                uiState = WeeklyResetUiState(
                    doneThisWeekCount = 11,
                    openTasksThisWeek = listOf(TodayTaskItem(openTask, study)),
                    mondayTasks = listOf(TodayTaskItem(mondayTask, study)),
                    areas = listOf(study),
                    mondayEpochDay = 20_504L,
                    isLoading = false,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onKeepForNextWeek = {},
                onDropTask = {},
                onToggleMondayBig3 = {},
                onDone = {},
            )
        }
    }
}
