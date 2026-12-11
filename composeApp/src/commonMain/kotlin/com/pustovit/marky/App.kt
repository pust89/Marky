package com.pustovit.marky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.deeplink.MarkyDeepLinks
import com.pustovit.marky.deeplink.attachMarkyDeeplinkHandler
import com.pustovit.marky.deeplink.markyDeeplinkHandler
import com.pustovit.marky.feature.pinlock.presentation.PinEntryRoot
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.notes.presentation.navigation.notesGraph
import com.pustovit.marky.feature.search.presentation.navigation.SearchGraphRoute
import com.pustovit.marky.feature.settings.navigation.SettingsGraphRoute
import com.pustovit.marky.feature.settings.navigation.settingsGraph
import com.pustovit.marky.feature.search.presentation.navigation.searchGraph
import com.pustovit.marky.feature.tasks.presentation.navigation.DayListRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TasksGraphRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.tasksGraph
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherGraphRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherRoute
import com.pustovit.marky.feature.weather.presentation.navigation.weatherGraph

@Composable
fun App() {
    FieldTheme {
        val navController = rememberNavController()
        val handler = remember(navController) { navController.markyDeeplinkHandler() }
        val entry by navController.currentBackStackEntryAsState()
        val destination = entry?.destination
        val colors = LocalFieldColors.current
        val inspection = LocalInspectionMode.current
        Box(modifier = Modifier.fillMaxSize()) {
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
                    weatherGraph(
                        onOpenSettings = { navController.navigate(SettingsGraphRoute) },
                        deepLinks = MarkyDeepLinks.weather,
                    )
                    settingsGraph(navController)
                }
                DisposableEffect(handler) {
                    val detach = attachMarkyDeeplinkHandler(handler)
                    onDispose { detach() }
                }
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
            if (!inspection) {
                PinEntryRoot()
            }
        }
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
