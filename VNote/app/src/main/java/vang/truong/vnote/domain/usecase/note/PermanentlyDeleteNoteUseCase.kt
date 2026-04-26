package vang.truong.vnote.domain.usecase.note

import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class PermanentlyDeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(noteId: String) = repository.permanentlyDelete(noteId)
}
