package com.enzatech.habitos.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TaskDurationHelperTest {
    @Test
    fun computeBufferedDurationRoundsUpToNextFive() {
        assertEquals(15, TaskDurationHelper.computeBufferedDurationMin(10, 1.5f))
        assertEquals(25, TaskDurationHelper.computeBufferedDurationMin(15, 1.5f))
        assertEquals(30, TaskDurationHelper.computeBufferedDurationMin(20, 1.5f))
        assertEquals(40, TaskDurationHelper.computeBufferedDurationMin(25, 1.5f))
        assertEquals(45, TaskDurationHelper.computeBufferedDurationMin(30, 1.5f))
    }

    @Test
    fun computeBufferedDurationHandlesMultiplierSteps() {
        assertEquals(15, TaskDurationHelper.computeBufferedDurationMin(15, 1.0f))
        assertEquals(20, TaskDurationHelper.computeBufferedDurationMin(15, 1.25f))
        assertEquals(30, TaskDurationHelper.computeBufferedDurationMin(15, 1.75f))
        assertEquals(30, TaskDurationHelper.computeBufferedDurationMin(15, 2.0f))
    }

    @Test
    fun computeBufferedDurationMinimumIsFive() {
        assertEquals(5, TaskDurationHelper.computeBufferedDurationMin(0, 1.5f))
        assertEquals(5, TaskDurationHelper.computeBufferedDurationMin(2, 1.0f))
        assertEquals(5, TaskDurationHelper.computeBufferedDurationMin(3, 1.5f))
    }
}
