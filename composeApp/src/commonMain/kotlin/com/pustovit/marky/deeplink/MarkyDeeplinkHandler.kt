package com.pustovit.marky.deeplink

import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavUri
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.tasks.presentation.navigation.TasksGraphRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherGraphRoute

/**
 * Turns one raw link into a single [handleDeepLink] call.
 * The graph start is the link's tab only for that call, then notes again.
 * A missing string, or one that does not normalize, does nothing.
 */
internal class MarkyDeeplinkHandler(
    private val setStart: (MarkyTab) -> Unit,
    private val handleDeepLink: (String) -> Boolean,
    private val openNotes: () -> Unit,
) {
    fun open(raw: String?) {
        if (raw == null) return
        val address = normalizeMarkyAddress(raw) ?: return
        // handleDeepLink rebuilds the stack from the graph start, so the link's tab is selected first.
        setStart(tabOfMarkyAddress(address))
        val handled = handleDeepLink(address)
        setStart(MarkyTab.Notes)
        if (!handled) openNotes()
    }
}

internal fun NavController.markyDeeplinkHandler(): MarkyDeeplinkHandler = MarkyDeeplinkHandler(
    setStart = { tab -> setMarkyStart(tab) },
    handleDeepLink = { address ->
        handleDeepLink(NavDeepLinkRequest.Builder.fromUri(NavUri(address)).build())
    },
    openNotes = {
        navigate(NotesGraphRoute) {
            popUpTo(graph.id) { inclusive = true }
            launchSingleTop = true
        }
    },
)

private fun NavController.setMarkyStart(tab: MarkyTab) {
    when (tab) {
        MarkyTab.Notes -> graph.setStartDestination(NotesGraphRoute)
        MarkyTab.Tasks -> graph.setStartDestination(TasksGraphRoute)
        MarkyTab.Weather -> graph.setStartDestination(WeatherGraphRoute)
    }
}
