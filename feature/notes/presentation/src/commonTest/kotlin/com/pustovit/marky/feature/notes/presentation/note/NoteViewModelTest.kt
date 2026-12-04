package com.pustovit.marky.feature.notes.presentation.note

import androidx.lifecycle.SavedStateHandle
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotEmpty
import assertk.assertions.isNull
import assertk.assertions.isTrue
import app.cash.turbine.test
import com.pustovit.marky.core.designsystem.component.EditMode
import com.pustovit.marky.core.designsystem.component.FormatAction
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.presentation.ui.UiText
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
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.delete_failed
import marky.feature.notes.presentation.generated.resources.open_failed
import marky.feature.notes.presentation.generated.resources.save_failed

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModelTest {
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
    fun `a new note opens in edit and is not saved until there is text`() = runTest {
        val repository = RecordingNotes()
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "")))

        assertThat(viewModel.state.value.mode).isEqualTo(EditMode.Edit)
        assertThat(viewModel.state.value.ready).isTrue()
        assertThat(viewModel.state.value.isBlank).isTrue()
        assertThat(repository.saved).isEmpty()

        viewModel.onAction(NoteEditorAction.TitleChanged("   "))
        viewModel.onAction(NoteEditorAction.TextChanged("\n", 1, 1))
        assertThat(repository.saved).isEmpty()
    }

    @Test
    fun `typing creates one note and a later edit updates it`() = runTest {
        val repository = RecordingNotes()
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "")), ids = listOf("created"))

        viewModel.onAction(NoteEditorAction.TitleChanged("Weekend market"))
        viewModel.onAction(NoteEditorAction.TextChanged("Bring the 👍🏽", 0, 0))

        assertThat(repository.saved.map { it.id }).isEqualTo(listOf("created", "created"))
        val stored = repository.saved.last()
        assertThat(stored.title).isEqualTo("Weekend market")
        assertThat(stored.text).isEqualTo("Bring the 👍🏽")
        assertThat(stored.pinned).isFalse()
        assertThat(stored.updatedAtEpochMillis).isEqualTo(NOW)
    }

    @Test
    fun `an existing note opens in preview`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Weekend market", "# Plan", pinned = true)
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        assertThat(viewModel.state.value.ready).isTrue()
        assertThat(viewModel.state.value.mode).isEqualTo(EditMode.Preview)
        assertThat(viewModel.state.value.title).isEqualTo("Weekend market")
        assertThat(viewModel.state.value.text).isEqualTo("# Plan")
        assertThat(viewModel.state.value.pinned).isTrue()
        assertThat(viewModel.state.value.blocks).isNotEmpty()
    }

    @Test
    fun `a missing note stays blank and keeps the route id for the next save`() = runTest {
        val repository = RecordingNotes()
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "gone")))

        assertThat(viewModel.state.value.isBlank).isTrue()
        assertThat(viewModel.state.value.ready).isTrue()
        viewModel.onAction(NoteEditorAction.TitleChanged("Again"))
        assertThat(repository.saved.single().id).isEqualTo("gone")
    }

    @Test
    fun `a load failure shows an error and does not invent a note`() = runTest {
        val repository = RecordingNotes(getError = DataError.Local.DISK_FULL)
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        val banner = viewModel.state.value.banner
        assertThat(banner is UiText.Resource).isTrue()
        assertThat((banner as UiText.Resource).id).isEqualTo(Res.string.open_failed)
        assertThat(repository.saved).isEmpty()
    }

    @Test
    fun `a restored draft wins over the stored note`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Stored", "Stored body")
        val handle = SavedStateHandle(
            mapOf(
                "noteId" to "market",
                "draftTitle" to "Draft 👍🏽",
                "draftText" to "Draft body",
                "draftPinned" to true,
                "draftMode" to "Edit",
                "persistedId" to "market",
            ),
        )
        val viewModel = viewModel(repository, handle)

        assertThat(viewModel.state.value.title).isEqualTo("Draft 👍🏽")
        assertThat(viewModel.state.value.text).isEqualTo("Draft body")
        assertThat(viewModel.state.value.mode).isEqualTo(EditMode.Edit)
        assertThat(viewModel.state.value.pinned).isTrue()
        assertThat(repository.saved).isEmpty()
    }

    @Test
    fun `pinning a saved note writes the new flag and pinning again clears it`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Weekend", "Text")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.onAction(NoteEditorAction.PinClicked)
        assertThat(repository.saved.last().pinned).isTrue()
        assertThat(viewModel.state.value.menuOpen).isFalse()
        viewModel.onAction(NoteEditorAction.PinClicked)
        assertThat(repository.saved.last().pinned).isFalse()
    }

    @Test
    fun `pinning a blank new note waits until there is text`() = runTest {
        val repository = RecordingNotes()
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "")), ids = listOf("created"))

        viewModel.onAction(NoteEditorAction.PinClicked)
        assertThat(viewModel.state.value.pinned).isTrue()
        assertThat(repository.saved).isEmpty()
        viewModel.onAction(NoteEditorAction.TitleChanged("Later"))
        assertThat(repository.saved.single().pinned).isTrue()
        assertThat(repository.saved.single().id).isEqualTo("created")
    }

    @Test
    fun `clearing an existing note saves the empty text`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Weekend", "Text")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.onAction(NoteEditorAction.TitleChanged(""))
        viewModel.onAction(NoteEditorAction.TextChanged("", 0, 0))

        assertThat(repository.saved.last().title).isEqualTo("")
        assertThat(repository.saved.last().text).isEqualTo("")
        assertThat(repository.deleted).isEmpty()
    }

    @Test
    fun `delete removes a saved note and closes`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Weekend", "Text")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.events.test {
            viewModel.onAction(NoteEditorAction.DeleteConfirmed)
            assertThat(awaitItem()).isEqualTo(NoteEditorEvent.Close)
        }

        assertThat(repository.deleted).isEqualTo(listOf("market"))
    }

    @Test
    fun `delete of a note that was never saved closes without calling the repository`() = runTest {
        val repository = RecordingNotes()
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "")))

        viewModel.events.test {
            viewModel.onAction(NoteEditorAction.DeleteConfirmed)
            assertThat(awaitItem()).isEqualTo(NoteEditorEvent.Close)
        }

        assertThat(repository.deleted).isEmpty()
    }

    @Test
    fun `a failed delete stays on the note`() = runTest {
        val repository = RecordingNotes(deleteError = DataError.Local.UNKNOWN)
        repository.notes["market"] = editorNote("market", "Weekend", "Text")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.events.test {
            viewModel.onAction(NoteEditorAction.DeleteConfirmed)
            expectNoEvents()
        }

        assertThat(viewModel.state.value.confirmDelete).isFalse()
        assertThat((viewModel.state.value.banner as UiText.Resource).id).isEqualTo(Res.string.delete_failed)
    }

    @Test
    fun `a failed save surfaces an error and the next edit retries the same id`() = runTest {
        val repository = RecordingNotes(upsertError = DataError.Local.DISK_FULL)
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "")), ids = listOf("created"))

        viewModel.onAction(NoteEditorAction.TitleChanged("Market"))
        assertThat((viewModel.state.value.banner as UiText.Resource).id).isEqualTo(Res.string.save_failed)
        assertThat(repository.saved).isEmpty()

        repository.upsertError = null
        viewModel.onAction(NoteEditorAction.TitleChanged("Market day"))
        assertThat(viewModel.state.value.banner).isNull()
        assertThat(repository.saved.single().id).isEqualTo("created")
    }

    @Test
    fun `checking a box rewrites the markdown and saves it`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Pack", "- [ ] Cash\n- [x] Bag")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.onAction(NoteEditorAction.CheckToggled(0))

        assertThat(repository.saved.last().text).isEqualTo("- [x] Cash\n- [x] Bag")
    }

    @Test
    fun `bold formats the current selection`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Pack", "Cash")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))
        viewModel.onAction(NoteEditorAction.SelectionChanged(0, 4))

        viewModel.onAction(NoteEditorAction.FormatClicked(FormatAction.Bold))

        assertThat(viewModel.state.value.text).isEqualTo("**Cash**")
    }

    @Test
    fun `switching mode does not write`() = runTest {
        val repository = RecordingNotes()
        repository.notes["market"] = editorNote("market", "Pack", "Cash")
        val viewModel = viewModel(repository, SavedStateHandle(mapOf("noteId" to "market")))

        viewModel.onAction(NoteEditorAction.ModeChanged(EditMode.Edit))

        assertThat(viewModel.state.value.mode).isEqualTo(EditMode.Edit)
        assertThat(repository.saved).isEmpty()
    }
}

