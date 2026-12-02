package com.pustovit.marky.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun databaseBuilder(context: Context): RoomDatabase.Builder<MarkyDatabase> {
    val dbFile = context.applicationContext.getDatabasePath(DATABASE_FILE_NAME)
    return Room.databaseBuilder<MarkyDatabase>(
        context = context.applicationContext,
        name = dbFile.absolutePath,
    )
}
