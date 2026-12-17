package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity

/**
 * Hook invoked when a task transitions to DONE (wired to XP & streaks in Phase 10).
 */
fun interface TaskCompletionHook {
    suspend fun onTaskCompleted(task: TaskEntity)
}

object NoOpTaskCompletionHook : TaskCompletionHook {
    override suspend fun onTaskCompleted(task: TaskEntity) = Unit
}
