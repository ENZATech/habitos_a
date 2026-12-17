package com.enzatech.habitos.data.backup

import androidx.room.withTransaction
import com.enzatech.habitos.data.db.AppDatabase
import com.enzatech.habitos.data.prefs.SettingsStore
import com.enzatech.habitos.data.prefs.StatsStore
import com.enzatech.habitos.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Exports all Room tables and DataStore preferences as JSON and restores them inside one transaction.
 */
class BackupManager(
    private val database: AppDatabase,
    private val settingsStore: SettingsStore,
    private val statsStore: StatsStore,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val payload = BackupPayload(
            schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
            exportedAtMillis = System.currentTimeMillis(),
            lifeAreas = database.lifeAreaDao().getAll().map(BackupLifeArea::fromEntity),
            tasks = database.taskDao().getAll().map(BackupTask::fromEntity),
            routines = database.routineDao().getAllRoutines().map(BackupRoutine::fromEntity),
            routineSteps = database.routineDao().getAllSteps().map(BackupRoutineStep::fromEntity),
            routineLogs = database.routineDao().getAllLogs().map(BackupRoutineLog::fromEntity),
            focusSessions = database.focusSessionDao().getAll().map(BackupFocusSession::fromEntity),
            settings = BackupSettings.fromModel(settingsStore.settings.first()),
            stats = BackupStats.fromModel(statsStore.stats.first()),
        )
        BackupCodec.encode(payload)
    }

    fun parseBackup(rawJson: String): Result<BackupPayload> = runCatching {
        val parsed = BackupCodec.decode(rawJson)
        require(parsed.schemaVersion in 1..BackupPayload.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schema version: ${parsed.schemaVersion}"
        }
        parsed
    }

    suspend fun restoreBackup(payload: BackupPayload) = withContext(Dispatchers.IO) {
        val oldTasks = database.taskDao().getAll()
        val oldRoutines = database.routineDao().getAllRoutines()
        oldTasks.forEach { reminderScheduler.cancelFor(it.id) }
        oldRoutines.forEach { reminderScheduler.cancelForRoutine(it.id) }
        reminderScheduler.cancelFocusFinishAlarm()

        database.withTransaction {
            database.focusSessionDao().deleteAll()
            database.routineDao().deleteAllLogs()
            database.routineDao().deleteAllSteps()
            database.routineDao().deleteAllRoutines()
            database.taskDao().deleteAll()
            database.lifeAreaDao().deleteAll()

            val areas = payload.lifeAreas.map { it.toEntity() }
            if (areas.isNotEmpty()) {
                database.lifeAreaDao().insertAll(areas)
            }
            val tasks = payload.tasks.map { it.toEntity() }
            if (tasks.isNotEmpty()) {
                database.taskDao().insertAll(tasks)
            }
            val routines = payload.routines.map { it.toEntity() }
            if (routines.isNotEmpty()) {
                database.routineDao().insertRoutines(routines)
            }
            val steps = payload.routineSteps.map { it.toEntity() }
            if (steps.isNotEmpty()) {
                database.routineDao().insertSteps(steps)
            }
            val logs = payload.routineLogs.map { it.toEntity() }
            if (logs.isNotEmpty()) {
                database.routineDao().insertLogs(logs)
            }
            val sessions = payload.focusSessions.map { it.toEntity() }
            if (sessions.isNotEmpty()) {
                database.focusSessionDao().insertAll(sessions)
            }
        }

        settingsStore.restoreAll(payload.settings.toModel())
        statsStore.restoreAll(payload.stats.toModel())
        reminderScheduler.rescheduleAllFuture()
    }
}
