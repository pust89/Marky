package com.pustovit.marky.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.pustovit.marky.core.database.note.NoteDao
import com.pustovit.marky.core.database.note.NoteEntity
import com.pustovit.marky.core.database.task.TaskDao
import com.pustovit.marky.core.database.task.TaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(
    entities = [NoteEntity::class, TaskEntity::class],
    version = 2,
    exportSchema = true,
)
@ConstructedBy(MarkyDatabaseConstructor::class)
abstract class MarkyDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    abstract fun taskDao(): TaskDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object MarkyDatabaseConstructor : RoomDatabaseConstructor<MarkyDatabase> {
    override fun initialize(): MarkyDatabase
}

fun createDatabase(builder: RoomDatabase.Builder<MarkyDatabase>): MarkyDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .addMigrations(MIGRATION_1_2)
        .build()
}
