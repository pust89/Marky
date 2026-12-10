package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class ApplyIncomingDeepLinkTest {
    @Test
    fun `launch without an address does not handle a deep link`() {
        val calls = mutableListOf<String>()
        applyIncomingDeepLink(
            raw = null,
            selectTab = { calls += "tab" },
            handleDeepLink = { calls += it; true },
            openNotes = { calls += "notes" },
        )
        assertThat(calls).isEqualTo(emptyList())
    }

    @Test
    fun `a repeated address replaces the stack with one call each time`() {
        val calls = mutableListOf<String>()
        repeat(2) {
            applyIncomingDeepLink(
                raw = "marky://weather",
                selectTab = {},
                handleDeepLink = { calls += it; true },
                openNotes = { calls += "notes" },
            )
        }
        assertThat(calls).isEqualTo(listOf(MARKY_WEATHER, MARKY_WEATHER))
    }

    @Test
    fun `the owning tab is selected before the link and notes are restored after`() {
        val events = mutableListOf<String>()
        applyIncomingDeepLink(
            raw = "marky://tasks/2026-12-09/buy-milk",
            selectTab = { events += "tab:$it" },
            handleDeepLink = { events += "handle:$it"; true },
            openNotes = { events += "notes" },
        )
        assertThat(events).isEqualTo(
            listOf(
                "tab:${MarkyTab.Tasks}",
                "handle:$MARKY_TASKS/2026-12-09/buy-milk",
                "tab:${MarkyTab.Notes}",
            ),
        )
    }

    @Test
    fun `search stays on the notes tab`() {
        val tabs = mutableListOf<MarkyTab>()
        applyIncomingDeepLink(
            raw = "marky://search",
            selectTab = { tabs += it },
            handleDeepLink = { true },
            openNotes = {},
        )
        assertThat(tabs).isEqualTo(listOf(MarkyTab.Notes, MarkyTab.Notes))
    }

    @Test
    fun `an unknown address is normalized before it is handled`() {
        val calls = mutableListOf<String>()
        applyIncomingDeepLink(
            raw = "marky://other",
            selectTab = {},
            handleDeepLink = { calls += it; true },
            openNotes = {},
        )
        assertThat(calls).isEqualTo(listOf(MARKY_NOTES))
    }

    @Test
    fun `a rejected deep link opens the notes list`() {
        val events = mutableListOf<String>()
        applyIncomingDeepLink(
            raw = "marky://weather",
            selectTab = {},
            handleDeepLink = { events += "handle"; false },
            openNotes = { events += "notes" },
        )
        assertThat(events).isEqualTo(listOf("handle", "notes"))
    }
}
