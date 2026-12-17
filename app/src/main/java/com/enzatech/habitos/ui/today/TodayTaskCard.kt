package com.enzatech.habitos.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.components.TaskCompletionCheckbox
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayTaskCard(
    item: TodayTaskItem,
    showStartButton: Boolean,
    showStarToggle: Boolean,
    onToggleComplete: (TaskEntity) -> Unit,
    onToggleBig3: (TaskEntity) -> Unit,
    onStartFocus: (Long) -> Unit,
    onClick: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier,
    onKeepsMovingClick: (TaskEntity) -> Unit = {},
) {
    val task = item.task
    val isDone = task.status == TaskStatus.DONE

    HabitOSCard(
        onClick = { onClick(task) },
        contentDescription = stringResource(id = R.string.inbox_task_cd, task.title),
        contentPadding = PaddingValues(
            start = HabitOSSpacing.xs,
            end = HabitOSSpacing.md,
            top = HabitOSSpacing.sm,
            bottom = HabitOSSpacing.sm,
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TaskCompletionCheckbox(
                checked = isDone,
                onCheckedChange = { onToggleComplete(task) },
                contentDescription = stringResource(id = R.string.today_checkbox_cd, task.title),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = HabitOSSpacing.xs),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (isDone) TextDecoration.LineThrough else null,
                    ),
                    color = if (isDone) {
                        HabitOSTheme.colors.onSurfaceVariant
                    } else {
                        HabitOSTheme.colors.onSurface
                    },
                )
                Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                TodayTaskMetaRow(
                    item = item,
                    isDone = isDone,
                    onKeepsMovingClick = onKeepsMovingClick,
                )
            }
            TodayTaskActions(
                task = task,
                isDone = isDone,
                showStartButton = showStartButton,
                showStarToggle = showStarToggle,
                onToggleBig3 = onToggleBig3,
                onStartFocus = onStartFocus,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TodayTaskMetaRow(
    item: TodayTaskItem,
    isDone: Boolean,
    onKeepsMovingClick: (TaskEntity) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
    ) {
        item.area?.let { area ->
            AreaChip(
                label = area.name,
                accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        Text(
            text = stringResource(id = R.string.inbox_duration_short, item.task.durationMin),
            style = MaterialTheme.typography.labelMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterVertically),
        )
        item.task.startMinute?.let { minute ->
            Text(
                text = TaskDurationHelper.formatMinuteOfDay(minute),
                style = MaterialTheme.typography.labelMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        if (item.task.rolledOverCount >= 3 && !isDone) {
            AreaChip(
                label = stringResource(id = R.string.keeps_moving_chip),
                accentColor = HabitOSTheme.colors.warning,
                onClick = { onKeepsMovingClick(item.task) },
                contentDescription = stringResource(id = R.string.keeps_moving_cd),
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
private fun TodayTaskActions(
    task: TaskEntity,
    isDone: Boolean,
    showStartButton: Boolean,
    showStarToggle: Boolean,
    onToggleBig3: (TaskEntity) -> Unit,
    onStartFocus: (Long) -> Unit,
) {
    if (showStarToggle) {
        val starCd = stringResource(
            id = if (task.isBig3) R.string.today_unstar_cd else R.string.today_star_cd,
            task.title,
        )
        IconButton(onClick = { onToggleBig3(task) }) {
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
    if (showStartButton && !isDone) {
        Spacer(modifier = Modifier.width(HabitOSSpacing.xs))
        val startCd = stringResource(id = R.string.today_start_focus_cd, task.title)
        OutlinedButton(
            onClick = { onStartFocus(task.id) },
            shape = HabitOSShapeTokens.Button,
            border = BorderStroke(1.dp, HabitOSTheme.colors.primary),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = HabitOSTheme.colors.primary,
            ),
            contentPadding = PaddingValues(horizontal = HabitOSSpacing.md),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .semantics { this.contentDescription = startCd },
        ) {
            Icon(
                imageVector = Icons.Outlined.PlayArrow,
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.xs))
            Text(
                text = stringResource(id = R.string.today_start_focus),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
