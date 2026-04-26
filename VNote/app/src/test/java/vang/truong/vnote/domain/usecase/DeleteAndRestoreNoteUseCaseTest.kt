package vang.truong.vnote.domain.usecase

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import vang.truong.vnote.domain.repository.NoteRepository
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.RestoreNoteUseCase

class DeleteAndRestoreNoteUseCaseTest {

    private val repository = mockk<NoteRepository>(relaxed = true)
    private val deleteUseCase = DeleteNoteUseCase(repository)
    private val restoreUseCase = RestoreNoteUseCase(repository)

    @Test
    fun `DeleteNoteUseCase calls moveToTrash`() = runTest {
        deleteUseCase("note-id")
        coVerify(exactly = 1) { repository.moveToTrash("note-id") }
    }

    @Test
    fun `RestoreNoteUseCase calls restoreFromTrash`() = runTest {
        restoreUseCase("note-id")
        coVerify(exactly = 1) { repository.restoreFromTrash("note-id") }
    }
}
