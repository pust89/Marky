package com.pustovit.marky.feature.search.presentation

internal const val SEARCH_SNIPPET_LEADING = 140
private const val SEARCH_SNIPPET_RADIUS = 48
private val whitespace = Regex("\\s+")

internal fun searchSnippet(text: String, query: String): String {
    val normalized = whitespace.replace(text, " ").trim()
    if (normalized.isEmpty() || query.isBlank()) return normalized
    val match = normalized.indexOf(query, ignoreCase = true)
    if (match < 0 || match < SEARCH_SNIPPET_LEADING) return normalized
    val matchEnd = match + query.length
    val start = windowStart(normalized, (match - SEARCH_SNIPPET_RADIUS).coerceAtLeast(0), match)
    val end = windowEnd(
        normalized,
        (matchEnd + SEARCH_SNIPPET_RADIUS).coerceAtMost(normalized.length),
        matchEnd,
    )
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < normalized.length) "…" else ""
    return prefix + normalized.substring(start, end).trim() + suffix
}

private fun windowStart(text: String, raw: Int, match: Int): Int {
    if (raw <= 0) return 0
    val space = text.lastIndexOf(' ', startIndex = raw)
    var start = if (space != -1 && space < match) space + 1 else raw
    if (start > match) start = match
    if (start in 1 until text.length && text[start].isLowSurrogate()) start--
    return start.coerceIn(0, match)
}

private fun windowEnd(text: String, raw: Int, matchEnd: Int): Int {
    if (raw >= text.length) return text.length
    val space = text.indexOf(' ', startIndex = raw)
    var end = if (space >= matchEnd) space else raw
    if (end < matchEnd) end = matchEnd
    if (end in 1 until text.length && text[end].isLowSurrogate()) end++
    return end.coerceIn(matchEnd, text.length)
}
