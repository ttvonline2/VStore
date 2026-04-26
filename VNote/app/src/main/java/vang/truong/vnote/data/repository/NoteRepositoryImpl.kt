package vang.truong.vnote.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import vang.truong.vnote.data.local.dao.NoteDao
import vang.truong.vnote.data.local.entity.NoteEntity
import vang.truong.vnote.data.local.entity.NoteTagCrossRef
import vang.truong.vnote.data.local.model.NoteWithTags
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun observeNotes(tagId: String?): Flow<List<Note>> =
        if (tagId != null) {
            noteDao.observeActiveNotesByTagWithTags(tagId).map { it.map(NoteWithTags::toDomain) }
        } else {
            noteDao.observeActiveNotesWithTags().map { it.map(NoteWithTags::toDomain) }
        }

    override fun searchNotes(query: String): Flow<List<Note>> =
        noteDao.searchActiveNotesWithTags(query).map { it.map(NoteWithTags::toDomain) }

    override fun observeTrash(): Flow<List<Note>> =
        noteDao.observeTrashNotesWithTags().map { it.map(NoteWithTags::toDomain) }

    override suspend fun getNoteById(noteId: String): Note? =
        noteDao.getNoteWithTagsById(noteId)?.toDomain()

    override suspend fun createNote(note: Note) {
        noteDao.insertNote(note.toEntity())
        note.tags.forEach { noteDao.insertNoteTagCrossRef(NoteTagCrossRef(note.id, it.id)) }
    }

    override suspend fun updateNote(note: Note) {
        noteDao.updateNote(note.toEntity())
        noteDao.deleteNoteTagCrossRefsForNote(note.id)
        note.tags.forEach { noteDao.insertNoteTagCrossRef(NoteTagCrossRef(note.id, it.id)) }
    }

    override suspend fun moveToTrash(noteId: String) =
        noteDao.softDeleteNote(noteId, System.currentTimeMillis())

    override suspend fun restoreFromTrash(noteId: String) = noteDao.restoreNote(noteId)

    override suspend fun permanentlyDelete(noteId: String) = noteDao.deleteNoteById(noteId)

    override suspend fun purgeExpiredTrash() {
        val cutoff = System.currentTimeMillis() - THREE_DAYS_MILLIS
        noteDao.purgeExpiredTrash(cutoff)
    }

    override suspend fun emptyTrash() = noteDao.emptyTrash()

    override suspend fun togglePin(noteId: String) = noteDao.togglePin(noteId)

    override suspend fun getAllNotesSnapshot(): List<Note> =
        noteDao.getAllNotesWithTagsOnce().map(NoteWithTags::toDomain)

    override suspend fun upsertAll(notes: List<Note>) {
        notes.forEach { note ->
            noteDao.upsertNote(note.toEntity())
            noteDao.deleteNoteTagCrossRefsForNote(note.id)
            note.tags.forEach { noteDao.insertNoteTagCrossRef(NoteTagCrossRef(note.id, it.id)) }
        }
    }

    companion object {
        private const val THREE_DAYS_MILLIS = 3L * 24 * 60 * 60 * 1000
    }
}

private fun NoteWithTags.toDomain() = Note(
    id = note.id,
    title = note.title,
    body = note.body,
    createdAt = note.createdAt,
    modifiedAt = note.modifiedAt,
    deletedAt = note.deletedAt,
    isPinned = note.isPinned,
    tags = tags.map { Tag(it.id, it.name) }
)

private fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    body = body,
    createdAt = createdAt,
    modifiedAt = modifiedAt,
    deletedAt = deletedAt,
    isPinned = isPinned
)
