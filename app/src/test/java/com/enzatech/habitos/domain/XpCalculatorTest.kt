package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XpCalculatorTest {
    @Test
    fun xpRewardsMatchPlanValuesForTasksFocusAndRoutines() {
        val regularTask = TaskEntity(
            id = 1L,
            title = "Water plants",
            status = TaskStatus.DONE,
            isBig3 = false,
            createdAtMillis = 1L,
        )
        val big3Task = TaskEntity(
            id = 2L,
            title = "Submit assignment",
            status = TaskStatus.DONE,
            isBig3 = true,
            createdAtMillis = 2L,
        )

        assertEquals(10, XpCalculator.xpForTask(regularTask))
        assertEquals(20, XpCalculator.xpForTask(big3Task))
        assertEquals(15, XpCalculator.xpForFocusSession())
        assertEquals(25, XpCalculator.xpForRoutine())
    }

    @Test
    fun levelAndProgressFollowOnePlusXpDividedBy200() {
        assertEquals(1, XpCalculator.levelForXp(0))
        assertEquals(0, XpCalculator.xpInCurrentLevel(0))

        assertEquals(1, XpCalculator.levelForXp(199))
        assertEquals(199, XpCalculator.xpInCurrentLevel(199))

        assertEquals(2, XpCalculator.levelForXp(200))
        assertEquals(0, XpCalculator.xpInCurrentLevel(200))
        assertEquals(0f, XpCalculator.levelProgress(200), 0.0001f)

        assertEquals(3, XpCalculator.levelForXp(450))
        assertEquals(50, XpCalculator.xpInCurrentLevel(450))
        assertEquals(0.25f, XpCalculator.levelProgress(450), 0.0001f)
    }

    @Test
    fun achievementEvaluatorUnlocksAllFiveMilestonesAndRetainsExisting() {
        val afterFirstTask = AchievementEvaluator.unlockedKeys(
            existing = emptySet(),
            counts = AchievementCounts(
                tasksDoneCount = 1,
                focusDoneCount = 0,
                routinesDoneCount = 0,
                currentStreak = 1,
            ),
        )
        assertEquals(setOf(AchievementId.FIRST_TASK.key), afterFirstTask)

        val allUnlocked = AchievementEvaluator.unlockedKeys(
            existing = setOf(AchievementId.SEVEN_DAY_STREAK.key),
            counts = AchievementCounts(
                tasksDoneCount = 20,
                focusDoneCount = 3,
                routinesDoneCount = 1,
                currentStreak = 1,
            ),
        )
        assertEquals(5, allUnlocked.size)
        assertTrue(AchievementId.entries.all { it.key in allUnlocked })
    }
}
