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
            }
            if (screen != null && tabBarVisible(screen)) {
                MainTabBar(
                    selected = if (screen == ShellScreen.DayList) MainTab.Tasks else MainTab.Notes,
                    onTasksClick = { openTab(navController, TasksGraphRoute) },
                    onNotesClick = { openTab(navController, NotesGraphRoute) },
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
}

fun tabBarVisible(screen: ShellScreen): Boolean {
    return when (screen) {
        ShellScreen.DayList, ShellScreen.NoteList -> true
        ShellScreen.Day, ShellScreen.Task, ShellScreen.Note, ShellScreen.Search -> false
    }
}

fun shellScreenOf(
    dayList: Boolean,
    day: Boolean,
    task: Boolean,
    noteList: Boolean,
    note: Boolean,
    search: Boolean,
): ShellScreen? {
    return when {
        dayList -> ShellScreen.DayList
        day -> ShellScreen.Day
        task -> ShellScreen.Task
        noteList -> ShellScreen.NoteList
        note -> ShellScreen.Note
        search -> ShellScreen.Search
        else -> null
    }
}

@Preview
@Composable
fun AppPreview() {
    App()
}
