package com.enzatech.habitos.ui.routines

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.domain.RoutineTemplateSpec
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun RoutinesScreen(
    onRunRoutine: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = rememberAppContainer()
    val viewModel: RoutinesViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            RoutinesViewModel(
                routineRepository = it.routineRepository,
                areaRepository = it.areaRepository,
                onReminderRoutineSaved = it::requestNotificationPermissionIfNeeded,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RoutinesScreenContent(
        uiState = uiState,
        onNewRoutine = viewModel::openNewRoutineEditor,
        onEditRoutine = viewModel::openEditRoutineEditor,
        onRunRoutine = onRunRoutine,
        onUseTemplate = viewModel::createFromTemplate,
        onEditorAction = viewModel::onEditorAction,
        onSaveEditor = viewModel::saveEditor,
        onDeleteEditor = viewModel::deleteCurrentRoutine,
        onDismissEditor = viewModel::dismissEditor,
        modifier = modifier,
    )
}

@Composable
fun RoutinesScreenContent(
    uiState: RoutinesUiState,
    onNewRoutine: () -> Unit,
    onEditRoutine: (RoutineListItem) -> Unit,
    onRunRoutine: (Long) -> Unit,
    onUseTemplate: (RoutineTemplateSpec) -> Unit,
    onEditorAction: (RoutineEditorAction) -> Unit,
    onSaveEditor: () -> Unit,
    onDeleteEditor: () -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = HabitOSSpacing.lg),
    ) {
        Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
        Text(
            text = stringResource(id = R.string.nav_routines),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        if (!uiState.isLoading && uiState.routines.isEmpty()) {
            RoutineEmptyTemplatesState(
                onSelectTemplate = onUseTemplate,
                onCreateCustom = onNewRoutine,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = HabitOSSpacing.md),
                verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
            ) {
                items(items = uiState.routines, key = { it.routine.id }) { item ->
                    RoutineListCard(
                        item = item,
                        onEdit = onEditRoutine,
                        onRun = onRunRoutine,
                    )
                }
            }
            BigButton(
                text = stringResource(id = R.string.routines_new_button),
                onClick = onNewRoutine,
                modifier = Modifier.padding(bottom = HabitOSSpacing.lg),
            )
        }
    }

    uiState.editorState?.let { editor ->
        RoutineEditorSheet(
            state = editor,
            areas = uiState.areas,
            onAction = onEditorAction,
            onSave = onSaveEditor,
            onDelete = onDeleteEditor,
            onDismiss = onDismissEditor,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoutinesScreenListPreview() {
    val health = LifeAreaEntity(2L, "Health", "#4FAE87", "health", 1)
    val routine = RoutineEntity(
        id = 1L,
        name = "Morning",
        areaId = 2L,
        daysMask = 0b0011111,
        startMinute = 7 * 60 + 30,
        isEssential = true,
    )
    val steps = listOf(
        RoutineStepEntity(1L, 1L, "Drink water", 2, 0),
        RoutineStepEntity(2L, 1L, "Plan the day", 5, 1),
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            RoutinesScreenContent(
                uiState = RoutinesUiState(
                    routines = listOf(RoutineListItem(routine, steps, health, 7)),
                    areas = listOf(health),
                    isLoading = false,
                ),
                onNewRoutine = {},
                onEditRoutine = {},
                onRunRoutine = {},
                onUseTemplate = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDeleteEditor = {},
                onDismissEditor = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoutinesScreenEmptyPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            RoutinesScreenContent(
                uiState = RoutinesUiState(isLoading = false),
                onNewRoutine = {},
                onEditRoutine = {},
                onRunRoutine = {},
                onUseTemplate = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDeleteEditor = {},
                onDismissEditor = {},
            )
        }
    }
}
