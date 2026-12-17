package com.enzatech.habitos.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.enzatech.habitos.ui.theme.AreaPalette
import com.enzatech.habitos.ui.theme.HabitOSMotion
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val colorIndex: Int,
)

/**
 * 800ms non-interactive confetti celebration overlay skipped when animation scale is 0.
 */
@Composable
fun ConfettiOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier,
) {
    val shouldAnimate = rememberShouldAnimate()
    val progress = remember { Animatable(1f) }
    val particles = remember {
        val random = Random(42)
        List(28) { idx ->
            val angleDeg = -165f + (idx / 27f) * 150f + random.nextFloat() * 14f - 7f
            ConfettiParticle(
                angleRad = Math.toRadians(angleDeg.toDouble()).toFloat(),
                speed = 240f + random.nextFloat() * 260f,
                sizeDp = 6f + random.nextFloat() * 4f,
                rotationSpeed = (random.nextFloat() - 0.5f) * 540f,
                colorIndex = idx % 6,
            )
        }
    }

    LaunchedEffect(burstTrigger, shouldAnimate) {
        if (burstTrigger > 0 && shouldAnimate) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = HabitOSMotion.ConfettiDurationMs,
                    easing = LinearEasing,
                ),
            )
        } else {
            progress.snapTo(1f)
        }
    }

    val currentProgress = progress.value
    if (currentProgress >= 1f || !shouldAnimate) return

    val palette = listOf(
        HabitOSTheme.colors.primary,
        HabitOSTheme.colors.success,
        HabitOSTheme.colors.warning,
        AreaPalette.StudyAccent,
        AreaPalette.RestAccent,
        AreaPalette.SocialAccent,
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width * 0.5f, size.height * 0.28f)
        val alpha = (1f - currentProgress).coerceIn(0f, 1f)
        val gravity = 460f * currentProgress * currentProgress

        particles.forEach { particle ->
            val distance = particle.speed * currentProgress
            val x = origin.x + cos(particle.angleRad) * distance
            val y = origin.y + sin(particle.angleRad) * distance + gravity
            val sizePx = particle.sizeDp * density
            val color: Color = palette[particle.colorIndex].copy(alpha = alpha)

            rotate(degrees = particle.rotationSpeed * currentProgress, pivot = Offset(x, y)) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x - sizePx / 2f, y - sizePx / 3f),
                    size = Size(sizePx, sizePx * 0.65f),
                    cornerRadius = CornerRadius(2f, 2f),
                )
            }
        }
    }
}
