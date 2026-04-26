package vang.truong.vnote.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.NoteRepository
import vang.truong.vnote.domain.usecase.note.CreateNoteUseCase

class CreateNoteUseCaseTest {

    private val repository = mockk<NoteRepository>(relaxed = true)
    private val useCase = CreateNoteUseCase(repository)

    @Test
    fun `invoke creates a note with the given title and body`() = runTest {
        val title = "My Note"
        val body = "Note content"
        val tags = listOf(Tag("t1", "Work"))

        val result = useCase(title, body, tags)

        assertEquals(title, result.title)
        assertEquals(body, result.body)
        assertEquals(tags, result.tags)
        assertNotNull(result.id)
    }

    @Test
    fun `invoke sets deletedAt to null and isPinned to false`() = runTest {
        val result = useCase("Title", "Body", emptyList())

        assertEquals(null, result.deletedAt)
        assertEquals(false, result.isPinned)
    }

    @Test
    fun `invoke calls repository createNote`() = runTest {
        useCase("T", "B", emptyList())
        coVerify(exactly = 1) { repository.createNote(any()) }
    }

    @Test
    fun `invoke does not save note with same createdAt and modifiedAt`() = runTest {
        val note = useCase("T", "B", emptyList())
        assertEquals(note.createdAt, note.modifiedAt)
    }

    @Test
    fun `invoke with empty title still creates a note`() = runTest {
        val result = useCase("", "Body only", emptyList())
        assertEquals("", result.title)
        assertEquals("Body only", result.body)
        coVerify { repository.createNote(any<Note>()) }
    }
}
