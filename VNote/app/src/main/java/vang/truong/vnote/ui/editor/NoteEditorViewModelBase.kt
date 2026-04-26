package vang.truong.vnote.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vang.truong.vnote.domain.usecase.note.CreateNoteUseCase
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.GetNoteByIdUseCase
import vang.truong.vnote.domain.usecase.note.UpdateNoteUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase

open class NoteEditorViewModelBase(
    protected val noteId: String?,
    private val createNoteUseCase: CreateNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    getTagsUseCase: GetTagsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteEditorUiState(noteId = noteId, isNew = noteId == null))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getTagsUseCase().collect { tags ->
                _uiState.update { it.copy(allTags = tags) }
            }
        }
        if (noteId != null) {
            viewModelScope.launch {
                val note = getNoteByIdUseCase(noteId)
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            title = note.title,
                            body = note.body,
                            selectedTagIds = note.tags.map { t -> t.id }.toSet(),
                            isNew = false
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(title: String) = _uiState.update { it.copy(title = title) }

    fun onBodyChange(body: String) = _uiState.update { it.copy(body = body) }

    fun onTagToggle(tagId: String) {
        _uiState.update { state ->
            val updated = if (tagId in state.selectedTagIds) {
                state.selectedTagIds - tagId
            } else {
                state.selectedTagIds + tagId
            }
            state.copy(selectedTagIds = updated)
        }
    }

    fun onDeleteNote() {
        val id = noteId ?: return
        viewModelScope.launch {
            deleteNoteUseCase(id)
            _uiState.update { it.copy(navigateBack = true) }
        }
    }

    fun saveAndExit() {
        viewModelScope.launch {
            val state = _uiState.value
            val selectedTags = state.allTags.filter { it.id in state.selectedTagIds }

            if (noteId == null) {
                if (state.title.isNotBlank() || state.body.isNotBlank()) {
                    createNoteUseCase(state.title.trim(), state.body, selectedTags)
                }
            } else {
                val original = getNoteByIdUseCase(noteId)
                if (original != null) {
                    updateNoteUseCase(
                        original.copy(
                            title = state.title.trim(),
                            body = state.body,
                            tags = selectedTags
                        )
                    )
                }
            }
            _uiState.update { it.copy(navigateBack = true) }
        }
    }

    fun onNavigateBackHandled() = _uiState.update { it.copy(navigateBack = false) }
}
