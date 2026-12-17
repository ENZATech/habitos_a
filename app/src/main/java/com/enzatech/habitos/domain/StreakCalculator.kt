package com.enzatech.habitos.domain

import com.enzatech.habitos.data.prefs.UserStats

data class StreakState(
    val streak: Int = 0,
    val freezeTokens: Int = 0,
    val lastSuccessEpochDay: Long? = null,
    val frozenEpochDays: Set<Long> = emptySet(),
    val freshStartEpochDay: Long? = null,
) {
    fun toUserStatsTransform(base: UserStats): UserStats = base.copy(
        streak = streak,
        freezeTokens = freezeTokens,
        lastSuccessEpochDay = lastSuccessEpochDay,
        frozenEpochDays = frozenEpochDays,
        freshStartEpochDay = freshStartEpochDay,
    )

    companion object {
        fun fromUserStats(stats: UserStats): StreakState = StreakState(
            streak = stats.streak,
            freezeTokens = stats.freezeTokens,
            lastSuccessEpochDay = stats.lastSuccessEpochDay,
            frozenEpochDays = stats.frozenEpochDays,
            freshStartEpochDay = stats.freshStartEpochDay,
        )
    }
}

data class StreakEvaluationResult(
    val state: StreakState,
    val usedFreezeToken: Boolean = false,
    val earnedFreezeToken: Boolean = false,
    val resetOccurred: Boolean = false,
)

/**
 * Pure date-driven streak calculator supporting freeze tokens, 7-day rewards, and fresh starts.
 */
object StreakCalculator {
    const val DAYS_FOR_FREEZE_TOKEN = 7
    const val MAX_FREEZE_TOKENS = 3
    private const val FROZEN_HISTORY_RETENTION_DAYS = 30L

    /**
     * Checks whether any calendar days were missed before [todayEpochDay],
     * consuming freeze tokens silently day-by-day or resetting gently on a miss.
     */
    fun evaluateAcrossMidnight(
        current: StreakState,
        todayEpochDay: Long,
    ): StreakEvaluationResult {
        val minKeepDay = todayEpochDay - FROZEN_HISTORY_RETENTION_DAYS
        val prunedFrozen = current.frozenEpochDays.filter { it >= minKeepDay }.toSet()
        val lastSuccess = current.lastSuccessEpochDay

        if (lastSuccess == null || current.streak <= 0 || todayEpochDay <= lastSuccess + 1L) {
            return StreakEvaluationResult(
                state = current.copy(frozenEpochDays = prunedFrozen),
            )
        }

        var remainingTokens = current.freezeTokens.coerceIn(0, MAX_FREEZE_TOKENS)
        val updatedFrozen = prunedFrozen.toMutableSet()
        var usedAnyToken = false

        for (missedDay in (lastSuccess + 1L) until todayEpochDay) {
            if (missedDay in updatedFrozen) continue
            if (remainingTokens > 0) {
                remainingTokens -= 1
                updatedFrozen.add(missedDay)
                usedAnyToken = true
            } else {
                return StreakEvaluationResult(
                    state = StreakState(
                        streak = 0,
                        freezeTokens = 0,
                        lastSuccessEpochDay = lastSuccess,
                        frozenEpochDays = updatedFrozen,
                        freshStartEpochDay = todayEpochDay,
                    ),
                    usedFreezeToken = usedAnyToken,
                    earnedFreezeToken = false,
                    resetOccurred = true,
                )
            }
        }

        return StreakEvaluationResult(
            state = current.copy(
                freezeTokens = remainingTokens,
                frozenEpochDays = updatedFrozen,
            ),
            usedFreezeToken = usedAnyToken,
            earnedFreezeToken = false,
            resetOccurred = false,
        )
    }

    /**
     * Records a successful completion (task or routine) on [todayEpochDay].
     * First-ever success starts streak at 1 quietly; subsequent same-day calls keep state idempotent.
     */
    fun recordSuccess(
        current: StreakState,
        todayEpochDay: Long,
    ): StreakEvaluationResult {
        val lastSuccess = current.lastSuccessEpochDay
        if (lastSuccess != null && todayEpochDay <= lastSuccess) {
            return StreakEvaluationResult(
                state = current.copy(streak = current.streak.coerceAtLeast(1)),
            )
        }

        val across = evaluateAcrossMidnight(current, todayEpochDay)
        val base = across.state
        val nextStreak = base.streak + 1
        val hitMilestone = nextStreak > 0 && nextStreak % DAYS_FOR_FREEZE_TOKEN == 0
        val nextTokens = if (hitMilestone) {
            (base.freezeTokens + 1).coerceAtMost(MAX_FREEZE_TOKENS)
        } else {
            base.freezeTokens
        }
        val earnedToken = nextTokens > base.freezeTokens

        val isFreshStart = across.resetOccurred || (lastSuccess != null && base.streak == 0)
        val nextFreshStartDay = when {
            isFreshStart -> todayEpochDay
            nextStreak <= 1 -> base.freshStartEpochDay
            else -> null
        }

        return StreakEvaluationResult(
            state = StreakState(
                streak = nextStreak,
                freezeTokens = nextTokens,
                lastSuccessEpochDay = todayEpochDay,
                frozenEpochDays = base.frozenEpochDays - todayEpochDay,
                freshStartEpochDay = nextFreshStartDay,
            ),
            usedFreezeToken = across.usedFreezeToken,
            earnedFreezeToken = earnedToken,
            resetOccurred = across.resetOccurred,
        )
    }
}
