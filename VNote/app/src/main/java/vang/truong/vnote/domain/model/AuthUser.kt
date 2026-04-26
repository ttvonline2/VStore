package vang.truong.vnote.domain.model

data class AuthUser(
    val id: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?
)
