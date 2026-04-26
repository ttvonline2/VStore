package vang.truong.vnote.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vang.truong.vnote.domain.usecase.note.CreateNoteUseCase
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.GetNoteByIdUseCase
import vang.truong.vnote.domain.usecase.note.UpdateNoteUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase
import javax.inject.Inject

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    createNoteUseCase: CreateNoteUseCase,
    updateNoteUseCase: UpdateNoteUseCase,
    deleteNoteUseCase: DeleteNoteUseCase,
    getNoteByIdUseCase: GetNoteByIdUseCase,
    getTagsUseCase: GetTagsUseCase
) : NoteEditorViewModelBase(
    noteId = savedStateHandle.get<String>("noteId")?.takeIf { it != "new" },
    createNoteUseCase = createNoteUseCase,
    updateNoteUseCase = updateNoteUseCase,
    deleteNoteUseCase = deleteNoteUseCase,
    getNoteByIdUseCase = getNoteByIdUseCase,
    getTagsUseCase = getTagsUseCase
)
