package com.enzatech.habitos.ui.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusStuckSheet(
    customText: String,
    onCustomTextChanged: (String) -> Unit,
    onPickSuggestion: (title: String, durationMin: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val opt1 = stringResource(id = R.string.focus_stuck_opt_1)
    val opt2 = stringResource(id = R.string.focus_stuck_opt_2)
    val opt3 = stringResource(id = R.string.focus_stuck_opt_3)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = HabitOSShapeTokens.BottomSheet,
        containerColor = HabitOSTheme.colors.surface,
        contentColor = HabitOSTheme.colors.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = HabitOSTheme.colors.outline) },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = HabitOSSpacing.lg)
                .padding(bottom = HabitOSSpacing.lg),
        ) {
            Text(
                text = stringResource(id = R.string.focus_stuck_title),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = stringResource(id = R.string.focus_stuck_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            SuggestionCard(title = opt1, minutes = 2, onClick = { onPickSuggestion(opt1, 2) })
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            SuggestionCard(title = opt2, minutes = 2, onClick = { onPickSuggestion(opt2, 2) })
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            SuggestionCard(title = opt3, minutes = 5, onClick = { onPickSuggestion(opt3, 5) })
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            OutlinedTextField(
                value = customText,
                onValueChange = onCustomTextChanged,
                label = { Text(stringResource(id = R.string.focus_stuck_custom_label)) },
                singleLine = true,
                shape = HabitOSShapeTokens.Button,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(
                    onGo = { if (customText.isNotBlank()) onPickSuggestion(customText, 3) },
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            if (customText.isNotBlank()) {
                Spacer(modifier = Modifier.height(HabitOSSpacing.md))
                BigButton(
                    text = stringResource(id = R.string.focus_stuck_custom_go),
                    contentDescription = stringResource(id = R.string.focus_stuck_custom_cd),
                    onClick = { onPickSuggestion(customText, 3) },
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    title: String,
    minutes: Int,
    onClick: () -> Unit,
) {
    HabitOSCard(
        onClick = onClick,
        contentDescription = title,
        containerColor = HabitOSTheme.colors.background,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.contentDescription = title },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
            Text(
                text = stringResource(id = R.string.inbox_duration_short, minutes),
                style = MaterialTheme.typography.labelLarge,
                color = HabitOSTheme.colors.primary,
            )
        }
    }
}
