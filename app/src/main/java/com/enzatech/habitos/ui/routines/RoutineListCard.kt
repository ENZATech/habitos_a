package com.enzatech.habitos.ui.routines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.domain.TaskDurationHelper
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineListCard(
    item: RoutineListItem,
    onEdit: (RoutineListItem) -> Unit,
    onRun: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val runCd = stringResource(id = R.string.today_run_routine_cd, item.routine.name)

    HabitOSCard(
        onClick = { onEdit(item) },
        contentDescription = stringResource(id = R.string.routines_card_cd, item.routine.name),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
                ) {
                    Text(
                        text = item.routine.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = HabitOSTheme.colors.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    if (item.routine.isEssential) {
                        Surface(
                            shape = HabitOSShapeTokens.Chip,
                            color = HabitOSTheme.colors.primary.copy(alpha = 0.14f),
                            modifier = Modifier.align(Alignment.CenterVertically),
                        ) {
                            Text(
                                text = stringResource(id = R.string.routines_essential_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = HabitOSTheme.colors.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
                ) {
                    item.area?.let { area ->
                        AreaChip(
                            label = area.name,
                            accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                        )
                    }
                    Text(
                        text = stringResource(
                            id = R.string.today_routine_meta,
                            item.steps.size,
                            item.totalMinutes,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = HabitOSTheme.colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                    item.routine.startMinute?.let { minute ->
                        Text(
                            text = TaskDurationHelper.formatMinuteOfDay(minute),
                            style = MaterialTheme.typography.labelMedium,
                            color = HabitOSTheme.colors.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
                WeekdayLettersRow(daysMask = item.routine.daysMask)
            }
            Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
            OutlinedButton(
                onClick = { onRun(item.routine.id) },
                shape = HabitOSShapeTokens.Button,
                border = BorderStroke(1.dp, HabitOSTheme.colors.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = HabitOSTheme.colors.primary,
                ),
                contentPadding = PaddingValues(horizontal = HabitOSSpacing.lg),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics { this.contentDescription = runCd },
            ) {
                Text(
                    text = stringResource(id = R.string.today_run_routine),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun WeekdayLettersRow(daysMask: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm)) {
        DayOfWeek.entries.forEachIndexed { index, dayOfWeek ->
            val active = (daysMask and (1 shl index)) != 0
            val letter = dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
            Text(
                text = letter,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                ),
                color = if (active) {
                    HabitOSTheme.colors.primary
                } else {
                    HabitOSTheme.colors.onSurfaceVariant.copy(alpha = 0.45f)
                },
            )
        }
    }
}
