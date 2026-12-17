package com.enzatech.habitos

import android.app.Application
import com.enzatech.habitos.di.AppContainer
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
        container = AppContainer(this)
        // Ensure database creation and initial life-area seeding run on launch off the main thread.
        appScope.launch {
            container.areaRepository.getAreas()
        }
    }
}
