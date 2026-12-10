package com.pustovit.marky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.deeplink.IncomingDeepLink
import com.pustovit.marky.deeplink.MarkyDeepLinks
import com.pustovit.marky.deeplink.MarkyTab
import com.pustovit.marky.deeplink.applyIncomingDeepLink
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.notes.presentation.navigation.notesGraph
import com.pustovit.marky.feature.search.presentation.navigation.SearchGraphRoute
import com.pustovit.marky.feature.search.presentation.navigation.searchGraph
import com.pustovit.marky.feature.tasks.presentation.navigation.DayListRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TasksGraphRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.tasksGraph
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherGraphRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherRoute
import com.pustovit.marky.feature.weather.presentation.navigation.weatherGraph

@Composable
fun App(incomingDeepLink: IncomingDeepLink? = null) {
    FieldTheme {
        val navController = rememberNavController()
        val entry by navController.currentBackStackEntryAsState()
        val destination = entry?.destination
        val colors = LocalFieldColors.current
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg),
        ) {
            NavHost(
                navController = navController,
                startDestination = NotesGraphRoute,
                modifier = Modifier.weight(1f),
            ) {
                notesGraph(
                    navController = navController,
                    onNavigateToSearch = { navController.navigate(SearchGraphRoute) },
                    noteListDeepLinks = MarkyDeepLinks.noteList,
                    noteDeepLinks = MarkyDeepLinks.note,
                ) {
                    searchGraph(
                        navController = navController,
                        onNavigateToNote = { noteId -> navController.navigate(NoteRoute(noteId)) },
                        deepLinks = MarkyDeepLinks.search,
                    )
                }
                tasksGraph(
                    navController = navController,
                    dayListDeepLinks = MarkyDeepLinks.dayList,
                    dayDeepLinks = MarkyDeepLinks.day,
                    taskDeepLinks = MarkyDeepLinks.task,
                )
                weatherGraph(deepLinks = MarkyDeepLinks.weather)
            }
            ApplyDeepLink(navController, incomingDeepLink)
            val tab = getSelectedTab(destination)
            if (tab != null) {
                MainTabBar(
                    selected = tab,
                    onTasksClick = { openTab(navController, TasksGraphRoute) },
                    onNotesClick = { openTab(navController, NotesGraphRoute) },
                    onWeatherClick = { openTab(navController, WeatherGraphRoute) },
                    modifier = Modifier.navigationBarsPadding(),
                )
            }
        }
    }
}

@Composable
private fun ApplyDeepLink(
    navController: NavController,
    incomingDeepLink: IncomingDeepLink?,
) {
    val handledId = remember { longArrayOf(Long.MIN_VALUE) }
    SideEffect {
        val link = incomingDeepLink ?: return@SideEffect
        if (handledId[0] == link.id) return@SideEffect
        handledId[0] = link.id
        applyIncomingDeepLink(
            raw = link.raw,
            selectTab = { tab -> navController.selectTab(tab) },
            handleDeepLink = { address ->
                navController.handleDeepLink(
                    NavDeepLinkRequest.Builder.fromUri(NavUri(address)).build(),
                )
            },
            openNotes = {
                navController.navigate(NotesGraphRoute) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
}

private fun NavController.selectTab(tab: MarkyTab) {
    // handleDeepLink rebuilds the stack from this start, so the link's tab has to be selected first.
    when (tab) {
        MarkyTab.Notes -> graph.setStartDestination(NotesGraphRoute)
        MarkyTab.Tasks -> graph.setStartDestination(TasksGraphRoute)
        MarkyTab.Weather -> graph.setStartDestination(WeatherGraphRoute)
    }
}

private inline fun <reified T : Any> openTab(navController: NavController, route: T) {
    navController.navigate(route) {
        popUpTo(navController.graph.id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

fun getSelectedTab(destination: NavDestination?): MainTab? = when {
    destination?.hasRoute<DayListRoute>() == true -> MainTab.Tasks
    destination?.hasRoute<NoteListRoute>() == true -> MainTab.Notes
    destination?.hasRoute<WeatherRoute>() == true -> MainTab.Weather
    else -> null
}

@Preview
@Composable
fun AppPreview() {
    App()
}
