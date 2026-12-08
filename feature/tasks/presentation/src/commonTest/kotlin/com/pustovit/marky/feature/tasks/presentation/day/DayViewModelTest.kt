package com.pustovit.marky.feature.tasks.presentation.day

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.domain.DaySummary
import com.pustovit.marky.feature.tasks.domain.LocalDates
import com.pustovit.marky.feature.tasks.domain.TaskRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val today = CalendarDay(2026, 12, 8)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `tasks stay in creation order when one is marked done`() = runTest {
        val first = task("first", createdAt = 10, done = false)
        val second = task("second", createdAt = 20, done = true)
        val repository = FakeTaskRepository(listOf(first, second))
        val viewModel = viewModel(repository)

        viewModel.state.test {
            assertThat(awaitItem().tasks.map { it.id }).isEqualTo(listOf("first", "second"))
            viewModel.onAction(DayAction.Toggle("first"))
            val saved = repository.upserts.single()
            assertThat(saved.id).isEqualTo("first")
            assertThat(saved.done).isEqualTo(true)
            assertThat(saved.createdAtEpochMillis).isEqualTo(10)
            assertThat(saved.text).isEqualTo(first.text)
            repository.emit(listOf(saved, second))
            val updated = awaitItem()
            assertThat(updated.tasks.map { it.id }).isEqualTo(listOf("first", "second"))
            assertThat(updated.tasks.last().done).isEqualTo(true)
        }
    }

    @Test
    fun `creating a task opens a blank editor and does not save it`() = runTest {
        val repository = FakeTaskRepository(emptyList())
        val viewModel = viewModel(repository)

        viewModel.events.test {
            viewModel.onAction(DayAction.Create)
            assertThat(awaitItem()).isEqualTo(DayEvent.OpenTask(date = "2026-12-08", taskId = ""))
            assertThat(repository.upserts).isEmpty()
        }
    }

    private fun viewModel(repository: TaskRepository): DayViewModel {
        return DayViewModel(
            repository = repository,
            dates = LocalDates { today },
            savedStateHandle = SavedStateHandle(mapOf(DayViewModel.DATE to "2026-12-08")),
        )
    }

    private fun task(id: String, createdAt: Long, done: Boolean): Task {
        return Task(
            id = id,
            date = "2026-12-08",
            text = "$id line\nrest",
            done = done,
            createdAtEpochMillis = createdAt,
        )
    }
}

private class FakeTaskRepository(
    initial: List<Task>,
) : TaskRepository {
    val upserts = mutableListOf<Task>()
    private val tasks = MutableStateFlow<Result<List<Task>, DataError.Local>>(Result.Success(initial))

    fun emit(value: List<Task>) {
        tasks.value = Result.Success(value)
    }

    override fun observeDays(): Flow<Result<List<DaySummary>, DataError.Local>> {
        return MutableStateFlow(Result.Success(emptyList()))
    }

    override fun observeTasks(date: String): Flow<Result<List<Task>, DataError.Local>> = tasks

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> = Result.Success(null)

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> {
        upserts += task
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> = Result.Success(Unit)
}
