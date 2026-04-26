package vang.truong.vnote.ui.trash

import vang.truong.vnote.domain.model.Note

data class TrashNoteItem(
    val note: Note,
    val daysUntilAutoDelete: Int
)

data class TrashUiState(
    val items: List<TrashNoteItem> = emptyList()
)
