package vang.truong.vnote.ui

import app.cash.turbine.test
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
import vang.truong.vnote.domain.usecase.note.CreateNoteUseCase
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.GetNoteByIdUseCase
import vang.truong.vnote.domain.usecase.note.UpdateNoteUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase
import vang.truong.vnote.ui.editor.NoteEditorViewModelBase

@OptIn(ExperimentalCoroutinesApi::class)
class NoteEditorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val sampleTags = listOf(Tag("t1", "Work"), Tag("t2", "Personal"))
    private val tagsFlow = flowOf<List<Tag>>(sampleTags)
    private val createNoteUseCase = mockk<CreateNoteUseCase>(relaxed = true)
    private val updateNoteUseCase = mockk<UpdateNoteUseCase>(relaxed = true)
    private val deleteNoteUseCase = mockk<DeleteNoteUseCase>(relaxed = true)
    private val getNoteByIdUseCase = mockk<GetNoteByIdUseCase>(relaxed = true)
    private val getTagsUseCase = mockk<GetTagsUseCase>().also {
        every { it.invoke() } returns tagsFlow
    }

    private fun buildViewModel(noteId: String = "new"): NoteEditorViewModelBase {
        val id = noteId.takeIf { it != "new" }
        return NoteEditorViewModelBase(id, createNoteUseCase, updateNoteUseCase,
            deleteNoteUseCase, getNoteByIdUseCase, getTagsUseCase)
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state for new note has empty title and body`() = runTest {
        val vm = buildViewModel()
        val state = vm.uiState.value
        assertEquals("", state.title)
        assertEquals("", state.body)
        assertTrue(state.isNew)
    }

    @Test
    fun `onTitleChange updates title in state`() = runTest {
        val vm = buildViewModel()
        vm.onTitleChange("Hello")
        assertEquals("Hello", vm.uiState.value.title)
    }

    @Test
    fun `onBodyChange updates body in state`() = runTest {
        val vm = buildViewModel()
        vm.onBodyChange("Content")
        assertEquals("Content", vm.uiState.value.body)
    }

    @Test
    fun `onTagToggle adds and removes tags`() = runTest {
        val vm = buildViewModel()
        vm.onTagToggle("t1")
        assertTrue("t1" in vm.uiState.value.selectedTagIds)
        vm.onTagToggle("t1")
        assertFalse("t1" in vm.uiState.value.selectedTagIds)
    }

    @Test
    fun `saveAndExit with empty content does not call createNote`() = runTest {
        val vm = buildViewModel()
        vm.saveAndExit()
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify(exactly = 0) { createNoteUseCase(any(), any(), any()) }
    }

    @Test
    fun `saveAndExit with content calls createNote`() = runTest {
        val vm = buildViewModel()
        vm.onTitleChange("My Title")
        vm.onBodyChange("My Body")
        vm.saveAndExit()
        testDispatcher.scheduler.advanceUntilIdle()
        coVerify(exactly = 1) { createNoteUseCase("My Title", "My Body", any()) }
    }

    @Test
    fun `saveAndExit sets navigateBack to true`() = runTest {
        val vm = buildViewModel()
        vm.onBodyChange("Some content")
        vm.saveAndExit()
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.uiState.value.navigateBack)
    }

    @Test
    fun `allTags are loaded from GetTagsUseCase`() = runTest {
        val vm = buildViewModel()
        vm.uiState.test {
            awaitItem() // initial
            val state = awaitItem() // after tags loaded
            assertEquals(2, state.allTags.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

