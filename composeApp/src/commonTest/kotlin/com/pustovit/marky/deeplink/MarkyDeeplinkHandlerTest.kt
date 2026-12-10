package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.pustovit.marky.core.designsystem.component.MainTab
import kotlin.test.Test

class MarkyDeeplinkHandlerTest {
    @Test
    fun `each address branch is handled once as the normalized address`() {
        validMarkyAddresses().forEach { (raw, address, _) ->
            val calls = mutableListOf<String>()
            handler(calls).open(raw)
            assertThat(raw to calls).isEqualTo(raw to listOf(address))
        }
    }

    @Test
    fun `the address tab is the graph start only while the link is handled`() {
        validMarkyAddresses().forEach { (raw, address, tab) ->
            val events = mutableListOf<String>()
            MarkyDeeplinkHandler(
                setStart = { events += "tab:$it" },
                handleDeepLink = { events += "handle:$it"; true },
            ).open(raw)
            assertThat(raw to events).isEqualTo(
                raw to listOf(
                    "tab:$tab",
                    "handle:$address",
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
        rejectedMarkyAddresses().forEach { raw ->
            val calls = mutableListOf<String>()
            MarkyDeeplinkHandler(
                setStart = { calls += "tab" },
                handleDeepLink = { calls += it; true },
            ).open(raw)
            assertThat(raw to calls).isEqualTo(raw to emptyList<String>())
        }
    }

    @Test
    fun `no address does not handle a deep link`() {
        val calls = mutableListOf<String>()
        MarkyDeeplinkHandler(
            setStart = { calls += "tab" },
            handleDeepLink = { calls += it; true },
        ).open(null)
        assertThat(calls).isEqualTo(emptyList())
    }

    @Test
    fun `a rejected deep link returns the start to notes and opens nothing else`() {
        val events = mutableListOf<String>()
        MarkyDeeplinkHandler(
            setStart = { events += "tab:$it" },
            handleDeepLink = { events += "handle:$it"; false },
        ).open("marky://weather")
        assertThat(events).isEqualTo(
            listOf(
                "tab:${MainTab.Weather}",
                "handle:$MARKY_WEATHER",
                "tab:${MainTab.Notes}",
            ),
        )
    }

    @Test
    fun `opening the normalized address again handles that same address`() {
        listOf(
            "marky://notes/gone?x=1",
            "marky://tasks/2026-13-40/buy-milk",
            "marky://notes/a%20b",
        ).forEach { raw ->
            val once = checkNotNull(addressHandledFor(raw))
            assertThat(raw to addressHandledFor(once)).isEqualTo(raw to once)
        }
    }

    private fun handler(calls: MutableList<String>): MarkyDeeplinkHandler = MarkyDeeplinkHandler(
        setStart = {},
        handleDeepLink = { calls += it; true },
    )
}

internal fun addressHandledFor(raw: String): String? {
    var handled: String? = null
    MarkyDeeplinkHandler(
        setStart = {},
        handleDeepLink = { handled = it; true },
    ).open(raw)
    return handled
}

internal fun validMarkyAddresses(): List<Triple<String, String, MainTab>> = listOf(
    Triple("marky://notes", MARKY_NOTES, MainTab.Notes),
    Triple("marky://notes/gone", "$MARKY_NOTES/gone", MainTab.Notes),
    Triple("marky://notes/market", "$MARKY_NOTES/market", MainTab.Notes),
    Triple("marky://notes/", MARKY_NOTES, MainTab.Notes),
    Triple("marky://notes/%00", "$MARKY_NOTES/%00", MainTab.Notes),
    Triple("marky://search", MARKY_SEARCH, MainTab.Notes),
    Triple("marky://search/", MARKY_SEARCH, MainTab.Notes),
    Triple("marky://weather", MARKY_WEATHER, MainTab.Weather),
    Triple("marky://weather/", MARKY_WEATHER, MainTab.Weather),
    Triple("MARKY://weather", MARKY_WEATHER, MainTab.Weather),
    Triple("  marky://weather\n", MARKY_WEATHER, MainTab.Weather),
    Triple("marky://tasks", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/2026-12-09", "$MARKY_TASKS/2026-12-09", MainTab.Tasks),
    Triple("marky://tasks/2024-02-29", "$MARKY_TASKS/2024-02-29", MainTab.Tasks),
    Triple("marky://tasks/2026-12-09/buy-milk", "$MARKY_TASKS/2026-12-09/buy-milk", MainTab.Tasks),
    Triple("marky://tasks/2026-12-09/", "$MARKY_TASKS/2026-12-09", MainTab.Tasks),
    Triple("marky://tasks/2026-13-40", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/2026-13-40/buy-milk", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/2026-02-29", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/2026-04-31", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/2026-12-9", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://tasks/0000-01-01", MARKY_TASKS, MainTab.Tasks),
    Triple("marky://notes/gone?x=1", "$MARKY_NOTES/gone", MainTab.Notes),
    Triple("marky://notes/gone?x=1#top", "$MARKY_NOTES/gone", MainTab.Notes),
    Triple("marky://search#top", MARKY_SEARCH, MainTab.Notes),
    Triple("marky://tasks/2026-12-09/buy-milk?done=1#top", "$MARKY_TASKS/2026-12-09/buy-milk", MainTab.Tasks),
    Triple("marky://weather?q=1#now", MARKY_WEATHER, MainTab.Weather),
    Triple("marky://notes?x=/tasks/2026-12-09", MARKY_NOTES, MainTab.Notes),
    Triple("marky://notes/buy%2Dmilk", "$MARKY_NOTES/buy-milk", MainTab.Notes),
    Triple("marky://notes/%2F", "$MARKY_NOTES/%2F", MainTab.Notes),
    Triple("marky://notes/a%20b", "$MARKY_NOTES/a%20b", MainTab.Notes),
    Triple("marky://notes/a+b", "$MARKY_NOTES/a%2Bb", MainTab.Notes),
    Triple("marky://notes/😀", "$MARKY_NOTES/%F0%9F%98%80", MainTab.Notes),
    Triple(
        "marky://notes/заметка",
        "$MARKY_NOTES/%D0%B7%D0%B0%D0%BC%D0%B5%D1%82%D0%BA%D0%B0",
        MainTab.Notes,
    ),
)

internal fun rejectedMarkyAddresses(): List<String> = listOf(
    "marky://other",
    "marky://example.com/notes",
    "marky://Notes",
    "marky://Weather",
    "https://notes",
    "marky:notes",
    "://notes",
    "",
    "marky://notes/gone/",
    "marky://notes/gone/extra",
    "marky://search/extra",
    "marky://weather/now",
    "marky://tasks/2026-12-09/buy-milk/extra",
    "marky://notes:443",
    "marky://user@notes",
    "marky:///notes",
    "marky://notes/%",
    "marky://notes/%ZZ",
    "marky://notes/%FF",
)
