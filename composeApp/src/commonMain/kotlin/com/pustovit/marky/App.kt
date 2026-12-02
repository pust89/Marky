package com.pustovit.marky

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.notes.presentation.navigation.notesGraph
import com.pustovit.marky.feature.search.presentation.navigation.SearchGraphRoute
import com.pustovit.marky.feature.search.presentation.navigation.searchGraph

@Composable
fun App() {
    FieldTheme {
        val navController = rememberNavController()
        NavHost(
            navController = navController,
            startDestination = NotesGraphRoute,
        ) {
            notesGraph(
                navController = navController,
                onNavigateToSearch = { navController.navigate(SearchGraphRoute) },
            )
            searchGraph(
                navController = navController,
                onNavigateToNote = { navController.navigate(NoteRoute(noteId = "")) },
                onNavigateToNoteList = {
                    navController.popBackStack(NoteListRoute, inclusive = false)
                },
            )
        }
    }
}

@Preview
@Composable
fun AppPreview() {
    App()
}
