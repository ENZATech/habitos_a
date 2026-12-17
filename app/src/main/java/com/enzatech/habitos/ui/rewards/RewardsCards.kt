package com.enzatech.habitos.ui.rewards

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.AchievementId
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.components.SoftProgressBar
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun LevelXpCard(
    level: Int,
    xp: Int,
    xpInLevel: Int,
    xpPerLevel: Int,
    levelProgress: Float,
    modifier: Modifier = Modifier,
) {
    val barCd = stringResource(id = R.string.rewards_xp_bar_cd, xpInLevel, xpPerLevel)
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.rewards_level, level),
                style = MaterialTheme.typography.headlineMedium,
                color = HabitOSTheme.colors.onSurface,
            )
            Text(
                text = stringResource(id = R.string.rewards_xp_progress, xpInLevel, xpPerLevel),
                style = MaterialTheme.typography.labelLarge,
                color = HabitOSTheme.colors.primary,
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        SoftProgressBar(
            progress = levelProgress,
            progressColor = HabitOSTheme.colors.primary,
            contentDescription = barCd,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Text(
            text = stringResource(id = R.string.rewards_total_xp, xp),
            style = MaterialTheme.typography.labelMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
fun StreakAndWeekCard(
    streak: Int,
    freezeTokens: Int,
    maxFreezeTokens: Int,
    showFreshStartMessage: Boolean,
    last7Days: List<DayDotItem>,
    modifier: Modifier = Modifier,
) {
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        StreakHeaderRow(
            streak = streak,
            freezeTokens = freezeTokens,
            maxFreezeTokens = maxFreezeTokens,
        )
        if (showFreshStartMessage) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            FreshStartCallout()
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = R.string.rewards_last_7_days),
            style = MaterialTheme.typography.labelLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            last7Days.forEach { day ->
                DayDotColumn(item = day)
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Text(
            text = stringResource(id = R.string.rewards_tokens_hint),
            style = MaterialTheme.typography.labelMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun StreakHeaderRow(
    streak: Int,
    freezeTokens: Int,
    maxFreezeTokens: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (streak > 0) HabitOSTheme.colors.warning else HabitOSTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.xs))
            Text(
                text = if (streak > 0) {
                    stringResource(id = R.string.rewards_streak_title, streak)
                } else {
                    stringResource(id = R.string.rewards_streak_empty)
                },
                style = MaterialTheme.typography.titleMedium,
                color = HabitOSTheme.colors.onSurface,
            )
        }
        Surface(
            shape = HabitOSShapeTokens.Chip,
            color = HabitOSTheme.colors.primary.copy(alpha = 0.14f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = HabitOSSpacing.sm, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.AcUnit,
                    contentDescription = null,
                    tint = HabitOSTheme.colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(
                        id = R.string.rewards_tokens_pill,
                        freezeTokens,
                        maxFreezeTokens,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = HabitOSTheme.colors.primary,
                )
            }
        }
    }
}

@Composable
private fun FreshStartCallout() {
    Surface(
        shape = HabitOSShapeTokens.Chip,
        color = HabitOSTheme.colors.warning.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, HabitOSTheme.colors.warning.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(id = R.string.rewards_fresh_start),
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurface,
            modifier = Modifier.padding(horizontal = HabitOSSpacing.md, vertical = HabitOSSpacing.sm),
        )
    }
}

@Composable
private fun DayDotColumn(item: DayDotItem) {
    val dotCd = stringResource(
        id = when {
            item.isCompleted -> R.string.rewards_dot_done_cd
            item.isFrozen -> R.string.rewards_dot_frozen_cd
            else -> R.string.rewards_dot_empty_cd
        },
        item.fullDayName,
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.semantics(mergeDescendants = true) { this.contentDescription = dotCd },
    ) {
        val fillColor = when {
            item.isCompleted -> HabitOSTheme.colors.success
            item.isFrozen -> HabitOSTheme.colors.primary.copy(alpha = 0.20f)
            else -> HabitOSTheme.colors.track
        }
        val borderModifier = when {
            item.isFrozen -> Modifier.border(1.5.dp, HabitOSTheme.colors.primary, CircleShape)
            item.isToday && !item.isCompleted -> Modifier.border(
                1.5.dp,
                HabitOSTheme.colors.primary.copy(alpha = 0.6f),
                CircleShape,
            )
            else -> Modifier
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(fillColor)
                .then(borderModifier),
            contentAlignment = Alignment.Center,
        ) {
            if (item.isCompleted) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = HabitOSTheme.colors.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            } else if (item.isFrozen) {
                Icon(
                    imageVector = Icons.Outlined.AcUnit,
                    contentDescription = null,
                    tint = HabitOSTheme.colors.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Text(
            text = item.shortLabel,
            style = MaterialTheme.typography.labelMedium,
            color = if (item.isToday) {
                HabitOSTheme.colors.primary
            } else {
                HabitOSTheme.colors.onSurfaceVariant
            },
        )
    }
}

@Composable
fun AchievementCard(
    item: AchievementUiItem,
    modifier: Modifier = Modifier,
) {
    val (titleRes, descRes) = when (item.id) {
        AchievementId.FIRST_TASK -> R.string.rewards_ach_first_task_title to R.string.rewards_ach_first_task_desc
        AchievementId.THREE_FOCUS_SESSIONS -> R.string.rewards_ach_three_focus_title to R.string.rewards_ach_three_focus_desc
        AchievementId.SEVEN_DAY_STREAK -> R.string.rewards_ach_seven_streak_title to R.string.rewards_ach_seven_streak_desc
        AchievementId.FIRST_ROUTINE_FINISHED -> R.string.rewards_ach_first_routine_title to R.string.rewards_ach_first_routine_desc
        AchievementId.TWENTY_TASKS_DONE -> R.string.rewards_ach_twenty_tasks_title to R.string.rewards_ach_twenty_tasks_desc
    }
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (item.unlocked) {
                    Icons.Outlined.CheckCircle
                } else {
                    Icons.Outlined.EmojiEvents
                },
                contentDescription = null,
                tint = if (item.unlocked) {
                    HabitOSTheme.colors.success
                } else {
                    HabitOSTheme.colors.onSurfaceVariant
                },
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (item.unlocked) {
                        HabitOSTheme.colors.onSurface
                    } else {
                        HabitOSTheme.colors.onSurfaceVariant
                    },
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
            if (!item.unlocked) {
                Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
                Text(
                    text = "${item.currentProgress}/${item.targetProgress}",
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}
