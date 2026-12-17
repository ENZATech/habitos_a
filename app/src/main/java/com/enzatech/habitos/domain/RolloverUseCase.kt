package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.data.repo.TaskRepository
import java.time.LocalDate

/**
 * Quietly moves past-due PLANNED tasks forward to today, clearing their start time
 * and incrementing rolledOverCount without red indicators or overdue lists.
 */
class RolloverUseCase(private val taskRepository: TaskRepository) {
    suspend fun run(todayEpochDay: Long = LocalDate.now().toEpochDay()): Int {
        val staleTasks = taskRepository.getOpenTasksBeforeDay(todayEpochDay)
        val rolled = applyRollover(staleTasks, todayEpochDay)
        rolled.forEach { taskRepository.updateTask(it) }
        return rolled.size
    }

    companion object {
        fun applyRollover(
            tasks: List<TaskEntity>,
            todayEpochDay: Long,
        ): List<TaskEntity> = tasks
            .asSequence()
            .filter { task ->
                task.status == TaskStatus.PLANNED &&
                    task.parentTaskId == null &&
                    task.scheduledEpochDay != null &&
                    task.scheduledEpochDay < todayEpochDay
            }
            .map { task ->
                task.copy(
                    scheduledEpochDay = todayEpochDay,
                    startMinute = null,
                    rolledOverCount = task.rolledOverCount + 1,
                )
            }
            .toList()
    }
}
