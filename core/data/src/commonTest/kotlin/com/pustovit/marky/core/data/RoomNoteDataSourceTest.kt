package com.pustovit.marky.core.data

import com.pustovit.marky.core.data.note.RoomNoteDataSource
import com.pustovit.marky.core.database.NoteDao
import com.pustovit.marky.core.database.NoteEntity
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.Result
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class RoomNoteDataSourceTest {

    @Test
    fun `observeNotes emits stored notes`() = runTest {
        val notes = listOf(note(id = "1", title = "Weekend market", text = "Bring the bag"))
        val source = RoomNoteDataSource(FakeNoteDao(notes.map { it.toEntity() }))

        assertEquals(Result.Success(notes), source.observeNotes().first())
    }

    @Test
    fun `observeNotes maps a database failure to unknown`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = IllegalStateException("disk")))

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.observeNotes().first())
    }

    @Test
    fun `observeNotes rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.observeNotes().first()
        }
    }

    @Test
    fun `getNotes returns an empty list`() = runTest {
        val dao = FakeNoteDao()
        val source = RoomNoteDataSource(dao)

        assertEquals(Result.Success(emptyList()), source.getNotes())
    }

    @Test
    fun `getNotes keeps every stored field`() = runTest {
        val notes = listOf(
            note(id = "", title = "", text = "", pinned = false, updatedAtEpochMillis = 0L),
            note(
                id = "заметка",
                title = "👍🏽",
                text = "e\u0301\n%_\\",
                pinned = true,
                updatedAtEpochMillis = Long.MIN_VALUE,
            ),
            note(
                id = "far",
                title = "Demo",
                text = "Stored with Room.",
                pinned = false,
                updatedAtEpochMillis = Long.MAX_VALUE,
            ),
        )
        val source = RoomNoteDataSource(FakeNoteDao(notes.map { it.toEntity() }))

        assertEquals(Result.Success(notes), source.getNotes())
    }

    @Test
    fun `getNotes returns a list the caller can change`() = runTest {
        val dao = FakeNoteDao(listOf(note(id = "1").toEntity()))
        val source = RoomNoteDataSource(dao)

        val first = (source.getNotes() as Result.Success).data.toMutableList()
        first.clear()

        assertEquals(listOf(note(id = "1")), (source.getNotes() as Result.Success).data)
    }

    @Test
    fun `getNotes maps a database failure to unknown`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = IllegalStateException("disk")))

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.getNotes())
    }

    @Test
    fun `getNotes rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.getNotes()
        }
    }

    @Test
    fun `upsert writes the same fields`() = runTest {
        val dao = FakeNoteDao()
        val source = RoomNoteDataSource(dao)
        val stored = note(
            id = "1",
            title = "Weekend market",
            text = "Bring the canvas bag.",
            pinned = true,
            updatedAtEpochMillis = 1_700_000_000_000L,
        )

        assertEquals(Result.Success(Unit), source.upsert(stored))
        assertEquals(listOf(stored.toEntity()), dao.upserts)
    }

    @Test
    fun `upsert maps a database failure to unknown and writes nothing`() = runTest {
        val dao = FakeNoteDao(error = IllegalStateException("full"))
        val source = RoomNoteDataSource(dao)

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.upsert(note(id = "1")))
        assertTrue(dao.upserts.isEmpty())
    }

    @Test
    fun `observeSearch with a blank query emits no notes`() = runTest {
        val dao = FakeNoteDao(listOf(note(id = "1").toEntity()))
        val source = RoomNoteDataSource(dao)

        assertEquals(Result.Success(emptyList()), source.observeSearch(" \n\t").first())
        assertEquals(emptyList(), dao.searchPatterns)
    }

    @Test
    fun `observeSearch escapes like wildcards and keeps stored order`() = runTest {
        val notes = listOf(
            note(
                id = "1",
                title = "100%",
                text = "a_b",
                pinned = true,
                updatedAtEpochMillis = Long.MIN_VALUE,
            ),
            note(
                id = "2",
                title = "Later",
                text = "👍🏽",
                pinned = false,
                updatedAtEpochMillis = Long.MAX_VALUE,
            ),
        )
        val dao = FakeNoteDao(notes.map { it.toEntity() })
        val source = RoomNoteDataSource(dao)

        assertEquals(Result.Success(notes), source.observeSearch("100%_\\").first())
        assertEquals(listOf("100\\%\\_\\\\"), dao.searchPatterns)
    }

    @Test
    fun `observeSearch maps a database failure to unknown`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = IllegalStateException("disk")))

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.observeSearch("market").first())
    }

    @Test
    fun `observeSearch rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.observeSearch("market").first()
        }
    }

    @Test
    fun `upsert rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.upsert(note(id = "1"))
        }
    }

    @Test
    fun `getNote returns the stored note`() = runTest {
        val stored = note(id = "market", title = "Weekend market", text = "Bring the bag", pinned = true)
        val source = RoomNoteDataSource(FakeNoteDao(listOf(stored.toEntity(), note(id = "other").toEntity())))

        assertEquals(Result.Success(stored), source.getNote("market"))
    }

    @Test
    fun `getNote returns null when the id is missing`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(listOf(note(id = "market").toEntity())))

        assertEquals(Result.Success(null), source.getNote(""))
        assertEquals(Result.Success(null), source.getNote("missing"))
    }

    @Test
    fun `getNote maps a database failure to unknown`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = IllegalStateException("disk")))

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.getNote("market"))
    }

    @Test
    fun `getNote rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.getNote("market")
        }
    }

    @Test
    fun `delete removes the note and leaves the others`() = runTest {
        val dao = FakeNoteDao(listOf(note(id = "market").toEntity(), note(id = "keep").toEntity()))
        val source = RoomNoteDataSource(dao)

        assertEquals(Result.Success(Unit), source.delete("market"))
        assertEquals(Result.Success(note(id = "keep")), source.getNote("keep"))
        assertEquals(Result.Success(null), source.getNote("market"))
    }

    @Test
    fun `delete of a missing id still succeeds`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao())

        assertEquals(Result.Success(Unit), source.delete("missing"))
    }

    @Test
    fun `delete maps a database failure to unknown`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = IllegalStateException("disk")))

        assertEquals(Result.Error(DataError.Local.UNKNOWN), source.delete("market"))
    }

    @Test
    fun `delete rethrows cancellation`() = runTest {
        val source = RoomNoteDataSource(FakeNoteDao(error = CancellationException("cancelled")))

        assertFailsWith<CancellationException> {
            source.delete("market")
        }
    }
}

private fun note(
    id: String,
    title: String = "Title",
    text: String = "Text",
    pinned: Boolean = false,
    updatedAtEpochMillis: Long = 1L,
): Note {
    return Note(
        id = id,
        title = title,
        text = text,
        pinned = pinned,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}

private fun Note.toEntity(): NoteEntity {
    return NoteEntity(
        id = id,
        title = title,
        text = text,
        pinned = pinned,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}

private class FakeNoteDao(
    notes: List<NoteEntity> = emptyList(),
    private val error: Exception? = null,
) : NoteDao() {
    val upserts = mutableListOf<NoteEntity>()
    private var stored = notes

    override fun observeNotes(): Flow<List<NoteEntity>> {
        error?.let { throw it }
        return flowOf(stored)
    }

    override suspend fun getById(id: String): NoteEntity? {
        error?.let { throw it }
        return stored.find { it.id == id }
    }

    override suspend fun upsert(note: NoteEntity) {
        error?.let { throw it }
        upserts += note
        stored = stored.filter { it.id != note.id } + note
    }

    override suspend fun deleteById(id: String) {
        error?.let { throw it }
        stored = stored.filter { it.id != id }
    }

    val searchPatterns = mutableListOf<String>()

    override fun observeSearchByPattern(pattern: String): Flow<List<NoteEntity>> {
        searchPatterns += pattern
        error?.let { throw it }
        return flowOf(stored)
    }
}
