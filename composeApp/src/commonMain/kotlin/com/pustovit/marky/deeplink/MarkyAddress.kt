package com.pustovit.marky.deeplink

import com.pustovit.marky.feature.tasks.domain.CalendarDay

internal const val MARKY_NOTES = "marky://notes"
internal const val MARKY_SEARCH = "marky://search"
internal const val MARKY_TASKS = "marky://tasks"
internal const val MARKY_WEATHER = "marky://weather"

data class IncomingDeepLink(
    val id: Long,
    val raw: String,
)

internal enum class MarkyTab {
    Notes,
    Tasks,
    Weather,
}

internal fun tabOfMarkyAddress(address: String): MarkyTab = when {
    address == MARKY_WEATHER || address.startsWith("$MARKY_WEATHER/") -> MarkyTab.Weather
    address == MARKY_TASKS || address.startsWith("$MARKY_TASKS/") -> MarkyTab.Tasks
    else -> MarkyTab.Notes
}

/**
 * Reduces an incoming string to one of the seven screen addresses.
 * An empty id drops that id. A date is kept only when [CalendarDay.parseIso] accepts it.
 * Query and fragment are ignored. Anything else, including another host, is the notes list.
 */
internal fun normalizeMarkyAddress(raw: String): String {
    val stripped = raw.trim().substringBefore('#').substringBefore('?')
    val schemeSeparator = stripped.indexOf("://")
    if (schemeSeparator <= 0) return MARKY_NOTES
    val scheme = stripped.substring(0, schemeSeparator)
    if (!scheme.equals("marky", ignoreCase = true)) return MARKY_NOTES
    val remainder = stripped.substring(schemeSeparator + 3)
    if (remainder.isEmpty() || remainder.contains('@')) return MARKY_NOTES
    val slash = remainder.indexOf('/')
    val host = if (slash < 0) remainder else remainder.substring(0, slash)
    val path = if (slash < 0) "" else remainder.substring(slash + 1)
    if (host.isEmpty() || host.contains(':')) return MARKY_NOTES
    val decoded = pathSegments(path) ?: return MARKY_NOTES
    return when (host) {
        "notes" -> notesAddress(decoded)
        "search" -> if (decoded.isEmpty()) MARKY_SEARCH else MARKY_NOTES
        "weather" -> if (decoded.isEmpty()) MARKY_WEATHER else MARKY_NOTES
        "tasks" -> tasksAddress(decoded)
        else -> MARKY_NOTES
    }
}

private fun pathSegments(path: String): List<String>? {
    if (path.isEmpty()) return emptyList()
    return path.split('/').map { segment -> decodeSegment(segment) ?: return null }
}

private fun notesAddress(segments: List<String>): String = when {
    segments.isEmpty() || (segments.size == 1 && segments[0].isEmpty()) -> MARKY_NOTES
    segments.size == 1 -> "$MARKY_NOTES/${encodeSegment(segments[0])}"
    else -> MARKY_NOTES
}

private fun tasksAddress(segments: List<String>): String = when (segments.size) {
    0 -> MARKY_TASKS
    1 -> dayAddress(segments[0])
    2 -> {
        val day = dayAddress(segments[0])
        if (day == MARKY_TASKS || segments[1].isEmpty()) day else "$day/${encodeSegment(segments[1])}"
    }
    else -> MARKY_NOTES
}

private fun dayAddress(date: String): String =
    if (CalendarDay.parseIso(date) == null) MARKY_TASKS else "$MARKY_TASKS/$date"

private fun decodeSegment(segment: String): String? {
    if ('%' !in segment) return segment
    val bytes = ArrayList<Byte>(segment.length)
    var index = 0
    while (index < segment.length) {
        val character = segment[index]
        when {
            character == '%' -> {
                if (index + 2 >= segment.length) return null
                val value = segment.substring(index + 1, index + 3).toIntOrNull(16) ?: return null
                bytes.add(value.toByte())
                index += 3
            }
            character.isHighSurrogate() -> {
                val next = index + 1
                if (next >= segment.length || !segment[next].isLowSurrogate()) return null
                segment.substring(index, next + 1).encodeToByteArray().forEach { bytes.add(it) }
                index += 2
            }
            character.isLowSurrogate() -> return null
            else -> {
                character.toString().encodeToByteArray().forEach { bytes.add(it) }
                index += 1
            }
        }
    }
    val decoded = bytes.toByteArray().decodeToString()
    if (decoded.contains('\uFFFD')) return null
    return decoded
}

private const val HEX = "0123456789ABCDEF"

private fun encodeSegment(value: String): String = buildString {
    for (byte in value.encodeToByteArray()) {
        val bits = byte.toInt() and 0xFF
        val asChar = bits.toChar()
        if (
            asChar in 'A'..'Z' ||
            asChar in 'a'..'z' ||
            asChar in '0'..'9' ||
            asChar == '-' ||
            asChar == '.' ||
            asChar == '_' ||
            asChar == '~'
        ) {
            append(asChar)
        } else {
            append('%')
            append(HEX[bits ushr 4])
            append(HEX[bits and 0x0F])
        }
    }
}
