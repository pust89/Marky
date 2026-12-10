package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class MarkyAddressTest {
    @Test
    fun `notes address stays the notes list`() {
        assertThat(normalizeMarkyAddress("marky://notes")).isEqualTo(MARKY_NOTES)
    }

    @Test
    fun `a note id is kept`() {
        assertThat(normalizeMarkyAddress("marky://notes/gone")).isEqualTo("$MARKY_NOTES/gone")
        assertThat(normalizeMarkyAddress("marky://notes/market")).isEqualTo("$MARKY_NOTES/market")
    }

    @Test
    fun `an empty note id becomes the notes list`() {
        assertThat(normalizeMarkyAddress("marky://notes/")).isEqualTo(MARKY_NOTES)
    }

    @Test
    fun `a null byte id is not empty`() {
        assertThat(normalizeMarkyAddress("marky://notes/%00")).isEqualTo("$MARKY_NOTES/%00")
    }

    @Test
    fun `search address stays search`() {
        assertThat(normalizeMarkyAddress("marky://search")).isEqualTo(MARKY_SEARCH)
        assertThat(normalizeMarkyAddress("marky://search/")).isEqualTo(MARKY_SEARCH)
    }

    @Test
    fun `weather address stays weather`() {
        assertThat(normalizeMarkyAddress("marky://weather")).isEqualTo(MARKY_WEATHER)
        assertThat(normalizeMarkyAddress("marky://weather/")).isEqualTo(MARKY_WEATHER)
    }

    @Test
    fun `tasks address stays the day list`() {
        assertThat(normalizeMarkyAddress("marky://tasks")).isEqualTo(MARKY_TASKS)
        assertThat(normalizeMarkyAddress("marky://tasks/")).isEqualTo(MARKY_TASKS)
    }

    @Test
    fun `a calendar date stays the day`() {
        assertThat(normalizeMarkyAddress("marky://tasks/2026-12-09")).isEqualTo("$MARKY_TASKS/2026-12-09")
        assertThat(normalizeMarkyAddress("marky://tasks/2024-02-29")).isEqualTo("$MARKY_TASKS/2024-02-29")
    }

    @Test
    fun `a task id stays with its date`() {
        assertThat(normalizeMarkyAddress("marky://tasks/2026-12-09/buy-milk"))
            .isEqualTo("$MARKY_TASKS/2026-12-09/buy-milk")
    }

    @Test
    fun `an empty task id becomes the day`() {
        assertThat(normalizeMarkyAddress("marky://tasks/2026-12-09/"))
            .isEqualTo("$MARKY_TASKS/2026-12-09")
    }

    @Test
    fun `a date that is not a calendar day becomes the day list`() {
        listOf(
            "marky://tasks/2026-13-40",
            "marky://tasks/2026-13-40/buy-milk",
            "marky://tasks/2026-02-29",
            "marky://tasks/2026-04-31",
            "marky://tasks/2026-12-9",
            "marky://tasks/0000-01-01",
        ).forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_TASKS)
        }
    }

    @Test
    fun `query and fragment are discarded`() {
        mapOf(
            "marky://notes/gone?x=1" to "$MARKY_NOTES/gone",
            "marky://search#top" to MARKY_SEARCH,
            "marky://tasks/2026-12-09/buy-milk?done=1#top" to "$MARKY_TASKS/2026-12-09/buy-milk",
            "marky://weather?q=1#now" to MARKY_WEATHER,
            "marky://notes?x=/tasks/2026-12-09" to MARKY_NOTES,
        ).forEach { (raw, address) ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to address)
        }
    }

    @Test
    fun `an unknown host becomes the notes list`() {
        listOf("marky://other", "marky://example.com/notes", "marky://Notes", "marky://Weather").forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_NOTES)
        }
    }

    @Test
    fun `the scheme is case insensitive`() {
        assertThat(normalizeMarkyAddress("MARKY://weather")).isEqualTo(MARKY_WEATHER)
    }

    @Test
    fun `a foreign scheme becomes the notes list`() {
        listOf("https://notes", "marky:notes", "://notes", "").forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_NOTES)
        }
    }

    @Test
    fun `extra path segments become the notes list`() {
        listOf(
            "marky://notes/gone/",
            "marky://notes/gone/extra",
            "marky://search/extra",
            "marky://weather/now",
            "marky://tasks/2026-12-09/buy-milk/extra",
        ).forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_NOTES)
        }
    }

    @Test
    fun `a port or userinfo becomes the notes list`() {
        listOf("marky://notes:443", "marky://user@notes", "marky:///notes").forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_NOTES)
        }
    }

    @Test
    fun `surrounding whitespace is ignored`() {
        assertThat(normalizeMarkyAddress("  marky://weather\n")).isEqualTo(MARKY_WEATHER)
    }

    @Test
    fun `a percent-encoded note id is decoded`() {
        assertThat(normalizeMarkyAddress("marky://notes/buy%2Dmilk")).isEqualTo("$MARKY_NOTES/buy-milk")
    }

    @Test
    fun `a slash inside an id stays one segment`() {
        assertThat(normalizeMarkyAddress("marky://notes/%2F")).isEqualTo("$MARKY_NOTES/%2F")
    }

    @Test
    fun `a space in an id is encoded`() {
        assertThat(normalizeMarkyAddress("marky://notes/a%20b")).isEqualTo("$MARKY_NOTES/a%20b")
    }

    @Test
    fun `plus in an id is not a space`() {
        assertThat(normalizeMarkyAddress("marky://notes/a+b")).isEqualTo("$MARKY_NOTES/a%2Bb")
    }

    @Test
    fun `an emoji id is preserved as one segment`() {
        assertThat(normalizeMarkyAddress("marky://notes/😀")).isEqualTo("$MARKY_NOTES/%F0%9F%98%80")
    }

    @Test
    fun `a non latin id is preserved as one segment`() {
        assertThat(normalizeMarkyAddress("marky://notes/заметка"))
            .isEqualTo("$MARKY_NOTES/%D0%B7%D0%B0%D0%BC%D0%B5%D1%82%D0%BA%D0%B0")
    }

    @Test
    fun `malformed percent encoding becomes the notes list`() {
        listOf("marky://notes/%", "marky://notes/%ZZ", "marky://notes/%FF").forEach { raw ->
            assertThat(raw to normalizeMarkyAddress(raw)).isEqualTo(raw to MARKY_NOTES)
        }
    }

    @Test
    fun `normalizing twice does not change the address`() {
        listOf(
            "marky://notes/gone?x=1",
            "marky://tasks/2026-13-40/buy-milk",
            "marky://other",
            "marky://notes/a%20b",
        ).forEach { raw ->
            val once = normalizeMarkyAddress(raw)
            assertThat(raw to normalizeMarkyAddress(once)).isEqualTo(raw to once)
        }
    }
}
