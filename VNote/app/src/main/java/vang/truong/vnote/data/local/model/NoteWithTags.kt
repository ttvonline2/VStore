package vang.truong.vnote.data.local.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import vang.truong.vnote.data.local.entity.NoteEntity
import vang.truong.vnote.data.local.entity.NoteTagCrossRef
import vang.truong.vnote.data.local.entity.TagEntity

data class NoteWithTags(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "note_id",
            entityColumn = "tag_id"
        )
    )
    val tags: List<TagEntity>
)
