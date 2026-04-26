package vang.truong.vnote.domain.usecase.note

import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(noteId: String): Note? = repository.getNoteById(noteId)
}
