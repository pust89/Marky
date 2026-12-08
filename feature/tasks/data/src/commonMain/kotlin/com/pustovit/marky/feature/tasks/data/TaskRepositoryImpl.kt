package com.pustovit.marky.feature.tasks.data

import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.map
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.core.domain.task.TaskLocalDataSource
import com.pustovit.marky.feature.tasks.domain.DaySummary
import com.pustovit.marky.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val dataSource: TaskLocalDataSource,
) : TaskRepository {
    override fun observeDays(): Flow<Result<List<DaySummary>, DataError.Local>> {
        return dataSource.observeTasks().map { result -> result.map { it.toDaySummaries() } }
    }

    override fun observeTasks(date: String): Flow<Result<List<Task>, DataError.Local>> {
        return dataSource.observeTasks().map { result ->
            result.map { tasks ->
                tasks
                    .filter { it.date == date }
                    .sortedWith(compareBy({ it.createdAtEpochMillis }, { it.id }))
            }
        }
    }

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> = dataSource.getTask(id)

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> = dataSource.upsert(task)

    override suspend fun delete(id: String): EmptyResult<DataError.Local> = dataSource.delete(id)
}

internal fun List<Task>.toDaySummaries(): List<DaySummary> {
    return groupBy { it.date }
        .map { (date, tasks) ->
            DaySummary(
                date = date,
                doneCount = tasks.count { it.done },
                totalCount = tasks.size,
            )
        }
        .filter { it.totalCount > 0 }
        .sortedBy { it.date }
}
