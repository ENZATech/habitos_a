package com.enzatech.habitos.ui.components.taskeditor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor

@Composable
fun TaskEditorTitleNotesFields(
    title: String,
    notes: String,
    onAction: (TaskEditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = title,
            onValueChange = { onAction(TaskEditorAction.TitleChanged(it)) },
            label = { Text(stringResource(id = R.string.editor_task_title_label)) },
            singleLine = true,
            shape = HabitOSShapeTokens.Button,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        OutlinedTextField(
            value = notes,
            onValueChange = { onAction(TaskEditorAction.NotesChanged(it)) },
            label = { Text(stringResource(id = R.string.editor_task_notes_label)) },
            minLines = 2,
            maxLines = 4,
            shape = HabitOSShapeTokens.Button,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskEditorAreaSection(
    areas: List<LifeAreaEntity>,
    selectedAreaId: Long?,
    onSelectArea: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.editor_area_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            areas.forEach { area ->
                AreaChip(
                    label = area.name,
                    accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                    selected = area.id == selectedAreaId,
                    onClick = { onSelectArea(area.id) },
                )
            }
        }
    }
}

@Composable
fun TaskEditorTogglesSection(
    isBig3: Boolean,
    reminderEnabled: Boolean,
    onAction: (TaskEditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val big3Label = stringResource(id = R.string.editor_big3_label)
    val reminderLabel = stringResource(id = R.string.editor_reminder_label)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(HabitOSShapeTokens.Chip)
                .clickable(role = Role.Switch) { onAction(TaskEditorAction.Big3Toggled(!isBig3)) }
                .semantics { this.contentDescription = big3Label }
                .padding(horizontal = HabitOSSpacing.xs, vertical = HabitOSSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isBig3) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = if (isBig3) HabitOSTheme.colors.warning else HabitOSTheme.colors.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(HabitOSSpacing.md))
                Column {
                    Text(
                        text = big3Label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = HabitOSTheme.colors.onSurface,
                    )
                    Text(
                        text = stringResource(id = R.string.editor_big3_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }
            Switch(
                checked = isBig3,
                onCheckedChange = { onAction(TaskEditorAction.Big3Toggled(it)) },
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(HabitOSShapeTokens.Chip)
                .clickable(role = Role.Switch) { onAction(TaskEditorAction.ReminderToggled(!reminderEnabled)) }
                .semantics { this.contentDescription = reminderLabel }
                .padding(horizontal = HabitOSSpacing.xs, vertical = HabitOSSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = reminderLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Switch(
                checked = reminderEnabled,
                onCheckedChange = { onAction(TaskEditorAction.ReminderToggled(it)) },
            )
        }
    }
}
