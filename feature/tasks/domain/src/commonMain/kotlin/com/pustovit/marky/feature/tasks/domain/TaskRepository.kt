package com.pustovit.marky.feature.tasks.domain

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import kotlinx.coroutines.flow.Flow

data class DaySummary(
    val date: String,
    val doneCount: Int,
    val totalCount: Int,
)

interface TaskRepository {
    fun observeDays(): Flow<Result<List<DaySummary>, DataError.Local>>

    fun observeTasks(date: String): Flow<Result<List<Task>, DataError.Local>>

    suspend fun getTask(id: String): Result<Task?, DataError.Local>

    suspend fun upsert(task: Task): EmptyResult<DataError.Local>

    suspend fun delete(id: String): EmptyResult<DataError.Local>
}
