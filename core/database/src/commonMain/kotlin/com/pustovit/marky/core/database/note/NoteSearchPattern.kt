package com.pustovit.marky.core.database.note

internal fun toSqlContainsPattern(query: String): String {
    return query
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
}
