package vang.truong.vnote.domain.usecase.note

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class GetTrashUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> = repository.observeTrash()
}
