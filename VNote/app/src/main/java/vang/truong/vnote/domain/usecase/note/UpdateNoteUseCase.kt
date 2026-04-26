package vang.truong.vnote.domain.usecase.note

import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class UpdateNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        repository.updateNote(note.copy(modifiedAt = System.currentTimeMillis()))
    }
}
