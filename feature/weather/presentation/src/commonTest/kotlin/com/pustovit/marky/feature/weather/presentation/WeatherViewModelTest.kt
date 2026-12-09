package com.pustovit.marky.feature.weather.presentation

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.pustovit.marky.core.presentation.ui.UiText
import kotlin.test.Test
import marky.feature.weather.presentation.generated.resources.Res
import marky.feature.weather.presentation.generated.resources.weather_body
import marky.feature.weather.presentation.generated.resources.weather_title

class WeatherViewModelTest {
    @Test
    fun `initial state points at the weather title and body resources`() {
        val state = WeatherViewModel().state.value
        val title = state.title
        val body = state.body
        assertThat(title).isInstanceOf<UiText.Resource>()
        assertThat(body).isInstanceOf<UiText.Resource>()
        assertThat((title as UiText.Resource).id).isEqualTo(Res.string.weather_title)
        assertThat((body as UiText.Resource).id).isEqualTo(Res.string.weather_body)
    }
}
