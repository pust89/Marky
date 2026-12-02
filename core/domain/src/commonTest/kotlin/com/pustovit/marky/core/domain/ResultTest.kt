package com.pustovit.marky.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class ResultTest {

    @Test
    fun `map on success applies the transform`() {
        val result = Result.Success("note").map { it.length }

        assertEquals(Result.Success(4), result)
    }

    @Test
    fun `map keeps the success value exactly`() {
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
                Result.Success(value),
                Result.Success(value).map { it },
                "value=$value",
            )
        }
    }

    @Test
    fun `map receives a null success value`() {
        val result: Result<String?, TestError> = Result.Success(null)

        assertEquals(Result.Success(true), result.map { it == null })
    }

    @Test
    fun `map on error does not transform`() {
        var called = false

        val result = Result.Error(TestError.Broken).map {
            called = true
            "transformed"
        }

        assertEquals(false, called)
        assertEquals(Result.Error(TestError.Broken), result)
    }

    @Test
    fun `onSuccess runs for success and returns the same result`() {
        val result = Result.Success("note")
        var seen: String? = null

        val returned = result.onSuccess { seen = it }

        assertEquals("note", seen)
        assertSame(result, returned)
    }

    @Test
    fun `onSuccess receives a null success value`() {
        var seen: String? = "sentinel"

        Result.Success<String?>(null).onSuccess { seen = it }

        assertEquals(null, seen)
    }

    @Test
    fun `onSuccess does not run for an error`() {
        var called = false

        val result = Result.Error(TestError.Broken).onSuccess { called = true }

        assertEquals(false, called)
        assertEquals(Result.Error(TestError.Broken), result)
    }

    @Test
    fun `onFailure does not run for a success`() {
        var called = false

        val result = Result.Success("note").onFailure { called = true }

        assertEquals(false, called)
        assertEquals(Result.Success("note"), result)
    }

    @Test
    fun `every local error is preserved through map and onFailure`() {
        DataError.Local.entries.forEach { error ->
            var received: DataError.Local? = null
            val original = Result.Error(error)

            val mapped = original
                .map { "unused" }
                .onFailure { received = it }

            assertEquals(Result.Error(error), mapped, "error=$error")
            assertEquals(error, received, "error=$error")
        }
    }

    @Test
    fun `asEmptyResult drops the success payload`() {
        assertEquals(Result.Success(Unit), Result.Success("secret").asEmptyResult())
    }

    @Test
    fun `asEmptyResult keeps the error`() {
        val original = Result.Error(DataError.Local.NOT_FOUND)

        val empty = original.asEmptyResult()

        assertEquals(Result.Error(DataError.Local.NOT_FOUND), empty)
    }
}

private enum class TestError : Error {
    Broken,
}
