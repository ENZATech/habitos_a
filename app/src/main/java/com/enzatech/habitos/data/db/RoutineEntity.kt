package com.enzatech.habitos.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val areaId: Long? = null,
    val daysMask: Int,
    val startMinute: Int? = null,
    val isEssential: Boolean = false,
    val isActive: Boolean = true,
)
