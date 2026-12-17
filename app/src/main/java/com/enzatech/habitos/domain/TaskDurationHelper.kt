package com.enzatech.habitos.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.ceil

/**
 * Domain calculations for realistic ADHD-friendly time buffering and formatting.
 */
object TaskDurationHelper {
    val durationPresetsMin = listOf(5, 15, 25, 45, 60, 90)

    /**
     * Multiplies [estimateMin] by [bufferMultiplier] and rounds up to the next 5 minutes.
     */
    fun computeBufferedDurationMin(estimateMin: Int, bufferMultiplier: Float): Int {
        if (estimateMin <= 0) return 5
        val scaled = estimateMin.toDouble() * bufferMultiplier.toDouble()
        val rounded = ceil((scaled - 1e-6) / 5.0).toInt() * 5
        return rounded.coerceAtLeast(5)
    }

    fun formatMinuteOfDay(minuteOfDay: Int): String {
        val clamped = minuteOfDay.coerceIn(0, 23 * 60 + 59)
        val time = LocalTime.of(clamped / 60, clamped % 60)
        return time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    }

    fun formatEpochDay(epochDay: Long): String {
        val date = LocalDate.ofEpochDay(epochDay)
        return date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }
}
