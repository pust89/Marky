package com.pustovit.marky.feature.weather.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.pustovit.marky.feature.weather.presentation.WeatherRoot
import kotlinx.serialization.Serializable

@Serializable
data object WeatherGraphRoute

@Serializable
data object WeatherRoute

fun NavGraphBuilder.weatherGraph() {
    navigation<WeatherGraphRoute>(startDestination = WeatherRoute) {
        composable<WeatherRoute> {
            WeatherRoot()
        }
    }
}
