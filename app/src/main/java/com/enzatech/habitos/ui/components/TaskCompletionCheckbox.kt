package com.enzatech.habitos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate

/**
 * 48dp accessible task completion checkbox with scale 1->1.2->1 pop and light haptic on check.
 */
@Composable
fun TaskCompletionCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val shouldAnimate = rememberShouldAnimate()
    val haptic = LocalHapticFeedback.current
    val scale = remember { Animatable(1f) }
    var wasChecked by remember { mutableStateOf(checked) }

    LaunchedEffect(checked) {
        if (!wasChecked && checked) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
            if (shouldAnimate) {
                scale.snapTo(1f)
                scale.animateTo(1.2f, animationSpec = tween(durationMillis = 110))
                scale.animateTo(1f, animationSpec = tween(durationMillis = 140))
            }
        }
        wasChecked = checked
    }

    val boxShape = RoundedCornerShape(8.dp)
    val fillColor = if (checked) HabitOSTheme.colors.success else Color.Transparent
    val borderColor = if (checked) HabitOSTheme.colors.success else HabitOSTheme.colors.onSurfaceVariant

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics {
                this.toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
                this.contentDescription = contentDescription
            }
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(boxShape)
                .background(fillColor)
                .border(width = 2.dp, color = borderColor, shape = boxShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TaskCompletionCheckboxPreview() {
    HabitOSTheme {
        TaskCompletionCheckbox(
            checked = true,
            onCheckedChange = {},
            contentDescription = "Mark complete",
        )
    }
}
