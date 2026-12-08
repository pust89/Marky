package com.pustovit.marky.weather

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import kotlinx.serialization.Serializable

@Serializable
data object WeatherGraphRoute

@Serializable
data object WeatherRoute

fun NavGraphBuilder.weatherGraph() {
    navigation<WeatherGraphRoute>(startDestination = WeatherRoute) {
        composable<WeatherRoute> {
            WeatherScreen()
        }
    }
}
