package vang.truong.vnote.domain.repository

import android.app.Activity
import kotlinx.coroutines.flow.Flow
import vang.truong.vnote.domain.model.AuthUser

interface AuthRepository {
    fun observeCurrentUser(): Flow<AuthUser?>
    suspend fun signIn(activity: Activity): Result<AuthUser>
    suspend fun signOut()
    suspend fun getAccessToken(activity: Activity): Result<String>
}
