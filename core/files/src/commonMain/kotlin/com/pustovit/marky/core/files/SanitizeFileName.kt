package com.pustovit.marky.core.files

private const val FALLBACK_BASE_NAME = "note"
private const val MAX_FILE_NAME_CODE_POINTS = 255
private const val MAX_EXTENSION_LENGTH = 16
private const val ZERO_WIDTH_JOINER = 0x200D
private const val REGIONAL_INDICATOR_FIRST = 0x1F1E6
private const val REGIONAL_INDICATOR_LAST = 0x1F1FF

private val reservedDeviceNames = setOf(
    "CON",
    "PRN",
    "AUX",
    "NUL",
    "COM1",
    "COM2",
    "COM3",
    "COM4",
    "COM5",
    "COM6",
    "COM7",
    "COM8",
    "COM9",
    "LPT1",
    "LPT2",
    "LPT3",
    "LPT4",
    "LPT5",
    "LPT6",
    "LPT7",
    "LPT8",
    "LPT9",
)

/**
 * Returns a single path segment that can be suggested to the system save dialog.
 *
 * Directory parts are dropped. Characters that are unsafe in a file name are removed. A blank or
 * reserved result becomes `note`. The result is at most 255 code points, and a short
 * ASCII extension is kept when the base name is shortened.
 */
fun sanitizeFileName(fileName: String): String {
    val leaf = fileName.substringAfterLast('/').substringAfterLast('\\')
    val cleaned = StringBuilder(leaf.length)
    var index = 0
    while (index < leaf.length) {
        val current = leaf[index]
        if (current.isHighSurrogate()) {
            val next = leaf.getOrNull(index + 1)
            if (next != null && next.isLowSurrogate()) {
                cleaned.append(current)
                cleaned.append(next)
                index += 2
            } else {
                index += 1
            }
            continue
        }
        if (current.isLowSurrogate() || current.isISOControl() || current.isRejectedInFileName()) {
            index += 1
            continue
        }
        cleaned.append(current)
        index += 1
    }

    val trimmed = cleaned.toString().trim().trimEnd('.')
    if (trimmed.isEmpty() || trimmed == "." || trimmed == "..") return FALLBACK_BASE_NAME

    val dot = trimmed.lastIndexOf('.')
    val rawExtension = if (dot > 0) trimmed.substring(dot + 1) else ""
    val keepExtension = rawExtension.length in 1..MAX_EXTENSION_LENGTH && rawExtension.all { it.isAsciiLetterOrDigit() }
    val base = if (keepExtension) trimmed.substring(0, dot).trim().trimEnd('.') else trimmed
    val extension = if (keepExtension) rawExtension else ""
    val safeBase = if (base.isEmpty() || isReservedDeviceName(base)) FALLBACK_BASE_NAME else base
    val extensionCost = if (extension.isEmpty()) 0 else extension.length + 1
    val shortened = truncateCodePoints(safeBase, MAX_FILE_NAME_CODE_POINTS - extensionCost)
    val finalBase = shortened.ifEmpty { FALLBACK_BASE_NAME }
    return if (extension.isEmpty()) finalBase else "$finalBase.$extension"
}

private fun Char.isRejectedInFileName(): Boolean {
    return this == '\\' ||
        this == '/' ||
        this == ':' ||
        this == '*' ||
        this == '?' ||
        this == '"' ||
        this == '<' ||
        this == '>' ||
        this == '|' ||
        this in '\u202A'..'\u202E' ||
        this in '\u2066'..'\u2069'
}

private fun Char.isAsciiLetterOrDigit(): Boolean {
    return this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}

private fun isReservedDeviceName(base: String): Boolean = base.uppercase() in reservedDeviceNames

private fun truncateCodePoints(value: String, maxCodePoints: Int): String {
    if (maxCodePoints <= 0) return ""
    val codePoints = ArrayList<Int>(value.length)
    var index = 0
    while (index < value.length) {
        val current = value[index]
        val next = value.getOrNull(index + 1)
        if (current.isHighSurrogate() && next != null && next.isLowSurrogate()) {
            codePoints.add(supplementaryCodePoint(current, next))
            index += 2
        } else {
            codePoints.add(current.code)
            index += 1
        }
    }
    if (codePoints.size <= maxCodePoints) return value

    while (codePoints.size > maxCodePoints) {
        codePoints.removeAt(codePoints.lastIndex)
    }
    while (codePoints.lastOrNull() == ZERO_WIDTH_JOINER) {
        codePoints.removeAt(codePoints.lastIndex)
    }
    val trailingIndicators = codePoints.takeLastWhile { it in REGIONAL_INDICATOR_FIRST..REGIONAL_INDICATOR_LAST }.size
    if (trailingIndicators % 2 == 1) {
        codePoints.removeAt(codePoints.lastIndex)
    }
    return buildString {
        codePoints.forEach(::appendCodePoint)
    }
}

private fun supplementaryCodePoint(high: Char, low: Char): Int {
    return 0x10000 + (high.code - 0xD800) * 0x400 + (low.code - 0xDC00)
}

private fun StringBuilder.appendCodePoint(codePoint: Int) {
    if (codePoint <= 0xFFFF) {
        append(codePoint.toChar())
        return
    }
    val adjusted = codePoint - 0x10000
    append((0xD800 + (adjusted shr 10)).toChar())
    append((0xDC00 + (adjusted and 0x3FF)).toChar())
}
