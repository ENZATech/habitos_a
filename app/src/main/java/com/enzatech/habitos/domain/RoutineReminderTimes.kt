package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class RoutineTemplateSpec(
    val name: String,
    val preferredAreaName: String,
    val steps: List<Pair<String, Int>>,
)

object RoutineTemplates {
    val morning = RoutineTemplateSpec(
        name = "Morning",
        preferredAreaName = "Health",
        steps = listOf(
            "Drink water" to 2,
            "Wash up" to 5,
            "Breakfast" to 15,
            "Plan the day" to 5,
        ),
    )

    val night = RoutineTemplateSpec(
        name = "Night",
        preferredAreaName = "Rest",
        steps = listOf(
            "Pack bag" to 5,
            "Phone on charger" to 2,
            "Brush teeth" to 3,
        ),
    )

    fun toSteps(steps: List<Pair<String, Int>>): List<RoutineStepEntity> =
        steps.mapIndexed { index, (title, minutes) ->
            RoutineStepEntity(
                routineId = 0L,
                title = title,
                durationMin = minutes,
                sortOrder = index,
            )
        }
}

fun routineRequestCode(routineId: Long): Int =
    1_000_000 + (31 * routineId.hashCode())

/**
 * Computes the next trigger timestamp (in epoch millis) for an active routine with a start time.
 */
fun computeNextRoutineStartMillis(
    routine: RoutineEntity,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
): Long? {
    if (!routine.isActive || routine.daysMask == 0) return null
    val startMinute = routine.startMinute ?: return null

    val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
    val startTime = LocalTime.of(
        (startMinute / 60).coerceIn(0, 23),
        (startMinute % 60).coerceIn(0, 59),
    )

    for (dayOffset in 0L..7L) {
        val candidateDate = today.plusDays(dayOffset)
        if (!RoutineScheduleHelper.isScheduledOn(routine.daysMask, candidateDate)) continue
        val triggerMillis = ZonedDateTime.of(candidateDate, startTime, zoneId)
            .toInstant()
            .toEpochMilli()
        if (triggerMillis > nowMillis) {
            return triggerMillis
        }
    }
    return null
}
