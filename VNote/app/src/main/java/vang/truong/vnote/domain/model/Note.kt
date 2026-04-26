package vang.truong.vnote.domain.model

data class Note(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val modifiedAt: Long,
    val deletedAt: Long?,
    val isPinned: Boolean,
    val tags: List<Tag>
)
