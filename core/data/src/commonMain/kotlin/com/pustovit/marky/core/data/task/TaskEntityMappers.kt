package com.pustovit.marky.core.data.task

import com.pustovit.marky.core.database.task.TaskEntity
import com.pustovit.marky.core.domain.task.Task

internal fun TaskEntity.toTask(): Task {
    return Task(
        id = id,
        date = date,
        text = text,
        done = done,
        createdAtEpochMillis = createdAtEpochMillis,
    )
}

internal fun Task.toTaskEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        date = date,
        text = text,
        done = done,
        createdAtEpochMillis = createdAtEpochMillis,
    )
}
