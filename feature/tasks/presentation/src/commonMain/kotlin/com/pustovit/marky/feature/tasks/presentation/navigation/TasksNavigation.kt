package com.pustovit.marky.feature.tasks.presentation.navigation

import androidx.navigation.NavController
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
data class DayRoute(val date: String)

@Serializable
data class TaskRoute(val date: String, val taskId: String)

fun NavGraphBuilder.tasksGraph(navController: NavController) {
    navigation<TasksGraphRoute>(startDestination = DayListRoute) {
        composable<DayListRoute> {
            DayListRoot(onDayClick = { date -> navController.navigate(DayRoute(date)) })
        }
        composable<DayRoute> {
            DayRoot(
                onBack = { navController.popBackStack() },
                onOpenTask = { date, taskId -> navController.navigate(TaskRoute(date, taskId)) },
            )
        }
        composable<TaskRoute> {
            TaskRoot(onBack = { navController.popBackStack() })
        }
    }
}
