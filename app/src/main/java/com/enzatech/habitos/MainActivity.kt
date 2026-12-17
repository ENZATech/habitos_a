package com.enzatech.habitos

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.ThemeMode
import com.enzatech.habitos.data.prefs.UserSettings
import com.enzatech.habitos.ui.navigation.HabitOSNavHost
import com.enzatech.habitos.ui.onboarding.OnboardingScreen
import com.enzatech.habitos.ui.theme.HabitOSTheme
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single activity host for HabitOS.
 */
class MainActivity : ComponentActivity() {
    private val pendingFocusTaskId = MutableStateFlow<Long?>(null)
    private val pendingRoutineRunId = MutableStateFlow<Long?>(null)
    private val pendingOpenWeeklyReset = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        val settingsFlow = (application as HabitOSApp).container.settingsStore.settings
        setContent {
            val focusTaskId by pendingFocusTaskId.collectAsStateWithLifecycle()
            val routineRunId by pendingRoutineRunId.collectAsStateWithLifecycle()
            val openWeeklyReset by pendingOpenWeeklyReset.collectAsStateWithLifecycle()
            val settingsOrNull: UserSettings? by settingsFlow.collectAsStateWithLifecycle(
                initialValue = null,
            )
            val resolvedThemeMode = settingsOrNull?.themeMode ?: ThemeMode.SYSTEM
            val resolvedAccentKey = settingsOrNull?.accentKey ?: AccentKey.INDIGO
            val darkTheme = when (resolvedThemeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            HabitOSTheme(
                darkTheme = darkTheme,
                accentKey = resolvedAccentKey,
            ) {
                val loadedSettings = settingsOrNull
                when {
                    loadedSettings == null -> Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = HabitOSTheme.colors.background,
                    ) {}
                    !loadedSettings.onboardingDone -> OnboardingScreen()
                    else -> HabitOSNavHost(
                        pendingFocusTaskId = focusTaskId,
                        onFocusDeepLinkHandled = { pendingFocusTaskId.value = null },
                        pendingRoutineRunId = routineRunId,
                        onRoutineDeepLinkHandled = { pendingRoutineRunId.value = null },
                        pendingOpenWeeklyReset = openWeeklyReset,
                        onWeeklyResetDeepLinkHandled = { pendingOpenWeeklyReset.value = false },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        if (notificationId != 0) {
            getSystemService(NotificationManager::class.java)?.cancel(notificationId)
            intent.removeExtra(EXTRA_NOTIFICATION_ID)
        }
        val focusTaskId = intent.getLongExtra(EXTRA_FOCUS_TASK_ID, -1L)
        if (focusTaskId > 0L) {
            pendingFocusTaskId.value = focusTaskId
            intent.removeExtra(EXTRA_FOCUS_TASK_ID)
        }
        val routineRunId = intent.getLongExtra(EXTRA_ROUTINE_RUN_ID, -1L)
        if (routineRunId > 0L) {
            pendingRoutineRunId.value = routineRunId
            intent.removeExtra(EXTRA_ROUTINE_RUN_ID)
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_WEEKLY_RESET, false)) {
            pendingOpenWeeklyReset.value = true
            intent.removeExtra(EXTRA_OPEN_WEEKLY_RESET)
        }
    }

    companion object {
        const val EXTRA_FOCUS_TASK_ID = "extra_focus_task_id"
        const val EXTRA_ROUTINE_RUN_ID = "extra_routine_run_id"
        const val EXTRA_OPEN_WEEKLY_RESET = "extra_open_weekly_reset"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
