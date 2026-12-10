package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.pustovit.marky.core.designsystem.component.MainTab
import kotlin.test.Test

class MarkyDeeplinkHandlerTest {
    @Test
    fun `each address branch is handled once as the normalized address`() {
        listOf(
            "marky://notes" to MARKY_NOTES,
            "marky://notes/gone" to "$MARKY_NOTES/gone",
            "marky://notes/" to MARKY_NOTES,
            "marky://search" to MARKY_SEARCH,
            "marky://weather" to MARKY_WEATHER,
            "marky://tasks" to MARKY_TASKS,
            "marky://tasks/" to MARKY_TASKS,
            "marky://tasks/2026-12-09" to "$MARKY_TASKS/2026-12-09",
            "marky://tasks/2026-12-09/buy-milk" to "$MARKY_TASKS/2026-12-09/buy-milk",
            "marky://tasks/2026-12-09/" to "$MARKY_TASKS/2026-12-09",
            "marky://tasks/2026-13-40" to MARKY_TASKS,
            "marky://tasks/2026-13-40/buy-milk" to MARKY_TASKS,
            "marky://notes/gone?x=1#top" to "$MARKY_NOTES/gone",
        ).forEach { (raw, address) ->
            val calls = mutableListOf<String>()
            handler(calls).open(raw)
            assertThat(raw to calls).isEqualTo(raw to listOf(address))
        }
    }

    @Test
    fun `the address tab is the graph start only while the link is handled`() {
        listOf(
            "marky://notes/gone" to MainTab.Notes,
            "marky://search" to MainTab.Notes,
            "marky://tasks/2026-12-09" to MainTab.Tasks,
            "marky://tasks/2026-12-09/buy-milk" to MainTab.Tasks,
            "marky://tasks/2026-13-40" to MainTab.Tasks,
            "marky://tasks/2026-13-40/buy-milk" to MainTab.Tasks,
            "marky://weather" to MainTab.Weather,
        ).forEach { (raw, tab) ->
            val events = mutableListOf<String>()
            MarkyDeeplinkHandler(
                setStart = { events += "tab:$it" },
                handleDeepLink = { events += "handle:$it"; true },
                openNotes = { events += "notes" },
            ).open(raw)
            assertThat(raw to events).isEqualTo(
                raw to listOf(
                    "tab:$tab",
                    "handle:${normalizeMarkyAddress(raw)}",
                    "tab:${MainTab.Notes}",
                ),
            )
        }
    }

    @Test
    fun `a repeated address handles the deep link once per arrival`() {
        val calls = mutableListOf<String>()
        val handler = handler(calls)
        handler.open("marky://weather")
        handler.open("marky://weather")
        assertThat(calls).isEqualTo(listOf(MARKY_WEATHER, MARKY_WEATHER))
    }

    @Test
    fun `an address that does not normalize does not handle a deep link`() {
        val calls = mutableListOf<String>()
        MarkyDeeplinkHandler(
            setStart = { calls += "tab" },
            handleDeepLink = { calls += it; true },
            openNotes = { calls += "notes" },
        ).open("marky://other")
        assertThat(calls).isEqualTo(emptyList())
    }

    @Test
    fun `no address does not handle a deep link`() {
        val calls = mutableListOf<String>()
        MarkyDeeplinkHandler(
            setStart = { calls += "tab" },
            handleDeepLink = { calls += it; true },
            openNotes = { calls += "notes" },
        ).open(null)
        assertThat(calls).isEqualTo(emptyList())
    }

    @Test
    fun `a rejected deep link opens the notes list after the start returns to notes`() {
        val events = mutableListOf<String>()
        MarkyDeeplinkHandler(
            setStart = { events += "tab:$it" },
            handleDeepLink = { events += "handle:$it"; false },
            openNotes = { events += "notes" },
        ).open("marky://weather")
        assertThat(events).isEqualTo(
            listOf(
                "tab:${MainTab.Weather}",
                "handle:$MARKY_WEATHER",
                "tab:${MainTab.Notes}",
                "notes",
            ),
        )
    }

    private fun handler(calls: MutableList<String>): MarkyDeeplinkHandler = MarkyDeeplinkHandler(
        setStart = {},
        handleDeepLink = { calls += it; true },
        openNotes = {},
    )
}
