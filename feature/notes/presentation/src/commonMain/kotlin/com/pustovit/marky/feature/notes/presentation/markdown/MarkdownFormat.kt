package com.pustovit.marky.feature.notes.presentation.markdown

import com.pustovit.marky.core.designsystem.component.FormatAction

data class MarkdownEdit(
    val text: String,
    val selectionStart: Int,
    val selectionEnd: Int,
)

fun applyMarkdownFormat(
    text: String,
    selectionStart: Int,
    selectionEnd: Int,
    action: FormatAction,
): MarkdownEdit {
    val start = selectionStart.coerceIn(0, text.length)
    val end = selectionEnd.coerceIn(0, text.length)
    val from = minOf(start, end)
    val to = maxOf(start, end)
    return when (action) {
        FormatAction.Heading -> prefixLines(text, from, to, "# ") { it.startsWith("#") }
        FormatAction.Bold -> wrap(text, from, to, "**", "**")
        FormatAction.Italic -> wrap(text, from, to, "*", "*")
        FormatAction.List -> prefixLines(text, from, to, "- ") { line ->
            line.startsWith("- ") || line.startsWith("* ") || numberedItem.matches(line)
        }
        FormatAction.Checklist -> prefixChecklist(text, from, to)
        FormatAction.Quote -> prefixLines(text, from, to, "> ") { it.startsWith(">") }
        FormatAction.Code -> wrapCode(text, from, to)
        FormatAction.Link -> wrapLink(text, from, to)
    }
}

fun suggestedMarkdownName(title: String): String {
    val base = title.trim().ifEmpty { "note" }
    return if (base.endsWith(".md", ignoreCase = true)) base else "$base.md"
}

private val numberedItem = Regex("""\d+\. .*""")
private val checklistItem = Regex("""- \[[ xX]].*""")

private fun wrap(text: String, start: Int, end: Int, before: String, after: String): MarkdownEdit {
    val selected = text.substring(start, end)
    val inserted = before + selected + after
    val contentStart = start + before.length
    val contentEnd = contentStart + selected.length
    return MarkdownEdit(
        text = text.replaceRange(start, end, inserted),
        selectionStart = contentStart,
        selectionEnd = if (selected.isEmpty()) contentStart else contentEnd,
    )
}

private fun wrapCode(text: String, start: Int, end: Int): MarkdownEdit {
    val selected = text.substring(start, end)
    val inserted = if (selected.isEmpty()) "```\n\n```" else "```\n$selected\n```"
    val cursor = start + "```\n".length
    return MarkdownEdit(
        text = text.replaceRange(start, end, inserted),
        selectionStart = cursor,
        selectionEnd = if (selected.isEmpty()) cursor else cursor + selected.length,
    )
}

private fun wrapLink(text: String, start: Int, end: Int): MarkdownEdit {
    val selected = text.substring(start, end)
    val inserted = "[$selected](url)"
    val urlStart = start + selected.length + 3
    return MarkdownEdit(
        text = text.replaceRange(start, end, inserted),
        selectionStart = if (selected.isEmpty()) start + 1 else urlStart,
        selectionEnd = if (selected.isEmpty()) start + 1 else urlStart + "url".length,
    )
}

private fun prefixChecklist(text: String, start: Int, end: Int): MarkdownEdit {
    return transformLines(text, start, end) { line ->
        when {
            checklistItem.matches(line) -> line
            line.startsWith("- ") -> "- [ ] " + line.removePrefix("- ")
            line.startsWith("* ") -> "- [ ] " + line.removePrefix("* ")
            else -> "- [ ] $line"
        }
    }
}

private fun prefixLines(
    text: String,
    start: Int,
    end: Int,
    prefix: String,
    already: (String) -> Boolean,
): MarkdownEdit {
    return transformLines(text, start, end) { line ->
        if (already(line)) line else prefix + line
    }
}

private fun transformLines(
    text: String,
    start: Int,
    end: Int,
    transform: (String) -> String,
): MarkdownEdit {
    val lineStart = if (start == 0) {
        0
    } else {
        val newline = text.lastIndexOf('\n', start - 1)
        if (newline == -1) 0 else newline + 1
    }
    val lineEnd = if (end < text.length && text[end] == '\n' && end > start) {
        end
    } else {
        val newline = text.indexOf('\n', end.coerceAtMost(text.length))
        if (newline == -1) text.length else newline
    }
    val regionEnd = lineEnd.coerceAtMost(text.length)
    val lines = text.substring(lineStart, regionEnd).split('\n')
    val rewritten = ArrayList<String>(lines.size)
    var startShift = 0
    var endShift = 0
    var seenCursorLine = false
    lines.forEachIndexed { index, line ->
        val next = transform(line)
        val growth = next.length - line.length
        val lineOffset = lineStart + lines.take(index).sumOf { it.length + 1 }
        rewritten += next
        if (!seenCursorLine && start <= lineOffset + line.length) {
            startShift = growth
            seenCursorLine = true
        }
        if (end >= lineOffset && end <= lineOffset + line.length) {
            endShift += growth
        } else if (end > lineOffset + line.length) {
            endShift += growth
        }
    }
    return MarkdownEdit(
        text = text.replaceRange(lineStart, regionEnd, rewritten.joinToString("\n")),
        selectionStart = (start + startShift).coerceAtLeast(0),
        selectionEnd = (end + endShift).coerceAtLeast(0),
    )
}
