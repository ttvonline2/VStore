package vang.truong.vnote.ui

import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import io.mockk.coVerify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.GetNotesUseCase
import vang.truong.vnote.domain.usecase.note.PurgeExpiredTrashUseCase
import vang.truong.vnote.domain.usecase.note.SearchNotesUseCase
import vang.truong.vnote.domain.usecase.note.TogglePinUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase
import vang.truong.vnote.ui.notelist.NoteListViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleNotes = listOf(
        Note("1", "Title 1", "Body 1", 1000L, 2000L, null, false, emptyList()),
        Note("2", "Title 2", "Body 2", 1001L, 2001L, null, true, listOf(Tag("t1", "Work")))
    )

    private val notesFlow = flowOf<List<Note>>(sampleNotes)
    private val emptyNotesFlow = flowOf<List<Note>>(emptyList())
    private val emptyTagsFlow = flowOf<List<Tag>>(emptyList())

    private val getNotesUseCase = mockk<GetNotesUseCase>().also {
        every { it.invoke(any()) } returns notesFlow
    }
    private val searchNotesUseCase = mockk<SearchNotesUseCase>().also {
        every { it.invoke(any()) } returns emptyNotesFlow
    }
    private val deleteNoteUseCase = mockk<DeleteNoteUseCase>(relaxed = true)
    private val togglePinUseCase = mockk<TogglePinUseCase>(relaxed = true)
    private val purgeExpiredTrashUseCase = mockk<PurgeExpiredTrashUseCase>(relaxed = true)
    private val getTagsUseCase = mockk<GetTagsUseCase>().also {
        every { it.invoke() } returns emptyTagsFlow
    }

    private lateinit var viewModel: NoteListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = NoteListViewModel(
            getNotesUseCase, searchNotesUseCase, deleteNoteUseCase,
            togglePinUseCase, purgeExpiredTrashUseCase, getTagsUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has empty notes`() = runTest {
        assertTrue(viewModel.uiState.value.notes.isEmpty())
    }

    @Test
    fun `uiState emits notes after collection`() = runTest {
        viewModel.uiState.test {
            val initial = awaitItem()
            assertTrue(initial.notes.isEmpty())
            val loaded = awaitItem()
            assertEquals(2, loaded.notes.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onSearchQueryChange updates searchQuery in state`() = runTest {
        viewModel.uiState.test {
            awaitItem() // initial
            awaitItem() // loaded
            viewModel.onSearchQueryChange("hello")
            // debounced — advance time
            testDispatcher.scheduler.advanceTimeBy(400)
            val result = awaitItem()
            assertEquals("hello", result.searchQuery)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onDeleteNote calls deleteNoteUseCase`() = runTest {
        viewModel.onDeleteNote("note-1")
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { deleteNoteUseCase("note-1") }
    }

    @Test
    fun `onTogglePin calls togglePinUseCase`() = runTest {
        viewModel.onTogglePin("note-2")
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify { togglePinUseCase("note-2") }
    }
}
