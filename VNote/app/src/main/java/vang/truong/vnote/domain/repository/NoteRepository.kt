package vang.truong.vnote.domain.repository

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Note

interface NoteRepository {
    fun observeNotes(tagId: String? = null): Flow<List<Note>>
    fun searchNotes(query: String): Flow<List<Note>>
    fun observeTrash(): Flow<List<Note>>
    suspend fun getNoteById(noteId: String): Note?
    suspend fun createNote(note: Note)
    suspend fun updateNote(note: Note)
    suspend fun moveToTrash(noteId: String)
    suspend fun restoreFromTrash(noteId: String)
    suspend fun permanentlyDelete(noteId: String)
    suspend fun purgeExpiredTrash()
    suspend fun emptyTrash()
    suspend fun togglePin(noteId: String)
    suspend fun getAllNotesSnapshot(): List<Note>
    suspend fun upsertAll(notes: List<Note>)
}
