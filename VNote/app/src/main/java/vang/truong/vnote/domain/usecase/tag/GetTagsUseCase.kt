package vang.truong.vnote.domain.usecase.tag

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.TagRepository
import javax.inject.Inject

class GetTagsUseCase @Inject constructor(
    private val repository: TagRepository
) {
    operator fun invoke(): Flow<List<Tag>> = repository.observeAllTags()
}
