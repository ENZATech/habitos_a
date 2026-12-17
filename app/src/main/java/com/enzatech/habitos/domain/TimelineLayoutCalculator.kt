package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus

data class TimelineBlock(
    val task: TaskEntity,
    val area: LifeAreaEntity?,
    val startMinute: Int,
    val endMinute: Int,
    val columnIndex: Int,
    val columnCount: Int,
)

data class TimelineScheduleLayout(
    val blocks: List<TimelineBlock>,
    val unscheduled: List<TodayTaskItem>,
)

/**
 * Computes side-by-side layout columns for overlapping scheduled blocks in 06:00..23:00.
 */
object TimelineLayoutCalculator {
    const val START_HOUR = 6
    const val END_HOUR = 23
    const val MIN_MINUTE = START_HOUR * 60
    const val MAX_MINUTE = END_HOUR * 60

    fun compute(
        tasks: List<TaskEntity>,
        areaById: Map<Long, LifeAreaEntity>,
        subtaskCounts: Map<Long, Int>,
    ): TimelineScheduleLayout {
        val visibleTasks = tasks.filter { it.status != TaskStatus.SKIPPED }
        val unscheduled = mutableListOf<TodayTaskItem>()
        val rawBlocks = mutableListOf<RawBlock>()

        visibleTasks.forEach { task ->
            val start = task.startMinute
            val duration = task.durationMin.coerceAtLeast(1)
            val end = start?.plus(duration)
            if (start == null || end == null || end <= MIN_MINUTE || start >= MAX_MINUTE) {
                unscheduled.add(
                    TodayTaskItem(
                        task = task,
                        area = task.areaId?.let(areaById::get),
                        subtaskCount = subtaskCounts[task.id] ?: 0,
                    ),
                )
            } else {
                val clampedStart = start.coerceIn(MIN_MINUTE, MAX_MINUTE - 15)
                val clampedEnd = end.coerceIn(clampedStart + 15, MAX_MINUTE)
                rawBlocks.add(
                    RawBlock(
                        task = task,
                        area = task.areaId?.let(areaById::get),
                        start = clampedStart,
                        end = clampedEnd,
                    ),
                )
            }
        }

        val sorted = rawBlocks.sortedWith(compareBy<RawBlock> { it.start }.thenBy { it.end })
        val positioned = assignColumns(sorted)
        return TimelineScheduleLayout(blocks = positioned, unscheduled = unscheduled)
    }

    private fun assignColumns(sorted: List<RawBlock>): List<TimelineBlock> {
        if (sorted.isEmpty()) return emptyList()
        val result = mutableListOf<TimelineBlock>()
        var cluster = mutableListOf<RawBlock>()
        var clusterEnd = -1

        for (block in sorted) {
            if (cluster.isEmpty() || block.start < clusterEnd) {
                cluster.add(block)
                clusterEnd = maxOf(clusterEnd, block.end)
            } else {
                result.addAll(layoutCluster(cluster))
                cluster = mutableListOf(block)
                clusterEnd = block.end
            }
        }
        if (cluster.isNotEmpty()) {
            result.addAll(layoutCluster(cluster))
        }
        return result
    }

    private fun layoutCluster(cluster: List<RawBlock>): List<TimelineBlock> {
        val columnEnds = mutableListOf<Int>()
        val assigned = cluster.map { block ->
            val reusableColumn = columnEnds.indexOfFirst { endMin -> endMin <= block.start }
            val columnIndex = if (reusableColumn >= 0) {
                columnEnds[reusableColumn] = block.end
                reusableColumn
            } else {
                columnEnds.add(block.end)
                columnEnds.lastIndex
            }
            block to columnIndex
        }
        val columnCount = columnEnds.size.coerceAtLeast(1)
        return assigned.map { (block, col) ->
            TimelineBlock(
                task = block.task,
                area = block.area,
                startMinute = block.start,
                endMinute = block.end,
                columnIndex = col,
                columnCount = columnCount,
            )
        }
    }

    private data class RawBlock(
        val task: TaskEntity,
        val area: LifeAreaEntity?,
        val start: Int,
        val end: Int,
    )
}
