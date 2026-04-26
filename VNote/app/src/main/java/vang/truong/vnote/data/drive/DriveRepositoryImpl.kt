package vang.truong.vnote.data.drive

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import vang.truong.vnote.domain.model.Note
import vang.truong.vnote.domain.model.Tag
import vang.truong.vnote.domain.repository.DriveRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DriveRepositoryImpl @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) : DriveRepository {

    override suspend fun uploadNotes(notes: List<Note>, accessToken: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val allTags = notes.flatMap { it.tags }
                    .distinctBy { it.id }
                    .map { TagJson(id = it.id, name = it.name) }
                val noteJsons = notes.map { note ->
                    NoteJson(
                        id = note.id,
                        title = note.title,
                        body = note.body,
                        createdAt = note.createdAt,
                        modifiedAt = note.modifiedAt,
                        deletedAt = note.deletedAt,
                        isPinned = note.isPinned,
                        tagIds = note.tags.map { it.id }
                    )
                }
                val snapshot = NoteJsonSnapshot(
                    exportedAt = System.currentTimeMillis(),
                    notes = noteJsons,
                    tags = allTags
                )
                val jsonContent = json.encodeToString(snapshot)

                // Check if file already exists to decide create vs update
                val existingFileId = findExistingFileId(accessToken)
                if (existingFileId != null) {
                    updateFile(existingFileId, jsonContent, accessToken)
                } else {
                    createFile(jsonContent, accessToken)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    override suspend fun downloadNotes(accessToken: String): Result<List<Note>> =
        withContext(Dispatchers.IO) {
            try {
                val fileId = findExistingFileId(accessToken)
                    ?: return@withContext Result.success(emptyList())

                val request = Request.Builder()
                    .url("https://www.googleapis.com/drive/v3/files/$fileId?alt=media")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .get()
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        RuntimeException("Drive download failed: ${response.code}")
                    )
                }
                val body = response.body?.string()
                    ?: return@withContext Result.failure(RuntimeException("Empty response body"))

                val snapshot = json.decodeFromString<NoteJsonSnapshot>(body)
                val tagMap = snapshot.tags.associateBy { it.id }
                val notes = snapshot.notes.map { noteJson ->
                    Note(
                        id = noteJson.id,
                        title = noteJson.title,
                        body = noteJson.body,
                        createdAt = noteJson.createdAt,
                        modifiedAt = noteJson.modifiedAt,
                        deletedAt = noteJson.deletedAt,
                        isPinned = noteJson.isPinned,
                        tags = noteJson.tagIds.mapNotNull { tagId ->
                            tagMap[tagId]?.let { Tag(id = it.id, name = it.name) }
                        }
                    )
                }
                Result.success(notes)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun findExistingFileId(accessToken: String): String? {
        val query = "name='$SNAPSHOT_FILE_NAME' and trashed=false"
        val request = Request.Builder()
            .url("https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=${query.encode()}&fields=files(id)")
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) return null
        val body = response.body?.string() ?: return null
        // Simple parse to extract file id — avoids a full JSON parse dependency cycle
        val match = Regex(""""id"\s*:\s*"([^"]+)"""").find(body)
        return match?.groupValues?.getOrNull(1)
    }

    private fun createFile(jsonContent: String, accessToken: String) {
        val metadata = """{"name":"$SNAPSHOT_FILE_NAME","parents":["appDataFolder"]}"""
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "metadata", null,
                metadata.toRequestBody("application/json; charset=UTF-8".toMediaType())
            )
            .addFormDataPart(
                "file", SNAPSHOT_FILE_NAME,
                jsonContent.toRequestBody("application/json".toMediaType())
            )
            .build()
        val request = Request.Builder()
            .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
            .addHeader("Authorization", "Bearer $accessToken")
            .post(body)
            .build()
        okHttpClient.newCall(request).execute().close()
    }

    private fun updateFile(fileId: String, jsonContent: String, accessToken: String) {
        val body = jsonContent.toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("https://www.googleapis.com/upload/drive/v3/files/$fileId?uploadType=media")
            .addHeader("Authorization", "Bearer $accessToken")
            .patch(body)
            .build()
        okHttpClient.newCall(request).execute().close()
    }

    private fun String.encode(): String = java.net.URLEncoder.encode(this, "UTF-8")

    companion object {
        private const val SNAPSHOT_FILE_NAME = "vnote_snapshot.json"
    }
}
