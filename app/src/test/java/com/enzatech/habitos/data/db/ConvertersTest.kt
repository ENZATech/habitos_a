package com.enzatech.habitos.data.db

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {
    private val converters = Converters()

    @Test
    fun taskStatusRoundTripsAllEnumValues() {
        TaskStatus.entries.forEach { status ->
            val encoded = converters.fromTaskStatus(status)
            assertEquals(status.name, encoded)
            assertEquals(status, converters.toTaskStatus(encoded))
        }
    }

    @Test
    fun focusStatusRoundTripsAllEnumValues() {
        FocusStatus.entries.forEach { status ->
            val encoded = converters.fromFocusStatus(status)
            assertEquals(status.name, encoded)
            assertEquals(status, converters.toFocusStatus(encoded))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownTaskStatusThrows() {
        converters.toTaskStatus("UNKNOWN")
    }

    @Test(expected = IllegalArgumentException::class)
    fun unknownFocusStatusThrows() {
        converters.toFocusStatus("UNKNOWN")
    }

    @Test
    fun seededLifeAreasMatchSpec() {
        assertEquals(
            listOf("Study", "Health", "Social", "Chores", "Rest", "Fun"),
            SeedLifeAreas.all.map { it.name },
        )
        assertEquals((0..5).toList(), SeedLifeAreas.all.map { it.sortOrder })
    }
}
