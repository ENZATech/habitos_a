package com.enzatech.habitos.ui.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.components.BigButton
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun FocusFinishContent(
    plannedMin: Int,
    isBreak: Boolean,
    onTakeBreak: () -> Unit,
    onNextTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val headline = if (isBreak) {
        stringResource(id = R.string.focus_finish_break_headline)
    } else {
        stringResource(id = R.string.focus_finish_headline, plannedMin)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(HabitOSTheme.colors.success.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = HabitOSTheme.colors.success,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(modifier = Modifier.height(HabitOSSpacing.lg))
        Text(
            text = headline,
            style = MaterialTheme.typography.headlineLarge,
            color = HabitOSTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.sm))
        Text(
            text = stringResource(id = R.string.focus_finish_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = HabitOSTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(HabitOSSpacing.xl))
        if (!isBreak) {
            OutlinedButton(
                onClick = onTakeBreak,
                shape = HabitOSShapeTokens.Button,
                border = BorderStroke(1.dp, HabitOSTheme.colors.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = HabitOSTheme.colors.primary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.focus_take_break),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(modifier = Modifier.height(HabitOSSpacing.md))
        }
        BigButton(
            text = stringResource(id = R.string.focus_next_task),
            onClick = onNextTask,
        )
    }
}
