package com.enzatech.habitos.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.data.backup.BackupPayload
import com.enzatech.habitos.data.prefs.AccentKey
import com.enzatech.habitos.data.prefs.ThemeMode
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.AccentPresets
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

private val LEAD_OPTIONS_MIN = listOf(0, 5, 10, 15, 30)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsCard(
    themeMode: ThemeMode,
    accentKey: AccentKey,
    onThemeSelected: (ThemeMode) -> Unit,
    onAccentSelected: (AccentKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.settings_appearance_title),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = R.string.settings_theme_label),
            style = MaterialTheme.typography.labelLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs)) {
            ThemeMode.entries.forEach { mode ->
                val labelRes = when (mode) {
                    ThemeMode.SYSTEM -> R.string.settings_theme_system
                    ThemeMode.LIGHT -> R.string.settings_theme_light
                    ThemeMode.DARK -> R.string.settings_theme_dark
                }
                val label = stringResource(id = labelRes)
                AreaChip(
                    label = label,
                    accentColor = HabitOSTheme.colors.primary,
                    selected = themeMode == mode,
                    onClick = { onThemeSelected(mode) },
                    contentDescription = label,
                )
            }
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = R.string.settings_accent_label),
            style = MaterialTheme.typography.labelLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            AccentKey.entries.forEach { key ->
                AccentPresetChip(
                    accentKey = key,
                    selected = accentKey == key,
                    onClick = { onAccentSelected(key) },
                )
            }
        }
    }
}

@Composable
private fun AccentPresetChip(
    accentKey: AccentKey,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val labelRes = when (accentKey) {
        AccentKey.INDIGO -> R.string.settings_accent_indigo
        AccentKey.TEAL -> R.string.settings_accent_teal
        AccentKey.ROSE -> R.string.settings_accent_rose
        AccentKey.AMBER -> R.string.settings_accent_amber
        AccentKey.SAGE -> R.string.settings_accent_sage
        AccentKey.SLATE -> R.string.settings_accent_slate
    }
    val label = stringResource(id = labelRes)
    val swatchColor = AccentPresets.primary(accentKey, isDark = HabitOSTheme.colors.isDark)
    val cd = stringResource(id = R.string.settings_accent_cd, label)
    val border = if (selected) {
        BorderStroke(1.5.dp, swatchColor)
    } else {
        BorderStroke(1.dp, HabitOSTheme.colors.outline)
    }

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(HabitOSShapeTokens.Chip)
            .semantics {
                this.selected = selected
                this.contentDescription = cd
            }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = HabitOSShapeTokens.Chip,
            color = if (selected) swatchColor.copy(alpha = 0.16f) else HabitOSTheme.colors.surface,
            border = border,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(0.5.dp, HabitOSTheme.colors.outline, CircleShape),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = HabitOSTheme.colors.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanningSettingsCard(
    bufferMultiplier: Float,
    reminderLeadMin: Int,
    onBufferChanged: (Float) -> Unit,
    onLeadSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sliderCd = stringResource(id = R.string.settings_buffer_slider_cd, bufferMultiplier)
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.settings_planning_title),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Text(
            text = stringResource(id = R.string.settings_buffer_label, bufferMultiplier),
            style = MaterialTheme.typography.labelLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = R.string.settings_buffer_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Slider(
            value = bufferMultiplier.coerceIn(1.0f, 2.0f),
            onValueChange = onBufferChanged,
            valueRange = 1.0f..2.0f,
            steps = 3,
            colors = SliderDefaults.colors(
                thumbColor = HabitOSTheme.colors.primary,
                activeTrackColor = HabitOSTheme.colors.primary,
                inactiveTrackColor = HabitOSTheme.colors.track,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { this.contentDescription = sliderCd },
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Text(
            text = stringResource(id = R.string.settings_lead_label),
            style = MaterialTheme.typography.labelLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
        ) {
            LEAD_OPTIONS_MIN.forEach { minutes ->
                val label = stringResource(id = R.string.settings_lead_option, minutes)
                AreaChip(
                    label = label,
                    accentColor = HabitOSTheme.colors.primary,
                    selected = reminderLeadMin == minutes,
                    onClick = { onLeadSelected(minutes) },
                    contentDescription = label,
                )
            }
        }
    }
}

@Composable
fun ReliableRemindersCard(
    status: ReliabilityStatus,
    onOpenNotifications: () -> Unit,
    onOpenExactAlarms: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.settings_reliability_title),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        ReliabilityStatusRow(
            label = stringResource(id = R.string.settings_reliability_notif),
            ok = status.notificationsAllowed,
            okText = stringResource(id = R.string.settings_status_allowed),
            onOpen = onOpenNotifications,
        )
        ReliabilityStatusRow(
            label = stringResource(id = R.string.settings_reliability_exact),
            ok = status.exactAlarmsAllowed,
            okText = stringResource(id = R.string.settings_status_allowed),
            onOpen = onOpenExactAlarms,
        )
        ReliabilityStatusRow(
            label = stringResource(id = R.string.settings_reliability_battery),
            ok = status.batteryOptimizationOff,
            okText = stringResource(id = R.string.settings_status_off),
            onOpen = onOpenBatteryOptimization,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Surface(
            shape = HabitOSShapeTokens.Chip,
            color = HabitOSTheme.colors.track.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(id = R.string.settings_oem_autostart_note),
                style = MaterialTheme.typography.bodyMedium,
                color = HabitOSTheme.colors.onSurfaceVariant,
                modifier = Modifier.padding(HabitOSSpacing.md),
            )
        }
    }
}

