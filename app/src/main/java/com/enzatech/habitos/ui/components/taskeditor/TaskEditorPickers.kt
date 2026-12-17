package com.enzatech.habitos.ui.components.taskeditor

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun TaskSchedulePickerRow(
    scheduledEpochDay: Long?,
    startMinute: Int?,
    onDatePicked: (Long?) -> Unit,
    onTimePicked: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDateDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    val today = remember { LocalDate.now().toEpochDay() }

    val dateLabel = when (scheduledEpochDay) {
        null -> stringResource(id = R.string.editor_date_unscheduled)
        today -> stringResource(id = R.string.editor_date_today)
        today + 1L -> stringResource(id = R.string.editor_date_tomorrow)
        else -> TaskDurationHelper.formatEpochDay(scheduledEpochDay)
    }
    val timeLabel = startMinute?.let { TaskDurationHelper.formatMinuteOfDay(it) }
        ?: stringResource(id = R.string.editor_time_unscheduled)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.editor_when_label),
            style = MaterialTheme.typography.titleSmall,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        PickerFieldButton(
            icon = Icons.Outlined.CalendarToday,
            label = dateLabel,
            hasValue = scheduledEpochDay != null,
            clearContentDescription = stringResource(id = R.string.editor_clear_date_cd),
            onClick = { showDateDialog = true },
            onClear = { onDatePicked(null) },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        PickerFieldButton(
            icon = Icons.Outlined.AccessTime,
            label = timeLabel,
            hasValue = startMinute != null,
            clearContentDescription = stringResource(id = R.string.editor_clear_time_cd),
            onClick = { showTimeDialog = true },
            onClear = { onTimePicked(null) },
        )
    }

    if (showDateDialog) {
        TaskDatePickerDialog(
            initialEpochDay = scheduledEpochDay ?: today,
            onConfirm = { picked ->
                showDateDialog = false
                onDatePicked(picked)
            },
            onDismiss = { showDateDialog = false },
        )
    }
    if (showTimeDialog) {
        TaskTimePickerDialog(
            initialMinute = startMinute ?: (9 * 60),
            onConfirm = { minute ->
                showTimeDialog = false
                onTimePicked(minute)
            },
            onDismiss = { showTimeDialog = false },
        )
    }
}

@Composable
private fun PickerFieldButton(
    icon: ImageVector,
    label: String,
    hasValue: Boolean,
    clearContentDescription: String,
    onClick: () -> Unit,
    onClear: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = HabitOSShapeTokens.Button,
        color = HabitOSTheme.colors.background,
        border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(start = HabitOSSpacing.md, end = HabitOSSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = HabitOSSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (hasValue) HabitOSTheme.colors.primary else HabitOSTheme.colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(HabitOSSpacing.md))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (hasValue) HabitOSTheme.colors.onSurface else HabitOSTheme.colors.onSurfaceVariant,
                )
            }
            if (hasValue) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = clearContentDescription,
                        tint = HabitOSTheme.colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDatePickerDialog(
    initialEpochDay: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val initialMillis = remember(initialEpochDay) {
        LocalDate.ofEpochDay(initialEpochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis ?: initialMillis
                    val pickedDay = Instant.ofEpochMilli(millis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                        .toEpochDay()
                    onConfirm(pickedDay)
                },
            ) {
                Text(text = stringResource(id = R.string.editor_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.editor_cancel))
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTimePickerDialog(
    initialMinute: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val safeMinute = initialMinute.coerceIn(0, 23 * 60 + 59)
    val timePickerState = rememberTimePickerState(
        initialHour = safeMinute / 60,
        initialMinute = safeMinute % 60,
        is24Hour = DateFormat.is24HourFormat(context),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onConfirm(timePickerState.hour * 60 + timePickerState.minute) },
            ) {
                Text(text = stringResource(id = R.string.editor_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(id = R.string.editor_cancel))
            }
        },
        text = { TimePicker(state = timePickerState) },
    )
}
