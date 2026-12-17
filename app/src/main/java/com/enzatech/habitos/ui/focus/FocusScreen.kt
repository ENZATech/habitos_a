package com.enzatech.habitos.ui.focus

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.di.habitOSSavedStateViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.FocusTimerRing
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun FocusScreen(
    taskId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToTask: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = rememberAppContainer()
    val viewModel: FocusViewModel = viewModel(
        key = "focus_$taskId",
        factory = habitOSSavedStateViewModelFactory(container) { appContainer, savedStateHandle ->
            FocusViewModel(
                taskId = taskId,
                savedStateHandle = savedStateHandle,
                taskRepository = appContainer.taskRepository,
                focusRepository = appContainer.focusRepository,
                taskCompletionHook = appContainer.taskCompletionHook,
                focusCompletionHook = appContainer.focusCompletionHook,
                reminderScheduler = appContainer.reminderScheduler,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                FocusEvent.NavigateBack -> onNavigateBack()
                is FocusEvent.NavigateToTask -> onNavigateToTask(event.taskId)
            }
        }
    }

    FocusScreenContent(
        uiState = uiState,
        onBack = onNavigateBack,
        onTogglePauseResume = viewModel::togglePauseResume,
        onAddFiveMin = viewModel::addFiveMinutes,
        onDone = viewModel::markDone,
        onOpenStuck = viewModel::openStuckSheet,
        onDismissStuck = viewModel::dismissStuckSheet,
        onCustomStepChanged = viewModel::onCustomStepTextChanged,
        onPickSmallerStep = viewModel::startSmallerStep,
        onTakeBreak = viewModel::startBreak,
        onNextTask = viewModel::goToNextTask,
        modifier = modifier,
    )
}

@Composable
fun FocusScreenContent(
    uiState: FocusUiState,
    onBack: () -> Unit,
    onTogglePauseResume: () -> Unit,
    onAddFiveMin: () -> Unit,
    onDone: () -> Unit,
    onOpenStuck: () -> Unit,
    onDismissStuck: () -> Unit,
    onCustomStepChanged: (String) -> Unit,
    onPickSmallerStep: (String, Int) -> Unit,
    onTakeBreak: () -> Unit,
    onNextTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayTitle = when {
        uiState.isBreak -> stringResource(id = R.string.focus_break_title)
        uiState.title.isNotBlank() -> uiState.title
        else -> stringResource(id = R.string.focus_default_title)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = HabitOSTheme.colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(HabitOSSpacing.lg),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(id = R.string.focus_back_cd),
                        tint = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }

            if (uiState.phase == FocusPhase.FINISHED) {
                FocusFinishContent(
                    plannedMin = uiState.plannedMin,
                    isBreak = uiState.isBreak,
                    onTakeBreak = onTakeBreak,
                    onNextTask = onNextTask,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = HabitOSSpacing.sm),
                )
            } else {
                FocusActiveTimerContent(
                    title = displayTitle,
                    uiState = uiState,
                    onTogglePauseResume = onTogglePauseResume,
                    onAddFiveMin = onAddFiveMin,
                    onDone = onDone,
                    onOpenStuck = onOpenStuck,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (uiState.showStuckSheet) {
        FocusStuckSheet(
            customText = uiState.customStepText,
            onCustomTextChanged = onCustomStepChanged,
            onPickSuggestion = onPickSmallerStep,
            onDismiss = onDismissStuck,
        )
    }
}

@Composable
private fun FocusActiveTimerContent(
    title: String,
    uiState: FocusUiState,
    onTogglePauseResume: () -> Unit,
    onAddFiveMin: () -> Unit,
    onDone: () -> Unit,
    onOpenStuck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ofMinText = stringResource(id = R.string.focus_of_minutes, uiState.plannedMin)
    val ringCd = stringResource(id = R.string.focus_ring_cd, uiState.formattedTime, uiState.plannedMin)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = HabitOSSpacing.md),
        )
        FocusTimerRing(
            progress = uiState.progress,
            timeText = uiState.formattedTime,
            subtitleText = ofMinText,
            contentDescription = ringCd,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.md),
            ) {
                OutlinedButton(
                    onClick = onTogglePauseResume,
                    shape = HabitOSShapeTokens.Button,
                    border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HabitOSTheme.colors.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(
                            id = if (uiState.phase == FocusPhase.PAUSED) {
                                R.string.focus_resume
                            } else {
                                R.string.focus_pause
                            },
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                OutlinedButton(
                    onClick = onAddFiveMin,
                    shape = HabitOSShapeTokens.Button,
                    border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HabitOSTheme.colors.onSurface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.focus_plus_five),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            BigButton(
                text = stringResource(id = R.string.focus_done),
                onClick = onDone,
            )
            if (!uiState.isBreak) {
                Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                TextButton(
                    onClick = onOpenStuck,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.focus_stuck),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabitOSTheme.colors.primary,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FocusScreenRunningPreview() {
    HabitOSTheme {
        FocusScreenContent(
            uiState = FocusUiState(
                title = "Finish lab report draft",
                plannedMin = 25,
                remainingMs = 18 * 60_000L,
                formattedTime = "18:00",
                phase = FocusPhase.RUNNING,
            ),
            onBack = {},
            onTogglePauseResume = {},
            onAddFiveMin = {},
            onDone = {},
            onOpenStuck = {},
            onDismissStuck = {},
            onCustomStepChanged = {},
            onPickSmallerStep = { _, _ -> },
            onTakeBreak = {},
            onNextTask = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FocusScreenFinishPreview() {
    HabitOSTheme {
        FocusScreenContent(
            uiState = FocusUiState(
                title = "Finish lab report draft",
                plannedMin = 25,
                remainingMs = 0L,
                formattedTime = "00:00",
                phase = FocusPhase.FINISHED,
            ),
            onBack = {},
            onTogglePauseResume = {},
            onAddFiveMin = {},
            onDone = {},
            onOpenStuck = {},
            onDismissStuck = {},
            onCustomStepChanged = {},
            onPickSmallerStep = { _, _ -> },
            onTakeBreak = {},
            onNextTask = {},
        )
    }
}
