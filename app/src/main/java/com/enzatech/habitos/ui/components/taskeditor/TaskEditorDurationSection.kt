package com.enzatech.habitos.ui.components.taskeditor

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun TaskEditorDurationEstimateSection(
    durationMin: Int,
    estimateText: String,
    bufferedPlanMin: Int?,
    onAction: (TaskEditorAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        DurationChipsGrid(
            durationMin = durationMin,
            onSelectDuration = { onAction(TaskEditorAction.DurationSelected(it)) },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        EstimateAndBufferField(
            estimateText = estimateText,
            bufferedPlanMin = bufferedPlanMin,
            onEstimateChanged = { onAction(TaskEditorAction.EstimateChanged(it)) },
            onApplyBuffered = { onAction(TaskEditorAction.ApplyBufferedDuration) },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DurationChipsGrid(
    durationMin: Int,
    onSelectDuration: (Int) -> Unit,
) {
    val options = if (durationMin in TaskDurationHelper.durationPresetsMin) {
        TaskDurationHelper.durationPresetsMin
    } else {
        (TaskDurationHelper.durationPresetsMin + durationMin).sorted()
    }

    Text(
        text = stringResource(id = R.string.editor_duration_label, durationMin),
        style = MaterialTheme.typography.titleSmall,
        color = HabitOSTheme.colors.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
    ) {
        options.forEach { minutes ->
            val selected = minutes == durationMin
            val chipText = stringResource(id = R.string.editor_duration_chip, minutes)
            Surface(
                onClick = { onSelectDuration(minutes) },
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
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { this.contentDescription = chipText },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = HabitOSSpacing.md, vertical = HabitOSSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = chipText,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) HabitOSTheme.colors.primary else HabitOSTheme.colors.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun EstimateAndBufferField(
    estimateText: String,
    bufferedPlanMin: Int?,
    onEstimateChanged: (String) -> Unit,
    onApplyBuffered: () -> Unit,
) {
    OutlinedTextField(
        value = estimateText,
        onValueChange = onEstimateChanged,
        label = { Text(stringResource(id = R.string.editor_estimate_label)) },
        singleLine = true,
        shape = HabitOSShapeTokens.Button,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
    if (bufferedPlanMin != null) {
        val helperLabel = stringResource(id = R.string.editor_plan_for_min, bufferedPlanMin)
        val helperCd = stringResource(id = R.string.editor_plan_for_min_cd, bufferedPlanMin)
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Surface(
            onClick = onApplyBuffered,
            shape = HabitOSShapeTokens.Chip,
            color = HabitOSTheme.colors.primary.copy(alpha = 0.14f),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .semantics { this.contentDescription = helperCd },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = HabitOSSpacing.md, vertical = HabitOSSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = HabitOSTheme.colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
                Text(
                    text = helperLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.primary,
                )
            }
        }
    }
}
