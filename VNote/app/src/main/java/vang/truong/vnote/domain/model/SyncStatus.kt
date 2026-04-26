package vang.truong.vnote.domain.model

sealed class SyncStatus {
    data object Idle : SyncStatus()
    data object Syncing : SyncStatus()
    data object Synced : SyncStatus()
    data object Offline : SyncStatus()
    data class Error(val message: String) : SyncStatus()
}
