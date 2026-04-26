package vang.truong.vnote.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import vang.truong.vnote.data.sync.SyncManager
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag

class SyncMergeTest {

    private fun note(
        id: String,
        modifiedAt: Long,
        title: String = "Title",
        deletedAt: Long? = null
    ) = Note(
        id = id,
        title = title,
        body = "Body",
        createdAt = 1000L,
        modifiedAt = modifiedAt,
        deletedAt = deletedAt,
        isPinned = false,
        tags = emptyList()
    )

    @Test
    fun `merge returns remote note when remote is newer`() {
        val local = listOf(note("a", modifiedAt = 100L, title = "Old"))
        val remote = listOf(note("a", modifiedAt = 200L, title = "New"))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(1, result.size)
        assertEquals("New", result[0].title)
    }

    @Test
    fun `merge keeps local note when local is newer`() {
        val local = listOf(note("a", modifiedAt = 300L, title = "Local"))
        val remote = listOf(note("a", modifiedAt = 100L, title = "Remote"))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(1, result.size)
        assertEquals("Local", result[0].title)
    }

    @Test
    fun `merge keeps local note when timestamps are equal`() {
        val local = listOf(note("a", modifiedAt = 200L, title = "Local"))
        val remote = listOf(note("a", modifiedAt = 200L, title = "Remote"))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(1, result.size)
        assertEquals("Local", result[0].title)
    }

    @Test
    fun `merge adds new remote note not present locally`() {
        val local = listOf(note("a", modifiedAt = 100L))
        val remote = listOf(note("a", modifiedAt = 100L), note("b", modifiedAt = 200L))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(2, result.size)
        val ids = result.map { it.id }.toSet()
        assertEquals(setOf("a", "b"), ids)
    }

    @Test
    fun `merge keeps local-only note not on remote`() {
        val local = listOf(note("a", modifiedAt = 100L), note("c", modifiedAt = 50L))
        val remote = listOf(note("a", modifiedAt = 100L))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(2, result.size)
        val ids = result.map { it.id }.toSet()
        assertEquals(setOf("a", "c"), ids)
    }

    @Test
    fun `merge with empty local returns all remote notes`() {
        val remote = listOf(note("x", modifiedAt = 500L), note("y", modifiedAt = 600L))
        val result = SyncManager.mergeNotes(emptyList(), remote)
        assertEquals(2, result.size)
    }

    @Test
    fun `merge with empty remote returns all local notes`() {
        val local = listOf(note("x", modifiedAt = 500L))
        val result = SyncManager.mergeNotes(local, emptyList())
        assertEquals(1, result.size)
        assertEquals("x", result[0].id)
    }

    @Test
    fun `merge preserves deletedAt from winning note`() {
        val local = listOf(note("a", modifiedAt = 100L, deletedAt = 9999L))
        val remote = listOf(note("a", modifiedAt = 200L, deletedAt = null))
        val result = SyncManager.mergeNotes(local, remote)
        assertEquals(null, result[0].deletedAt) // remote wins
    }

    @Test
    fun `merge preserves tags from winning note`() {
        val tag = Tag("t1", "Work")
        val localNote = Note("a", "T", "B", 100L, 100L, null, false, listOf(tag))
        val remoteNote = Note("a", "T", "B", 100L, 200L, null, false, emptyList())
        val result = SyncManager.mergeNotes(listOf(localNote), listOf(remoteNote))
        assertEquals(emptyList<Tag>(), result[0].tags) // remote wins, no tags
    }
}
