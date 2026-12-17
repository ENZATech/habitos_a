package com.enzatech.habitos.data.db

import androidx.room.TypeConverter

/**
 * Room type converters for domain enum columns.
 */
class Converters {
    @TypeConverter
    fun fromTaskStatus(status: TaskStatus): String = status.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = TaskStatus.valueOf(value)

    @TypeConverter
    fun fromFocusStatus(status: FocusStatus): String = status.name

    @TypeConverter
    fun toFocusStatus(value: String): FocusStatus = FocusStatus.valueOf(value)
}
