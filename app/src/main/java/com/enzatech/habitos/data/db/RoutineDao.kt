package com.enzatech.habitos.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Transaction
    @Query("SELECT * FROM routines WHERE isActive = 1 ORDER BY id ASC")
    fun observeActiveRoutinesWithSteps(): Flow<List<RoutineWithSteps>>

    @Transaction
    @Query("SELECT * FROM routines ORDER BY id ASC")
    fun observeAllRoutinesWithSteps(): Flow<List<RoutineWithSteps>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :routineId")
    suspend fun getRoutineWithSteps(routineId: Long): RoutineWithSteps?

    @Query("SELECT * FROM routine_logs WHERE routineId = :routineId AND epochDay = :epochDay LIMIT 1")
    fun observeLogForDay(routineId: Long, epochDay: Long): Flow<RoutineLogEntity?>

    @Query("SELECT * FROM routine_logs WHERE epochDay = :epochDay")
    fun observeLogsForDay(epochDay: Long): Flow<List<RoutineLogEntity>>

    @Query("SELECT * FROM routine_logs WHERE routineId = :routineId AND epochDay = :epochDay LIMIT 1")
    suspend fun getLogForDay(routineId: Long, epochDay: Long): RoutineLogEntity?

    @Query("SELECT * FROM routine_logs WHERE finished = 1")
    fun observeFinishedLogs(): Flow<List<RoutineLogEntity>>

    @Query("SELECT COUNT(*) FROM routine_logs WHERE finished = 1")
    suspend fun countFinishedLogs(): Int

    @Query("SELECT * FROM routines ORDER BY id ASC")
    suspend fun getAllRoutines(): List<RoutineEntity>

    @Query("SELECT * FROM routine_steps ORDER BY routineId ASC, sortOrder ASC")
    suspend fun getAllSteps(): List<RoutineStepEntity>

    @Query("SELECT * FROM routine_logs ORDER BY id ASC")
    suspend fun getAllLogs(): List<RoutineLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RoutineEntity>)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutineById(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RoutineStepEntity>)

    @Query("DELETE FROM routine_steps WHERE routineId = :routineId")
    suspend fun deleteStepsForRoutine(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: RoutineLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<RoutineLogEntity>)

    @Query("DELETE FROM routines")
    suspend fun deleteAllRoutines()

    @Query("DELETE FROM routine_steps")
    suspend fun deleteAllSteps()

    @Query("DELETE FROM routine_logs")
    suspend fun deleteAllLogs()

    @Transaction
    suspend fun saveRoutineWithSteps(
        routine: RoutineEntity,
        steps: List<RoutineStepEntity>,
    ): Long {
        val routineId = if (routine.id == 0L) {
            insertRoutine(routine)
        } else {
            updateRoutine(routine)
            routine.id
        }
        deleteStepsForRoutine(routineId)
        if (steps.isNotEmpty()) {
            insertSteps(
                steps.mapIndexed { index, step ->
                    step.copy(id = 0L, routineId = routineId, sortOrder = index)
                },
            )
        }
        return routineId
    }
}
