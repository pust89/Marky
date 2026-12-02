package com.pustovit.marky.feature.notes.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.pustovit.marky.feature.notes.presentation.NoteListRoot
import com.pustovit.marky.feature.notes.presentation.NoteScreen
import kotlinx.serialization.Serializable

@Serializable
data object NotesGraphRoute

@Serializable
data object NoteListRoute

@Serializable
data class NoteRoute(val noteId: String)

fun NavGraphBuilder.notesGraph(
    navController: NavController,
    onNavigateToSearch: () -> Unit,
) {
    navigation<NotesGraphRoute>(startDestination = NoteListRoute) {
        composable<NoteListRoute> {
            NoteListRoot(
                onNoteClick = { noteId -> navController.navigate(NoteRoute(noteId)) },
                onSearchClick = onNavigateToSearch,
                onImportClick = {},
                onCreateClick = { navController.navigate(NoteRoute(noteId = "")) },
            )
        }
        composable<NoteRoute> { entry ->
            val route = entry.toRoute<NoteRoute>()
            NoteScreen(
                noteId = route.noteId,
                onBackClick = { navController.popBackStack() },
                onNoteListClick = {
                    navController.popBackStack(NoteListRoute, inclusive = false)
                },
                onSearchClick = onNavigateToSearch,
            )
        }
    }
}
