package com.enzatech.habitos.ui.components.timeline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.domain.TimelineBlock
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.areaChipBackgroundColor
import com.enzatech.habitos.ui.theme.areaChipTextColor
import com.enzatech.habitos.ui.theme.parseHexColor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TimelineBlockCard(
    block: TimelineBlock,
    onClick: (TaskEntity) -> Unit,
    onLongPress: ((TaskEntity) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isDark = HabitOSTheme.colors.isDark
    val accent = block.area?.let { parseHexColor(it.colorHex, HabitOSTheme.colors.primary) }
        ?: HabitOSTheme.colors.primary
    val fill = areaChipBackgroundColor(accent)
    val textColor = areaChipTextColor(accent, isDark = isDark)
    val isDone = block.task.status == TaskStatus.DONE
    val startLabel = TaskDurationHelper.formatMinuteOfDay(block.startMinute)
    val blockCd = stringResource(
        id = R.string.today_timeline_block_cd,
        block.task.title,
        startLabel,
        block.task.durationMin,
    )

    Surface(
        shape = HabitOSShapeTokens.Chip,
        color = fill,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .clip(HabitOSShapeTokens.Chip)
            .semantics { this.contentDescription = blockCd }
            .combinedClickable(
                role = Role.Button,
                onClick = { onClick(block.task) },
                onLongClick = onLongPress?.let { handler -> { handler(block.task) } },
            ),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = HabitOSSpacing.sm, vertical = HabitOSSpacing.xs),
            ) {
                Text(
                    text = block.task.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        textDecoration = if (isDone) TextDecoration.LineThrough else null,
                    ),
                    color = if (isDone) textColor.copy(alpha = 0.65f) else textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (block.endMinute - block.startMinute >= 35) {
                    Text(
                        text = "$startLabel • ${block.task.durationMin} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
