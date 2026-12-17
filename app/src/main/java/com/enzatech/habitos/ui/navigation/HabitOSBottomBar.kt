package com.enzatech.habitos.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import com.enzatech.habitos.ui.theme.HabitOSTheme

/**
 * Flat bottom navigation bar with a 1dp top outline border.
 */
@Composable
fun HabitOSBottomBar(
    currentDestination: NavDestination?,
    onSelectDestination: (HabitOSDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = HabitOSTheme.colors.outline,
        )
        NavigationBar(
            containerColor = HabitOSTheme.colors.surface,
            tonalElevation = 0.dp,
        ) {
            HabitOSDestination.entries.forEach { destination ->
                val selected = currentDestination?.hierarchy?.any {
                    it.route == destination.route
                } == true
                val label = stringResource(id = destination.labelRes)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectDestination(destination) },
                    icon = {
                        Icon(
                            imageVector = if (selected) {
                                destination.selectedIcon
                            } else {
                                destination.unselectedIcon
                            },
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HabitOSTheme.colors.primary,
                        selectedTextColor = HabitOSTheme.colors.primary,
                        indicatorColor = HabitOSTheme.colors.primary.copy(alpha = 0.14f),
                        unselectedIconColor = HabitOSTheme.colors.onSurfaceVariant,
                        unselectedTextColor = HabitOSTheme.colors.onSurfaceVariant,
                    ),
                    modifier = Modifier.semantics {
                        this.contentDescription = label
                    },
                )
            }
        }
    }
}
