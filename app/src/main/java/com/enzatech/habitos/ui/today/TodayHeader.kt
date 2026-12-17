package com.enzatech.habitos.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.SoftProgressBar
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayHeader(
    epochDay: Long,
    doneCount: Int,
    totalCount: Int,
    progress: Float,
    viewMode: TodayViewMode,
    onViewModeChange: (TodayViewMode) -> Unit,
    modifier: Modifier = Modifier,
    isBadDay: Boolean = false,
    onRoughDayClick: () -> Unit = {},
    onTurnOffBadDay: () -> Unit = {},
) {
    val date = remember(epochDay) { LocalDate.ofEpochDay(epochDay) }
    val weekdayText = remember(date) {
        date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }
    val dateText = remember(date) {
        date.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault()))
    }
    val progressText = stringResource(id = R.string.today_progress_count, doneCount, totalCount)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = weekdayText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = HabitOSTheme.colors.onSurface,
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
            ViewModeToggle(
                viewMode = viewMode,
                onViewModeChange = onViewModeChange,
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            Text(
                text = progressText,
                style = MaterialTheme.typography.labelLarge,
                color = HabitOSTheme.colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            if (!isBadDay) {
                AreaChip(
                    label = stringResource(id = R.string.bad_day_chip),
                    accentColor = HabitOSTheme.colors.onSurfaceVariant,
                    onClick = onRoughDayClick,
                    contentDescription = stringResource(id = R.string.bad_day_chip_cd),
                )
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        SoftProgressBar(
            progress = progress,
            contentDescription = progressText,
        )
        if (isBadDay) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            GentleDayBanner(onTurnOff = onTurnOffBadDay)
        }
    }
}

@Composable
private fun GentleDayBanner(
    onTurnOff: () -> Unit,
) {
    val turnOffCd = stringResource(id = R.string.bad_day_turn_off_cd)
    Surface(
        shape = HabitOSShapeTokens.Chip,
        color = HabitOSTheme.colors.warning.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, HabitOSTheme.colors.warning.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = HabitOSSpacing.md, end = HabitOSSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(id = R.string.bad_day_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = HabitOSSpacing.sm),
            )
            TextButton(
                onClick = onTurnOff,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics { this.contentDescription = turnOffCd },
            ) {
                Text(
                    text = stringResource(id = R.string.bad_day_turn_off),
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ViewModeToggle(
    viewMode: TodayViewMode,
    onViewModeChange: (TodayViewMode) -> Unit,
) {
    Surface(
        shape = HabitOSShapeTokens.Button,
        color = HabitOSTheme.colors.surface,
        border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
    ) {
        Row(modifier = Modifier.padding(2.dp)) {
            ToggleSegment(
                label = stringResource(id = R.string.today_view_list),
                contentDescription = stringResource(id = R.string.today_view_list_cd),
                selected = viewMode == TodayViewMode.LIST,
                onClick = { onViewModeChange(TodayViewMode.LIST) },
            )
            ToggleSegment(
                label = stringResource(id = R.string.today_view_timeline),
                contentDescription = stringResource(id = R.string.today_view_timeline_cd),
                selected = viewMode == TodayViewMode.TIMELINE,
                onClick = { onViewModeChange(TodayViewMode.TIMELINE) },
            )
        }
    }
}

@Composable
private fun ToggleSegment(
    label: String,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = HabitOSShapeTokens.Chip,
        color = if (selected) {
            HabitOSTheme.colors.primary.copy(alpha = 0.16f)
        } else {
            HabitOSTheme.colors.surface
        },
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(HabitOSShapeTokens.Chip)
            .semantics {
                this.selected = selected
                this.contentDescription = contentDescription
            }
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = HabitOSSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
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
