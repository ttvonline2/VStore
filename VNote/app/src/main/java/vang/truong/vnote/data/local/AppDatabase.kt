package vang.truong.vnote.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import vang.truong.vnote.data.local.dao.NoteDao
import vang.truong.vnote.data.local.dao.TagDao
import vang.truong.vnote.data.local.entity.NoteEntity
import vang.truong.vnote.data.local.entity.NoteTagCrossRef
import vang.truong.vnote.data.local.entity.TagEntity

@Database(
    entities = [NoteEntity::class, TagEntity::class, NoteTagCrossRef::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
}
