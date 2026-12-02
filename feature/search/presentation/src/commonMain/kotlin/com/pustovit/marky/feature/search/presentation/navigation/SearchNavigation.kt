package com.pustovit.marky.feature.search.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.search.presentation.SearchScreen
import kotlinx.serialization.Serializable

@Serializable
data object SearchGraphRoute

@Serializable
data object SearchRoute

fun NavGraphBuilder.searchGraph(
    navController: NavController,
    onNavigateToNote: () -> Unit,
    onNavigateToNoteList: () -> Unit,
) {
    navigation<SearchGraphRoute>(startDestination = SearchRoute) {
        composable<SearchRoute> {
            SearchScreen(
                onBackClick = { navController.popBackStack() },
                onNoteClick = onNavigateToNote,
                onNoteListClick = onNavigateToNoteList,
            )
        }
    }
}
