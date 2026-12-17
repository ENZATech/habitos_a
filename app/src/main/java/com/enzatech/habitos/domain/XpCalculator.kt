package com.enzatech.habitos.domain

import com.enzatech.habitos.data.db.TaskEntity

/**
 * Pure XP and level calculations (Part 7 Phase 10).
 */
object XpCalculator {
    const val TASK_DONE_XP = 10
    const val BIG3_BONUS_XP = 10
    const val FOCUS_DONE_XP = 15
    const val ROUTINE_DONE_XP = 25
    const val XP_PER_LEVEL = 200

    fun xpForTask(isBig3: Boolean): Int =
        TASK_DONE_XP + if (isBig3) BIG3_BONUS_XP else 0

    fun xpForTask(task: TaskEntity): Int = xpForTask(task.isBig3)

    fun xpForFocusSession(): Int = FOCUS_DONE_XP

    fun xpForRoutine(): Int = ROUTINE_DONE_XP

    fun levelForXp(xp: Int): Int = 1 + xp.coerceAtLeast(0) / XP_PER_LEVEL

    fun xpInCurrentLevel(xp: Int): Int = xp.coerceAtLeast(0) % XP_PER_LEVEL

    fun levelProgress(xp: Int): Float =
        xpInCurrentLevel(xp).toFloat() / XP_PER_LEVEL.toFloat()
}
