package vang.truong.vnote.ui.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vang.truong.vnote.data.auth.AuthorizationResolutionRequired
import vang.truong.vnote.data.sync.SyncManager
import vang.truong.vnote.domain.model.SyncStatus
import vang.truong.vnote.domain.repository.AuthRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val syncManager: SyncManager
) : ViewModel() {

    private val _localState = MutableStateFlow(SettingsUiState())

    val uiState = combine(
        _localState,
        authRepository.observeCurrentUser(),
        syncManager.syncStatus
    ) { local, user, syncStatus ->
        local.copy(currentUser = user, syncStatus = syncStatus)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun signIn(activity: Activity) {
        viewModelScope.launch {
            _localState.update { it.copy(isLoading = true, error = null) }
            authRepository.signIn(activity)
                .onSuccess {
                    _localState.update { it.copy(isLoading = false) }
                }
                .onFailure { e ->
                    _localState.update { it.copy(isLoading = false, error = e.message) }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun syncNow(activity: Activity) {
        viewModelScope.launch {
            val tokenResult = authRepository.getAccessToken(activity)
            tokenResult.onFailure { e ->
                if (e is AuthorizationResolutionRequired) {
                    _localState.update { it.copy(needsAuthorizationIntent = e.pendingIntent) }
                } else {
                    _localState.update { it.copy(syncStatus = SyncStatus.Error(e.message ?: "Auth failed")) }
                }
                return@launch
            }
            syncManager.sync(activity)
        }
    }

    fun onAuthorizationIntentHandled() {
        _localState.update { it.copy(needsAuthorizationIntent = null) }
    }

    fun clearError() {
        _localState.update { it.copy(error = null) }
    }
}
