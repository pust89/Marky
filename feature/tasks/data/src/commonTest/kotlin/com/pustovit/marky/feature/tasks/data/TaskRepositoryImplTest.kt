package com.pustovit.marky.feature.tasks.data

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.core.domain.task.TaskLocalDataSource
import com.pustovit.marky.feature.tasks.domain.DaySummary
import kotlin.test.Test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest

class TaskRepositoryImplTest {
    @Test
    fun `tasks of a day stay in creation order when one is marked done`() = runTest {
        val source = FakeTaskDataSource(
            task(id = "later", createdAt = 20, done = true),
            task(id = "same-b", createdAt = 10, done = true),
            task(id = "same-a", createdAt = 10, done = false),
            task(id = "other-day", date = "2026-12-09", createdAt = 1),
        )
        val repository = TaskRepositoryImpl(source)

        val tasks = (repository.observeTasks("2026-12-08").first() as Result.Success).data

        assertThat(tasks.map { it.id }).isEqualTo(listOf("same-a", "same-b", "later"))
        assertThat(tasks.map { it.done }).isEqualTo(listOf(false, true, true))
    }

    @Test
    fun `a day counts done tasks over every task that day`() = runTest {
        val repository = TaskRepositoryImpl(
            FakeTaskDataSource(
                task(id = "1", done = true),
                task(id = "2", done = true),
                task(id = "3", done = true),
                task(id = "4", done = false),
                task(id = "5", done = false),
                task(id = "other", date = "2026-12-09", done = true),
            ),
        )

        val days = (repository.observeDays().first() as Result.Success).data

        assertThat(days).isEqualTo(
            listOf(
                DaySummary(date = "2026-12-08", doneCount = 3, totalCount = 5),
                DaySummary(date = "2026-12-09", doneCount = 1, totalCount = 1),
            ),
        )
    }

    @Test
    fun `deleting the last task removes that date and leaves the mark on the others`() = runTest {
        val source = FakeTaskDataSource(
            task(id = "only", date = "2026-12-07", done = true),
            task(id = "kept", date = "2026-12-08", done = false),
        )
        val repository = TaskRepositoryImpl(source)

        assertThat(repository.delete("only")).isEqualTo(Result.Success(Unit))

        val days = (repository.observeDays().first() as Result.Success).data
        assertThat(days.map { it.date }).isEqualTo(listOf("2026-12-08"))
        val kept = (repository.getTask("kept") as Result.Success).data
        assertThat(kept?.done).isEqualTo(false)
        assertThat((repository.getTask("only") as Result.Success).data).isNull()
    }

    @Test
    fun `an upsert keeps the done mark and the text`() = runTest {
        val source = FakeTaskDataSource()
        val repository = TaskRepositoryImpl(source)
        val stored = task(
            id = "beans",
            text = "Buy coffee beans\n👍🏽",
            done = true,
            createdAt = Long.MAX_VALUE,
        )

        assertThat(repository.upsert(stored)).isEqualTo(Result.Success(Unit))

        assertThat((repository.getTask("beans") as Result.Success).data).isEqualTo(stored)
        assertThat((repository.getTask("beans") as Result.Success).data?.done).isEqualTo(true)
    }
}

private fun task(
    id: String,
    date: String = "2026-12-08",
    text: String = id,
    done: Boolean = false,
    createdAt: Long = 1,
): Task {
    return Task(
        id = id,
        date = date,
        text = text,
        done = done,
        createdAtEpochMillis = createdAt,
    )
}

private class FakeTaskDataSource(
    vararg tasks: Task,
) : TaskLocalDataSource {
    private val stored = MutableStateFlow(tasks.toList())

    override fun observeTasks(): Flow<Result<List<Task>, DataError.Local>> {
        return stored.map { Result.Success(it) }
    }

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> {
        return Result.Success(stored.value.find { it.id == id })
    }

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> {
        stored.value = stored.value.filter { it.id != task.id } + task
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> {
        stored.value = stored.value.filter { it.id != id }
        return Result.Success(Unit)
    }
}
