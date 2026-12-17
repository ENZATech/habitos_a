package com.enzatech.habitos.ui.routines

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.ConfettiOverlay
import com.enzatech.habitos.ui.components.FocusTimerRing
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun RoutineRunScreen(
    routineId: Long,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = rememberAppContainer()
    val viewModel: RoutineRunViewModel = viewModel(
        key = "routine_run_$routineId",
        factory = habitOSViewModelFactory(container) {
            RoutineRunViewModel(
                routineId = routineId,
                routineRepository = it.routineRepository,
                routineCompletionHook = it.routineCompletionHook,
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
                RoutineRunEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    RoutineRunScreenContent(
        uiState = uiState,
        onClose = onNavigateBack,
        onDoneStep = viewModel::doneStep,
        onSkipStep = viewModel::skipStep,
        onBackStep = viewModel::goBack,
        modifier = modifier,
    )
}

@Composable
fun RoutineRunScreenContent(
    uiState: RoutineRunUiState,
    onClose: () -> Unit,
    onDoneStep: () -> Unit,
    onSkipStep: () -> Unit,
    onBackStep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = HabitOSTheme.colors.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(HabitOSSpacing.lg),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.align(Alignment.CenterStart),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.routines_run_back_cd),
                            tint = HabitOSTheme.colors.onSurfaceVariant,
                        )
                    }
                    if (!uiState.isFinished && uiState.steps.isNotEmpty()) {
                        Text(
                            text = stringResource(
                                id = R.string.routines_run_step_counter,
                                uiState.currentStepIndex + 1,
                                uiState.steps.size,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = HabitOSTheme.colors.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }
                }

                if (uiState.isFinished) {
                    RoutineCompleteContent(
                        routineName = uiState.routineName,
                        onDone = onClose,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    RoutineStepRunnerContent(
                        uiState = uiState,
                        onDoneStep = onDoneStep,
                        onSkipStep = onSkipStep,
                        onBackStep = onBackStep,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        ConfettiOverlay(burstTrigger = uiState.confettiBurstId)
    }
}

@Composable
private fun RoutineStepRunnerContent(
    uiState: RoutineRunUiState,
    onDoneStep: () -> Unit,
    onSkipStep: () -> Unit,
    onBackStep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stepTitle = uiState.currentStep?.title.orEmpty()
    val ofMinText = stringResource(id = R.string.focus_of_minutes, uiState.stepDurationMin)
    val ringCd = stringResource(id = R.string.focus_ring_cd, uiState.formattedTime, uiState.stepDurationMin)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = HabitOSSpacing.md),
        ) {
            Text(
                text = uiState.routineName,
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = stepTitle,
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            )
        }

        FocusTimerRing(
            progress = uiState.progress,
            timeText = uiState.formattedTime,
            subtitleText = ofMinText,
            contentDescription = ringCd,
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            BigButton(
                text = stringResource(id = R.string.routines_run_done_step),
                onClick = onDoneStep,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.md),
            ) {
                OutlinedButton(
                    onClick = onBackStep,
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
                        text = stringResource(id = R.string.routines_run_back),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                OutlinedButton(
                    onClick = onSkipStep,
                    shape = HabitOSShapeTokens.Button,
                    border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = HabitOSTheme.colors.onSurfaceVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.routines_run_skip),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun RoutineCompleteContent(
    routineName: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(HabitOSTheme.colors.success.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = HabitOSTheme.colors.success,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
        Text(
            text = stringResource(id = R.string.routines_run_complete_title, routineName),
            style = MaterialTheme.typography.headlineLarge,
            color = HabitOSTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Text(
            text = stringResource(id = R.string.routines_run_complete_body),
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xl))
        BigButton(
            text = stringResource(id = R.string.routines_run_complete_done),
            onClick = onDone,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoutineRunScreenPreview() {
    HabitOSTheme {
        RoutineRunScreenContent(
            uiState = RoutineRunUiState(
                routineName = "Morning",
                steps = listOf(
                    RoutineStepEntity(1L, 1L, "Drink water", 2, 0),
                    RoutineStepEntity(2L, 1L, "Plan the day", 5, 1),
                ),
                currentStepIndex = 1,
                remainingMs = 4 * 60_000L,
                formattedTime = "04:00",
                isLoading = false,
            ),
            onClose = {},
            onDoneStep = {},
            onSkipStep = {},
            onBackStep = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RoutineRunCompletePreview() {
    HabitOSTheme {
        RoutineRunScreenContent(
            uiState = RoutineRunUiState(
                routineName = "Morning",
                isFinished = true,
                isLoading = false,
            ),
            onClose = {},
            onDoneStep = {},
            onSkipStep = {},
            onBackStep = {},
        )
    }
}
