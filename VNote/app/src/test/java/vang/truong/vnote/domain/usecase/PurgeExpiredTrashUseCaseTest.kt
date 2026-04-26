package vang.truong.vnote.domain.usecase

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import vang.truong.vnote.domain.repository.NoteRepository
import vang.truong.vnote.domain.usecase.note.PurgeExpiredTrashUseCase

class PurgeExpiredTrashUseCaseTest {

    private val repository = mockk<NoteRepository>(relaxed = true)
    private val useCase = PurgeExpiredTrashUseCase(repository)

    @Test
    fun `invoke calls repository purgeExpiredTrash`() = runTest {
        useCase()
        coVerify(exactly = 1) { repository.purgeExpiredTrash() }
    }
}
