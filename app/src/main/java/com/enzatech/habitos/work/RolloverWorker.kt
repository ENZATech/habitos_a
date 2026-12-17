package com.enzatech.habitos.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.enzatech.habitos.HabitOSApp

/**
 * Daily WorkManager job moving past uncompleted planned tasks forward to today.
 */
class RolloverWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as HabitOSApp
        app.container.rolloverUseCase.run()
        app.container.rewardsCoordinator.syncMidnightAndAchievements()
        app.container.reminderScheduler.rescheduleAllFuture()
        return Result.success()
    }
}
