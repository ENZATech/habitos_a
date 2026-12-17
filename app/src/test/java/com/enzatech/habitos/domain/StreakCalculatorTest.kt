package com.enzatech.habitos.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {
    private val day1 = LocalDate.of(2026, 3, 2).toEpochDay()

    @Test
    fun firstSuccessStartsAtOneAndSameDayRemainsIdempotent() {
        val first = StreakCalculator.recordSuccess(StreakState(), todayEpochDay = day1)
        assertEquals(1, first.state.streak)
        assertEquals(day1, first.state.lastSuccessEpochDay)
        assertNull(first.state.freshStartEpochDay)

        val secondSameDay = StreakCalculator.recordSuccess(first.state, todayEpochDay = day1)
        assertEquals(1, secondSameDay.state.streak)
        assertEquals(0, secondSameDay.state.freezeTokens)
    }

    @Test
    fun sevenConsecutiveDaysAwardFreezeTokenCappedAtThree() {
        var state = StreakState()
        for (offset in 0L until 28L) {
            state = StreakCalculator.recordSuccess(state, todayEpochDay = day1 + offset).state
            val expectedStreak = (offset + 1).toInt()
            val expectedTokens = (expectedStreak / 7).coerceAtMost(3)
            assertEquals(expectedStreak, state.streak)
            assertEquals(expectedTokens, state.freezeTokens)
        }
        assertEquals(28, state.streak)
        assertEquals(3, state.freezeTokens)
    }

    @Test
    fun missedDayWithFreezeTokenSilentlyPreservesStreakAcrossMidnight() {
        val sevenDayStreak = StreakState(
            streak = 7,
            freezeTokens = 1,
            lastSuccessEpochDay = day1 + 6L,
        )

        // Day 8 (day1 + 7): no missed days yet because yesterday (day1 + 6) succeeded.
        val day8Check = StreakCalculator.evaluateAcrossMidnight(sevenDayStreak, todayEpochDay = day1 + 7L)
        assertEquals(7, day8Check.state.streak)
        assertEquals(1, day8Check.state.freezeTokens)
        assertFalse(day8Check.usedFreezeToken)

        // Day 9 (day1 + 8) after midnight: Day 8 was missed -> consumes 1 token silently.
        val day9Check = StreakCalculator.evaluateAcrossMidnight(day8Check.state, todayEpochDay = day1 + 8L)
        assertEquals(7, day9Check.state.streak)
        assertEquals(0, day9Check.state.freezeTokens)
        assertTrue(day9Check.usedFreezeToken)
        assertFalse(day9Check.resetOccurred)

        // Re-running midnight check on the same day does not double-charge tokens.
        val day9Recheck = StreakCalculator.evaluateAcrossMidnight(day9Check.state, todayEpochDay = day1 + 8L)
        assertEquals(0, day9Recheck.state.freezeTokens)
        assertFalse(day9Recheck.usedFreezeToken)

        // Completing a task on Day 9 advances streak to 8 cleanly.
        val day9Success = StreakCalculator.recordSuccess(day9Recheck.state, todayEpochDay = day1 + 8L)
        assertEquals(8, day9Success.state.streak)
        assertEquals(0, day9Success.state.freezeTokens)
        assertNull(day9Success.state.freshStartEpochDay)
    }

    @Test
    fun missedDayWithoutFreezeTokenResetsStreakAndTriggersFreshStartMessage() {
        val fiveDayStreak = StreakState(
            streak = 5,
            freezeTokens = 0,
            lastSuccessEpochDay = day1 + 4L,
        )

        // Missed day1 + 5 -> evaluated on day1 + 6
        val resetCheck = StreakCalculator.evaluateAcrossMidnight(fiveDayStreak, todayEpochDay = day1 + 6L)
        assertEquals(0, resetCheck.state.streak)
        assertTrue(resetCheck.resetOccurred)
        assertEquals(day1 + 6L, resetCheck.state.freshStartEpochDay)

        // Completing a task on day1 + 6 sets streak to 1 and keeps freshStartEpochDay on that day.
        val resumeDay = StreakCalculator.recordSuccess(resetCheck.state, todayEpochDay = day1 + 6L)
        assertEquals(1, resumeDay.state.streak)
        assertEquals(day1 + 6L, resumeDay.state.freshStartEpochDay)

        // Completing on the next day advances streak to 2 and clears freshStartEpochDay.
        val nextDay = StreakCalculator.recordSuccess(resumeDay.state, todayEpochDay = day1 + 7L)
        assertEquals(2, nextDay.state.streak)
        assertNull(nextDay.state.freshStartEpochDay)
    }

    @Test
    fun directSuccessAfterTwoMissedDaysWithOnlyOneTokenResetsCleanly() {
        val sevenWithOneToken = StreakState(
            streak = 7,
            freezeTokens = 1,
            lastSuccessEpochDay = day1 + 6L,
        )

        // Two missed days (day1 + 7 and day1 + 8), returning on day1 + 9
        val returned = StreakCalculator.recordSuccess(sevenWithOneToken, todayEpochDay = day1 + 9L)
        assertEquals(1, returned.state.streak)
        assertEquals(0, returned.state.freezeTokens)
        assertTrue(returned.resetOccurred)
        assertEquals(day1 + 9L, returned.state.freshStartEpochDay)
    }
}
