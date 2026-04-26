package vang.truong.vnote.domain.repository

import vang.truong.vnote.domain.model.Note

interface DriveRepository {
    suspend fun uploadNotes(notes: List<Note>, accessToken: String): Result<Unit>
    suspend fun downloadNotes(accessToken: String): Result<List<Note>>
}
