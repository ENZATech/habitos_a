package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineLayoutCalculatorTest {
    private val today = 20_500L

    @Test
    fun separatesUnscheduledAndAssignsColumnsForOverlappingBlocks() {
        val unscheduled = TaskEntity(
            id = 1L,
            title = "Loose task",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = null,
            createdAtMillis = 1L,
        )
        val blockA = TaskEntity(
            id = 2L,
            title = "Block A",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 9 * 60,
            durationMin = 60,
            createdAtMillis = 2L,
        )
        val blockB = TaskEntity(
            id = 3L,
            title = "Block B",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 9 * 60 + 30,
            durationMin = 60,
            createdAtMillis = 3L,
        )
        val blockC = TaskEntity(
            id = 4L,
            title = "Block C",
            status = TaskStatus.PLANNED,
            scheduledEpochDay = today,
            startMinute = 11 * 60,
            durationMin = 30,
            createdAtMillis = 4L,
        )

        val layout = TimelineLayoutCalculator.compute(
            tasks = listOf(unscheduled, blockA, blockB, blockC),
            areaById = emptyMap(),
            subtaskCounts = emptyMap(),
        )

        assertEquals(listOf(1L), layout.unscheduled.map { it.task.id })
        assertEquals(3, layout.blocks.size)

        val laidOutA = layout.blocks.first { it.task.id == 2L }
        val laidOutB = layout.blocks.first { it.task.id == 3L }
        val laidOutC = layout.blocks.first { it.task.id == 4L }

        assertEquals(2, laidOutA.columnCount)
        assertEquals(2, laidOutB.columnCount)
        assertEquals(0, laidOutA.columnIndex)
        assertEquals(1, laidOutB.columnIndex)
        assertEquals(1, laidOutC.columnCount)
        assertEquals(0, laidOutC.columnIndex)
    }
}
