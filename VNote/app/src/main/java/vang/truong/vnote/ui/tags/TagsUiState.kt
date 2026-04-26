package vang.truong.vnote.ui.tags

import vang.truong.vnote.domain.model.Tag

data class TagsUiState(
    val tags: List<Tag> = emptyList(),
    val isRenaming: Tag? = null,
    val renameText: String = ""
)
