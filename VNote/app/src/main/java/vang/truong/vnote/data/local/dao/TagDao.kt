package vang.truong.vnote.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.data.local.entity.TagEntity

@Dao
interface TagDao {

    @Query("SELECT * FROM tag ORDER BY name ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tag WHERE id = :id")
    suspend fun getTagById(id: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("UPDATE tag SET name = :newName WHERE id = :tagId")
    suspend fun renameTag(tagId: String, newName: String)

    @Query("DELETE FROM tag WHERE id = :tagId")
    suspend fun deleteTagById(tagId: String)
}
