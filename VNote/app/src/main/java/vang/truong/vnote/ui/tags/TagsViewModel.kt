package vang.truong.vnote.ui.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.usecase.tag.CreateTagUseCase
import vang.truong.vnote.domain.usecase.tag.DeleteTagUseCase
import vang.truong.vnote.domain.usecase.tag.GetTagsUseCase
import vang.truong.vnote.domain.usecase.tag.RenameTagUseCase
import javax.inject.Inject

@HiltViewModel
class TagsViewModel @Inject constructor(
    getTagsUseCase: GetTagsUseCase,
    private val createTagUseCase: CreateTagUseCase,
    private val deleteTagUseCase: DeleteTagUseCase,
    private val renameTagUseCase: RenameTagUseCase
) : ViewModel() {

    private val _renaming = MutableStateFlow<Tag?>(null)
    private val _renameText = MutableStateFlow("")

    val uiState = combine(
        getTagsUseCase(),
        _renaming,
        _renameText
    ) { tags, renaming, renameText ->
        TagsUiState(tags = tags, isRenaming = renaming, renameText = renameText)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TagsUiState()
    )

    fun onCreateTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch { createTagUseCase(trimmed) }
    }

    fun onStartRename(tag: Tag) {
        _renaming.value = tag
        _renameText.value = tag.name
    }

    fun onRenameTextChange(text: String) {
        _renameText.value = text
    }

    fun onConfirmRename() {
        val tag = _renaming.value ?: return
        val newName = _renameText.value.trim()
        if (newName.isNotBlank() && newName != tag.name) {
            viewModelScope.launch { renameTagUseCase(tag.id, newName) }
        }
        _renaming.value = null
        _renameText.value = ""
    }

    fun onCancelRename() {
        _renaming.value = null
        _renameText.value = ""
    }

    fun onDeleteTag(tagId: String) {
        viewModelScope.launch { deleteTagUseCase(tagId) }
    }
}
