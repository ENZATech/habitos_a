package com.enzatech.habitos.ui.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

object HabitOSMotion {
    const val StandardDurationMs = 250
    const val ShortDurationMs = 200
    const val ConfettiDurationMs = 800
}

/**
 * Returns false when the device animator duration scale is set to 0 so
 * animations are skipped when the user disables system animations.
 */
@Composable
fun rememberShouldAnimate(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) > 0f
        }.getOrDefault(true)
    }
}
