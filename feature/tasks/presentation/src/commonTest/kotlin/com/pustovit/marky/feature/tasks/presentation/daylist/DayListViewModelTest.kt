package com.pustovit.marky.feature.tasks.presentation.daylist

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
class DayListViewModelTest {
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
    fun `days are grouped with a done counter and empty dates stay out`() = runTest {
        val repository = FakeTaskRepository(
            days = listOf(
                DaySummary("2026-12-01", doneCount = 4, totalCount = 4),
                DaySummary("2026-12-10", doneCount = 1, totalCount = 1),
                DaySummary("2026-12-08", doneCount = 3, totalCount = 5),
                DaySummary("2026-12-07", doneCount = 2, totalCount = 4),
                DaySummary("2026-12-09", doneCount = 0, totalCount = 2),
            ),
        )
        val viewModel = DayListViewModel(repository, LocalDates { today })

        viewModel.state.test {
            val state = awaitItem()
            assertThat(state.todayRows.map { it.date }).isEqualTo(listOf("2026-12-08"))
            assertThat(state.todayRows.single().doneCount).isEqualTo(3)
            assertThat(state.todayRows.single().totalCount).isEqualTo(5)
            assertThat(state.todayRows.single().label).isEqualTo(DayLabel.Today)
            assertThat(state.upcoming.map { it.date }).isEqualTo(listOf("2026-12-09", "2026-12-10"))
            assertThat(state.upcoming.map { it.label }).isEqualTo(
                listOf(DayLabel.Tomorrow, DayLabel.NamedWeekday(com.pustovit.marky.feature.tasks.domain.Weekday.Thursday)),
            )
            assertThat(state.earlier.map { it.date }).isEqualTo(listOf("2026-12-07", "2026-12-01"))
            assertThat(state.earlier.first().label).isEqualTo(DayLabel.Yesterday)
        }
    }

    @Test
    fun `picking today or a later date opens that day and a past date does not`() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = DayListViewModel(repository, LocalDates { today })

        viewModel.events.test {
            viewModel.onAction(DayListAction.DatePicked(today.plusDays(-1)))
            expectNoEvents()
            viewModel.onAction(DayListAction.DatePicked(CalendarDay(2026, 12, 20)))
            assertThat(awaitItem()).isEqualTo(DayListEvent.OpenDay("2026-12-20"))
            viewModel.onAction(DayListAction.DatePicked(CalendarDay(2026, 12, 20)))
            assertThat(awaitItem()).isEqualTo(DayListEvent.OpenDay("2026-12-20"))
            assertThat(repository.upserts).isEmpty()
        }
    }
}

private class FakeTaskRepository(
    days: List<DaySummary> = emptyList(),
) : TaskRepository {
    val upserts = mutableListOf<Task>()
    private val daysFlow = MutableStateFlow<Result<List<DaySummary>, DataError.Local>>(Result.Success(days))

    override fun observeDays(): Flow<Result<List<DaySummary>, DataError.Local>> = daysFlow

    override fun observeTasks(date: String): Flow<Result<List<Task>, DataError.Local>> {
        return MutableStateFlow(Result.Success(emptyList()))
    }

    override suspend fun getTask(id: String): Result<Task?, DataError.Local> = Result.Success(null)

    override suspend fun upsert(task: Task): EmptyResult<DataError.Local> {
        upserts += task
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): EmptyResult<DataError.Local> = Result.Success(Unit)
}
