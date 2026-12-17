package com.enzatech.habitos.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "life_areas")
data class LifeAreaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val colorHex: String,
    val iconKey: String,
    val sortOrder: Int,
)

/**
 * Default six life areas seeded when the database is first created.
 */
object SeedLifeAreas {
    val all: List<LifeAreaEntity> = listOf(
        LifeAreaEntity(name = "Study", colorHex = "#7C9BE8", iconKey = "study", sortOrder = 0),
        LifeAreaEntity(name = "Health", colorHex = "#4FAE87", iconKey = "health", sortOrder = 1),
        LifeAreaEntity(name = "Social", colorHex = "#E58AA8", iconKey = "social", sortOrder = 2),
        LifeAreaEntity(name = "Chores", colorHex = "#9A93D6", iconKey = "chores", sortOrder = 3),
        LifeAreaEntity(name = "Rest", colorHex = "#5DB5B0", iconKey = "rest", sortOrder = 4),
        LifeAreaEntity(name = "Fun", colorHex = "#E9A93B", iconKey = "fun", sortOrder = 5),
    )
}
