package com.enzatech.habitos.ui.inbox

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enzatech.habitos.R
import com.enzatech.habitos.data.db.LifeAreaEntity
import com.enzatech.habitos.data.db.TaskEntity
import com.enzatech.habitos.data.db.TaskStatus
import com.enzatech.habitos.di.habitOSViewModelFactory
import com.enzatech.habitos.di.rememberAppContainer
import com.enzatech.habitos.ui.components.EmptyState
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorAction
import com.enzatech.habitos.ui.components.taskeditor.TaskEditorSheet
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import kotlinx.coroutines.launch

@Composable
fun InboxScreen(modifier: Modifier = Modifier) {
    val container = rememberAppContainer()
    val viewModel: InboxViewModel = viewModel(
        factory = habitOSViewModelFactory(container) {
            InboxViewModel(
                taskRepository = it.taskRepository,
                areaRepository = it.areaRepository,
                settingsStore = it.settingsStore,
                onReminderTaskSaved = it::requestNotificationPermissionIfNeeded,
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            snackbarHostState.currentSnackbarData?.dismiss()
            when (event) {
                is InboxEvent.ShowUndoDelete -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.inbox_deleted_snackbar, event.title),
                        actionLabel = context.getString(R.string.inbox_action_undo),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoLastDelete()
                    }
                }
                is InboxEvent.ShowScheduledToday -> {
                    snackbarHostState.showSnackbar(
                        message = context.getString(
                            R.string.inbox_scheduled_today_snackbar,
                            event.title,
                        ),
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    InboxScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onCaptureTextChanged = viewModel::onCaptureTextChanged,
        onSubmitCapture = viewModel::submitCapture,
        onSpeechResult = viewModel::submitSpeechCapture,
        onSpeechUnavailable = {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    context.getString(R.string.inbox_speech_unavailable),
                )
            }
        },
        onTaskClick = viewModel::openTaskEditor,
        onDoToday = viewModel::scheduleForToday,
        onDeleteTask = viewModel::deleteTask,
        onEditorAction = viewModel::onEditorAction,
        onSaveEditor = viewModel::saveTaskEditor,
        onDismissEditor = viewModel::dismissTaskEditor,
        modifier = modifier,
    )
}

@Composable
fun InboxScreenContent(
    uiState: InboxUiState,
    snackbarHostState: SnackbarHostState,
    onCaptureTextChanged: (String) -> Unit,
    onSubmitCapture: () -> Unit,
    onSpeechResult: (String) -> Unit,
    onSpeechUnavailable: () -> Unit,
    onTaskClick: (TaskEntity) -> Unit,
    onDoToday: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onEditorAction: (TaskEditorAction) -> Unit,
    onSaveEditor: () -> Unit,
    onDismissEditor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = HabitOSSpacing.lg),
        ) {
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            Text(
                text = stringResource(id = R.string.nav_inbox),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            InboxCaptureBar(
                text = uiState.captureText,
                focusRequester = focusRequester,
                onTextChanged = onCaptureTextChanged,
                onSubmit = onSubmitCapture,
                onSpeechResult = onSpeechResult,
                onSpeechUnavailable = onSpeechUnavailable,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
            if (!uiState.isLoading && uiState.tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    EmptyState(
                        icon = Icons.Outlined.Inbox,
                        headline = stringResource(id = R.string.inbox_empty_headline),
                        body = stringResource(id = R.string.inbox_empty_body),
                        actionLabel = stringResource(id = R.string.inbox_empty_action),
                        onAction = {
                            focusRequester.requestFocus()
                            keyboardController?.show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = HabitOSSpacing.xl),
                    verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                ) {
                    items(
                        items = uiState.tasks,
                        key = { it.task.id },
                    ) { item ->
                        InboxTaskRow(
                            item = item,
                            onClick = { onTaskClick(item.task) },
                            onDoToday = { onDoToday(item.task) },
                            onDelete = { onDeleteTask(item.task) },
                        )
                    }
                }
            }
        }
    }

    uiState.editorState?.let { editor ->
        TaskEditorSheet(
            state = editor,
            areas = uiState.areas,
            onAction = onEditorAction,
            onSave = onSaveEditor,
            onDismiss = onDismissEditor,
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InboxScreenPreview() {
    val studyArea = LifeAreaEntity(
        id = 1L,
        name = "Study",
        colorHex = "#7C9BE8",
        iconKey = "study",
        sortOrder = 0,
    )
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            InboxScreenContent(
                uiState = InboxUiState(
                    tasks = listOf(
                        InboxTaskItem(
                            task = TaskEntity(
                                id = 1L,
                                title = "Read chapter 4 summary",
                                notes = "Highlight key definitions only",
                                areaId = 1L,
                                status = TaskStatus.INBOX,
                                durationMin = 25,
                                createdAtMillis = 1_000L,
                            ),
                            area = studyArea,
                            subtaskCount = 2,
                        ),
                    ),
                    areas = listOf(studyArea),
                    isLoading = false,
                ),
                snackbarHostState = remember { SnackbarHostState() },
                onCaptureTextChanged = {},
                onSubmitCapture = {},
                onSpeechResult = {},
                onSpeechUnavailable = {},
                onTaskClick = {},
                onDoToday = {},
                onDeleteTask = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDismissEditor = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun InboxScreenEmptyPreview() {
    HabitOSTheme {
        Surface(color = HabitOSTheme.colors.background) {
            InboxScreenContent(
                uiState = InboxUiState(isLoading = false),
                snackbarHostState = remember { SnackbarHostState() },
                onCaptureTextChanged = {},
                onSubmitCapture = {},
                onSpeechResult = {},
                onSpeechUnavailable = {},
                onTaskClick = {},
                onDoToday = {},
                onDeleteTask = {},
                onEditorAction = {},
                onSaveEditor = {},
                onDismissEditor = {},
            )
        }
    }
}
