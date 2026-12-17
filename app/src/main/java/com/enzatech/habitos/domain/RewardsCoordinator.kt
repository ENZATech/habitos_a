package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.data.prefs.UserStats
import com.enzatech.habitos.data.repo.FocusRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.data.repo.TaskRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

enum class AchievementId(val key: String) {
    FIRST_TASK("first_task"),
    THREE_FOCUS_SESSIONS("three_focus_sessions"),
    SEVEN_DAY_STREAK("seven_day_streak"),
    FIRST_ROUTINE_FINISHED("first_routine_finished"),
    TWENTY_TASKS_DONE("twenty_tasks_done"),
}

data class AchievementCounts(
    val tasksDoneCount: Int,
    val focusDoneCount: Int,
    val routinesDoneCount: Int,
    val currentStreak: Int,
)

object AchievementEvaluator {
    fun unlockedKeys(
        existing: Set<String>,
        counts: AchievementCounts,
    ): Set<String> {
        val result = existing.toMutableSet()
        if (counts.tasksDoneCount >= 1) result.add(AchievementId.FIRST_TASK.key)
        if (counts.focusDoneCount >= 3) result.add(AchievementId.THREE_FOCUS_SESSIONS.key)
        if (counts.currentStreak >= 7) result.add(AchievementId.SEVEN_DAY_STREAK.key)
        if (counts.routinesDoneCount >= 1) result.add(AchievementId.FIRST_ROUTINE_FINISHED.key)
        if (counts.tasksDoneCount >= 20) result.add(AchievementId.TWENTY_TASKS_DONE.key)
        return result
    }
}

/**
 * Coordinates XP awards, daily streak updates across midnight, and achievement unlocks.
 */
class RewardsCoordinator(
    private val statsStore: StatsStore,
    private val taskRepository: TaskRepository,
    private val focusRepository: FocusRepository,
    private val routineRepository: RoutineRepository,
) : TaskCompletionHook, FocusCompletionHook, RoutineCompletionHook {
    private val mutex = Mutex()

    override suspend fun onTaskCompleted(task: TaskEntity) = mutex.withLock {
        val today = LocalDate.now().toEpochDay()
        val tasksDone = taskRepository.countCompletedTasks()
        val focusDone = focusRepository.countCompletedSessions()
        val routinesDone = routineRepository.countFinishedLogs()
        val earnedXp = XpCalculator.xpForTask(task)

        statsStore.updateStats { current ->
            val streakOutcome = StreakCalculator.recordSuccess(
                current = StreakState.fromUserStats(current),
                todayEpochDay = today,
            )
            applyRewardUpdate(
                current = current,
                streakState = streakOutcome.state,
                addedXp = earnedXp,
                tasksDone = tasksDone,
                focusDone = focusDone,
                routinesDone = routinesDone,
            )
        }
    }

    override suspend fun onFocusCompleted(session: FocusSessionEntity) = mutex.withLock {
        val today = LocalDate.now().toEpochDay()
        val tasksDone = taskRepository.countCompletedTasks()
        val focusDone = focusRepository.countCompletedSessions()
        val routinesDone = routineRepository.countFinishedLogs()
        val earnedXp = XpCalculator.xpForFocusSession()

        statsStore.updateStats { current ->
            val across = StreakCalculator.evaluateAcrossMidnight(
                current = StreakState.fromUserStats(current),
                todayEpochDay = today,
            )
            applyRewardUpdate(
                current = current,
                streakState = across.state,
                addedXp = earnedXp,
                tasksDone = tasksDone,
                focusDone = focusDone,
                routinesDone = routinesDone,
            )
        }
    }

    override suspend fun onRoutineCompleted(routine: RoutineEntity) = mutex.withLock {
        val today = LocalDate.now().toEpochDay()
        val tasksDone = taskRepository.countCompletedTasks()
        val focusDone = focusRepository.countCompletedSessions()
        val routinesDone = routineRepository.countFinishedLogs()
        val earnedXp = XpCalculator.xpForRoutine()

        statsStore.updateStats { current ->
            val streakOutcome = StreakCalculator.recordSuccess(
                current = StreakState.fromUserStats(current),
                todayEpochDay = today,
            )
            applyRewardUpdate(
                current = current,
                streakState = streakOutcome.state,
                addedXp = earnedXp,
                tasksDone = tasksDone,
                focusDone = focusDone,
                routinesDone = routinesDone,
            )
        }
    }

    suspend fun syncMidnightAndAchievements(todayEpochDay: Long = LocalDate.now().toEpochDay()) =
        mutex.withLock {
            val tasksDone = taskRepository.countCompletedTasks()
            val focusDone = focusRepository.countCompletedSessions()
            val routinesDone = routineRepository.countFinishedLogs()

            statsStore.updateStats { current ->
                val across = StreakCalculator.evaluateAcrossMidnight(
                    current = StreakState.fromUserStats(current),
                    todayEpochDay = todayEpochDay,
                )
                applyRewardUpdate(
                    current = current,
                    streakState = across.state,
                    addedXp = 0,
                    tasksDone = tasksDone,
                    focusDone = focusDone,
                    routinesDone = routinesDone,
                )
            }
        }

    private fun applyRewardUpdate(
        current: UserStats,
        streakState: StreakState,
        addedXp: Int,
        tasksDone: Int,
        focusDone: Int,
        routinesDone: Int,
    ): UserStats {
        val updatedAchievements = AchievementEvaluator.unlockedKeys(
            existing = current.achievements,
            counts = AchievementCounts(
                tasksDoneCount = tasksDone,
                focusDoneCount = focusDone,
                routinesDoneCount = routinesDone,
                currentStreak = streakState.streak,
            ),
        )
        return streakState.toUserStatsTransform(current).copy(
            xp = (current.xp + addedXp).coerceAtLeast(0),
            achievements = updatedAchievements,
        )
    }
}
