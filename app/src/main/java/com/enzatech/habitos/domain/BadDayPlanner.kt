package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

data class BadDayPartition(
    val kept: List<TaskEntity>,
    val movedToTomorrow: List<TaskEntity>,
)

/**
 * Pure planners for Bad Day Mode and Weekly Reset scheduling.
 */
object BadDayPlanner {
    private const val MAX_BAD_DAY_TASKS = 3

    /**
     * Keeps at most 3 PLANNED tasks (prioritizing Big 3, else earliest by startMinute),
     * moving all remaining PLANNED tasks to tomorrow. Completed/skipped tasks stay untouched.
     */
    fun partitionForBadDay(todayTasks: List<TaskEntity>): BadDayPartition {
        val planned = todayTasks.filter {
            it.status == TaskStatus.PLANNED && it.parentTaskId == null
        }
        if (planned.size <= MAX_BAD_DAY_TASKS) {
            return BadDayPartition(kept = planned, movedToTomorrow = emptyList())
        }

        val ordered = planned.sortedWith(
            compareByDescending<TaskEntity> { it.isBig3 }
                .thenBy { it.startMinute ?: Int.MAX_VALUE }
                .thenBy { it.createdAtMillis },
        )
        val kept = ordered.take(MAX_BAD_DAY_TASKS)
        val keptIds = kept.map { it.id }.toSet()
        val moved = planned.filterNot { it.id in keptIds }
        return BadDayPartition(kept = kept, movedToTomorrow = moved)
    }
}

object WeeklyResetScheduleHelper {
    private val RESET_TIME = LocalTime.of(18, 0)

    /**
     * Returns milliseconds from [now] until the next Sunday at 18:00 local time.
     */
    fun millisUntilNextSunday1800(now: ZonedDateTime): Long {
        val candidateToday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            .withHour(RESET_TIME.hour)
            .withMinute(RESET_TIME.minute)
            .withSecond(0)
            .withNano(0)
        val target = if (candidateToday.isAfter(now)) {
            candidateToday
        } else {
            candidateToday.plusWeeks(1)
        }
        return Duration.between(now, target).toMillis().coerceAtLeast(1_000L)
    }

    fun upcomingMondayEpochDay(today: LocalDate): Long =
        today.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).toEpochDay()
}
