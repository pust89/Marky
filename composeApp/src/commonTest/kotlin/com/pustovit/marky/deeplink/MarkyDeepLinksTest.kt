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
        validMarkyAddresses().forEach { (raw, address, _) ->
            val matches = leafPatterns().count { pattern -> pattern.matches(address) }
            assertThat(raw to matches).isEqualTo(raw to 1)
        }
    }

    @Test
    fun `a rejected address is not opened as a leaf`() {
        rejectedMarkyAddresses().forEach { raw ->
            assertThat(raw to addressHandledFor(raw)).isEqualTo(raw to null)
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
