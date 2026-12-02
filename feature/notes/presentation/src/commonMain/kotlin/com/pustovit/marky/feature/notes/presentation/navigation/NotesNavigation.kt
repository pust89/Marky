package com.pustovit.marky.feature.notes.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.notes.presentation.NoteListScreen
import com.pustovit.marky.feature.notes.presentation.NoteScreen
import kotlinx.serialization.Serializable

@Serializable
data object NotesGraphRoute

@Serializable
data object NoteListRoute

@Serializable
data object NoteRoute

fun NavGraphBuilder.notesGraph(
    navController: NavController,
    onNavigateToSearch: () -> Unit,
) {
    navigation<NotesGraphRoute>(startDestination = NoteListRoute) {
        composable<NoteListRoute> {
            NoteListScreen(
                onNoteClick = { navController.navigate(NoteRoute) },
                onSearchClick = onNavigateToSearch,
            )
        }
        composable<NoteRoute> {
            NoteScreen(
                onBackClick = { navController.popBackStack() },
                onNoteListClick = {
                    navController.popBackStack(NoteListRoute, inclusive = false)
                },
                onSearchClick = onNavigateToSearch,
            )
        }
    }
}
