package com.pustovit.marky.core.database.note

import kotlin.test.Test
import kotlin.test.assertEquals

class NoteSearchPatternTest {

    @Test
    fun `plain text is unchanged`() {
        listOf(
            "",
            " ",
            "\n",
            "заметка",
            "👍🏽",
            "👨‍👩‍👧‍👦",
            "e\u0301",
            "ß",
        ).forEach { query ->
            assertEquals(query, toSqlContainsPattern(query), "query=$query")
        }
    }

    @Test
    fun `percent underscore and backslash are escaped for LIKE`() {
        assertEquals("100\\%", toSqlContainsPattern("100%"))
        assertEquals("a\\_b", toSqlContainsPattern("a_b"))
        assertEquals("\\\\", toSqlContainsPattern("\\"))
        assertEquals("100\\%\\_a\\\\\\\\b", toSqlContainsPattern("100%_a\\\\b"))
        assertEquals("\\\\\\%", toSqlContainsPattern("\\%"))
    }
}
