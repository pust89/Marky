package com.pustovit.marky.feature.tasks.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.tasks.presentation.day.DayRoot
import com.pustovit.marky.feature.tasks.presentation.daylist.DayListRoot
import com.pustovit.marky.feature.tasks.presentation.task.TaskRoot
import kotlinx.serialization.Serializable

@Serializable
data object TasksGraphRoute

@Serializable
data object DayListRoute

@Serializable
data class DayGraphRoute(val date: String)

@Serializable
data class DayRoute(val date: String)

@Serializable
data class TaskRoute(val date: String, val taskId: String)

fun NavGraphBuilder.tasksGraph(
    navController: NavController,
    dayListDeepLinks: List<NavDeepLink> = emptyList(),
    dayDeepLinks: List<NavDeepLink> = emptyList(),
    taskDeepLinks: List<NavDeepLink> = emptyList(),
) {
    tasksDestinations(
        onOpenDay = { date -> navController.navigate(DayGraphRoute(date)) },
        onBack = { navController.popBackStack() },
        onOpenTask = { date, taskId -> navController.navigate(TaskRoute(date, taskId)) },
        dayListDeepLinks = dayListDeepLinks,
        dayDeepLinks = dayDeepLinks,
        taskDeepLinks = taskDeepLinks,
    )
}

internal fun NavGraphBuilder.tasksDestinations(
    onOpenDay: (String) -> Unit,
    onBack: () -> Unit,
    onOpenTask: (String, String) -> Unit,
    dayListDeepLinks: List<NavDeepLink> = emptyList(),
    dayDeepLinks: List<NavDeepLink> = emptyList(),
    taskDeepLinks: List<NavDeepLink> = emptyList(),
) {
    navigation<TasksGraphRoute>(startDestination = DayListRoute) {
        composable<DayListRoute>(deepLinks = dayListDeepLinks) {
            DayListRoot(onDayClick = onOpenDay)
        }
        navigation<DayGraphRoute>(startDestination = DayRoute::class) {
            composable<DayRoute>(deepLinks = dayDeepLinks) {
                DayRoot(
                    onBack = onBack,
                    onOpenTask = onOpenTask,
                )
            }
            composable<TaskRoute>(deepLinks = taskDeepLinks) {
                TaskRoot(onBack = onBack)
            }
        }
    }
}
