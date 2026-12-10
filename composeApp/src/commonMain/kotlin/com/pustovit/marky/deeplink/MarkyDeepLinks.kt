package com.pustovit.marky.deeplink

import androidx.navigation.navDeepLink
import com.pustovit.marky.feature.notes.presentation.navigation.NoteListRoute
import com.pustovit.marky.feature.notes.presentation.navigation.NoteRoute
import com.pustovit.marky.feature.search.presentation.navigation.SearchRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.DayListRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.DayRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TaskRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherRoute

internal object MarkyDeepLinks {
    val noteList = listOf(navDeepLink<NoteListRoute>(basePath = MARKY_NOTES))
    val note = listOf(navDeepLink<NoteRoute>(basePath = MARKY_NOTES))
    val search = listOf(navDeepLink<SearchRoute>(basePath = MARKY_SEARCH))
    val dayList = listOf(navDeepLink<DayListRoute>(basePath = MARKY_TASKS))
    val day = listOf(navDeepLink<DayRoute>(basePath = MARKY_TASKS))
    val task = listOf(navDeepLink<TaskRoute>(basePath = MARKY_TASKS))
    val weather = listOf(navDeepLink<WeatherRoute>(basePath = MARKY_WEATHER))
}
