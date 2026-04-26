package vang.truong.vnote.domain.usecase.note

import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.NoteRepository
import java.util.UUID
import javax.inject.Inject

class CreateNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(title: String, body: String, tags: List<Tag>): Note {
        val now = System.currentTimeMillis()
        val note = Note(
            id = UUID.randomUUID().toString(),
            title = title,
            body = body,
            createdAt = now,
            modifiedAt = now,
            deletedAt = null,
            isPinned = false,
            tags = tags
        )
        repository.createNote(note)
        return note
    }
}
