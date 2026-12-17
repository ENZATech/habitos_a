package com.enzatech.habitos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.enzatech.habitos.ui.theme.HabitOSShapeTokens
import com.enzatech.habitos.ui.theme.HabitOSSpacing
import com.enzatech.habitos.ui.theme.HabitOSTheme

/**
 * Flat card with a 1dp outline and 16dp corners (no drop shadow).
 */
@Composable
fun HabitOSCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    containerColor: Color = HabitOSTheme.colors.surface,
    borderColor: Color = HabitOSTheme.colors.outline,
    contentPadding: PaddingValues = PaddingValues(HabitOSSpacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = HabitOSTheme.colors.onSurface,
    )
    val elevation = CardDefaults.cardElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
    )
    val border = BorderStroke(1.dp, borderColor)

    if (onClick != null) {
        val interactiveModifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .let { base ->
                if (contentDescription != null) {
                    base.semantics { this.contentDescription = contentDescription }
                } else {
                    base
                }
            }
        Card(
            onClick = onClick,
            modifier = interactiveModifier,
            shape = HabitOSShapeTokens.Card,
            colors = colors,
            elevation = elevation,
            border = border,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Card(
            modifier = modifier,
            shape = HabitOSShapeTokens.Card,
            colors = colors,
            elevation = elevation,
            border = border,
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HabitOSCardPreview() {
    HabitOSTheme {
        HabitOSCard(modifier = Modifier.padding(HabitOSSpacing.lg)) {
            Text(text = "Review lecture notes", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
