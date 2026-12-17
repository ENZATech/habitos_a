package com.enzatech.habitos.ui.components.taskeditor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

/**
 * Reusable modal bottom sheet for editing or scheduling a task.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    state: TaskEditorUiState,
    areas: List<LifeAreaEntity>,
    onAction: (TaskEditorAction) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = HabitOSShapeTokens.BottomSheet,
        containerColor = HabitOSTheme.colors.surface,
        contentColor = HabitOSTheme.colors.onSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = HabitOSTheme.colors.outline)
        },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = HabitOSSpacing.lg)
                .padding(bottom = HabitOSSpacing.lg),
        ) {
            Text(
                text = stringResource(
                    id = if (state.isNewTask) R.string.editor_title_new else R.string.editor_title_edit,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            ) {
                TaskEditorTitleNotesFields(
                    title = state.title,
                    notes = state.notes,
                    onAction = onAction,
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TaskEditorAreaSection(
                    areas = areas,
                    selectedAreaId = state.areaId,
                    onSelectArea = { onAction(TaskEditorAction.AreaSelected(it)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TaskSchedulePickerRow(
                    scheduledEpochDay = state.scheduledEpochDay,
                    startMinute = state.startMinute,
                    onDatePicked = { onAction(TaskEditorAction.DatePicked(it)) },
                    onTimePicked = { onAction(TaskEditorAction.TimePicked(it)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TaskEditorDurationEstimateSection(
                    durationMin = state.durationMin,
                    estimateText = state.estimateText,
                    bufferedPlanMin = state.bufferedPlanMin,
                    onAction = onAction,
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TaskEditorSubtasksSection(
                    subtasks = state.subtasks,
                    newSubtaskText = state.newSubtaskText,
                    onAction = onAction,
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                TaskEditorTogglesSection(
                    isBig3 = state.isBig3,
                    reminderEnabled = state.reminderEnabled,
                    onAction = onAction,
                )
            }
            state.gentleMessageRes?.let { messageRes ->
                Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
                Surface(
                    shape = HabitOSShapeTokens.Chip,
                    color = HabitOSTheme.colors.warning.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(id = messageRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = HabitOSTheme.colors.onSurface,
                        modifier = Modifier.padding(HabitOSSpacing.md),
                    )
                }
            }
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            BigButton(
                text = stringResource(id = R.string.editor_save),
                onClick = onSave,
            )
        }
    }
}
