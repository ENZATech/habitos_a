package com.enzatech.habitos

import android.app.Application
import com.enzatech.habitos.di.AppContainer
import com.enzatech.habitos.notifications.Channels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application entry point owning the manual dependency container.
 */
class HabitOSApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        Channels.ensureCreated(this)
        container = AppContainer(this)
        // Ensure database creation, life-area seeding, and reminder rescheduling run off the main thread.
        appScope.launch {
            container.areaRepository.getAreas()
            container.reminderScheduler.rescheduleAllFuture()
        }
    }
}
