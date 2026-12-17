package com.enzatech.habitos.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.enzatech.habitos.domain.WeeklyResetScheduleHelper
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Schedules unique WorkManager jobs for daily task rollover and Sunday 18:00 weekly reset.
 */
object WorkScheduler {
    private const val ROLLOVER_WORK_NAME = "habitos_daily_rollover"
    private const val WEEKLY_RESET_WORK_NAME = "habitos_weekly_reset"

    fun scheduleAll(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        val now = ZonedDateTime.now()

        val nextRolloverTarget = now.toLocalDate()
            .plusDays(1)
            .atTime(LocalTime.of(0, 10))
            .atZone(now.zone)
        val rolloverDelayMs = Duration.between(now, nextRolloverTarget).toMillis().coerceAtLeast(1_000L)

        val rolloverRequest = PeriodicWorkRequestBuilder<RolloverWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(rolloverDelayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            ROLLOVER_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            rolloverRequest,
        )

        val weeklyDelayMs = WeeklyResetScheduleHelper.millisUntilNextSunday1800(now)
        val weeklyResetRequest = PeriodicWorkRequestBuilder<WeeklyResetWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(weeklyDelayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            WEEKLY_RESET_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            weeklyResetRequest,
        )
    }
}
