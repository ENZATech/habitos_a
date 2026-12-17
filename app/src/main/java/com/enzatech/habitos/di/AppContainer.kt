package com.enzatech.habitos.di

import android.content.Context
import androidx.room.Room
import com.enzatech.habitos.data.db.AppDatabase
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.FocusRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.FocusCompletionHook
import com.enzatech.habitos.domain.NoOpFocusCompletionHook
import com.enzatech.habitos.domain.NoOpTaskCompletionHook
import com.enzatech.habitos.domain.TaskCompletionHook

/**
 * Manual dependency container owned by [com.enzatech.habitos.HabitOSApp].
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        AppDatabase.DATABASE_NAME,
    )
        .addCallback(AppDatabase.seedCallback())
        .build()

    val areaRepository: AreaRepository = AreaRepository(database.lifeAreaDao())
    val taskRepository: TaskRepository = TaskRepository(database.taskDao())
    val routineRepository: RoutineRepository = RoutineRepository(database.routineDao())
    val focusRepository: FocusRepository = FocusRepository(database.focusSessionDao())

    val settingsStore: SettingsStore = SettingsStore(appContext)
    val statsStore: StatsStore = StatsStore(appContext)

    val taskCompletionHook: TaskCompletionHook = NoOpTaskCompletionHook
    val focusCompletionHook: FocusCompletionHook = NoOpFocusCompletionHook
}
