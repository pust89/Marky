package com.pustovit.marky.core.presentation.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking

class UiTextTest {

    @Test
    fun `dynamic string is returned verbatim`() = runBlocking {
        listOf(
            "",
            " ",
            "\n",
            "заметка",
            "👍🏽",
            "ß",
            "%s",
            "{0}",
            "\u0000",
            "\u200B",
            "e\u0301",
        ).forEach { value ->
            assertEquals(
                value,
                UiText.DynamicString(value).asStringAsync(),
                "value=$value",
            )
        }
    }
}
