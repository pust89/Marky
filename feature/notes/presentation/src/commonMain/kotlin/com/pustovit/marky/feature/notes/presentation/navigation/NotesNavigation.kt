package com.pustovit.marky.feature.notes.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.notes.presentation.note.NoteRoot
import com.pustovit.marky.feature.notes.presentation.notelist.NoteListRoot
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
    noteListDeepLinks: List<NavDeepLink> = emptyList(),
    noteDeepLinks: List<NavDeepLink> = emptyList(),
    nested: NavGraphBuilder.() -> Unit = {},
) {
    notesDestinations(
        onNoteClick = { noteId -> navController.navigate(NoteRoute(noteId)) },
        onSearchClick = onNavigateToSearch,
        onCreateClick = { navController.navigate(NoteRoute(noteId = "")) },
        onBack = { navController.popBackStack() },
        noteListDeepLinks = noteListDeepLinks,
        noteDeepLinks = noteDeepLinks,
        nested = nested,
    )
}

internal fun NavGraphBuilder.notesDestinations(
    onNoteClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCreateClick: () -> Unit,
    onBack: () -> Unit,
    noteListDeepLinks: List<NavDeepLink> = emptyList(),
    noteDeepLinks: List<NavDeepLink> = emptyList(),
    nested: NavGraphBuilder.() -> Unit = {},
) {
    navigation<NotesGraphRoute>(startDestination = NoteListRoute) {
        composable<NoteListRoute>(deepLinks = noteListDeepLinks) {
            NoteListRoot(
                onNoteClick = onNoteClick,
                onSearchClick = onSearchClick,
                onCreateClick = onCreateClick,
            )
        }
        composable<NoteRoute>(deepLinks = noteDeepLinks) {
            NoteRoot(onBack = onBack)
        }
        nested()
    }
}
