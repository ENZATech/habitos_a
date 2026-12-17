package com.enzatech.habitos.di

import android.content.Context
import androidx.room.Room
import com.enzatech.habitos.data.backup.BackupManager
import com.enzatech.habitos.data.db.AppDatabase
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.data.repo.AreaRepository
import com.enzatech.habitos.data.repo.FocusRepository
import com.enzatech.habitos.data.repo.RoutineRepository
import com.enzatech.habitos.data.repo.TaskRepository
import com.enzatech.habitos.domain.FocusCompletionHook
import com.enzatech.habitos.domain.RewardsCoordinator
import com.enzatech.habitos.domain.RolloverUseCase
import com.enzatech.habitos.domain.RoutineCompletionHook
import com.enzatech.habitos.domain.TaskCompletionHook
import com.enzatech.habitos.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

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

    val settingsStore: SettingsStore = SettingsStore(appContext)
    val statsStore: StatsStore = StatsStore(appContext)

    val reminderScheduler: ReminderScheduler = ReminderScheduler(
        context = appContext,
        taskDao = database.taskDao(),
        routineDao = database.routineDao(),
        settingsStore = settingsStore,
    )

    val areaRepository: AreaRepository = AreaRepository(database.lifeAreaDao())
    val taskRepository: TaskRepository = TaskRepository(
        taskDao = database.taskDao(),
        onTaskChanged = { reminderScheduler.scheduleFor(it) },
        onTaskDeleted = { reminderScheduler.cancelFor(it) },
    )
    val routineRepository: RoutineRepository = RoutineRepository(
        routineDao = database.routineDao(),
        onRoutineChanged = { reminderScheduler.scheduleForRoutine(it) },
        onRoutineDeleted = { reminderScheduler.cancelForRoutine(it) },
    )
    val focusRepository: FocusRepository = FocusRepository(database.focusSessionDao())

    val rolloverUseCase: RolloverUseCase = RolloverUseCase(taskRepository)

    val rewardsCoordinator: RewardsCoordinator = RewardsCoordinator(
        statsStore = statsStore,
        taskRepository = taskRepository,
        focusRepository = focusRepository,
        routineRepository = routineRepository,
    )

    val taskCompletionHook: TaskCompletionHook = rewardsCoordinator
    val focusCompletionHook: FocusCompletionHook = rewardsCoordinator
    val routineCompletionHook: RoutineCompletionHook = rewardsCoordinator

    val backupManager: BackupManager = BackupManager(
        database = database,
        settingsStore = settingsStore,
        statsStore = statsStore,
        reminderScheduler = reminderScheduler,
    )

    private val _notificationPermissionRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val notificationPermissionRequests: Flow<Unit> = _notificationPermissionRequests.asSharedFlow()

    fun requestNotificationPermissionIfNeeded() {
        _notificationPermissionRequests.tryEmit(Unit)
    }
}
