package com.enzatech.habitos.ui.today

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LowPriority
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

/**
 * Confirmation bottom sheet for switching Today into gentle Bad Day Mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadDayConfirmSheet(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = HabitOSTheme.colors.warning,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            Text(
                text = stringResource(id = R.string.bad_day_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            Text(
                text = stringResource(id = R.string.bad_day_sheet_body),
                style = MaterialTheme.typography.bodyLarge,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            BigButton(
                text = stringResource(id = R.string.bad_day_sheet_confirm),
                onClick = onConfirm,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.editor_cancel),
                    style = MaterialTheme.typography.labelLarge,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Recovery options bottom sheet shown when tapping the 'Keeps moving' chip.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeepsMovingSheet(
    taskTitle: String,
    onMakeSmaller: () -> Unit,
    onPickFixedTime: () -> Unit,
    onDropTask: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                text = stringResource(id = R.string.keeps_moving_title),
                style = MaterialTheme.typography.titleLarge,
                color = HabitOSTheme.colors.onSurface,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = taskTitle,
                style = MaterialTheme.typography.labelLarge,
                color = HabitOSTheme.colors.primary,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
            Text(
                text = stringResource(id = R.string.keeps_moving_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
            KeepsMovingOptionCard(
                icon = Icons.Outlined.AutoAwesome,
                iconTint = HabitOSTheme.colors.primary,
                title = stringResource(id = R.string.keeps_moving_smaller),
                description = stringResource(id = R.string.keeps_moving_smaller_desc),
                onClick = onMakeSmaller,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            KeepsMovingOptionCard(
                icon = Icons.Outlined.Schedule,
                iconTint = HabitOSTheme.colors.success,
                title = stringResource(id = R.string.keeps_moving_pick_time),
                description = stringResource(id = R.string.keeps_moving_pick_time_desc),
                onClick = onPickFixedTime,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
            KeepsMovingOptionCard(
                icon = Icons.Outlined.LowPriority,
                iconTint = HabitOSTheme.colors.warning,
                title = stringResource(id = R.string.keeps_moving_drop),
                description = stringResource(id = R.string.keeps_moving_drop_desc),
                onClick = onDropTask,
            )
            Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        }
    }
}

@Composable
private fun KeepsMovingOptionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    HabitOSCard(
        onClick = onClick,
        contentDescription = title,
        contentPadding = PaddingValues(HabitOSSpacing.md),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
            )
            Spacer(modifier = Modifier.width(HabitOSSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = HabitOSTheme.colors.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HabitOSTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}
