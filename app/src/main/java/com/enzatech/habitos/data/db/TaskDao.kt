package com.enzatech.habitos.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE scheduledEpochDay = :epochDay AND parentTaskId IS NULL
        ORDER BY CASE WHEN startMinute IS NULL THEN 1 ELSE 0 END,
                 startMinute ASC,
                 isBig3 DESC,
                 createdAtMillis ASC
        """,
    )
    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status = 'INBOX' AND parentTaskId IS NULL
        ORDER BY createdAtMillis DESC
        """,
    )
    fun observeInboxTasks(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status = 'PLANNED'
          AND scheduledEpochDay IS NOT NULL
          AND scheduledEpochDay < :epochDay
          AND parentTaskId IS NULL
        ORDER BY scheduledEpochDay ASC, createdAtMillis ASC
        """,
    )
    fun observeOpenTasksBeforeDay(epochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE parentTaskId = :parentTaskId
        ORDER BY createdAtMillis ASC
        """,
    )
    fun observeSubtasks(parentTaskId: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE scheduledEpochDay BETWEEN :startEpochDay AND :endEpochDay
          AND parentTaskId IS NULL
        ORDER BY scheduledEpochDay ASC, startMinute ASC
        """,
    )
    fun observeTasksInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun observeById(taskId: Long): Flow<TaskEntity?>

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getById(taskId: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE parentTaskId = :parentTaskId ORDER BY createdAtMillis ASC")
    suspend fun getSubtasks(parentTaskId: Long): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status = 'PLANNED'
          AND scheduledEpochDay IS NOT NULL
          AND scheduledEpochDay < :epochDay
          AND parentTaskId IS NULL
        """,
    )
    suspend fun getOpenTasksBeforeDay(epochDay: Long): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE scheduledEpochDay = :epochDay AND parentTaskId IS NULL
        ORDER BY CASE WHEN startMinute IS NULL THEN 1 ELSE 0 END,
                 startMinute ASC,
                 isBig3 DESC,
                 createdAtMillis ASC
        """,
    )
    suspend fun getTasksForDay(epochDay: Long): List<TaskEntity>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status = 'PLANNED'
          AND reminderEnabled = 1
          AND scheduledEpochDay >= :fromEpochDay
          AND startMinute IS NOT NULL
          AND parentTaskId IS NULL
        """,
    )
    suspend fun getFuturePlannedTasksWithReminders(fromEpochDay: Long): List<TaskEntity>

    @Query("SELECT * FROM tasks ORDER BY id ASC")
    suspend fun getAll(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId OR parentTaskId = :taskId")
    suspend fun deleteById(taskId: Long)

    @Query("DELETE FROM tasks")
    suspend fun deleteAll()
}
