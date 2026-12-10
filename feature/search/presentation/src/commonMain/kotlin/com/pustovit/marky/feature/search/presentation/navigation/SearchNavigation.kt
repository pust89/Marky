package com.pustovit.marky.feature.search.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.search.presentation.SearchRoot
import kotlinx.serialization.Serializable

@Serializable
data object SearchGraphRoute

@Serializable
data object SearchRoute

fun NavGraphBuilder.searchGraph(
    navController: NavController,
    onNavigateToNote: (String) -> Unit,
    deepLinks: List<NavDeepLink> = emptyList(),
) {
    searchDestinations(
        onBack = { navController.popBackStack() },
        onNoteClick = onNavigateToNote,
        deepLinks = deepLinks,
    )
}

internal fun NavGraphBuilder.searchDestinations(
    onBack: () -> Unit,
    onNoteClick: (String) -> Unit,
    deepLinks: List<NavDeepLink> = emptyList(),
) {
    navigation<SearchGraphRoute>(startDestination = SearchRoute) {
        composable<SearchRoute>(deepLinks = deepLinks) {
            SearchRoot(
                onBackClick = onBack,
                onNoteClick = onNoteClick,
            )
        }
    }
}
