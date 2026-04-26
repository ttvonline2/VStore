package vang.truong.vnote.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.data.local.entity.NoteEntity
import vang.truong.vnote.data.local.entity.NoteTagCrossRef
import vang.truong.vnote.data.local.model.NoteWithTags

@Dao
interface NoteDao {

    @Transaction
    @Query("SELECT * FROM note WHERE deleted_at IS NULL ORDER BY is_pinned DESC, modified_at DESC")
    fun observeActiveNotesWithTags(): Flow<List<NoteWithTags>>

    @Transaction
    @Query("""
        SELECT DISTINCT n.* FROM note n
        INNER JOIN note_tag_cross_ref r ON n.id = r.note_id
        WHERE n.deleted_at IS NULL AND r.tag_id = :tagId
        ORDER BY n.is_pinned DESC, n.modified_at DESC
    """)
    fun observeActiveNotesByTagWithTags(tagId: String): Flow<List<NoteWithTags>>

    @Transaction
    @Query("""
        SELECT * FROM note
        WHERE deleted_at IS NULL
        AND (title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%')
        ORDER BY is_pinned DESC, modified_at DESC
    """)
    fun searchActiveNotesWithTags(query: String): Flow<List<NoteWithTags>>

    @Transaction
    @Query("SELECT * FROM note WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC")
    fun observeTrashNotesWithTags(): Flow<List<NoteWithTags>>

    @Transaction
    @Query("SELECT * FROM note WHERE id = :noteId")
    suspend fun getNoteWithTagsById(noteId: String): NoteWithTags?

    @Transaction
    @Query("SELECT * FROM note")
    suspend fun getAllNotesWithTagsOnce(): List<NoteWithTags>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("UPDATE note SET deleted_at = :timestamp WHERE id = :noteId")
    suspend fun softDeleteNote(noteId: String, timestamp: Long)

    @Query("UPDATE note SET deleted_at = NULL WHERE id = :noteId")
    suspend fun restoreNote(noteId: String)

    @Query("DELETE FROM note WHERE id = :noteId")
    suspend fun deleteNoteById(noteId: String)

    @Query("DELETE FROM note WHERE deleted_at IS NOT NULL")
    suspend fun emptyTrash()

    @Query("DELETE FROM note WHERE deleted_at IS NOT NULL AND deleted_at < :cutoffMillis")
    suspend fun purgeExpiredTrash(cutoffMillis: Long)

    @Query("UPDATE note SET is_pinned = (1 - is_pinned) WHERE id = :noteId")
    suspend fun togglePin(noteId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteTagCrossRef(crossRef: NoteTagCrossRef)

    @Query("DELETE FROM note_tag_cross_ref WHERE note_id = :noteId")
    suspend fun deleteNoteTagCrossRefsForNote(noteId: String)
}
