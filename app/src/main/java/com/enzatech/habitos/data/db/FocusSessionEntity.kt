package com.enzatech.habitos.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "focus_sessions",
    indices = [
        Index(value = ["taskId"]),
        Index(value = ["status"]),
    ],
)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val taskId: Long? = null,
    val startedAtMillis: Long,
    val plannedMin: Int,
    val endAtMillis: Long,
    val status: FocusStatus,
    val remainingMsWhenPaused: Long? = null,
)
