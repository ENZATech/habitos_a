package com.enzatech.habitos.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import com.enzatech.habitos.R
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.theme.HabitOSTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Prompts once for POST_NOTIFICATIONS on API 33+ after a one-line explanation
 * the first time a task with a reminder is saved.
 */
@Composable
fun NotificationPermissionHost() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val container = rememberAppContainer()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showExplanation by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        coroutineScope.launch {
            container.settingsStore.setReminderPermissionAsked(true)
        }
    }

    LaunchedEffect(container, context) {
        container.notificationPermissionRequests.collect {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            val alreadyAsked = container.settingsStore.settings.first().reminderPermissionAsked
            if (!granted && !alreadyAsked) {
                showExplanation = true
            }
        }
    }

    if (showExplanation) {
        AlertDialog(
            onDismissRequest = {
                showExplanation = false
                coroutineScope.launch {
                    container.settingsStore.setReminderPermissionAsked(true)
                }
            },
            title = {
                Text(
                    text = stringResource(id = R.string.notif_permission_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = HabitOSTheme.colors.onSurface,
                )
            },
            text = {
                Text(
                    text = stringResource(id = R.string.notif_permission_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExplanation = false
                        coroutineScope.launch {
                            container.settingsStore.setReminderPermissionAsked(true)
                        }
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                ) {
                    Text(text = stringResource(id = R.string.notif_permission_allow))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExplanation = false
                        coroutineScope.launch {
                            container.settingsStore.setReminderPermissionAsked(true)
                        }
                    },
                ) {
                    Text(text = stringResource(id = R.string.notif_permission_not_now))
                }
            },
        )
    }
}
