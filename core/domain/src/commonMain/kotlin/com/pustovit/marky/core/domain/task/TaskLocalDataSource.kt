package com.pustovit.marky.core.domain.task

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import kotlinx.coroutines.flow.Flow

interface TaskLocalDataSource {
    fun observeTasks(): Flow<Result<List<Task>, DataError.Local>>

    suspend fun getTask(id: String): Result<Task?, DataError.Local>

    suspend fun upsert(task: Task): EmptyResult<DataError.Local>

    suspend fun delete(id: String): EmptyResult<DataError.Local>
}
