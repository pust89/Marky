package com.pustovit.marky.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.settings.SettingsRoot
import kotlinx.serialization.Serializable

@Serializable
data object SettingsGraphRoute

@Serializable
data object SettingsRoute

fun NavGraphBuilder.settingsGraph(navController: NavController) {
    navigation<SettingsGraphRoute>(startDestination = SettingsRoute) {
        composable<SettingsRoute> {
            SettingsRoot(onBack = { navController.popBackStack() })
        }
    }
}
