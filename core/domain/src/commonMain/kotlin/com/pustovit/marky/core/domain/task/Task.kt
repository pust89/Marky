package com.pustovit.marky.core.domain.task

data class Task(
    val id: String,
    val date: String,
    val text: String,
    val done: Boolean,
    val createdAtEpochMillis: Long,
)
