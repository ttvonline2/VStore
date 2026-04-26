# VNote — Software Design Document (SDD)
**Version:** 1.0  
**Date:** 2026-04-26  
**Author:** VNote Team  

---

## 1. Purpose

This document describes the detailed design decisions for VNote v1.0: database schema, domain models, ViewModel contracts, navigation, and the Drive sync mechanism.

---

## 2. Database Schema (Room)

### 2.1 `note` table

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | TEXT (UUID) | PRIMARY KEY | Unique note identifier |
| `title` | TEXT | NOT NULL, default `""` | Note title (can be empty) |
| `body` | TEXT | NOT NULL | Note body (plain text) |
| `created_at` | INTEGER | NOT NULL | Unix epoch millis |
| `modified_at` | INTEGER | NOT NULL | Unix epoch millis; updated on every edit |
| `deleted_at` | INTEGER | NULLABLE | NULL = active note; non-null = in trash |
| `is_pinned` | INTEGER | NOT NULL, default 0 | 1 = pinned to top of list |

### 2.2 `tag` table

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | TEXT (UUID) | PRIMARY KEY | Unique tag identifier |
| `name` | TEXT | NOT NULL, UNIQUE | Tag display name |

### 2.3 `note_tag_cross_ref` table

| Column | Type | Constraints | Description |
|---|---|---|---|
| `note_id` | TEXT | FK → note.id | Part of composite PK |
| `tag_id` | TEXT | FK → tag.id | Part of composite PK |

### 2.4 ER Diagram (text)

```
note ──< note_tag_cross_ref >── tag
 id             note_id             id
 title          tag_id              name
 body
 created_at
 modified_at
 deleted_at
 is_pinned
```

---

## 3. Domain Models

### `Note.kt`
```kotlin
data class Note(
    val id: String,          // UUID
    val title: String,
    val body: String,
    val createdAt: Long,     // epoch millis
    val modifiedAt: Long,    // epoch millis
    val deletedAt: Long?,    // null = active
    val isPinned: Boolean,
    val tags: List<Tag>
)
```

### `Tag.kt`
```kotlin
data class Tag(
    val id: String,
    val name: String
)
```

---

## 4. DAO Contracts

### `NoteDao`

```kotlin
// Observe active notes (deletedAt IS NULL), sorted: pinned first, then by modifiedAt DESC
@Query("SELECT * FROM note WHERE deleted_at IS NULL ORDER BY is_pinned DESC, modified_at DESC")
fun observeActiveNotes(): Flow<List<NoteEntity>>

// Observe trash notes older than a threshold (for display)
@Query("SELECT * FROM note WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC")
fun observeTrashNotes(): Flow<List<NoteEntity>>

// Full-text search in title and body (active notes only)
@Query("SELECT * FROM note WHERE deleted_at IS NULL AND (title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%')")
fun searchNotes(query: String): Flow<List<NoteEntity>>

// Purge notes in trash older than given timestamp
@Query("DELETE FROM note WHERE deleted_at IS NOT NULL AND deleted_at < :cutoffMillis")
suspend fun purgeExpiredTrash(cutoffMillis: Long)

// Upsert (insert or replace) — used for Drive sync merge
@Insert(onConflict = OnConflictStrategy.REPLACE)
suspend fun upsertAll(notes: List<NoteEntity>)
```

### `TagDao`

```kotlin
@Query("SELECT * FROM tag ORDER BY name ASC")
fun observeAllTags(): Flow<List<TagEntity>>

@Insert(onConflict = OnConflictStrategy.IGNORE)
suspend fun insertTag(tag: TagEntity)

@Delete
suspend fun deleteTag(tag: TagEntity)

// Get tags for a specific note (via cross-ref join)
@Query("""
    SELECT t.* FROM tag t
    INNER JOIN note_tag_cross_ref r ON t.id = r.tag_id
    WHERE r.note_id = :noteId
""")
fun observeTagsForNote(noteId: String): Flow<List<TagEntity>>
```

---

## 5. Repository Interface

```kotlin
interface NoteRepository {
    // Active notes (real-time stream)
    fun observeNotes(tagId: String? = null): Flow<List<Note>>

    // Search
    fun searchNotes(query: String): Flow<List<Note>>

    // Trash
    fun observeTrash(): Flow<List<Note>>

    // CRUD
    suspend fun createNote(note: Note)
    suspend fun updateNote(note: Note)
    suspend fun moveToTrash(noteId: String)
    suspend fun restoreFromTrash(noteId: String)
    suspend fun permanentlyDelete(noteId: String)

    // Trash maintenance
    suspend fun purgeExpiredTrash()   // deletes notes in trash > 3 days
    suspend fun emptyTrash()

    // Sync
    suspend fun getAllNotesSnapshot(): List<Note>  // for Drive export
    suspend fun upsertAll(notes: List<Note>)       // for Drive import
}
```

---

## 6. Use Case Designs

Each use case is a class with a single `invoke` operator, injected with `@Inject constructor`.

| Use Case | Input | Output | Notes |
|---|---|---|---|
| `CreateNoteUseCase` | title, body, tagIds | `Note` | Generates UUID, sets timestamps |
| `UpdateNoteUseCase` | `Note` | `Unit` | Updates `modifiedAt` to now |
| `DeleteNoteUseCase` | noteId | `Unit` | Sets `deletedAt` to now (soft delete) |
| `RestoreNoteUseCase` | noteId | `Unit` | Clears `deletedAt` |
| `PermanentlyDeleteUseCase` | noteId | `Unit` | Hard delete |
| `GetNotesUseCase` | tagId? | `Flow<List<Note>>` | Filters by tag if provided |
| `SearchNotesUseCase` | query | `Flow<List<Note>>` | Debounce in ViewModel |
| `GetTrashUseCase` | — | `Flow<List<Note>>` | With computed `daysUntilDeletion` |
| `PurgeExpiredTrashUseCase` | — | `Unit` | Called on app start |
| `EmptyTrashUseCase` | — | `Unit` | Permanently deletes all trash |

