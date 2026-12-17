package com.enzatech.habitos.ui.inbox

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

/**
 * Always-visible brain-dump input bar with Enter-to-add (keeping IME open) and optional speech button.
 */
@Composable
fun InboxCaptureBar(
    text: String,
    focusRequester: FocusRequester,
    onTextChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSpeechResult: (String) -> Unit,
    onSpeechUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val submitAndKeepImeOpen: () -> Unit = {
        onSubmit()
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    HabitOSCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = HabitOSSpacing.sm, vertical = HabitOSSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChanged,
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.inbox_capture_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                    )
                },
                singleLine = true,
                shape = HabitOSShapeTokens.Button,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HabitOSTheme.colors.surface,
                    unfocusedBorderColor = HabitOSTheme.colors.surface,
                    focusedContainerColor = HabitOSTheme.colors.surface,
                    unfocusedContainerColor = HabitOSTheme.colors.surface,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                ),
                keyboardActions = KeyboardActions(onSend = { submitAndKeepImeOpen() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.key == Key.Enter && keyEvent.type == KeyEventType.KeyUp) {
                            submitAndKeepImeOpen()
                            true
                        } else {
                            false
                        }
                    },
            )
            if (text.isNotBlank()) {
                IconButton(onClick = submitAndKeepImeOpen) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowUpward,
                        contentDescription = stringResource(id = R.string.inbox_add_cd),
                        tint = HabitOSTheme.colors.primary,
                    )
                }
            }
            SpeechCaptureButton(
                onSpeechResult = onSpeechResult,
                onSpeechUnavailable = onSpeechUnavailable,
            )
        }
    }
}

@Composable
private fun SpeechCaptureButton(
    onSpeechResult: (String) -> Unit,
    onSpeechUnavailable: () -> Unit,
) {
    val context = LocalContext.current
    val speechPrompt = stringResource(id = R.string.inbox_speech_prompt)
    val hasSpeechRecognizer = remember(context) {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .resolveActivity(context.packageManager) != null
    }
    if (!hasSpeechRecognizer) return

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotEmpty()) {
                onSpeechResult(spoken)
            }
        }
    }

    IconButton(
        onClick = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, speechPrompt)
            }
            try {
                speechLauncher.launch(intent)
            } catch (_: ActivityNotFoundException) {
                onSpeechUnavailable()
            }
        },
        modifier = Modifier.padding(end = HabitOSSpacing.xs),
    ) {
        Icon(
            imageVector = Icons.Outlined.Mic,
            contentDescription = stringResource(id = R.string.inbox_mic_cd),
            tint = HabitOSTheme.colors.primary,
        )
    }
}
