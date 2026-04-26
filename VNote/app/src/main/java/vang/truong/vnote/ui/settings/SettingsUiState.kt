package vang.truong.vnote.ui.settings

import vang.truong.vnote.domain.model.AuthUser
import vang.truong.vnote.domain.model.SyncStatus

data class SettingsUiState(
    val currentUser: AuthUser? = null,
    val isLoading: Boolean = false,
    val syncStatus: SyncStatus = SyncStatus.Idle,
    val error: String? = null,
    val needsAuthorizationIntent: android.app.PendingIntent? = null
)