@Composable
private fun ReliabilityStatusRow(
    label: String,
    ok: Boolean,
    okText: String,
    onOpen: () -> Unit,
) {
    val openCd = stringResource(id = R.string.settings_fix_cd, label)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .padding(vertical = HabitOSSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = HabitOSShapeTokens.Chip,
            color = if (ok) {
                HabitOSTheme.colors.success.copy(alpha = 0.16f)
            } else {
                HabitOSTheme.colors.warning.copy(alpha = 0.20f)
            },
        ) {
            Text(
                text = if (ok) okText else stringResource(id = R.string.settings_status_needed),
                style = MaterialTheme.typography.labelMedium,
                color = HabitOSTheme.colors.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        TextButton(
            onClick = onOpen,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { this.contentDescription = openCd },
        ) {
            Text(
                text = stringResource(id = R.string.settings_fix_btn),
                style = MaterialTheme.typography.labelLarge,
                color = HabitOSTheme.colors.primary,
            )
        }
    }
}

@Composable
fun BackupSettingsCard(
    isBusy: Boolean,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.settings_backup_title),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Text(
            text = stringResource(id = R.string.settings_backup_body),
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
        ) {
            OutlinedButton(
                onClick = onExportClick,
                enabled = !isBusy,
                shape = HabitOSShapeTokens.Button,
                border = BorderStroke(1.dp, HabitOSTheme.colors.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = HabitOSTheme.colors.primary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.settings_export_btn),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            OutlinedButton(
                onClick = onImportClick,
                enabled = !isBusy,
                shape = HabitOSShapeTokens.Button,
                border = BorderStroke(1.dp, HabitOSTheme.colors.outline),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = HabitOSTheme.colors.onSurface,
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.settings_import_btn),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun AboutSettingsCard(
    versionName: String,
    modifier: Modifier = Modifier,
) {
    HabitOSCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.settings_about_title),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.titleMedium,
            color = HabitOSTheme.colors.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = R.string.settings_about_version, versionName),
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
        Text(
            text = stringResource(id = R.string.settings_about_privacy),
            style = MaterialTheme.typography.bodyMedium,
            color = HabitOSTheme.colors.onSurface,
        )
    }
}

@Composable
fun ImportConfirmDialog(
    payload: BackupPayload,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(id = R.string.settings_import_confirm_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(
                    id = R.string.settings_import_confirm_body,
                    payload.tasks.size,
                    payload.routines.size,
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(text = stringResource(id = R.string.settings_import_confirm_btn))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Text(text = stringResource(id = R.string.editor_cancel))
            }
        },
    )
}
