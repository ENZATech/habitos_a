package com.enzatech.habitos.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.ui.components.EmptyState
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun TodayListContent(
    uiState: TodayUiState,
    onToggleComplete: (TaskEntity) -> Unit,
    onToggleBig3: (TaskEntity) -> Unit,
    onToggleLater: () -> Unit,
    onStartFocus: (Long) -> Unit,
    onRunRoutine: (Long) -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onPickBig3FromInbox: () -> Unit,
    modifier: Modifier = Modifier,
    onKeepsMovingClick: (TaskEntity) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = HabitOSSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
    ) {
        if (!uiState.isLoading && uiState.isAllDoneForToday) {
            item(key = "all_done_today") {
                AllDoneForTodayBanner()
            }
        }
        if (!uiState.isLoading && !uiState.hasAnyTasks && !uiState.isAllDoneForToday) {
            item(key = "empty_today") {
                EmptyState(
                    icon = Icons.Outlined.Today,
                    headline = stringResource(id = R.string.today_empty_headline),
                    body = stringResource(id = R.string.today_empty_body),
                    actionLabel = stringResource(id = R.string.today_empty_action),
                    onAction = onPickBig3FromInbox,
                )
            }
        } else if (uiState.hasAnyTasks) {
            if (uiState.big3.isNotEmpty()) {
                item(key = "header_big3") {
                    SectionTitle(text = stringResource(id = R.string.today_big3_section))
                }
                items(items = uiState.big3, key = { "big3_${it.task.id}" }) { item ->
                    TodayTaskCard(
                        item = item,
                        showStartButton = true,
                        showStarToggle = false,
                        onToggleComplete = onToggleComplete,
                        onToggleBig3 = onToggleBig3,
                        onStartFocus = onStartFocus,
                        onClick = onTaskClick,
                        onKeepsMovingClick = onKeepsMovingClick,
                    )
                }
            }

            uiState.nowTask?.let { nowItem ->
                item(key = "header_now") {
                    Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                    SectionTitle(text = stringResource(id = R.string.today_now_section))
                }
                item(key = "now_${nowItem.task.id}") {
                    TodayTaskCard(
                        item = nowItem,
                        showStartButton = false,
                        showStarToggle = true,
                        onToggleComplete = onToggleComplete,
                        onToggleBig3 = onToggleBig3,
                        onStartFocus = onStartFocus,
                        onClick = onTaskClick,
                        onKeepsMovingClick = onKeepsMovingClick,
                    )
                }
            }

            uiState.nextTask?.let { nextItem ->
                item(key = "header_next") {
                    Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                    SectionTitle(text = stringResource(id = R.string.today_next_section))
                }
                item(key = "next_${nextItem.task.id}") {
                    TodayTaskCard(
                        item = nextItem,
                        showStartButton = false,
                        showStarToggle = true,
                        onToggleComplete = onToggleComplete,
                        onToggleBig3 = onToggleBig3,
                        onStartFocus = onStartFocus,
                        onClick = onTaskClick,
                        onKeepsMovingClick = onKeepsMovingClick,
                    )
                }
            }

            if (uiState.laterTasks.isNotEmpty()) {
                item(key = "header_later") {
                    Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                    LaterCollapseHeader(
                        count = uiState.laterTasks.size,
                        expanded = uiState.isLaterExpanded,
                        onToggle = onToggleLater,
                    )
                }
                if (uiState.isLaterExpanded) {
                    items(items = uiState.laterTasks, key = { "later_${it.task.id}" }) { item ->
                        TodayTaskCard(
                            item = item,
                            showStartButton = false,
                            showStarToggle = true,
                            onToggleComplete = onToggleComplete,
                            onToggleBig3 = onToggleBig3,
                            onStartFocus = onStartFocus,
                            onClick = onTaskClick,
                            onKeepsMovingClick = onKeepsMovingClick,
                        )
                    }
                }
            }
        }

        if (uiState.routinesToday.isNotEmpty()) {
            item(key = "routines_today") {
                Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
                TodayRoutinesSection(
                    routines = uiState.routinesToday,
                    onRunRoutine = onRunRoutine,
                )
            }
        }
    }
}

@Composable
private fun AllDoneForTodayBanner() {
    Surface(
        shape = HabitOSShapeTokens.Card,
        color = HabitOSTheme.colors.success.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, HabitOSTheme.colors.success.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(HabitOSSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = HabitOSTheme.colors.success,
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.today_all_done_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = HabitOSTheme.colors.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.today_all_done_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = HabitOSTheme.colors.onSurface,
    )
}

@Composable
private fun LaterCollapseHeader(
    count: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val toggleCd = stringResource(
        id = if (expanded) R.string.today_later_collapse_cd else R.string.today_later_expand_cd,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(HabitOSShapeTokens.Chip)
            .semantics { this.contentDescription = toggleCd }
            .clickable(role = Role.Button, onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(id = R.string.today_later_section, count),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Icon(
            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
            contentDescription = null,
            tint = HabitOSTheme.colors.onSurfaceVariant,
        )
    }
}
