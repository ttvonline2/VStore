package vang.truong.vnote.ui.navigation

object Routes {
    const val NOTE_LIST = "note_list"
    const val NOTE_EDITOR = "note_editor/{noteId}"
    const val TRASH = "trash"
    const val TAGS = "tags"
    const val SETTINGS = "settings"

    fun noteEditor(noteId: String = "new") = "note_editor/$noteId"
}
