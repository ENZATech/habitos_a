package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.FocusStatus
import java.util.Locale

/**
 * Clock-driven math for reliable focus timers across pauses, rotation, and process death.
 */
object FocusTimerCalculator {
    const val MILLIS_PER_MINUTE = 60_000L

    fun computeRemainingMs(session: FocusSessionEntity, nowMillis: Long): Long =
        when (session.status) {
            FocusStatus.RUNNING -> (session.endAtMillis - nowMillis).coerceAtLeast(0L)
            FocusStatus.PAUSED -> (session.remainingMsWhenPaused ?: 0L).coerceAtLeast(0L)
            FocusStatus.DONE, FocusStatus.ABANDONED -> 0L
        }

    fun isSessionExpired(session: FocusSessionEntity, nowMillis: Long): Boolean =
        session.status == FocusStatus.RUNNING && nowMillis >= session.endAtMillis

    fun pauseSession(session: FocusSessionEntity, nowMillis: Long): FocusSessionEntity {
        if (session.status != FocusStatus.RUNNING) return session
        val remaining = computeRemainingMs(session, nowMillis)
        return session.copy(
            status = FocusStatus.PAUSED,
            remainingMsWhenPaused = remaining,
        )
    }

    fun resumeSession(session: FocusSessionEntity, nowMillis: Long): FocusSessionEntity {
        if (session.status != FocusStatus.PAUSED) return session
        val remaining = (session.remainingMsWhenPaused ?: 0L).coerceAtLeast(0L)
        return session.copy(
            status = FocusStatus.RUNNING,
            endAtMillis = nowMillis + remaining,
            remainingMsWhenPaused = null,
        )
    }

    fun addMinutes(
        session: FocusSessionEntity,
        extraMinutes: Int,
        nowMillis: Long,
    ): FocusSessionEntity {
        val deltaMs = extraMinutes.coerceAtLeast(1) * MILLIS_PER_MINUTE
        return when (session.status) {
            FocusStatus.RUNNING -> session.copy(
                plannedMin = session.plannedMin + extraMinutes,
                endAtMillis = maxOf(nowMillis, session.endAtMillis) + deltaMs,
            )
            FocusStatus.PAUSED -> session.copy(
                plannedMin = session.plannedMin + extraMinutes,
                remainingMsWhenPaused = (session.remainingMsWhenPaused ?: 0L) + deltaMs,
            )
            FocusStatus.DONE, FocusStatus.ABANDONED -> session
        }
    }

    fun formatMmSs(remainingMs: Long): String {
        val totalSeconds = if (remainingMs <= 0L) 0L else (remainingMs + 999L) / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
