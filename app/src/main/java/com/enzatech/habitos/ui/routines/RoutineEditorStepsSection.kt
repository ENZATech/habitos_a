package com.enzatech.habitos.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun RoutineEditorStepsSection(
    steps: List<RoutineStepDraft>,
    newStepTitle: String,
    newStepMinutesText: String,
    onAction: (RoutineEditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.routines_editor_steps_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        steps.forEachIndexed { index, step ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = HabitOSTheme.colors.onSurface,
                    )
                    Text(
                        text = stringResource(id = R.string.inbox_duration_short, step.durationMin),
                        style = MaterialTheme.typography.labelMedium,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { onAction(RoutineEditorAction.MoveStepUp(index)) },
                    enabled = index > 0,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowUp,
                        contentDescription = stringResource(id = R.string.routines_editor_step_up_cd),
                    )
                }
                IconButton(
                    onClick = { onAction(RoutineEditorAction.MoveStepDown(index)) },
                    enabled = index < steps.lastIndex,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = stringResource(id = R.string.routines_editor_step_down_cd),
                    )
                }
                IconButton(
                    onClick = { onAction(RoutineEditorAction.RemoveStep(step.localId)) },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(id = R.string.routines_editor_step_remove_cd),
                        tint = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
        ) {
            OutlinedTextField(
                value = newStepTitle,
                onValueChange = { onAction(RoutineEditorAction.NewStepTitleChanged(it)) },
                label = { Text(stringResource(id = R.string.routines_editor_step_title_hint)) },
                singleLine = true,
                shape = HabitOSShapeTokens.Button,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onAction(RoutineEditorAction.AddStep) }),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = newStepMinutesText,
                onValueChange = { onAction(RoutineEditorAction.NewStepMinutesChanged(it)) },
                label = { Text(stringResource(id = R.string.routines_editor_step_min_hint)) },
                singleLine = true,
                shape = HabitOSShapeTokens.Button,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(72.dp),
            )
            IconButton(
                onClick = { onAction(RoutineEditorAction.AddStep) },
                enabled = newStepTitle.isNotBlank(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(id = R.string.routines_editor_step_add_cd),
                    tint = HabitOSTheme.colors.primary,
                )
            }
        }
    }
}
