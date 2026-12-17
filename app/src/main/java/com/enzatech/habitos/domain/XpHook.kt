package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.FocusSessionEntity
import com.enzatech.habitos.data.db.RoutineEntity
import com.enzatech.habitos.data.db.TaskEntity

/**
 * Hooks invoked on completions (wired to XP & streaks in Phase 10).
 */
fun interface TaskCompletionHook {
    suspend fun onTaskCompleted(task: TaskEntity)
}

object NoOpTaskCompletionHook : TaskCompletionHook {
    override suspend fun onTaskCompleted(task: TaskEntity) = Unit
}

fun interface FocusCompletionHook {
    suspend fun onFocusCompleted(session: FocusSessionEntity)
}

object NoOpFocusCompletionHook : FocusCompletionHook {
    override suspend fun onFocusCompleted(session: FocusSessionEntity) = Unit
}

fun interface RoutineCompletionHook {
    suspend fun onRoutineCompleted(routine: RoutineEntity)
}

object NoOpRoutineCompletionHook : RoutineCompletionHook {
    override suspend fun onRoutineCompleted(routine: RoutineEntity) = Unit
}
