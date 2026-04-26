package vang.truong.vnote.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import vang.truong.vnote.data.local.dao.TagDao
import vang.truong.vnote.data.local.entity.TagEntity
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.TagRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TagRepositoryImpl @Inject constructor(
    private val tagDao: TagDao
) : TagRepository {

    override fun observeAllTags(): Flow<List<Tag>> =
        tagDao.observeAllTags().map { list -> list.map { Tag(it.id, it.name) } }

    override suspend fun createTag(name: String): Tag {
        val tag = Tag(id = UUID.randomUUID().toString(), name = name.trim())
        tagDao.insertTag(TagEntity(tag.id, tag.name))
        return tag
    }

    override suspend fun renameTag(tagId: String, newName: String) =
        tagDao.renameTag(tagId, newName.trim())

    override suspend fun deleteTag(tagId: String) =
        tagDao.deleteTagById(tagId)
}
