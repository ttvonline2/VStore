package vang.truong.vnote.ui.editor

import vang.truong.vnote.domain.model.Tag

data class NoteEditorUiState(
    val noteId: String? = null,
    val title: String = "",
    val body: String = "",
    val selectedTagIds: Set<String> = emptySet(),
    val allTags: List<Tag> = emptyList(),
    val isNew: Boolean = true,
    val navigateBack: Boolean = false
)