---

## 7. ViewModel Contracts

### `NoteListViewModel`

```
UiState:
  notes: List<Note>
  tags: List<Tag>
  selectedTagId: String?
  searchQuery: String
  isLoading: Boolean

Events (user actions):
  onSearchQueryChange(query)
  onTagSelected(tagId?)
  onNoteClick(noteId)         → navigate to editor
  onCreateNote()              → navigate to editor (new)
  onDeleteNote(noteId)        → soft delete
  onPinNote(noteId)
```

### `NoteEditorViewModel`

```
UiState:
  noteId: String?             (null = new note)
  title: String
  body: String
  selectedTags: List<Tag>
  allTags: List<Tag>
  isSaved: Boolean

Events:
  onTitleChange(title)
  onBodyChange(body)
  onTagToggle(tagId)
  onSave()
  onDelete()                  → soft delete, navigate back
```

### `TrashViewModel`

```
UiState:
  notes: List<TrashNote>      (Note + daysUntilAutoDelete)
  
Events:
  onRestoreNote(noteId)
  onPermanentDelete(noteId)
  onEmptyTrash()
```

### `SettingsViewModel`

```
UiState:
  userEmail: String?
  userName: String?
  isSignedIn: Boolean
  syncStatus: SyncStatus      (IDLE | SYNCING | SUCCESS | ERROR)
  lastSyncAt: Long?

Events:
  onSignIn()
  onSignOut()
  onManualSync()
```

---

## 8. Navigation

```
NavGraph:
  NoteListScreen  (startDestination)
      │
      ├──▶ NoteEditorScreen(noteId: String?)
      │         (null = create new note)
      │
      ├──▶ TrashScreen
      │
      └──▶ SettingsScreen
                │
                └──▶ (Google Sign-In dialog — launched as Activity Result)
```

Routes defined as sealed class or object in `Routes.kt`:

```kotlin
object Routes {
    const val NOTE_LIST = "note_list"
    const val NOTE_EDITOR = "note_editor/{noteId}"   // noteId = "new" for creation
    const val TRASH = "trash"
    const val SETTINGS = "settings"
}
```

---

## 9. Google Drive Sync Design

### 9.1 Storage Format

A single JSON file stored at `appDataFolder/vnote_data.json`:

```json
{
  "exportedAt": 1714123456789,
  "notes": [
    {
      "id": "uuid-...",
      "title": "My note",
      "body": "Content here",
      "createdAt": 1714000000000,
      "modifiedAt": 1714100000000,
      "deletedAt": null,
      "isPinned": false,
      "tags": ["uuid-tag-1"]
    }
  ],
  "tags": [
    { "id": "uuid-tag-1", "name": "Work" }
  ]
}
```

### 9.2 Sync Flow

```
SyncManager.sync()
    │
    ├── if NOT signed in → return (no-op)
    ├── if NOT connected → return (show offline indicator)
    │
    ├── download vnote_data.json from Drive
    ├── parse JSON → remoteDump
    │
    ├── load all local notes from Room → localDump
    │
    ├── merge(local, remote):
    │       for each note id in union(local.ids, remote.ids):
    │           pick the version with higher modifiedAt
    │
    ├── upsertAll(merged) into Room
    │
    └── upload merged JSON → Drive (overwrite)
```

### 9.3 Conflict Resolution (v1.0)

**Last-write-wins per note by `modifiedAt` timestamp.** This means if you edit a note on two devices while offline and then sync, the device that synced *last* wins. This is acceptable for a personal notes app in v1.0.

---

## 10. Testing Strategy

| Layer | Tool | Type |
|---|---|---|
| Room DAOs | JUnit 4 + in-memory Room | Integration test (runs on JVM via Robolectric or emulator) |
| Use Cases | JUnit 4 + MockK | Unit test |
| ViewModels | JUnit 4 + MockK + Turbine | Unit test (Flow testing) |
| Drive sync merge | JUnit 4 | Unit test (pure logic) |
| UI | Manual QA (v1.0, no Compose UI tests yet) | Manual |

### Example: ViewModel test pattern

```kotlin
@Test
fun `deleting a note moves it to trash`() = runTest {
    // Arrange
    val fakeRepo = FakeNoteRepository()
    fakeRepo.addNote(testNote)
    val viewModel = NoteListViewModel(DeleteNoteUseCase(fakeRepo), ...)

    // Act
    viewModel.onDeleteNote(testNote.id)

    // Assert
    val trash = fakeRepo.observeTrash().first()
    assertThat(trash).contains(testNote.copy(deletedAt = ...))
}
```

---

## 11. Dependency Versions (target at project start)

See `gradle/libs.versions.toml` for the authoritative list. Key libraries:

| Library | Approximate Version |
|---|---|
| Kotlin | 2.0.x |
| Compose BOM | 2024.09+ |
| Room | 2.6.x |
| Hilt | 2.51.x |
| Navigation Compose | 2.8.x |
| Lifecycle / ViewModel | 2.8.x |
| Credential Manager | 1.3.x |
| Google Drive API | v3 (REST via Retrofit or official client) |
| MockK | 1.13.x |
| Turbine | 1.1.x |
| Coroutines Test | 1.8.x |
