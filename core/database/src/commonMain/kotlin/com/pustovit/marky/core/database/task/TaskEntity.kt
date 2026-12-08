package com.pustovit.marky.core.database.task

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val date: String,
    val text: String,
    val done: Boolean,
    val createdAtEpochMillis: Long,
)
