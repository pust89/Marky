package com.pustovit.marky.core.database

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal const val TASKS_TABLE_SQL =
    "CREATE TABLE IF NOT EXISTS `tasks` (`id` TEXT NOT NULL, `date` TEXT NOT NULL, " +
        "`text` TEXT NOT NULL, `done` INTEGER NOT NULL, `createdAtEpochMillis` INTEGER NOT NULL, " +
        "PRIMARY KEY(`id`))"

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(TASKS_TABLE_SQL)
    }
}
