package com.pustovit.marky.feature.tasks.presentation.task

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.task.Task
import com.pustovit.marky.feature.tasks.domain.DaySummary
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
class TaskViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `editing a saved task keeps the new text`() = runTest {
        val repository = FakeTaskRepository(
            Task(
                id = "task-1",
                date = "2026-12-08",
                text = "Buy coffee beans",
                done = true,
                createdAtEpochMillis = 10,
            ),
        )
        val viewModel = viewModel(repository, taskId = "task-1")
        viewModel.onAction(TaskAction.TextChanged("Buy milk", 8, 8))
        viewModel.onAction(TaskAction.Save)

        val saved = repository.upserts.single()
        assertThat(saved.text).isEqualTo("Buy milk")
        assertThat(saved.done).isEqualTo(true)
        assertThat(saved.createdAtEpochMillis).isEqualTo(10)
        assertThat(repository.deletes).isEmpty()
    }

    @Test
    fun `a new task with no text is not saved`() = runTest {
        val repository = FakeTaskRepository(null)
        val viewModel = viewModel(repository, taskId = "")
        viewModel.onAction(TaskAction.TextChanged("   ", 3, 3))
        viewModel.onAction(TaskAction.Save)
        assertThat(repository.upserts).isEmpty()
    }

    @Test
    fun `clearing the text of a saved task keeps the task`() = runTest {
        val repository = FakeTaskRepository(
            Task(
                id = "task-1",
                date = "2026-12-08",
                text = "Buy coffee beans",
                done = false,
                createdAtEpochMillis = 10,
            ),
        )
        val viewModel = viewModel(repository, taskId = "task-1")
        viewModel.onAction(TaskAction.TextChanged("", 0, 0))
        viewModel.onAction(TaskAction.Save)

        assertThat(repository.upserts.single().text).isEqualTo("")
        assertThat(repository.deletes).isEmpty()
    }

    @Test
    fun `delete removes the task only after confirmation`() = runTest {
        val repository = FakeTaskRepository(
            Task(
                id = "task-1",
                date = "2026-12-08",
                text = "Buy coffee beans\nDark roast",
                done = false,
                createdAtEpochMillis = 10,
            ),
        )
        val viewModel = viewModel(repository, taskId = "task-1")

        viewModel.state.test {
            assertThat(awaitItem().firstLine).isEqualTo("Buy coffee beans")
            viewModel.onAction(TaskAction.DeleteClicked)
            assertThat(awaitItem().confirmDelete).isTrue()
            assertThat(repository.deletes).isEmpty()
            viewModel.onAction(TaskAction.DeleteDismissed)
            assertThat(awaitItem().confirmDelete).isFalse()
            assertThat(repository.deletes).isEmpty()
            viewModel.onAction(TaskAction.DeleteClicked)
            assertThat(awaitItem().confirmDelete).isTrue()
        }
        viewModel.events.test {
            viewModel.onAction(TaskAction.DeleteConfirmed)
            assertThat(awaitItem()).isEqualTo(TaskEditorEvent.Close)
        }
        assertThat(repository.deletes).isEqualTo(listOf("task-1"))
    }

    private fun viewModel(repository: TaskRepository, taskId: String): TaskViewModel {
        return TaskViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(
                mapOf(
                    TaskViewModel.DATE to "2026-12-08",
                    TaskViewModel.TASK_ID to taskId,
                ),
            ),
            clock = TaskClock { 99 },
            ids = TaskIds { "new-id" },
        )
    }
}

private class FakeTaskRepository(
    private val stored: Task?,
) : TaskRepository {
    val upserts = mutableListOf<Task>()
    val deletes = mutableListOf<String>()

    override fun observeDays(): Flow<Result<List<DaySummary>, DataError.Local>> {
        return MutableStateFlow(Result.Success(emptyList()))
    }

    override fun observeTasks(date: String): Flow<Result<List<Task>, DataError.Local>> {
        return MutableStateFlow(Result.Success(emptyList()))
    }

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> {
        return Result.Success(stored?.takeIf { it.id == id })
    }

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> {
        upserts += task
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> {
        deletes += id
        return Result.Success(Unit)
    }
}
