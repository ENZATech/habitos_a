package com.enzatech.habitos.ui.rewards

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.domain.AchievementId
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun MeScreen(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
) {
    val container = rememberAppContainer()
    val viewModel: MeViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            MeViewModel(
                statsStore = it.statsStore,
                taskRepository = it.taskRepository,
                focusRepository = it.focusRepository,
                routineRepository = it.routineRepository,
                rewardsCoordinator = it.rewardsCoordinator,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MeScreenContent(
        uiState = uiState,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
fun MeScreenContent(
    uiState: MeUiState,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = HabitOSSpacing.lg),
        contentPadding = PaddingValues(top = HabitOSSpacing.lg, bottom = HabitOSSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.md),
    ) {
        item(key = "me_header") {
            MeHeader(onOpenSettings = onOpenSettings)
        }
        item(key = "level_xp") {
            LevelXpCard(
                level = uiState.level,
                xp = uiState.xp,
                xpInLevel = uiState.xpInLevel,
                xpPerLevel = uiState.xpPerLevel,
                levelProgress = uiState.levelProgress,
            )
        }
        item(key = "streak_week") {
            StreakAndWeekCard(
                streak = uiState.streak,
                freezeTokens = uiState.freezeTokens,
                maxFreezeTokens = uiState.maxFreezeTokens,
                showFreshStartMessage = uiState.showFreshStartMessage,
                last7Days = uiState.last7Days,
            )
        }
        item(key = "achievements_header") {
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.rewards_achievements_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = HabitOSTheme.colors.onSurface,
                )
                Text(
                    text = stringResource(id = R.string.rewards_achievements_count, uiState.unlockedCount),
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.primary,
                )
            }
        }
        items(items = uiState.achievements, key = { it.id.key }) { item ->
            AchievementCard(item = item)
        }
    }
}

@Composable
private fun MeHeader(onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.nav_me),
                style = MaterialTheme.typography.headlineLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = stringResource(id = R.string.rewards_me_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(id = R.string.settings_open_cd),
                tint = HabitOSTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MeScreenPreview() {
    val sampleDays = listOf(
        DayDotItem(20_500L, "M", "Monday", isCompleted = true, isFrozen = false, isToday = false),
        DayDotItem(20_501L, "T", "Tuesday", isCompleted = true, isFrozen = false, isToday = false),
        DayDotItem(20_502L, "W", "Wednesday", isCompleted = false, isFrozen = true, isToday = false),
        DayDotItem(20_503L, "T", "Thursday", isCompleted = true, isFrozen = false, isToday = false),
        DayDotItem(20_504L, "F", "Friday", isCompleted = true, isFrozen = false, isToday = false),
        DayDotItem(20_505L, "S", "Saturday", isCompleted = false, isFrozen = false, isToday = false),
        DayDotItem(20_506L, "S", "Sunday", isCompleted = true, isFrozen = false, isToday = true),
    )
    val sampleAchievements = listOf(
        AchievementUiItem(AchievementId.FIRST_TASK, unlocked = true, 1, 1),
        AchievementUiItem(AchievementId.THREE_FOCUS_SESSIONS, unlocked = true, 3, 3),
        AchievementUiItem(AchievementId.SEVEN_DAY_STREAK, unlocked = false, 5, 7),
        AchievementUiItem(AchievementId.FIRST_ROUTINE_FINISHED, unlocked = true, 1, 1),
        AchievementUiItem(AchievementId.TWENTY_TASKS_DONE, unlocked = false, 14, 20),
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            MeScreenContent(
                uiState = MeUiState(
                    xp = 275,
                    level = 2,
                    xpInLevel = 75,
                    levelProgress = 75f / 200f,
                    streak = 5,
                    freezeTokens = 1,
                    last7Days = sampleDays,
                    achievements = sampleAchievements,
                    isLoading = false,
                ),
            )
        }
    }
}
