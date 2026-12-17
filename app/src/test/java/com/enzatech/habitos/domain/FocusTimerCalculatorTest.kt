package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.FocusStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusTimerCalculatorTest {
    @Test
    fun computeRemainingMsFollowsSystemClockAndClampsAtZero() {
        val start = 1_000_000L
        val session = FocusSessionEntity(
            id = 1L,
            taskId = 10L,
            startedAtMillis = start,
            plannedMin = 25,
            endAtMillis = start + 25 * 60_000L,
            status = FocusStatus.RUNNING,
        )

        assertEquals(25 * 60_000L, FocusTimerCalculator.computeRemainingMs(session, start))
        assertEquals(15 * 60_000L, FocusTimerCalculator.computeRemainingMs(session, start + 10 * 60_000L))
        assertEquals(0L, FocusTimerCalculator.computeRemainingMs(session, start + 26 * 60_000L))
        assertFalse(FocusTimerCalculator.isSessionExpired(session, start + 24 * 60_000L))
        assertTrue(FocusTimerCalculator.isSessionExpired(session, start + 25 * 60_000L))
    }

    @Test
    fun pauseAndResumePreserveExactRemainingMillisAcrossTimeGap() {
        val start = 1_000_000L
        val running = FocusSessionEntity(
            id = 1L,
            taskId = 10L,
            startedAtMillis = start,
            plannedMin = 25,
            endAtMillis = start + 25 * 60_000L,
            status = FocusStatus.RUNNING,
        )

        val pausedAt = start + 5 * 60_000L
        val paused = FocusTimerCalculator.pauseSession(running, pausedAt)
        assertEquals(FocusStatus.PAUSED, paused.status)
        assertEquals(20 * 60_000L, paused.remainingMsWhenPaused)
        assertEquals(20 * 60_000L, FocusTimerCalculator.computeRemainingMs(paused, pausedAt + 600_000L))

        val resumedAt = pausedAt + 120_000L
        val resumed = FocusTimerCalculator.resumeSession(paused, resumedAt)
        assertEquals(FocusStatus.RUNNING, resumed.status)
        assertNull(resumed.remainingMsWhenPaused)
        assertEquals(resumedAt + 20 * 60_000L, resumed.endAtMillis)
        assertEquals(20 * 60_000L, FocusTimerCalculator.computeRemainingMs(resumed, resumedAt))
    }

    @Test
    fun addMinutesUpdatesRunningAndPausedSessions() {
        val start = 1_000_000L
        val running = FocusSessionEntity(
            id = 1L,
            taskId = 10L,
            startedAtMillis = start,
            plannedMin = 25,
            endAtMillis = start + 25 * 60_000L,
            status = FocusStatus.RUNNING,
        )

        val extendedRunning = FocusTimerCalculator.addMinutes(running, 5, start + 60_000L)
        assertEquals(30, extendedRunning.plannedMin)
        assertEquals(start + 30 * 60_000L, extendedRunning.endAtMillis)

        val paused = FocusTimerCalculator.pauseSession(running, start + 10 * 60_000L)
        val extendedPaused = FocusTimerCalculator.addMinutes(paused, 5, start + 10 * 60_000L)
        assertEquals(30, extendedPaused.plannedMin)
        assertEquals(20 * 60_000L, extendedPaused.remainingMsWhenPaused)
    }

    @Test
    fun formatMmSsRoundsUpPartialSecondsUntilZero() {
        assertEquals("25:00", FocusTimerCalculator.formatMmSs(25 * 60_000L))
        assertEquals("25:00", FocusTimerCalculator.formatMmSs(25 * 60_000L - 500L))
        assertEquals("00:01", FocusTimerCalculator.formatMmSs(1L))
        assertEquals("00:00", FocusTimerCalculator.formatMmSs(0L))
    }
}
