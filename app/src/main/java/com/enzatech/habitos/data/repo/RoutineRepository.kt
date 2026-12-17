package com.enzatech.habitos.data.repo

import com.enzatech.habitos.data.db.RoutineDao
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.RoutineLogEntity
import com.enzatech.habitos.data.db.RoutineStepEntity
import com.enzatech.habitos.data.db.RoutineWithSteps
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutineRepository(
    private val routineDao: RoutineDao,
    private val onRoutineChanged: suspend (RoutineEntity) -> Unit = {},
    private val onRoutineDeleted: suspend (Long) -> Unit = {},
) {
    fun observeActiveRoutines(): Flow<List<RoutineWithSteps>> =
        routineDao.observeActiveRoutinesWithSteps().map { list ->
            list.map { item -> item.copy(steps = item.steps.sortedBy { it.sortOrder }) }
        }

    fun observeAllRoutines(): Flow<List<RoutineWithSteps>> =
        routineDao.observeAllRoutinesWithSteps().map { list ->
            list.map { item -> item.copy(steps = item.steps.sortedBy { it.sortOrder }) }
        }

    fun observeLogForDay(routineId: Long, epochDay: Long): Flow<RoutineLogEntity?> =
        routineDao.observeLogForDay(routineId, epochDay)

    fun observeLogsForDay(epochDay: Long): Flow<List<RoutineLogEntity>> =
        routineDao.observeLogsForDay(epochDay)

    fun observeFinishedLogs(): Flow<List<RoutineLogEntity>> = routineDao.observeFinishedLogs()

    suspend fun countFinishedLogs(): Int = routineDao.countFinishedLogs()

    suspend fun getRoutineWithSteps(routineId: Long): RoutineWithSteps? =
        routineDao.getRoutineWithSteps(routineId)?.let { item ->
            item.copy(steps = item.steps.sortedBy { it.sortOrder })
        }

    suspend fun getLogForDay(routineId: Long, epochDay: Long): RoutineLogEntity? =
        routineDao.getLogForDay(routineId, epochDay)

    suspend fun saveRoutine(
        routine: RoutineEntity,
        steps: List<RoutineStepEntity>,
    ): Long {
        val id = routineDao.saveRoutineWithSteps(routine, steps)
        onRoutineChanged(routine.copy(id = id))
        return id
    }

    suspend fun deleteRoutine(routineId: Long) {
        routineDao.deleteRoutineById(routineId)
        onRoutineDeleted(routineId)
    }

    suspend fun saveLog(log: RoutineLogEntity): Long = routineDao.upsertLog(log)
}
