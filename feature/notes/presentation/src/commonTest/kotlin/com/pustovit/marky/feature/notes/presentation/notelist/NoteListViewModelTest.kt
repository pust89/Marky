package com.pustovit.marky.feature.notes.presentation.notelist

import assertk.assertThat
import assertk.assertions.isEqualTo
import app.cash.turbine.test
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.feature.notes.domain.note.NoteRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val now = 10 * DAY_MILLIS + 15 * 3_600_000L

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `notes are split into pinned and recent`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = NoteListViewModel(repository, FakeClock(now))

        viewModel.state.test {
            assertThat(awaitItem().isEmpty).isEqualTo(true)
            repository.emit(
                Result.Success(
                    listOf(
                        note("pin", pinned = true, at = now - DAY_MILLIS),
                        note("market", pinned = false, at = now - 2 * 3_600_000L),
                    ),
                ),
            )
            val loaded = awaitItem()
            assertThat(loaded.pinned.map { it.id }).isEqualTo(listOf("pin"))
            assertThat(loaded.pinned.single().editedAt).isEqualTo(EditedAt.Yesterday)
            assertThat(loaded.recent.map { it.id }).isEqualTo(listOf("market"))
            assertThat(loaded.recent.single().editedAt).isEqualTo(EditedAt.HoursAgo(2))
        }
    }

    @Test
    fun `a load failure keeps the notes already shown`() = runTest {
        val repository = FakeNoteRepository(
            Result.Success(listOf(note("market", pinned = false, at = now))),
        )
        val viewModel = NoteListViewModel(repository, FakeClock(now))

        viewModel.state.test {
            assertThat(awaitItem().recent.map { it.id }).isEqualTo(listOf("market"))
            repository.emit(Result.Error(DataError.Local.DISK_FULL))
            expectNoEvents()
        }
    }

    @Test
    fun `a later list replaces the previous one`() = runTest {
        val repository = FakeNoteRepository(
            Result.Success(listOf(note("old", pinned = false, at = now))),
        )
        val viewModel = NoteListViewModel(repository, FakeClock(now))
        viewModel.state.test {
            skipItems(1)
            repository.emit(Result.Success(emptyList()))
            assertThat(awaitItem().isEmpty).isEqualTo(true)
        }
    }
}

private class FakeNoteRepository(
    initial: Result<List<Note>, DataError.Local> = Result.Success(emptyList()),
) : NoteRepository {
    private val notes = MutableStateFlow(initial)

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> = notes

    override suspend fun getNote(id: String): Result<Note?, DataError.Local> = Result.Success(null)

    override suspend fun upsert(note: Note): Result<Unit, DataError.Local> = Result.Success(Unit)

    override suspend fun delete(id: String): Result<Unit, DataError.Local> = Result.Success(Unit)

    fun emit(value: Result<List<Note>, DataError.Local>) {
        notes.value = value
    }
}

private class FakeClock(private val millis: Long) : Clock {
    override fun now(): Instant = Instant.fromEpochMilliseconds(millis)
}

private fun note(id: String, pinned: Boolean, at: Long): Note {
    return Note(
        id = id,
        title = id,
        text = "Text",
        pinned = pinned,
        updatedAtEpochMillis = at,
    )
}
