package vang.truong.vnote.ui.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vang.truong.vnote.domain.usecase.note.EmptyTrashUseCase
import vang.truong.vnote.domain.usecase.note.GetTrashUseCase
import vang.truong.vnote.domain.usecase.note.PermanentlyDeleteNoteUseCase
import vang.truong.vnote.domain.usecase.note.RestoreNoteUseCase
import javax.inject.Inject

@HiltViewModel
class TrashViewModel @Inject constructor(
    getTrashUseCase: GetTrashUseCase,
    private val restoreNoteUseCase: RestoreNoteUseCase,
    private val permanentlyDeleteNoteUseCase: PermanentlyDeleteNoteUseCase,
    private val emptyTrashUseCase: EmptyTrashUseCase
) : ViewModel() {

    val uiState = getTrashUseCase()
        .map { notes ->
            val now = System.currentTimeMillis()
            val items = notes.map { note ->
                val elapsed = now - (note.deletedAt ?: now)
                val remaining = THREE_DAYS_MILLIS - elapsed
                val daysLeft = (remaining / DAY_MILLIS).toInt().coerceAtLeast(0)
                TrashNoteItem(note = note, daysUntilAutoDelete = daysLeft)
            }
            TrashUiState(items = items)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrashUiState()
        )

    fun onRestoreNote(noteId: String) {
        viewModelScope.launch { restoreNoteUseCase(noteId) }
    }

    fun onPermanentlyDelete(noteId: String) {
        viewModelScope.launch { permanentlyDeleteNoteUseCase(noteId) }
    }

    fun onEmptyTrash() {
        viewModelScope.launch { emptyTrashUseCase() }
    }

    companion object {
        private const val DAY_MILLIS = 24 * 60 * 60 * 1000L
        private const val THREE_DAYS_MILLIS = 3 * DAY_MILLIS
    }
}
