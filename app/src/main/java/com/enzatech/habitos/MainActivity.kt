package com.enzatech.habitos

import android.app.NotificationManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enzatech.habitos.ui.navigation.HabitOSNavHost
import com.enzatech.habitos.ui.theme.HabitOSTheme
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single activity host for HabitOS.
 */
class MainActivity : ComponentActivity() {
    private val pendingFocusTaskId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        setContent {
            val focusTaskId by pendingFocusTaskId.collectAsStateWithLifecycle()
            HabitOSTheme {
                HabitOSNavHost(
                    pendingFocusTaskId = focusTaskId,
                    onFocusDeepLinkHandled = { pendingFocusTaskId.value = null },
                )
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
    }

    companion object {
        const val EXTRA_FOCUS_TASK_ID = "extra_focus_task_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
