package com.pustovit.marky.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

class TaskMigrationTest {
    @Test
    fun `a task keeps its fields after migrating the notes schema`() {
        val connection = BundledSQLiteDriver().open(":memory:")
        connection.use { db ->
            db.execSQL(NOTES_TABLE_SQL)
            db.execSQL(
                "INSERT INTO notes (id, title, text, pinned, updatedAtEpochMillis) " +
                    "VALUES ('note-1', 'Weekend market', 'Bring the bag', 1, -1)",
            )
            assertFails {
                db.prepare("SELECT id FROM tasks").use { it.step() }
            }

            MIGRATION_1_2.migrate(db)

            val note = db.prepare(
                "SELECT id, title, text, pinned, updatedAtEpochMillis FROM notes WHERE id = 'note-1'",
            ).use { statement ->
                assertTrue(statement.step())
                StoredNote(
                    id = statement.getText(0),
                    title = statement.getText(1),
                    text = statement.getText(2),
                    pinned = statement.getLong(3),
                    updatedAtEpochMillis = statement.getLong(4),
                )
            }
            assertEquals(
                StoredNote(
                    id = "note-1",
                    title = "Weekend market",
                    text = "Bring the bag",
                    pinned = 1,
                    updatedAtEpochMillis = -1,
                ),
                note,
            )

            db.prepare(
                "INSERT INTO tasks (id, date, text, done, createdAtEpochMillis) VALUES (?, ?, ?, ?, ?)",
            ).use { statement ->
                statement.bindText(1, "task-1")
                statement.bindText(2, "2026-12-08")
                statement.bindText(3, "Buy coffee beans\n👍🏽")
                statement.bindLong(4, 1)
                statement.bindLong(5, 1_700_000_000_000L)
                statement.step()
            }
            val task = db.prepare(
                "SELECT id, date, text, done, createdAtEpochMillis FROM tasks WHERE id = 'task-1'",
            ).use { statement ->
                assertTrue(statement.step())
                StoredTask(
                    id = statement.getText(0),
                    date = statement.getText(1),
                    text = statement.getText(2),
                    done = statement.getLong(3),
                    createdAtEpochMillis = statement.getLong(4),
                )
            }
            assertEquals(
                StoredTask(
                    id = "task-1",
                    date = "2026-12-08",
                    text = "Buy coffee beans\n👍🏽",
                    done = 1,
                    createdAtEpochMillis = 1_700_000_000_000L,
                ),
                task,
            )
        }
    }
}

private const val NOTES_TABLE_SQL =
    "CREATE TABLE IF NOT EXISTS `notes` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, " +
        "`text` TEXT NOT NULL, `pinned` INTEGER NOT NULL, `updatedAtEpochMillis` INTEGER NOT NULL, " +
        "PRIMARY KEY(`id`))"

private data class StoredNote(
    val id: String,
    val title: String,
    val text: String,
    val pinned: Long,
    val updatedAtEpochMillis: Long,
)

private data class StoredTask(
    val id: String,
    val date: String,
    val text: String,
    val done: Long,
    val createdAtEpochMillis: Long,
)

private inline fun <T> SQLiteConnection.use(block: (SQLiteConnection) -> T): T {
    try {
        return block(this)
    } finally {
        close()
    }
}
