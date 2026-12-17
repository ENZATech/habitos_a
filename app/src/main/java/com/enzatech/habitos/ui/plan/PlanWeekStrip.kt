package com.enzatech.habitos.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.NextFreeSlotFinder
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val BASE_WEEK_PAGE = 500
private const val TOTAL_WEEK_PAGES = 1001

@Composable
fun PlanWeekStrip(
    todayEpochDay: Long,
    selectedEpochDay: Long,
    weekStartEpochDay: Long,
    daysWithTasks: Set<Long>,
    onSelectDay: (Long) -> Unit,
    onWeekOffsetChanged: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenWeeklyReset: () -> Unit = {},
) {
    val todayWeekStart = remember(todayEpochDay) {
        NextFreeSlotFinder.weekStartEpochDay(todayEpochDay)
    }
    val pagerState = rememberPagerState(
        initialPage = BASE_WEEK_PAGE,
        pageCount = { TOTAL_WEEK_PAGES },
    )
    val coroutineScope = rememberCoroutineScope()
    val shouldAnimate = rememberShouldAnimate()

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                onWeekOffsetChanged(page - BASE_WEEK_PAGE)
            }
    }

    val selectedDate = remember(selectedEpochDay) { LocalDate.ofEpochDay(selectedEpochDay) }
    val monthTitle = remember(selectedDate) {
        selectedDate.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        WeekStripHeader(
            monthTitle = monthTitle,
            showTodayChip = selectedEpochDay != todayEpochDay,
            onOpenWeeklyReset = onOpenWeeklyReset,
            onJumpToToday = {
                onJumpToToday()
                coroutineScope.launch {
                    if (shouldAnimate) {
                        pagerState.animateScrollToPage(BASE_WEEK_PAGE)
                    } else {
                        pagerState.scrollToPage(BASE_WEEK_PAGE)
                    }
                }
            },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val pageWeekStart = todayWeekStart + (page - BASE_WEEK_PAGE) * 7L
            WeekDaysRow(
                weekStartEpochDay = pageWeekStart,
                todayEpochDay = todayEpochDay,
                selectedEpochDay = selectedEpochDay,
                daysWithTasks = daysWithTasks,
                onSelectDay = onSelectDay,
            )
        }
    }
}

@Composable
private fun WeekStripHeader(
    monthTitle: String,
    showTodayChip: Boolean,
    onOpenWeeklyReset: () -> Unit,
    onJumpToToday: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = monthTitle,
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        AreaChip(
            label = stringResource(id = R.string.weekly_reset_button),
            accentColor = HabitOSTheme.colors.onSurfaceVariant,
            onClick = onOpenWeeklyReset,
            contentDescription = stringResource(id = R.string.weekly_reset_button_cd),
        )
        if (showTodayChip) {
            val todayCd = stringResource(id = R.string.plan_today_chip_cd)
            Surface(
                onClick = onJumpToToday,
                shape = HabitOSShapeTokens.Chip,
                color = HabitOSTheme.colors.primary.copy(alpha = 0.14f),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { this.contentDescription = todayCd },
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = HabitOSSpacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(id = R.string.plan_today_chip),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabitOSTheme.colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekDaysRow(
    weekStartEpochDay: Long,
    todayEpochDay: Long,
    selectedEpochDay: Long,
    daysWithTasks: Set<Long>,
    onSelectDay: (Long) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
    ) {
        for (offset in 0L..6L) {
            val epochDay = weekStartEpochDay + offset
            DayStripCell(
                epochDay = epochDay,
                isToday = epochDay == todayEpochDay,
                isSelected = epochDay == selectedEpochDay,
                hasTasks = epochDay in daysWithTasks,
                onClick = { onSelectDay(epochDay) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DayStripCell(
    epochDay: Long,
    isToday: Boolean,
    isSelected: Boolean,
    hasTasks: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = remember(epochDay) { LocalDate.ofEpochDay(epochDay) }
    val dayLetter = remember(date) {
        date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
    }
    val formattedDate = remember(epochDay) { TaskDurationHelper.formatEpochDay(epochDay) }
    val fullDayName = remember(date) {
        date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    }
    val cellCd = stringResource(
        id = if (hasTasks) R.string.plan_day_has_tasks_cd else R.string.plan_day_cd,
        fullDayName,
        formattedDate,
    )

    val containerColor = when {
        isSelected -> HabitOSTheme.colors.primary
        isToday -> HabitOSTheme.colors.primary.copy(alpha = 0.12f)
        else -> HabitOSTheme.colors.surface
    }
    val primaryTextColor = if (isSelected) {
        HabitOSTheme.colors.onPrimary
    } else {
        HabitOSTheme.colors.onSurface
    }
    val secondaryTextColor = if (isSelected) {
        HabitOSTheme.colors.onPrimary.copy(alpha = 0.85f)
    } else {
        HabitOSTheme.colors.onSurfaceVariant
    }
    val dotColor = if (isSelected) HabitOSTheme.colors.onPrimary else HabitOSTheme.colors.primary

    Surface(
        shape = HabitOSShapeTokens.Chip,
        color = containerColor,
        border = if (isSelected) null else BorderStroke(1.dp, HabitOSTheme.colors.outline),
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(HabitOSShapeTokens.Chip)
            .semantics {
                this.selected = isSelected
                this.contentDescription = cellCd
            }
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = HabitOSSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = dayLetter,
                style = MaterialTheme.typography.labelMedium,
                color = secondaryTextColor,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = primaryTextColor,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (hasTasks) dotColor else containerColor),
            )
        }
    }
}
