package com.pustovit.marky.core.database.note

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class NoteDao {
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAtEpochMillis DESC")
    abstract fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    abstract suspend fun getById(id: String): NoteEntity?

    @Upsert
    abstract suspend fun upsert(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    abstract suspend fun deleteById(id: String)

    @Query(
        """
        SELECT * FROM notes
        WHERE title LIKE '%' || :pattern || '%' ESCAPE '\'
           OR text LIKE '%' || :pattern || '%' ESCAPE '\'
        ORDER BY
            CASE
                WHEN title LIKE '%' || :pattern || '%' ESCAPE '\' THEN 0
                ELSE 1
            END,
            updatedAtEpochMillis DESC
        """,
    )
    protected abstract fun observeSearchByPattern(pattern: String): Flow<List<NoteEntity>>

    fun observeSearch(query: String): Flow<List<NoteEntity>> {
        return observeSearchByPattern(toSqlContainsPattern(query))
    }
}
