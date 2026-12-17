package com.enzatech.habitos.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.ui.theme.HabitOSMotion
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate

/**
 * 6dp rounded horizontal progress bar that honours system animation settings.
 */
@Composable
fun SoftProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = HabitOSTheme.colors.track,
    progressColor: Color = HabitOSTheme.colors.success,
    contentDescription: String? = null,
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val shouldAnimate = rememberShouldAnimate()
    val displayProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(
            durationMillis = if (shouldAnimate) HabitOSMotion.StandardDurationMs else 0,
        ),
        label = "softProgress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = clampedProgress,
                    range = 0f..1f,
                )
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
    ) {
        if (displayProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(displayProgress)
                    .clip(CircleShape)
                    .background(progressColor),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SoftProgressBarPreview() {
    HabitOSTheme {
        SoftProgressBar(
            progress = 0.6f,
            contentDescription = "60 percent complete",
            modifier = Modifier.padding(HabitOSSpacing.lg),
        )
    }
}
