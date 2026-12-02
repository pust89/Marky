package com.pustovit.marky.core.database

internal fun toSqlContainsPattern(query: String): String {
    return query
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")
}
