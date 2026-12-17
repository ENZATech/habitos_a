package com.enzatech.habitos.ui.components.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.domain.TimelineLayoutCalculator
import com.enzatech.habitos.domain.TimelineScheduleLayout
import com.enzatech.habitos.domain.TodayTaskItem
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor
import java.util.Locale

private const val HOUR_HEIGHT_DP = 64f
private val LABEL_COLUMN_WIDTH = 56.dp

/**
 * Reusable 06:00-23:00 day timeline (64dp/hr) with a moving coral 'now' line and auto-scroll.
 */
@Composable
fun DayTimeline(
    layout: TimelineScheduleLayout,
    currentMinuteOfDay: Int,
    showNowLine: Boolean,
    onBlockClick: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier,
    onBlockLongPress: ((TaskEntity) -> Unit)? = null,
    showUnscheduledSection: Boolean = true,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    LaunchedEffect(showNowLine) {
        if (showNowLine) {
            val clamped = currentMinuteOfDay.coerceIn(
                TimelineLayoutCalculator.MIN_MINUTE,
                TimelineLayoutCalculator.MAX_MINUTE,
            )
            val nowDp = ((clamped - TimelineLayoutCalculator.MIN_MINUTE) / 60f) * HOUR_HEIGHT_DP
            val targetPx = with(density) { (nowDp.dp - 120.dp).toPx() }.coerceAtLeast(0f).toInt()
            scrollState.scrollTo(targetPx)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (showUnscheduledSection && layout.unscheduled.isNotEmpty()) {
            UnscheduledTimeRow(
                items = layout.unscheduled,
                onTaskClick = onBlockClick,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(bottom = HabitOSSpacing.xl),
        ) {
            TimelineGridCanvas(
                layout = layout,
                currentMinuteOfDay = currentMinuteOfDay,
                showNowLine = showNowLine,
                onBlockClick = onBlockClick,
                onBlockLongPress = onBlockLongPress,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnscheduledTimeRow(
    items: List<TodayTaskItem>,
    onTaskClick: (TaskEntity) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.today_timeline_unscheduled),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            items.forEach { item ->
                val accent = item.area?.let { parseHexColor(it.colorHex, HabitOSTheme.colors.primary) }
                    ?: HabitOSTheme.colors.primary
                AreaChip(
                    label = item.task.title,
                    accentColor = accent,
                    onClick = { onTaskClick(item.task) },
                )
            }
        }
    }
}

@Composable
private fun TimelineGridCanvas(
    layout: TimelineScheduleLayout,
    currentMinuteOfDay: Int,
    showNowLine: Boolean,
    onBlockClick: (TaskEntity) -> Unit,
    onBlockLongPress: ((TaskEntity) -> Unit)?,
) {
    val totalHours = TimelineLayoutCalculator.END_HOUR - TimelineLayoutCalculator.START_HOUR
    val totalHeight = (totalHours * HOUR_HEIGHT_DP).dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeight),
    ) {
        val blocksAreaWidth = (maxWidth - LABEL_COLUMN_WIDTH).coerceAtLeast(120.dp)

        (TimelineLayoutCalculator.START_HOUR..TimelineLayoutCalculator.END_HOUR).forEach { hour ->
            val topOffset = ((hour - TimelineLayoutCalculator.START_HOUR) * HOUR_HEIGHT_DP).dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = topOffset),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = String.format(Locale.US, "%02d:00", hour),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                    modifier = Modifier.width(LABEL_COLUMN_WIDTH),
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = HabitOSTheme.colors.outline.copy(alpha = 0.65f),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        layout.blocks.forEach { block ->
            val topDp = (((block.startMinute - TimelineLayoutCalculator.MIN_MINUTE) / 60f) * HOUR_HEIGHT_DP).dp
            val rawHeightDp = (((block.endMinute - block.startMinute) / 60f) * HOUR_HEIGHT_DP).dp
            val heightDp = (rawHeightDp - 2.dp).coerceAtLeast(28.dp)
            val columnWidth = blocksAreaWidth / block.columnCount
            val leftOffset = LABEL_COLUMN_WIDTH + (columnWidth * block.columnIndex)

            TimelineBlockCard(
                block = block,
                onClick = onBlockClick,
                onLongPress = onBlockLongPress,
                modifier = Modifier
                    .offset(x = leftOffset, y = topDp + 1.dp)
                    .width((columnWidth - 4.dp).coerceAtLeast(48.dp))
                    .height(heightDp),
            )
        }

        if (showNowLine &&
            currentMinuteOfDay in TimelineLayoutCalculator.MIN_MINUTE..TimelineLayoutCalculator.MAX_MINUTE
        ) {
            NowMarkerLine(
                currentMinuteOfDay = currentMinuteOfDay,
                modifier = Modifier.padding(start = LABEL_COLUMN_WIDTH - 4.dp),
            )
        }
    }
}

@Composable
private fun NowMarkerLine(
    currentMinuteOfDay: Int,
    modifier: Modifier = Modifier,
) {
    val nowCd = stringResource(id = R.string.today_timeline_now_cd)
    val offsetDp = (((currentMinuteOfDay - TimelineLayoutCalculator.MIN_MINUTE) / 60f) * HOUR_HEIGHT_DP).dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = offsetDp - 4.dp)
            .semantics { this.contentDescription = nowCd },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(HabitOSTheme.colors.nowMarker),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(HabitOSTheme.colors.nowMarker),
        )
    }
}
