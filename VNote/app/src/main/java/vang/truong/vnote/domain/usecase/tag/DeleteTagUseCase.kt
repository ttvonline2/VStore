package vang.truong.vnote.domain.usecase.tag

import vang.truong.vnote.domain.repository.TagRepository
import javax.inject.Inject

class DeleteTagUseCase @Inject constructor(
    private val repository: TagRepository
) {
    suspend operator fun invoke(tagId: String) = repository.deleteTag(tagId)
}
