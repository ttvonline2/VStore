package vang.truong.vnote.domain.usecase.note

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class GetNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(tagId: String? = null): Flow<List<Note>> = repository.observeNotes(tagId)
}
