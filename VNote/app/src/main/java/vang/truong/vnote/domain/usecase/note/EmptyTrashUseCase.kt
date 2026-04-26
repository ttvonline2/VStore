package vang.truong.vnote.domain.usecase.note

import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject

class EmptyTrashUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke() = repository.emptyTrash()
}
