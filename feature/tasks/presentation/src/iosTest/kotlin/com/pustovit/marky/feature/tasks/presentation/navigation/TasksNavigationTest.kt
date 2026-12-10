package com.pustovit.marky.feature.tasks.presentation.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavGraphNavigator
import androidx.navigation.NavigatorProvider
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.navigation
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isSameInstanceAs
import kotlin.reflect.KClass
import kotlin.test.Test

// Building a NavGraph calls android.net.Uri.parse, which Android host tests do not mock.
class TasksNavigationTest {
    @Test
    fun `a task is registered only inside the day graph`() {
        val root = buildGraph(TasksGraphRoute::class) {
            tasksDestinations(
                onOpenDay = {},
                onBack = {},
                onOpenTask = { _, _ -> },
            )
        }
        val tasks = root.findNode<TasksGraphRoute>() as NavGraph
        val children = tasks.directChildren()
        val dayGraph = children.single { it.hasRoute<DayGraphRoute>() } as NavGraph
        val day = dayGraph.directChildren().single { it.hasRoute<DayRoute>() }
        val task = dayGraph.directChildren().single { it.hasRoute<TaskRoute>() }

        assertThat(children.any { it.hasRoute<TaskRoute>() }).isFalse()
        assertThat(children.any { it.hasRoute<DayRoute>() }).isFalse()
        assertThat(tasks.startDestinationId).isEqualTo(children.single { it.hasRoute<DayListRoute>() }.id)
        assertThat(dayGraph.startDestinationId).isEqualTo(day.id)
        assertThat(task.parent).isSameInstanceAs(dayGraph)
    }
}

private fun buildGraph(start: KClass<*>, builder: NavGraphBuilder.() -> Unit): NavGraph {
    val provider = NavigatorProvider().apply {
        addNavigator(NavGraphNavigator(this))
        addNavigator(ComposeNavigator())
    }
    return provider.navigation(startDestination = start, builder = builder)
}

private fun NavGraph.directChildren(): List<NavDestination> = iterator().asSequence().toList()
