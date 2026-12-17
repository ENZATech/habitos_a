package com.enzatech.habitos.data.repo

import com.enzatech.habitos.data.db.TaskDao
import com.enzatech.habitos.data.db.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun observeTasksForDay(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksForDay(epochDay)

    fun observeInboxTasks(): Flow<List<TaskEntity>> = taskDao.observeInboxTasks()

    fun observeOpenTasksBeforeDay(epochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeOpenTasksBeforeDay(epochDay)

    fun observeSubtasks(parentTaskId: Long): Flow<List<TaskEntity>> =
        taskDao.observeSubtasks(parentTaskId)

    fun observeTasksInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>> =
        taskDao.observeTasksInRange(startEpochDay, endEpochDay)

    fun observeTask(taskId: Long): Flow<TaskEntity?> = taskDao.observeById(taskId)

    suspend fun getTaskById(taskId: Long): TaskEntity? = taskDao.getById(taskId)

    suspend fun getSubtasks(parentTaskId: Long): List<TaskEntity> =
        taskDao.getSubtasks(parentTaskId)

    suspend fun getOpenTasksBeforeDay(epochDay: Long): List<TaskEntity> =
        taskDao.getOpenTasksBeforeDay(epochDay)

    suspend fun getTasksForDay(epochDay: Long): List<TaskEntity> =
        taskDao.getTasksForDay(epochDay)

    suspend fun getFuturePlannedTasksWithReminders(fromEpochDay: Long): List<TaskEntity> =
        taskDao.getFuturePlannedTasksWithReminders(fromEpochDay)

    suspend fun addTask(task: TaskEntity): Long = taskDao.insert(task)

    suspend fun updateTask(task: TaskEntity) = taskDao.update(task)

    suspend fun deleteTask(taskId: Long) = taskDao.deleteById(taskId)

    suspend fun restoreTask(task: TaskEntity): Long = taskDao.insert(task)
}
