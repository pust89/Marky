package com.pustovit.marky.feature.notes.presentation.notelist

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import app.cash.turbine.test
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.files.PickedFile
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.domain.NoteRepository
import com.pustovit.marky.feature.notes.presentation.note.NoteIds
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.import_failed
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
        val viewModel = viewModel(repository)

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
        val viewModel = viewModel(repository)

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
        val viewModel = viewModel(repository)
        viewModel.state.test {
            skipItems(1)
            repository.emit(Result.Success(emptyList()))
            assertThat(awaitItem().isEmpty).isEqualTo(true)
        }
    }

    @Test
    fun `import stores the whole file under the file name at the current time`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository, ids = listOf("imported"))
        val text = "  \n# Saturday plan\n\nBring the 👍🏽"

        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("👍🏽.MD", text.encodeToByteArray())))

        assertThat(repository.saved).isEqualTo(
            listOf(
                Note(
                    id = "imported",
                    title = "👍🏽",
                    text = text,
                    pinned = false,
                    updatedAtEpochMillis = now,
                ),
            ),
        )
        assertThat(viewModel.state.value.importError).isNull()
    }

    @Test
    fun `a markdown extension after a directory is not part of the title`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(
            NoteListAction.ImportPicked(PickedFile("notes/sub\\Bread.markdown", "Bake".encodeToByteArray())),
        )

        assertThat(repository.saved.single().title).isEqualTo("Bread")
        assertThat(repository.saved.single().text).isEqualTo("Bake")
    }

    @Test
    fun `an empty file is still saved`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("Bread.md", ByteArray(0))))

        assertThat(repository.saved.single().text).isEqualTo("")
        assertThat(repository.saved.single().title).isEqualTo("Bread")
    }

    @Test
    fun `a file name that is only the extension saves an empty title`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("  .md  ", "Hi".encodeToByteArray())))

        assertThat(repository.saved.single().title).isEqualTo("")
    }

    @Test
    fun `a leading byte order mark is not stored`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(
            NoteListAction.ImportPicked(PickedFile("Hi.md", "\uFEFFHi".encodeToByteArray())),
        )

        assertThat(repository.saved.single().text).isEqualTo("Hi")
    }

    @Test
    fun `bytes that are not utf-8 set the import error and save nothing`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("Broken.md", byteArrayOf(0xFF.toByte()))))

        assertThat(repository.saved).isEmpty()
        assertThat(importErrorId(viewModel)).isEqualTo(Res.string.import_failed)
    }

    @Test
    fun `a failed save sets the import error and leaves the list`() = runTest {
        val repository = FakeNoteRepository(
            Result.Success(listOf(note("market", pinned = false, at = now))),
        )
        repository.upsertError = DataError.Local.DISK_FULL
        val viewModel = viewModel(repository)

        viewModel.state.test {
            assertThat(awaitItem().recent.map { it.id }).isEqualTo(listOf("market"))
            viewModel.onAction(NoteListAction.ImportPicked(PickedFile("Bread.md", "Bake".encodeToByteArray())))
            val failed = awaitItem()
            assertThat(failed.recent.map { it.id }).isEqualTo(listOf("market"))
            assertThat((failed.importError as UiText.Resource).id).isEqualTo(Res.string.import_failed)
            assertThat(repository.saved).isEmpty()
        }
    }

    @Test
    fun `import failed does not save a note`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(NoteListAction.ImportFailed)

        assertThat(repository.saved).isEmpty()
        assertThat(importErrorId(viewModel)).isEqualTo(Res.string.import_failed)
    }

    @Test
    fun `a successful import clears an earlier import error`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.onAction(NoteListAction.ImportFailed)
        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("Bread.md", "Bake".encodeToByteArray())))

        assertThat(viewModel.state.value.importError).isNull()
        assertThat(repository.saved).isEqualTo(
            listOf(
                Note(
                    id = "imported",
                    title = "Bread",
                    text = "Bake",
                    pinned = false,
                    updatedAtEpochMillis = now,
                ),
            ),
        )
    }

    @Test
    fun `a later list keeps the import error`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository)

        viewModel.state.test {
            skipItems(1)
            viewModel.onAction(NoteListAction.ImportFailed)
            skipItems(1)
            repository.emit(Result.Success(listOf(note("market", pinned = false, at = now))))
            val refreshed = awaitItem()
            assertThat(refreshed.recent.map { it.id }).isEqualTo(listOf("market"))
            assertThat((refreshed.importError as UiText.Resource).id).isEqualTo(Res.string.import_failed)
        }
    }

    @Test
    fun `two imports get different ids`() = runTest {
        val repository = FakeNoteRepository()
        val viewModel = viewModel(repository, ids = listOf("first", "second"))

        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("One.md", "A".encodeToByteArray())))
        viewModel.onAction(NoteListAction.ImportPicked(PickedFile("Two.md", "B".encodeToByteArray())))

        assertThat(repository.saved.map { it.id }).isEqualTo(listOf("first", "second"))
    }

    private fun viewModel(
        repository: FakeNoteRepository,
        ids: List<String> = listOf("imported"),
    ): NoteListViewModel {
        return NoteListViewModel(repository, FakeClock(now), SequenceIds(ids))
    }

    private fun importErrorId(viewModel: NoteListViewModel) =
        (viewModel.state.value.importError as UiText.Resource).id
}

private class FakeNoteRepository(
    initial: Result<List<Note>, DataError.Local> = Result.Success(emptyList()),
) : NoteRepository {
    private val notes = MutableStateFlow(initial)
    var upsertError: DataError.Local? = null
    val saved = mutableListOf<Note>()

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> = notes

    override suspend fun getNote(id: String): Result<Note?, DataError.Local> = Result.Success(null)

    override suspend fun upsert(note: Note): Result<Unit, DataError.Local> {
        upsertError?.let { return Result.Error(it) }
        saved += note
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): Result<Unit, DataError.Local> = Result.Success(Unit)

    fun emit(value: Result<List<Note>, DataError.Local>) {
        notes.value = value
    }
}

private class SequenceIds(values: List<String>) : NoteIds {
    private val pending = ArrayDeque(values)
    override fun next(): String = pending.removeFirst()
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
