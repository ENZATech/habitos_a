package com.enzatech.habitos.ui.rewards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enzatech.habitos.data.db.RoutineLogEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.data.repo.FocusRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.AchievementEvaluator
import com.enzatech.habitos.domain.AchievementCounts
import com.enzatech.habitos.domain.AchievementId
import com.enzatech.habitos.domain.RewardsCoordinator
import com.enzatech.habitos.domain.StreakCalculator
import com.enzatech.habitos.domain.XpCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

/**
 * ViewModel for the Me tab displaying XP level, streak, freeze tokens, 7-day dots, and achievements.
 */
class MeViewModel(
    statsStore: StatsStore,
    taskRepository: TaskRepository,
    focusRepository: FocusRepository,
    routineRepository: RoutineRepository,
    private val rewardsCoordinator: RewardsCoordinator,
) : ViewModel() {
    init {
        viewModelScope.launch {
            rewardsCoordinator.syncMidnightAndAchievements()
        }
    }

    val uiState: StateFlow<MeUiState> = combine(
        statsStore.stats,
        taskRepository.observeCompletedTasks(),
        focusRepository.observeCompletedSessionCount(),
        routineRepository.observeFinishedLogs(),
    ) { stats, completedTasks, focusDoneCount, finishedLogs ->
        val today = LocalDate.now().toEpochDay()
        val tasksDoneCount = completedTasks.size
        val routinesDoneCount = finishedLogs.size

        val unlockedKeys = AchievementEvaluator.unlockedKeys(
            existing = stats.achievements,
            counts = AchievementCounts(
                tasksDoneCount = tasksDoneCount,
                focusDoneCount = focusDoneCount,
                routinesDoneCount = routinesDoneCount,
                currentStreak = stats.streak,
            ),
        )

        MeUiState(
            xp = stats.xp,
            level = XpCalculator.levelForXp(stats.xp),
            xpInLevel = XpCalculator.xpInCurrentLevel(stats.xp),
            xpPerLevel = XpCalculator.XP_PER_LEVEL,
            levelProgress = XpCalculator.levelProgress(stats.xp),
            streak = stats.streak,
            freezeTokens = stats.freezeTokens.coerceIn(0, StreakCalculator.MAX_FREEZE_TOKENS),
            maxFreezeTokens = StreakCalculator.MAX_FREEZE_TOKENS,
            showFreshStartMessage = stats.freshStartEpochDay == today && stats.streak <= 1,
            last7Days = buildLast7Days(
                completedTasks = completedTasks,
                finishedLogs = finishedLogs,
                frozenDays = stats.frozenEpochDays,
                todayEpochDay = today,
            ),
            achievements = buildAchievements(
                unlockedKeys = unlockedKeys,
                tasksDoneCount = tasksDoneCount,
                focusDoneCount = focusDoneCount,
                streak = stats.streak,
                routinesDoneCount = routinesDoneCount,
            ),
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MeUiState(),
    )

    private fun buildLast7Days(
        completedTasks: List<TaskEntity>,
        finishedLogs: List<RoutineLogEntity>,
        frozenDays: Set<Long>,
        todayEpochDay: Long,
    ): List<DayDotItem> {
        val zone = ZoneId.systemDefault()
        val locale = Locale.getDefault()
        val completedDays = buildSet {
            completedTasks.forEach { task ->
                val day = task.completedAtMillis?.let { millis ->
                    Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().toEpochDay()
                } ?: task.scheduledEpochDay
                if (day != null) add(day)
            }
            finishedLogs.forEach { log ->
                add(log.epochDay)
            }
        }

        return ((todayEpochDay - 6L)..todayEpochDay).map { day ->
            val date = LocalDate.ofEpochDay(day)
            val isCompleted = day in completedDays
            DayDotItem(
                epochDay = day,
                shortLabel = date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                fullDayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                isCompleted = isCompleted,
                isFrozen = !isCompleted && day in frozenDays,
                isToday = day == todayEpochDay,
            )
        }
    }

    private fun buildAchievements(
        unlockedKeys: Set<String>,
        tasksDoneCount: Int,
        focusDoneCount: Int,
        streak: Int,
        routinesDoneCount: Int,
    ): List<AchievementUiItem> = listOf(
        AchievementUiItem(
            id = AchievementId.FIRST_TASK,
            unlocked = AchievementId.FIRST_TASK.key in unlockedKeys,
            currentProgress = tasksDoneCount.coerceAtMost(1),
            targetProgress = 1,
        ),
        AchievementUiItem(
            id = AchievementId.THREE_FOCUS_SESSIONS,
            unlocked = AchievementId.THREE_FOCUS_SESSIONS.key in unlockedKeys,
            currentProgress = focusDoneCount.coerceAtMost(3),
            targetProgress = 3,
        ),
        AchievementUiItem(
            id = AchievementId.SEVEN_DAY_STREAK,
            unlocked = AchievementId.SEVEN_DAY_STREAK.key in unlockedKeys,
            currentProgress = streak.coerceAtMost(7),
            targetProgress = 7,
        ),
        AchievementUiItem(
            id = AchievementId.FIRST_ROUTINE_FINISHED,
            unlocked = AchievementId.FIRST_ROUTINE_FINISHED.key in unlockedKeys,
            currentProgress = routinesDoneCount.coerceAtMost(1),
            targetProgress = 1,
        ),
        AchievementUiItem(
            id = AchievementId.TWENTY_TASKS_DONE,
            unlocked = AchievementId.TWENTY_TASKS_DONE.key in unlockedKeys,
            currentProgress = tasksDoneCount.coerceAtMost(20),
            targetProgress = 20,
        ),
    )
}
