package vang.truong.vnote.data.auth

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import vang.truong.vnote.domain.model.AuthUser
import vang.truong.vnote.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : AuthRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow(loadPersistedUser())

    override fun observeCurrentUser(): Flow<AuthUser?> = _currentUser.asStateFlow()

    override suspend fun signIn(activity: Activity): Result<AuthUser> {
        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(context = activity, request = request)
            val googleIdCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val user = AuthUser(
                id = googleIdCredential.id,
                displayName = googleIdCredential.displayName ?: "",
                email = googleIdCredential.id,
                photoUrl = googleIdCredential.profilePictureUri?.toString()
            )
            persistUser(user)
            _currentUser.value = user
            Result.success(user)
        } catch (e: GetCredentialCancellationException) {
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        clearPersistedUser()
        _currentUser.value = null
    }

    override suspend fun getAccessToken(activity: Activity): Result<String> {
        return try {
            val requestedScopes = listOf(Scope(DRIVE_APPDATA_SCOPE))
            val authRequest = AuthorizationRequest.builder()
                .setRequestedScopes(requestedScopes)
                .build()
            val authResult = Identity.getAuthorizationClient(activity)
                .authorize(authRequest)
                .await()
            val token = authResult.accessToken
            if (token != null) {
                Result.success(token)
            } else if (authResult.hasResolution()) {
                // Needs user consent — caller must handle the PendingIntent
                Result.failure<String>(AuthorizationResolutionRequired(authResult.pendingIntent))
            } else {
                Result.failure<String>(IllegalStateException("No access token and no resolution available"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun loadPersistedUser(): AuthUser? {
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        return AuthUser(
            id = id,
            displayName = prefs.getString(KEY_DISPLAY_NAME, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            photoUrl = prefs.getString(KEY_PHOTO_URL, null)
        )
    }

    private fun persistUser(user: AuthUser) {
        prefs.edit()
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_DISPLAY_NAME, user.displayName)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHOTO_URL, user.photoUrl)
            .apply()
    }

    private fun clearPersistedUser() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "vnote_auth"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHOTO_URL = "photo_url"
        // Replace with your actual OAuth 2.0 Web Client ID from Google Cloud Console
        const val WEB_CLIENT_ID = "102247046625-r4lfba98hk4c8tka5ng3qchhqbh8fb7g.apps.googleusercontent.com"
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    }
}

class AuthorizationResolutionRequired(
    val pendingIntent: android.app.PendingIntent?
) : Exception("Authorization requires user consent")
