package com.enzatech.habitos.ui.rewards

import com.enzatech.habitos.domain.AchievementId
import com.enzatech.habitos.domain.StreakCalculator
import com.enzatech.habitos.domain.XpCalculator

data class DayDotItem(
    val epochDay: Long,
    val shortLabel: String,
    val fullDayName: String,
    val isCompleted: Boolean,
    val isFrozen: Boolean,
    val isToday: Boolean,
)

data class AchievementUiItem(
    val id: AchievementId,
    val unlocked: Boolean,
    val currentProgress: Int,
    val targetProgress: Int,
)

data class MeUiState(
    val xp: Int = 0,
    val level: Int = 1,
    val xpInLevel: Int = 0,
    val xpPerLevel: Int = XpCalculator.XP_PER_LEVEL,
    val levelProgress: Float = 0f,
    val streak: Int = 0,
    val freezeTokens: Int = 0,
    val maxFreezeTokens: Int = StreakCalculator.MAX_FREEZE_TOKENS,
    val showFreshStartMessage: Boolean = false,
    val last7Days: List<DayDotItem> = emptyList(),
    val achievements: List<AchievementUiItem> = emptyList(),
    val isLoading: Boolean = true,
) {
    val unlockedCount: Int
        get() = achievements.count { it.unlocked }
}
