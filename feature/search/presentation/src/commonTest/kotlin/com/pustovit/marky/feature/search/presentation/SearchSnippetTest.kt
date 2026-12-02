package com.pustovit.marky.feature.search.presentation

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.doesNotContain
import assertk.assertions.endsWith
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import assertk.assertions.startsWith
import kotlin.test.Test

class SearchSnippetTest {

    @Test
    fun `a leading match keeps the text from the start`() {
        assertThat(searchSnippet("The riverside\nmarket opens at eight.", "market"))
            .isEqualTo("The riverside market opens at eight.")
    }

    @Test
    fun `a blank query or empty text returns the collapsed text`() {
        assertThat(searchSnippet("a\nb", " \n\t")).isEqualTo("a b")
        assertThat(searchSnippet("", "market")).isEqualTo("")
    }

    @Test
    fun `text without the query is collapsed and kept`() {
        assertThat(searchSnippet("Get there\nbefore.", "market")).isEqualTo("Get there before.")
    }

    @Test
    fun `a match at the last leading index stays uncut`() {
        val text = "a".repeat(SEARCH_SNIPPET_LEADING - 1) + "market"
        assertThat(searchSnippet(text, "market")).isEqualTo(text)
    }

    @Test
    fun `a match just past the leading window is a fragment around the word`() {
        val text = "a".repeat(SEARCH_SNIPPET_LEADING) + "market"
        val snippet = searchSnippet(text, "MaRkEt")
        assertThat(snippet).startsWith("…")
        assertThat(snippet).endsWith("market")
        assertThat(snippet).doesNotContain("a".repeat(SEARCH_SNIPPET_LEADING))
    }

    @Test
    fun `a far emoji match is kept whole and surrogates stay paired`() {
        val text = "👍🏽 ".repeat(80) + "picnic 👨‍👩‍👧‍👦 day " + "👍🏽 ".repeat(40)
        val snippet = searchSnippet(text, "👨‍👩‍👧‍👦")
        assertThat(snippet).contains("👨‍👩‍👧‍👦")
        assertThat(snippet).startsWith("…")
        assertThat(hasDanglingSurrogate(snippet)).isFalse()
    }
}

private fun hasDanglingSurrogate(snippet: String): Boolean {
    val body = snippet.removePrefix("…").removeSuffix("…")
    if (body.isEmpty()) return false
    if (body.first().isLowSurrogate() || body.last().isHighSurrogate()) return true
    return body.zipWithNext().any { (left, right) ->
        left.isHighSurrogate() && !right.isLowSurrogate() || right.isLowSurrogate() && !left.isHighSurrogate()
    }
}
