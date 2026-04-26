package vang.truong.vnote.domain.usecase.note

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class SearchNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(query: String): Flow<List<Note>> = repository.searchNotes(query)
}
