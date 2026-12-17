package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import java.time.LocalDate

data class TodayTaskItem(
    val task: TaskEntity,
    val area: LifeAreaEntity? = null,
    val subtaskCount: Int = 0,
)

data class TodaySections(
    val big3: List<TodayTaskItem>,
    val nowTask: TodayTaskItem?,
    val nextTask: TodayTaskItem?,
    val laterTasks: List<TodayTaskItem>,
)

object RoutineScheduleHelper {
    /**
     * Evaluates routine [daysMask] where bit0 = Monday ... bit6 = Sunday.
     */
    fun isScheduledOn(daysMask: Int, date: LocalDate): Boolean {
        val bitIndex = date.dayOfWeek.value - 1
        return (daysMask and (1 shl bitIndex)) != 0
    }
}

/**
 * Organizes today's tasks into Your Big 3, Now, Next, and Later.
 */
object TodaySectionPlanner {
    fun plan(
        tasks: List<TaskEntity>,
        areaById: Map<Long, LifeAreaEntity>,
        subtaskCounts: Map<Long, Int>,
        currentMinuteOfDay: Int,
    ): TodaySections {
        val activeAndDone = tasks.filter { it.status != TaskStatus.SKIPPED }
        val toItem: (TaskEntity) -> TodayTaskItem = { task ->
            TodayTaskItem(
                task = task,
                area = task.areaId?.let(areaById::get),
                subtaskCount = subtaskCounts[task.id] ?: 0,
            )
        }

        val big3 = activeAndDone
            .filter { it.isBig3 }
            .take(3)
            .map(toItem)

        val unfinished = activeAndDone.filter { it.status != TaskStatus.DONE }

        val coveringNow = unfinished
            .filter { task ->
                val start = task.startMinute ?: return@filter false
                val end = start + task.durationMin.coerceAtLeast(1)
                currentMinuteOfDay in start until end
            }
            .minByOrNull { it.startMinute ?: Int.MAX_VALUE }

        val nowEntity = coveringNow ?: unfinished.firstOrNull { it.isBig3 }

        val nextEntity = unfinished
            .filter { task ->
                task.id != nowEntity?.id &&
                    task.startMinute != null &&
                    task.startMinute > currentMinuteOfDay
            }
            .minByOrNull { it.startMinute ?: Int.MAX_VALUE }

        val excludedIds = setOfNotNull(nowEntity?.id, nextEntity?.id)
        val laterEntities = activeAndDone.filterNot { it.id in excludedIds }

        return TodaySections(
            big3 = big3,
            nowTask = nowEntity?.let(toItem),
            nextTask = nextEntity?.let(toItem),
            laterTasks = laterEntities.map(toItem),
        )
    }
}
