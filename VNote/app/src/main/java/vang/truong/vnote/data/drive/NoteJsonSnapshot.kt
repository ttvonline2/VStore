package vang.truong.vnote.data.drive

import kotlinx.serialization.Serializable

@Serializable
data class NoteJsonSnapshot(
    val schemaVersion: Int = 1,
    val exportedAt: Long,
    val notes: List<NoteJson>,
    val tags: List<TagJson>
)

@Serializable
data class NoteJson(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val modifiedAt: Long,
    val deletedAt: Long?,
    val isPinned: Boolean,
    val tagIds: List<String>
)

@Serializable
data class TagJson(
    val id: String,
    val name: String
)
