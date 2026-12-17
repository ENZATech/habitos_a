package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.ceil

data class FreeSlotResult(
    val epochDay: Long,
    val startMinute: Int,
)

/**
 * Pure schedule helpers for the weekly Plan tab and slot finding.
 */
object NextFreeSlotFinder {
    private const val MAX_SEARCH_DAYS = 14

    fun weekStartEpochDay(epochDay: Long): Long = LocalDate.ofEpochDay(epochDay)
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .toEpochDay()

    /**
     * Finds the first gap at least [durationMin] long starting on [startEpochDay]
     * (from [currentMinuteOfDay] rounded up to 5 min if [startEpochDay] == [todayEpochDay],
     * otherwise from 06:00), spilling into subsequent days up to 14 days ahead if needed.
     */
    fun findNextFreeSlot(
        durationMin: Int,
        startEpochDay: Long,
        todayEpochDay: Long,
        currentMinuteOfDay: Int,
        tasksByDay: Map<Long, List<TaskEntity>>,
        excludeTaskId: Long,
    ): FreeSlotResult? {
        val needed = durationMin.coerceAtLeast(1)
        if (needed > TimelineLayoutCalculator.MAX_MINUTE - TimelineLayoutCalculator.MIN_MINUTE) {
            return null
        }

        for (dayOffset in 0..MAX_SEARCH_DAYS) {
            val day = startEpochDay + dayOffset
            val dayStart = if (day == todayEpochDay) {
                val roundedNow = ceil(currentMinuteOfDay / 5.0).toInt() * 5
                roundedNow.coerceAtLeast(TimelineLayoutCalculator.MIN_MINUTE)
            } else {
                TimelineLayoutCalculator.MIN_MINUTE
            }
            if (TimelineLayoutCalculator.MAX_MINUTE - dayStart < needed) continue

            val occupied = tasksByDay[day].orEmpty()
                .asSequence()
                .filter {
                    it.id != excludeTaskId &&
                        it.status != TaskStatus.SKIPPED &&
                        it.status != TaskStatus.DONE &&
                        it.startMinute != null
                }
                .map { task ->
                    val start = task.startMinute!!
                    val end = start + task.durationMin.coerceAtLeast(1)
                    start to end
                }
                .sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenBy { it.second })
                .toList()

            var cursor = dayStart
            for ((occStart, occEnd) in occupied) {
                if (occEnd <= cursor) continue
                if (occStart - cursor >= needed) {
                    return FreeSlotResult(epochDay = day, startMinute = cursor)
                }
                cursor = maxOf(cursor, occEnd)
            }
            if (TimelineLayoutCalculator.MAX_MINUTE - cursor >= needed) {
                return FreeSlotResult(epochDay = day, startMinute = cursor)
            }
        }
        return null
    }
}
