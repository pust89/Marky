package com.pustovit.marky.core.data.task

import com.pustovit.marky.core.data.utill.safeDbCall
import com.pustovit.marky.core.data.utill.safeDbFlow
import com.pustovit.marky.core.database.task.TaskDao
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.core.domain.task.TaskLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTaskDataSource(
    private val dao: TaskDao,
) : TaskLocalDataSource {
    override fun observeTasks(): Flow<Result<List<Task>, DataError.Local>> = safeDbFlow {
        dao.observeTasks().map { tasks -> tasks.map { it.toTask() } }
    }

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> {
        return safeDbCall { Result.Success(dao.getById(id)?.toTask()) }
    }

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> {
        return safeDbCall {
            dao.upsert(task.toTaskEntity())
            Result.Success(Unit)
        }
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> {
        return safeDbCall {
            dao.deleteById(id)
            Result.Success(Unit)
        }
    }
}
