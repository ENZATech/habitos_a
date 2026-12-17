package com.enzatech.habitos.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.enzatech.habitos.ui.components.NotificationPermissionHost
import com.enzatech.habitos.ui.focus.FocusScreen
import com.enzatech.habitos.ui.inbox.InboxScreen
import com.enzatech.habitos.ui.plan.PlanScreen
import com.enzatech.habitos.ui.rewards.MeScreen
import com.enzatech.habitos.ui.routines.RoutinesScreen
import com.enzatech.habitos.ui.theme.HabitOSMotion
import com.enzatech.habitos.ui.theme.HabitOSTheme
import com.enzatech.habitos.ui.theme.rememberShouldAnimate
import com.enzatech.habitos.ui.today.TodayScreen

const val FOCUS_ROUTE_PATTERN = "focus/{taskId}"

fun focusRoute(taskId: Long): String = "focus/$taskId"

/**
 * Root navigation container hosting the 5 main HabitOS tabs and full-screen routes.
 */
@Composable
fun HabitOSNavHost(
    pendingFocusTaskId: Long? = null,
    onFocusDeepLinkHandled: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val shouldAnimate = rememberShouldAnimate()
    val showBottomBar = currentDestination?.route != FOCUS_ROUTE_PATTERN

    LaunchedEffect(pendingFocusTaskId) {
        val taskId = pendingFocusTaskId ?: return@LaunchedEffect
        navController.navigate(focusRoute(taskId)) {
            launchSingleTop = true
        }
        onFocusDeepLinkHandled()
    }

    val navigateToTab: (HabitOSDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = HabitOSTheme.colors.background,
        bottomBar = {
            if (showBottomBar) {
                HabitOSBottomBar(
                    currentDestination = currentDestination,
                    onSelectDestination = navigateToTab,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HabitOSDestination.Today.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                if (shouldAnimate) fadeIn(tween(HabitOSMotion.ShortDurationMs)) else EnterTransition.None
            },
            exitTransition = {
                if (shouldAnimate) fadeOut(tween(HabitOSMotion.ShortDurationMs)) else ExitTransition.None
            },
        ) {
            composable(HabitOSDestination.Today.route) {
                TodayScreen(
                    onOpenInbox = { navigateToTab(HabitOSDestination.Inbox) },
                    onStartFocus = { taskId -> navController.navigate(focusRoute(taskId)) },
                )
            }
            composable(HabitOSDestination.Inbox.route) { InboxScreen() }
            composable(HabitOSDestination.Plan.route) { PlanScreen() }
            composable(HabitOSDestination.Routines.route) { RoutinesScreen() }
            composable(HabitOSDestination.Me.route) { MeScreen() }
            composable(
                route = FOCUS_ROUTE_PATTERN,
                arguments = listOf(navArgument("taskId") { type = NavType.LongType }),
            ) { entry ->
                val taskId = entry.arguments?.getLong("taskId") ?: 0L
                FocusScreen(
                    taskId = taskId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToTask = { nextTaskId ->
                        navController.navigate(focusRoute(nextTaskId)) {
                            popUpTo(FOCUS_ROUTE_PATTERN) { inclusive = true }
                        }
                    },
                )
            }
        }
    }

    NotificationPermissionHost()
}
