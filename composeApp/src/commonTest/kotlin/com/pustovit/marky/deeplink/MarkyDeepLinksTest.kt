package com.pustovit.marky.deeplink

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class MarkyDeepLinksTest {
    @Test
    fun `leaf patterns are the addresses from parsing`() {
        assertThat(MarkyDeepLinks.noteList.single().uriPattern).isEqualTo(MARKY_NOTES)
        assertThat(MarkyDeepLinks.note.single().uriPattern).isEqualTo("$MARKY_NOTES/{noteId}")
        assertThat(MarkyDeepLinks.search.single().uriPattern).isEqualTo(MARKY_SEARCH)
        assertThat(MarkyDeepLinks.dayList.single().uriPattern).isEqualTo(MARKY_TASKS)
        assertThat(MarkyDeepLinks.day.single().uriPattern).isEqualTo("$MARKY_TASKS/{date}")
        assertThat(MarkyDeepLinks.task.single().uriPattern).isEqualTo("$MARKY_TASKS/{date}/{taskId}")
        assertThat(MarkyDeepLinks.weather.single().uriPattern).isEqualTo(MARKY_WEATHER)
    }

    @Test
    fun `each normalized address matches exactly one leaf`() {
        listOf(
            "marky://notes",
            "marky://notes/gone",
            "marky://search",
            "marky://tasks",
            "marky://tasks/2026-12-09",
            "marky://tasks/2026-12-09/buy-milk",
            "marky://weather",
            "marky://other",
            "marky://tasks/2026-13-40",
            "marky://tasks/2026-13-40/buy-milk",
        ).forEach { raw ->
            val address = normalizeMarkyAddress(raw)
            val matches = leafPatterns().count { pattern -> pattern.matches(address) }
            assertThat(raw to matches).isEqualTo(raw to 1)
        }
    }

    private fun leafPatterns(): List<Regex> = listOf(
        MarkyDeepLinks.noteList,
        MarkyDeepLinks.note,
        MarkyDeepLinks.search,
        MarkyDeepLinks.dayList,
        MarkyDeepLinks.day,
        MarkyDeepLinks.task,
        MarkyDeepLinks.weather,
    ).map { links ->
        val pattern = checkNotNull(links.single().uriPattern)
        deepLinkRegex(pattern)
    }
}

private fun deepLinkRegex(pattern: String): Regex = buildString {
    append('^')
    var index = 0
    while (index < pattern.length) {
        if (pattern[index] == '{') {
            val end = pattern.indexOf('}', index)
            append("[^/]+")
            index = end + 1
        } else {
            append(Regex.escape(pattern[index].toString()))
            index += 1
        }
    }
    append('$')
}.toRegex()
