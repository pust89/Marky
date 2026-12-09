package com.pustovit.marky.feature.weather.presentation

import androidx.compose.runtime.Stable
import com.pustovit.marky.core.presentation.ui.UiText

@Stable
data class WeatherScreenState(
    val title: UiText,
    val body: UiText,
)
