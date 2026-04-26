package vang.truong.vnote.domain.repository

import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.Tag

interface TagRepository {
    fun observeAllTags(): Flow<List<Tag>>
    suspend fun createTag(name: String): Tag
    suspend fun renameTag(tagId: String, newName: String)
    suspend fun deleteTag(tagId: String)
}
