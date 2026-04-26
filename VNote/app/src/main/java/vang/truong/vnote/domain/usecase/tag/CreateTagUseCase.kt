package vang.truong.vnote.domain.usecase.tag

import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.TagRepository
import javax.inject.Inject

class CreateTagUseCase @Inject constructor(
    private val repository: TagRepository
) {
    suspend operator fun invoke(name: String): Tag = repository.createTag(name)
}
