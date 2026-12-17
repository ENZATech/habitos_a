package com.enzatech.habitos.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Today
import androidx.compose.ui.graphics.vector.ImageVector
import com.enzatech.habitos.R

/**
 * Top-level bottom navigation destinations for HabitOS.
 */
enum class HabitOSDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Today(
        route = "today",
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Today,
        unselectedIcon = Icons.Outlined.Today,
    ),
    Inbox(
        route = "inbox",
        labelRes = R.string.nav_inbox,
        selectedIcon = Icons.Rounded.Inbox,
        unselectedIcon = Icons.Outlined.Inbox,
    ),
    Plan(
        route = "plan",
        labelRes = R.string.nav_plan,
        selectedIcon = Icons.Rounded.DateRange,
        unselectedIcon = Icons.Outlined.DateRange,
    ),
    Routines(
        route = "routines",
        labelRes = R.string.nav_routines,
        selectedIcon = Icons.Rounded.Repeat,
        unselectedIcon = Icons.Outlined.Repeat,
    ),
    Me(
        route = "me",
        labelRes = R.string.nav_me,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
    ),
}
