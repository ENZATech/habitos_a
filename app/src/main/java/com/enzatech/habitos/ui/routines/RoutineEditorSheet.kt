package com.enzatech.habitos.ui.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAreaSection
import com.enzatech.habitos.ui.components.taskeditor.TaskTimePickerDialog
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorSheet(
    state: RoutineEditorUiState,
    areas: List<LifeAreaEntity>,
    onAction: (RoutineEditorAction) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showTimeDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = HabitOSShapeTokens.BottomSheet,
        containerColor = HabitOSTheme.colors.surface,
        contentColor = HabitOSTheme.colors.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = HabitOSTheme.colors.outline) },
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
                    id = if (state.isNew) R.string.routines_editor_new_title else R.string.routines_editor_edit_title,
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
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onAction(RoutineEditorAction.NameChanged(it)) },
                    label = { Text(stringResource(id = R.string.routines_editor_name_label)) },
                    singleLine = true,
                    shape = HabitOSShapeTokens.Button,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                TaskEditorAreaSection(
                    areas = areas,
                    selectedAreaId = state.areaId,
                    onSelectArea = { onAction(RoutineEditorAction.AreaSelected(it)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                WeekdayToggleRow(
                    daysMask = state.daysMask,
                    onToggleDay = { onAction(RoutineEditorAction.DayToggled(it)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
                RoutineTimePickerButton(
                    startMinute = state.startMinute,
                    onPickClick = { showTimeDialog = true },
                    onClear = { onAction(RoutineEditorAction.StartTimePicked(null)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                EssentialSwitchRow(
                    isEssential = state.isEssential,
                    onToggle = { onAction(RoutineEditorAction.EssentialToggled(it)) },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                RoutineEditorStepsSection(
                    steps = state.steps,
                    newStepTitle = state.newStepTitle,
                    newStepMinutesText = state.newStepMinutesText,
                    onAction = onAction,
                )
                if (!state.isNew) {
                    Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                    TextButton(
                        onClick = onDelete,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.routines_editor_delete),
                            color = HabitOSTheme.colors.onSurfaceVariant,
                        )
                    }
                }
            }
            state.gentleMessageRes?.let { msgRes ->
                Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
                Surface(
                    shape = HabitOSShapeTokens.Chip,
                    color = HabitOSTheme.colors.warning.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(id = msgRes),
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

    if (showTimeDialog) {
        TaskTimePickerDialog(
            initialMinute = state.startMinute ?: (7 * 60 + 30),
            onConfirm = { minute ->
                showTimeDialog = false
                onAction(RoutineEditorAction.StartTimePicked(minute))
            },
            onDismiss = { showTimeDialog = false },
        )
    }
}

@Composable
private fun WeekdayToggleRow(
    daysMask: Int,
    onToggleDay: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.routines_editor_days_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            DayOfWeek.entries.forEachIndexed { index, dayOfWeek ->
                val selected = (daysMask and (1 shl index)) != 0
                val letter = dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
                val fullName = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                Surface(
                    shape = HabitOSShapeTokens.Chip,
                    color = if (selected) {
                        HabitOSTheme.colors.primary.copy(alpha = 0.16f)
                    } else {
                        HabitOSTheme.colors.background
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) HabitOSTheme.colors.primary else HabitOSTheme.colors.outline,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(HabitOSShapeTokens.Chip)
                        .semantics {
                            this.selected = selected
                            this.contentDescription = fullName
                        }
                        .clickable(role = Role.Checkbox) { onToggleDay(index) },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) {
                                HabitOSTheme.colors.primary
                            } else {
                                HabitOSTheme.colors.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineTimePickerButton(
    startMinute: Int?,
    onPickClick: () -> Unit,
    onClear: () -> Unit,
) {
    val label = startMinute?.let { TaskDurationHelper.formatMinuteOfDay(it) }
        ?: stringResource(id = R.string.routines_editor_no_start_time)
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.routines_editor_start_time_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Surface(
            onClick = onPickClick,
            shape = HabitOSShapeTokens.Button,
            color = HabitOSTheme.colors.background,
            border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .semantics { this.contentDescription = label },
        ) {
            Row(
                modifier = Modifier.padding(start = HabitOSSpacing.md, end = HabitOSSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = HabitOSSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = if (startMinute != null) {
                            HabitOSTheme.colors.primary
                        } else {
                            HabitOSTheme.colors.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(HabitOSSpacing.md))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (startMinute != null) {
                            HabitOSTheme.colors.onSurface
                        } else {
                            HabitOSTheme.colors.onSurfaceVariant
                        },
                    )
                }
                if (startMinute != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(id = R.string.editor_clear_time_cd),
                            tint = HabitOSTheme.colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EssentialSwitchRow(
    isEssential: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val label = stringResource(id = R.string.routines_editor_essential_label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(HabitOSShapeTokens.Chip)
            .clickable(role = Role.Switch) { onToggle(!isEssential) }
            .semantics { this.contentDescription = label }
            .padding(horizontal = HabitOSSpacing.xs, vertical = HabitOSSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Text(
                text = stringResource(id = R.string.routines_editor_essential_hint),
                style = MaterialTheme.typography.bodySmall,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
        Switch(checked = isEssential, onCheckedChange = onToggle)
    }
}
