package com.enzatech.habitos.data.db

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LifeAreaEntity::class,
        TaskEntity::class,
        RoutineEntity::class,
        RoutineStepEntity::class,
        RoutineLogEntity::class,
        FocusSessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lifeAreaDao(): LifeAreaDao
    abstract fun taskDao(): TaskDao
    abstract fun routineDao(): RoutineDao
    abstract fun focusSessionDao(): FocusSessionDao

    companion object {
        const val DATABASE_NAME = "habitos.db"

        /**
         * Seeds the six default life areas inside the initial schema creation transaction.
         */
        fun seedCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                SeedLifeAreas.all.forEach { area ->
                    val values = ContentValues().apply {
                        put("name", area.name)
                        put("colorHex", area.colorHex)
                        put("iconKey", area.iconKey)
                        put("sortOrder", area.sortOrder)
                    }
                    db.insert("life_areas", SQLiteDatabase.CONFLICT_IGNORE, values)
                }
            }
        }
    }
}
