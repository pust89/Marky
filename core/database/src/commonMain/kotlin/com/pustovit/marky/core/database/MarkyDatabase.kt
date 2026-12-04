package com.pustovit.marky.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.pustovit.marky.core.database.note.NoteDao
import com.pustovit.marky.core.database.note.NoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
@ConstructedBy(MarkyDatabaseConstructor::class)
abstract class MarkyDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object MarkyDatabaseConstructor : RoomDatabaseConstructor<MarkyDatabase> {
    override fun initialize(): MarkyDatabase
}

fun createDatabase(builder: RoomDatabase.Builder<MarkyDatabase>): MarkyDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
