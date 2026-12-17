package com.enzatech.habitos.data.repo

import com.enzatech.habitos.data.db.TaskDao
import com.enzatech.habitos.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
    private val taskDao: TaskDao,
    private val onTaskChanged: suspend (TaskEntity) -> Unit = {},
    private val onTaskDeleted: suspend (Long) -> Unit = {},
) {
    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksForDay(epochDay)

    fun observeInboxTasks(): Flow<List<TaskEntity>> = taskDao.observeInboxTasks()

    fun observeOpenTasksBeforeDay(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeOpenTasksBeforeDay(epochDay)

    fun observeSubtasks(parentTaskId: Long): Flow<List<TaskEntity>> =
        taskDao.observeSubtasks(parentTaskId)

    fun observeSubtaskCounts(): Flow<Map<Long, Int>> =
        taskDao.observeSubtaskCounts().map { rows ->
            rows.associate { it.parentTaskId to it.count }
        }

    fun observeTasksInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksInRange(startEpochDay, endEpochDay)

    fun observeCompletedTasks(): Flow<List<TaskEntity>> = taskDao.observeCompletedTasks()

    suspend fun countCompletedTasks(): Int = taskDao.countCompletedTasks()

    fun observeTask(taskId: Long): Flow<TaskEntity?> = taskDao.observeById(taskId)

    suspend fun getTaskById(taskId: Long): TaskEntity? = taskDao.getById(taskId)

    suspend fun getSubtasks(parentTaskId: Long): List<TaskEntity> =
        taskDao.getSubtasks(parentTaskId)

    suspend fun getOpenTasksBeforeDay(epochDay: Long): List<TaskEntity> =
        taskDao.getOpenTasksBeforeDay(epochDay)

    suspend fun getTasksForDay(epochDay: Long): List<TaskEntity> =
        taskDao.getTasksForDay(epochDay)

    suspend fun getTasksInRange(startEpochDay: Long, endEpochDay: Long): List<TaskEntity> =
        taskDao.getTasksInRange(startEpochDay, endEpochDay)

    suspend fun getFuturePlannedTasksWithReminders(fromEpochDay: Long): List<TaskEntity> =
        taskDao.getFuturePlannedTasksWithReminders(fromEpochDay)

    suspend fun countBig3ForDay(epochDay: Long, excludeTaskId: Long = 0L): Int =
        taskDao.countBig3ForDay(epochDay, excludeTaskId)

    suspend fun addTask(task: TaskEntity): Long {
        val id = taskDao.insert(task)
        val saved = task.copy(id = id)
        if (saved.parentTaskId == null) {
            onTaskChanged(saved)
        }
        return id
    }

    suspend fun updateTask(task: TaskEntity) {
        taskDao.update(task)
        if (task.parentTaskId == null) {
            onTaskChanged(task)
        }
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteById(taskId)
        onTaskDeleted(taskId)
    }

    suspend fun restoreTask(task: TaskEntity, subtasks: List<TaskEntity> = emptyList()): Long {
        val id = taskDao.restoreTaskWithSubtasks(task, subtasks)
        val restored = task.copy(id = id)
        if (restored.parentTaskId == null) {
            onTaskChanged(restored)
        }
        return id
    }

    suspend fun saveTaskWithSubtasks(
        task: TaskEntity,
        subtasksToSave: List<TaskEntity>,
        subtaskIdsToDelete: List<Long>,
    ): Long {
        val parentId = taskDao.saveTaskWithSubtasks(task, subtasksToSave, subtaskIdsToDelete)
        val saved = task.copy(id = parentId)
        if (saved.parentTaskId == null) {
            onTaskChanged(saved)
        }
        return parentId
    }
}
