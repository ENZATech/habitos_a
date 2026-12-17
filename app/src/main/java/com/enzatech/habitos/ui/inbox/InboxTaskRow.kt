package com.enzatech.habitos.ui.inbox

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSMotion
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor
import com.enzatech.habitos.ui.theme.rememberShouldAnimate

/**
 * Swipeable inbox card: right = Do today, left = Delete, tap = Edit.
 */
@Composable
fun InboxTaskRow(
    item: InboxTaskItem,
    onClick: () -> Unit,
    onDoToday: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissState = rememberSwipeToDismissBoxState()
    val shouldAnimate = rememberShouldAnimate()
    val direction = dismissState.dismissDirection

    val bgColor by animateColorAsState(
        targetValue = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> HabitOSTheme.colors.success.copy(alpha = 0.20f)
            SwipeToDismissBoxValue.EndToStart -> HabitOSTheme.colors.warning.copy(alpha = 0.20f)
            SwipeToDismissBoxValue.Settled -> Color.Transparent
        },
        animationSpec = tween(durationMillis = if (shouldAnimate) HabitOSMotion.ShortDurationMs else 0),
        label = "inboxSwipeBg",
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.fillMaxWidth(),
        onDismiss = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> onDoToday()
                SwipeToDismissBoxValue.EndToStart -> onDelete()
                SwipeToDismissBoxValue.Settled -> Unit
            }
        },
        backgroundContent = {
            InboxSwipeBackground(direction = direction, backgroundColor = bgColor)
        },
    ) {
        InboxTaskCardContent(item = item, onClick = onClick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InboxTaskCardContent(
    item: InboxTaskItem,
    onClick: () -> Unit,
) {
    HabitOSCard(
        onClick = onClick,
        contentDescription = stringResource(id = R.string.inbox_task_cd, item.task.title),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = item.task.title,
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        if (item.task.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = item.task.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.area != null || item.subtaskCount > 0 || item.task.durationMin != 25) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
            ) {
                item.area?.let { area ->
                    AreaChip(
                        label = area.name,
                        accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                    )
                }
                if (item.task.durationMin != 25) {
                    Text(
                        text = stringResource(id = R.string.inbox_duration_short, item.task.durationMin),
                        style = MaterialTheme.typography.labelMedium,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
                if (item.subtaskCount > 0) {
                    Text(
                        text = stringResource(id = R.string.inbox_subtasks_count, item.subtaskCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
            }
        }
    }
}
