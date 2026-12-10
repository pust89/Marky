package com.pustovit.marky

import androidx.navigation.NavDestination
import androidx.navigation.serialization.generateHashCode
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.DayListRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherRoute
import kotlin.test.Test
import kotlinx.serialization.serializer

class TabBarVisibilityTest {
    @Test
    fun `day list route selects the tasks tab`() {
        assertThat(getSelectedTab(destinationFor<DayListRoute>())).isEqualTo(MainTab.Tasks)
    }

    @Test
    fun `note list route selects the notes tab`() {
        assertThat(getSelectedTab(destinationFor<NoteListRoute>())).isEqualTo(MainTab.Notes)
    }

    @Test
    fun `weather route selects the weather tab`() {
        assertThat(getSelectedTab(destinationFor<WeatherRoute>())).isEqualTo(MainTab.Weather)
    }

    @Test
    fun `a note detail route selects nothing`() {
        assertThat(getSelectedTab(destinationFor<NoteRoute>())).isNull()
    }

    @Test
    fun `no destination selects nothing`() {
        assertThat(getSelectedTab(null)).isNull()
    }
}

private inline fun <reified T : Any> destinationFor(): NavDestination =
    NavDestination(navigatorName = "test").apply {
        id = serializer<T>().generateHashCode()
    }
