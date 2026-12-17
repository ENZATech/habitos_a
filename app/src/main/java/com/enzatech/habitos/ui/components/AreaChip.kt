package com.enzatech.habitos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.ui.theme.AreaPalette
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.areaChipBackgroundColor
import com.enzatech.habitos.ui.theme.areaChipTextColor

/**
 * Life-area pill with 8dp corners, 18% accent tint fill, and high-contrast text.
 * Interactive chips expand their tap target to at least 48dp.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AreaChip(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentDescription: String? = label,
) {
    val isDark = HabitOSTheme.colors.isDark
    val fillColor = if (selected) {
        accentColor.copy(alpha = 0.28f)
    } else {
        areaChipBackgroundColor(accentColor)
    }
    val textColor = areaChipTextColor(accentColor, isDark = isDark)
    val border = if (selected) BorderStroke(1.dp, accentColor) else null

    val pill: @Composable () -> Unit = {
        Surface(
            shape = HabitOSShapeTokens.Chip,
            color = fillColor,
            contentColor = textColor,
            border = border,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }

    if (onClick != null) {
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(HabitOSShapeTokens.Chip)
                .semantics {
                    this.selected = selected
                    if (contentDescription != null) {
                        this.contentDescription = contentDescription
                    }
                }
                .combinedClickable(
                    role = Role.Button,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            pill()
        }
    } else {
        Box(
            modifier = modifier.semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
        ) {
            pill()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AreaChipPreview() {
    HabitOSTheme {
        Row(modifier = Modifier.padding(HabitOSSpacing.lg)) {
            AreaChip(label = "Study", accentColor = AreaPalette.StudyAccent)
            AreaChip(
                label = "Health",
                accentColor = AreaPalette.HealthAccent,
                selected = true,
                onClick = {},
                modifier = Modifier.padding(start = HabitOSSpacing.sm),
            )
        }
    }
}
