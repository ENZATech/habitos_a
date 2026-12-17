package com.enzatech.habitos.ui.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.R
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

@Composable
fun InboxSwipeBackground(
    direction: SwipeToDismissBoxValue,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(HabitOSShapeTokens.Card)
            .background(backgroundColor)
            .padding(horizontal = HabitOSSpacing.lg),
        contentAlignment = when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
            else -> Alignment.CenterEnd
        },
    ) {
        when (direction) {
            SwipeToDismissBoxValue.StartToEnd -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Today,
                        contentDescription = null,
                        tint = HabitOSTheme.colors.success,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
                    Text(
                        text = stringResource(id = R.string.inbox_swipe_do_today),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabitOSTheme.colors.success,
                    )
                }
            }
            SwipeToDismissBoxValue.EndToStart -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(id = R.string.inbox_swipe_delete),
                        style = MaterialTheme.typography.labelLarge,
                        color = HabitOSTheme.colors.onSurface,
                    )
                    Spacer(modifier = Modifier.width(HabitOSSpacing.sm))
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        tint = HabitOSTheme.colors.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }
}
