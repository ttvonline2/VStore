package vang.truong.vnote.ui

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.usecase.note.EmptyTrashUseCase
import vang.truong.vnote.domain.usecase.note.GetTrashUseCase
import vang.truong.vnote.domain.usecase.note.PermanentlyDeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.RestoreNoteUseCase
import vang.truong.vnote.ui.trash.TrashViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class TrashViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val now = System.currentTimeMillis()
    private val twoDaysAgoMillis = now - (2 * 24 * 60 * 60 * 1000L)

    private val trashedNote = Note(
        id = "t1", title = "Deleted", body = "body",
        createdAt = 0L, modifiedAt = 0L, deletedAt = twoDaysAgoMillis,
        isPinned = false, tags = emptyList()
    )

    private val trashFlow = flowOf<List<Note>>(listOf(trashedNote))
    private val getTrashUseCase = mockk<GetTrashUseCase>().also {
        every { it.invoke() } returns trashFlow
    }
    private val restoreNoteUseCase = mockk<RestoreNoteUseCase>(relaxed = true)
    private val permanentlyDeleteNoteUseCase = mockk<PermanentlyDeleteNoteUseCase>(relaxed = true)
    private val emptyTrashUseCase = mockk<EmptyTrashUseCase>(relaxed = true)

    private lateinit var viewModel: TrashViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TrashViewModel(
            getTrashUseCase, restoreNoteUseCase, permanentlyDeleteNoteUseCase, emptyTrashUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `trash items are loaded with daysUntilAutoDelete computed`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial
            val state = awaitItem()
            assertEquals(1, state.items.size)
            // Deleted 2 days ago → 1 day left (may be 0 or 1 depending on exact millis)
            assertTrue(state.items[0].daysUntilAutoDelete in 0..1)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onRestoreNote calls restoreNoteUseCase`() = runTest {
        viewModel.onRestoreNote("t1")
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { restoreNoteUseCase("t1") }
    }

    @Test
    fun `onPermanentlyDelete calls permanentlyDeleteNoteUseCase`() = runTest {
        viewModel.onPermanentlyDelete("t1")
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { permanentlyDeleteNoteUseCase("t1") }
    }

    @Test
    fun `onEmptyTrash calls emptyTrashUseCase`() = runTest {
        viewModel.onEmptyTrash()
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { emptyTrashUseCase() }
    }
}
