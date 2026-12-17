package com.enzatech.habitos.ui.components.taskeditor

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun TaskEditorSubtasksSection(
    subtasks: List<SubtaskDraft>,
    newSubtaskText: String,
    onAction: (TaskEditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.editor_subtasks_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        subtasks.forEach { subtask ->
            val checkCd = stringResource(id = R.string.editor_subtask_check_cd, subtask.title)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = subtask.isDone,
                    onCheckedChange = { onAction(TaskEditorAction.ToggleSubtask(subtask.localId)) },
                    modifier = Modifier.semantics { this.contentDescription = checkCd },
                )
                Spacer(modifier = Modifier.width(HabitOSSpacing.xs))
                Text(
                    text = subtask.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (subtask.isDone) TextDecoration.LineThrough else null,
                    ),
                    color = if (subtask.isDone) {
                        HabitOSTheme.colors.onSurfaceVariant
                    } else {
                        HabitOSTheme.colors.onSurface
                    },
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onAction(TaskEditorAction.RemoveSubtask(subtask.localId)) }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(id = R.string.editor_subtask_remove_cd),
                        tint = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        OutlinedTextField(
            value = newSubtaskText,
            onValueChange = { onAction(TaskEditorAction.NewSubtaskTextChanged(it)) },
            placeholder = { Text(stringResource(id = R.string.editor_subtask_add_hint)) },
            singleLine = true,
            shape = HabitOSShapeTokens.Button,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { onAction(TaskEditorAction.AddSubtask) },
            ),
            trailingIcon = {
                if (newSubtaskText.isNotBlank()) {
                    IconButton(onClick = { onAction(TaskEditorAction.AddSubtask) }) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(id = R.string.editor_subtask_add_cd),
                            tint = HabitOSTheme.colors.primary,
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
