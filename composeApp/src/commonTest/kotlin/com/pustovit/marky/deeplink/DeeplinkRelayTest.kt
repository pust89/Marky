package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class DeeplinkRelayTest {
    @Test
    fun `a launch without an address never calls the handler`() {
        val calls = mutableListOf<String>()
        DeeplinkRelay().attach(handler(calls))
        assertThat(calls).isEqualTo(emptyList())
    }

    @Test
    fun `an address that arrives before the handler is opened once`() {
        val calls = mutableListOf<String>()
        val relay = DeeplinkRelay()
        relay.submit("marky://weather")
        assertThat(calls).isEqualTo(emptyList())
        relay.attach(handler(calls))
        assertThat(calls).isEqualTo(listOf(MARKY_WEATHER))
    }

    @Test
    fun `a second address is opened once`() {
        val calls = mutableListOf<String>()
        val relay = DeeplinkRelay()
        relay.attach(handler(calls))
        relay.submit("marky://weather")
        relay.submit("marky://tasks")
        assertThat(calls).isEqualTo(listOf(MARKY_WEATHER, MARKY_TASKS))
    }

    @Test
    fun `the same address again is opened once per arrival`() {
        val calls = mutableListOf<String>()
        val relay = DeeplinkRelay()
        relay.attach(handler(calls))
        relay.submit("marky://weather")
        relay.submit("marky://weather")
        assertThat(calls).isEqualTo(listOf(MARKY_WEATHER, MARKY_WEATHER))
    }

    @Test
    fun `an address after detach waits and is opened once on the next attach`() {
        val calls = mutableListOf<String>()
        val relay = DeeplinkRelay()
        val detach = relay.attach(handler(calls))
        detach()
        relay.submit("marky://search")
        assertThat(calls).isEqualTo(emptyList())
        relay.attach(handler(calls))
        assertThat(calls).isEqualTo(listOf(MARKY_SEARCH))
    }

    private fun handler(calls: MutableList<String>): MarkyDeeplinkHandler = MarkyDeeplinkHandler(
        setStart = {},
        handleDeepLink = { calls += it; true },
        openNotes = {},
    )
}
