package com.pustovit.marky.core.files

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SanitizeFileNameTest {

    @Test
    fun `keeps a usable markdown name`() {
        listOf(
            "Note.md",
            "My Note.md",
            "007.md",
            "my.backup.md",
            "note.MD",
            "%s.md",
            "{0}.md",
        ).forEach { name ->
            assertEquals(name, sanitizeFileName(name), name)
        }
    }

    @Test
    fun `keeps letters outside basic latin and emoji sequences`() {
        listOf(
            "заметка.md",
            "ملاحظة.md",
            "笔记.md",
            "ß.md",
            "e\u0301.md",
            "👍🏽.md",
            "👨‍👩‍👧‍👦.md",
            "a\u200B.md",
        ).forEach { name ->
            assertEquals(name, sanitizeFileName(name), name)
        }
    }

    @Test
    fun `trims surrounding whitespace`() {
        listOf(
            "  Note.md  ",
            "\n\tNote.md\n",
            "\u00A0Note.md\u00A0",
        ).forEach { name ->
            assertEquals("Note.md", sanitizeFileName(name), name)
        }
    }

    @Test
    fun `blank input becomes note`() {
        listOf(
            "",
            " ",
            "\n\t",
            "\u0000",
            "\u202E",
            ":*?\"<>|",
            ".",
            "..",
            "/",
            "\\",
            "...",
            "///",
        ).forEach { name ->
            assertEquals("note", sanitizeFileName(name), name)
        }
    }

    @Test
    fun `uses the last path segment`() {
        mapOf(
            "../secret.md" to "secret.md",
            "C:\\Users\\Note.md" to "Note.md",
            "dir/sub/a.md" to "a.md",
            "a/b\\c.md" to "c.md",
            "foo/../../x.md" to "x.md",
            "dir/" to "note",
            "folder/My Note.md" to "My Note.md",
        ).forEach { (name, expected) ->
            assertEquals(expected, sanitizeFileName(name), name)
        }
    }

    @Test
    fun `removes characters that break a file name`() {
        val raw = "a:b*c?\"d<e>f|g\u0000h\u001Fi\u202Ej.md"
        assertEquals("abcdefghij.md", sanitizeFileName(raw))
    }

    @Test
    fun `replaces reserved device names and keeps ordinary prefixes`() {
        mapOf(
            "CON.md" to "note.md",
            "con.md" to "note.md",
            "Com9.txt" to "note.txt",
            "LPT1" to "note",
            "AUX" to "note",
            "PRN.md" to "note.md",
            "NUL.md" to "note.md",
            "CONFERENCE.md" to "CONFERENCE.md",
            "COM10.md" to "COM10.md",
            "Comic.md" to "Comic.md",
        ).forEach { (name, expected) ->
            assertEquals(expected, sanitizeFileName(name), name)
        }
    }

    @Test
    fun `a leading dot stays a hidden name`() {
        assertEquals(".md", sanitizeFileName(".md"))
        assertEquals(".gitignore", sanitizeFileName(".gitignore"))
    }

    @Test
    fun `drops an unpaired surrogate`() {
        assertEquals("name.md", sanitizeFileName("na\uD800me.md"))
        assertEquals("name.md", sanitizeFileName("na\uDDE6me.md"))
    }

    @Test
    fun `an extension longer than 16 letters stays part of the name`() {
        val extension = "b".repeat(16)
        assertEquals("a.$extension", sanitizeFileName("a.$extension"))

        val tooLong = "b".repeat(17)
        assertEquals("a.$tooLong", sanitizeFileName("a.$tooLong"))
    }

    @Test
    fun `removes trailing dots`() {
        assertEquals("note.md", sanitizeFileName("note.md."))
        assertEquals("note", sanitizeFileName("note..."))
    }

    @Test
    fun `a name of 255 code points stays`() {
        val name = "a".repeat(252) + ".md"
        assertEquals(255, name.codePointCount())
        assertEquals(name, sanitizeFileName(name))
    }

    @Test
    fun `a longer name keeps the extension inside 255 code points`() {
        val shortened = sanitizeFileName("a".repeat(253) + ".md")
        assertEquals("a".repeat(252) + ".md", shortened)
        assertEquals(255, shortened.codePointCount())
    }

    @Test
    fun `emoji under the code point limit is not cut at a surrogate`() {
        val name = "😀".repeat(200) + ".md"
        assertTrue(name.length > 255)
        assertEquals(name, sanitizeFileName(name))
        assertFalse(name.hasUnpairedSurrogate())
    }

    @Test
    fun `shortening drops a joiner left at the cut`() {
        val name = "a".repeat(251) + "\u200D" + "X.md"
        assertEquals("a".repeat(251) + ".md", sanitizeFileName(name))
    }

    @Test
    fun `shortening drops a regional indicator left without its pair`() {
        val indicator = "\uD83C\uDDE6"
        val name = "a".repeat(251) + indicator + "b.md"
        assertEquals("a".repeat(251) + ".md", sanitizeFileName(name))
    }

    @Test
    fun `sanitizing twice is the same as once`() {
        listOf(
            "",
            "../CON.md",
            "a:b*?.md",
            "👨‍👩‍👧‍👦.md",
            "a".repeat(400) + ".md",
            "na\uD800me.md",
            ".md",
            "My Note.md",
        ).forEach { name ->
            val once = sanitizeFileName(name)
            assertEquals(once, sanitizeFileName(once), name)
        }
    }
}

private fun String.codePointCount(): Int {
    var count = 0
    var index = 0
    while (index < length) {
        if (this[index].isHighSurrogate() && index + 1 < length && this[index + 1].isLowSurrogate()) {
            index += 2
        } else {
            index += 1
        }
        count += 1
    }
    return count
}

private fun String.hasUnpairedSurrogate(): Boolean {
    var index = 0
    while (index < length) {
        val current = this[index]
        if (current.isHighSurrogate()) {
            val next = getOrNull(index + 1)
            if (next == null || !next.isLowSurrogate()) return true
            index += 2
            continue
        }
        if (current.isLowSurrogate()) return true
        index += 1
    }
    return false
}
