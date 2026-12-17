package com.enzatech.habitos.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["scheduledEpochDay"]),
        Index(value = ["status"]),
        Index(value = ["parentTaskId"]),
    ],
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val areaId: Long? = null,
    val status: TaskStatus = TaskStatus.INBOX,
    val isBig3: Boolean = false,
    val scheduledEpochDay: Long? = null,
    val startMinute: Int? = null,
    val durationMin: Int = 25,
    val estimateMin: Int? = null,
    val travelMin: Int = 0,
    val parentTaskId: Long? = null,
    val rolledOverCount: Int = 0,
    val reminderEnabled: Boolean = true,
    val completedAtMillis: Long? = null,
    val createdAtMillis: Long,
)
