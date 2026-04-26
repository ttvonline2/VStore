package vang.truong.vnote.data.sync

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.SyncStatus
import vang.truong.vnote.domain.repository.AuthRepository
import vang.truong.vnote.domain.repository.DriveRepository
import vang.truong.vnote.domain.repository.NoteRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val driveRepository: DriveRepository,
    private val noteRepository: NoteRepository
) {

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    suspend fun sync(activity: Activity) {
        val user = authRepository.observeCurrentUser().firstOrNull()
        if (user == null) {
            _syncStatus.value = SyncStatus.Idle
            return
        }
        if (!isOnline()) {
            _syncStatus.value = SyncStatus.Offline
            return
        }

        _syncStatus.value = SyncStatus.Syncing
        try {
            val tokenResult = authRepository.getAccessToken(activity)
            if (tokenResult.isFailure) {
                _syncStatus.value = SyncStatus.Error("Could not obtain Drive access token")
                return
            }
            val accessToken = tokenResult.getOrThrow()

            // Download remote notes
            val remoteResult = driveRepository.downloadNotes(accessToken)
            if (remoteResult.isFailure) {
                _syncStatus.value = SyncStatus.Error("Download failed: ${remoteResult.exceptionOrNull()?.message}")
                return
            }
            val remoteNotes = remoteResult.getOrThrow()

            // Get local notes snapshot (all, including trashed)
            val localNotes = noteRepository.getAllNotesSnapshot()

            // Merge: last-write-wins per note id by modifiedAt
            val merged = mergeNotes(local = localNotes, remote = remoteNotes)

            // Persist merged result locally
            noteRepository.upsertAll(merged)

            // Upload merged snapshot back to Drive
            val uploadResult = driveRepository.uploadNotes(merged, accessToken)
            if (uploadResult.isFailure) {
                _syncStatus.value = SyncStatus.Error("Upload failed: ${uploadResult.exceptionOrNull()?.message}")
                return
            }

            _syncStatus.value = SyncStatus.Synced
        } catch (e: Exception) {
            _syncStatus.value = SyncStatus.Error(e.message ?: "Sync failed")
        }
    }

    private fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        fun mergeNotes(local: List<Note>, remote: List<Note>): List<Note> {
            val merged = mutableMapOf<String, Note>()
            for (note in local) merged[note.id] = note
            for (note in remote) {
                val existing = merged[note.id]
                if (existing == null || note.modifiedAt > existing.modifiedAt) {
                    merged[note.id] = note
                }
            }
            return merged.values.toList()
        }
    }
}
