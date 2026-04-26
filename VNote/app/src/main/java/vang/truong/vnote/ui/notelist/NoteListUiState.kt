package vang.truong.vnote.ui.notelist

import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.SyncStatus
import vang.truong.vnote.domain.model.Tag

data class NoteListUiState(
    val notes: List<Note> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val selectedTagId: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.Idle
)
