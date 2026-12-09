package com.pustovit.marky

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.notes.presentation.navigation.notesGraph
import com.pustovit.marky.feature.search.presentation.navigation.SearchGraphRoute
import com.pustovit.marky.feature.search.presentation.navigation.SearchRoute
import com.pustovit.marky.feature.search.presentation.navigation.searchGraph
import com.pustovit.marky.feature.tasks.presentation.navigation.DayListRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.DayRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TaskRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TasksGraphRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.tasksGraph
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherGraphRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherRoute
import com.pustovit.marky.feature.weather.presentation.navigation.weatherGraph

@Composable
fun App() {
    FieldTheme {
        val navController = rememberNavController()
        val entry by navController.currentBackStackEntryAsState()
        val destination = entry?.destination
        val screen = shellScreenOf(
            dayList = destination?.hasRoute<DayListRoute>() == true,
            day = destination?.hasRoute<DayRoute>() == true,
            task = destination?.hasRoute<TaskRoute>() == true,
            noteList = destination?.hasRoute<NoteListRoute>() == true,
            note = destination?.hasRoute<NoteRoute>() == true,
            search = destination?.hasRoute<SearchRoute>() == true,
            weather = destination?.hasRoute<WeatherRoute>() == true,
        )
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
                ) {
                    searchGraph(
                        navController = navController,
                        onNavigateToNote = { noteId -> navController.navigate(NoteRoute(noteId)) },
                    )
                }
                tasksGraph(navController)
                weatherGraph()
            }
            val tab = screen?.let(::selectedTab)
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

private inline fun <reified T : Any> openTab(navController: NavController, route: T) {
    navController.navigate(route) {
        popUpTo(navController.graph.id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

enum class ShellScreen {
    DayList,
    Day,
    Task,
    NoteList,
    Note,
    Search,
    Weather,
}

fun selectedTab(screen: ShellScreen): MainTab? {
    return when (screen) {
        ShellScreen.DayList -> MainTab.Tasks
        ShellScreen.NoteList -> MainTab.Notes
        ShellScreen.Weather -> MainTab.Weather
        ShellScreen.Day, ShellScreen.Task, ShellScreen.Note, ShellScreen.Search -> null
    }
}

fun tabBarVisible(screen: ShellScreen): Boolean = selectedTab(screen) != null

fun shellScreenOf(
    dayList: Boolean,
    day: Boolean,
    task: Boolean,
    noteList: Boolean,
    note: Boolean,
    search: Boolean,
    weather: Boolean,
): ShellScreen? {
    return when {
        dayList -> ShellScreen.DayList
        day -> ShellScreen.Day
        task -> ShellScreen.Task
        noteList -> ShellScreen.NoteList
        note -> ShellScreen.Note
        search -> ShellScreen.Search
        weather -> ShellScreen.Weather
        else -> null
    }
}

@Preview
@Composable
fun AppPreview() {
    App()
}
