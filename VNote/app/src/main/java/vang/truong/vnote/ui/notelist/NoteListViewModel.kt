package vang.truong.vnote.ui.notelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vang.truong.vnote.domain.usecase.note.DeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.GetNotesUseCase
import vang.truong.vnote.domain.usecase.note.PurgeExpiredTrashUseCase
import vang.truong.vnote.domain.usecase.note.SearchNotesUseCase
import vang.truong.vnote.domain.usecase.note.TogglePinUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val getNotesUseCase: GetNotesUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
    private val togglePinUseCase: TogglePinUseCase,
    private val purgeExpiredTrashUseCase: PurgeExpiredTrashUseCase,
    getTagsUseCase: GetTagsUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedTagId = MutableStateFlow<String?>(null)

    val uiState = combine(
        _searchQuery.debounce(300),
        _selectedTagId,
        getTagsUseCase()
    ) { query, tagId, tags ->
        Triple(query, tagId, tags)
    }.flatMapLatest { (query, tagId, tags) ->
        val source = if (query.isNotBlank()) searchNotesUseCase(query) else getNotesUseCase(tagId)
        source.map { notes -> NoteListUiState(notes = notes, tags = tags, selectedTagId = tagId, searchQuery = query) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState()
    )

    init {
        viewModelScope.launch { purgeExpiredTrashUseCase() }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onTagSelected(tagId: String?) {
        _selectedTagId.value = tagId
    }

    fun onDeleteNote(noteId: String) {
        viewModelScope.launch { deleteNoteUseCase(noteId) }
    }

    fun onTogglePin(noteId: String) {
        viewModelScope.launch { togglePinUseCase(noteId) }
    }
}
