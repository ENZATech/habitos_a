package com.enzatech.habitos.ui.today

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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.AreaChip
import com.enzatech.habitos.ui.components.HabitOSCard
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.parseHexColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayRoutinesSection(
    routines: List<TodayRoutineItem>,
    onRunRoutine: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (routines.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
    ) {
        Text(
            text = stringResource(id = R.string.today_routines_section),
            style = MaterialTheme.typography.titleLarge,
            color = HabitOSTheme.colors.onSurface,
        )
        routines.forEach { item ->
            key(item.routine.id) {
                val runCd = stringResource(id = R.string.today_run_routine_cd, item.routine.name)
                HabitOSCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.routine.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = HabitOSTheme.colors.onSurface,
                            )
                            Spacer(modifier = Modifier.height(HabitOSSpacing.xs))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(HabitOSSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(HabitOSSpacing.xs),
                            ) {
                                item.area?.let { area ->
                                    AreaChip(
                                        label = area.name,
                                        accentColor = parseHexColor(area.colorHex, HabitOSTheme.colors.primary),
                                        modifier = Modifier.align(Alignment.CenterVertically),
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        id = R.string.today_routine_meta,
                                        item.stepCount,
                                        item.totalMinutes,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HabitOSTheme.colors.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
                        OutlinedButton(
                            onClick = { onRunRoutine(item.routine.id) },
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
        }
    }
}