private const val NOW = 1_700_000_000_000L

private fun viewModel(
    repository: RecordingNotes,
    handle: SavedStateHandle,
    ids: List<String> = listOf("unused"),
): NoteViewModel {
    return NoteViewModel(
        repository = repository,
        savedStateHandle = handle,
        clock = FixedClock(NOW),
        ids = SequenceIds(ids),
    )
}

private class SequenceIds(values: List<String>) : NoteIds {
    private val pending = ArrayDeque(values)
    override fun next(): String = pending.removeFirst()
}

private class FixedClock(private val millis: Long) : Clock {
    override fun now(): Instant = Instant.fromEpochMilliseconds(millis)
}

private class RecordingNotes(
    var getError: DataError.Local? = null,
    var upsertError: DataError.Local? = null,
    private val deleteError: DataError.Local? = null,
) : NoteRepository {
    val notes = mutableMapOf<String, Note>()
    val saved = mutableListOf<Note>()
    val deleted = mutableListOf<String>()

    override fun observeNotes(): Flow<Result<List<Note>, DataError.Local>> {
        return MutableStateFlow(Result.Success(notes.values.toList()))
    }

    override suspend fun getNote(id: String): Result<Note?, DataError.Local> {
        getError?.let { return Result.Error(it) }
        return Result.Success(notes[id])
    }

    override suspend fun upsert(note: Note): Result<Unit, DataError.Local> {
        upsertError?.let { return Result.Error(it) }
        notes[note.id] = note
        saved += note
        return Result.Success(Unit)
    }

    override suspend fun delete(id: String): Result<Unit, DataError.Local> {
        deleteError?.let { return Result.Error(it) }
        deleted += id
        notes.remove(id)
        return Result.Success(Unit)
    }
}

private fun editorNote(id: String, title: String, text: String, pinned: Boolean = false): Note {
    return Note(id = id, title = title, text = text, pinned = pinned, updatedAtEpochMillis = NOW)
}
