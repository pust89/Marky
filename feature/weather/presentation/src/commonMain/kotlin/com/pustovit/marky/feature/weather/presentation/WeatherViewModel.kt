package com.pustovit.marky.feature.weather.presentation

import androidx.lifecycle.ViewModel
import com.pustovit.marky.core.presentation.ui.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import marky.feature.weather.presentation.generated.resources.Res
import marky.feature.weather.presentation.generated.resources.weather_body
import marky.feature.weather.presentation.generated.resources.weather_title

class WeatherViewModel : ViewModel() {
    private val _state = MutableStateFlow(
        WeatherScreenState(
            title = UiText.Resource(Res.string.weather_title),
            body = UiText.Resource(Res.string.weather_body),
        ),
    )
    val state = _state.asStateFlow()
}
