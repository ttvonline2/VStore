# VNote — Software Architecture Document (SAD)
**Version:** 1.0  
**Date:** 2026-04-26  
**Author:** VNote Team  

---

## 1. Purpose

This document describes the high-level architecture of the VNote Android application. It is intended to guide developers and serve as a reference throughout the development lifecycle.

---

## 2. System Overview

VNote is a personal note-taking Android application. It supports two usage modes:

- **Guest mode** — Notes stored entirely on the device using a local SQLite database (Room).
- **Google Sign-In mode** — Notes stored locally **and** automatically synced to the user's own Google Drive (appDataFolder). No custom backend server is used.

```
┌──────────────────────────────────────────────────────┐
│                   Android Device                     │
│                                                      │
│  ┌─────────────┐     ┌──────────────────────────┐   │
│  │  VNote App  │────▶│  Room Database (SQLite)  │   │
│  │  (UI/VM)    │     │  Notes, Tags, CrossRefs  │   │
│  └──────┬──────┘     └──────────────────────────┘   │
│         │                                            │
│         │ (when signed in + online)                  │
└─────────┼────────────────────────────────────────────┘
          │
          ▼
  ┌───────────────────┐
  │  Google Drive API │
  │  (appDataFolder)  │
  │  vnote_data.json  │
  └───────────────────┘
```

---

## 3. Architectural Style

### 3.1 Overall Pattern: Clean Architecture + MVVM

The application is divided into three layers:

```
┌──────────────────────────────────────┐
│           UI Layer                   │
│  Composables + ViewModels            │
│  (knows Domain, never knows Data)    │
├──────────────────────────────────────┤
│         Domain Layer                 │
│  Use Cases + Repository Interfaces   │
│  + Domain Models                     │
│  (pure Kotlin, no Android deps)      │
├──────────────────────────────────────┤
│          Data Layer                  │
│  Repository Implementations          │
│  Room DAOs + Entities                │
│  Drive API client                    │
└──────────────────────────────────────┘
```

**Dependency rule:** Each layer only depends on the layer below it. The Domain layer has **no** dependency on Android framework classes — it is testable with plain JUnit.

### 3.2 Why This Architecture?

| Concern | Decision | Reason |
|---|---|---|
| Testability | Domain layer is pure Kotlin | ViewModels and Use Cases can be unit tested without an emulator |
| Separation of concerns | Repository pattern | UI never directly queries the database |
| Scalability | Use Cases | Single-responsibility; easy to add/change behavior |
| Reactivity | Kotlin Flow | UI automatically updates when data changes |

---

## 4. Package Structure

```
vang.truong.vnote/
├── di/                          # Hilt modules
│   ├── DatabaseModule.kt
│   ├── RepositoryModule.kt
│   ├── AuthModule.kt
│   └── SyncModule.kt
│
├── domain/                      # Pure Kotlin — no Android imports
│   ├── model/
│   │   ├── Note.kt
│   │   ├── Tag.kt
│   │   ├── AuthUser.kt
│   │   └── SyncStatus.kt
│   ├── repository/
│   │   ├── NoteRepository.kt    # interface
│   │   ├── TagRepository.kt     # interface
│   │   ├── AuthRepository.kt    # interface
│   │   └── DriveRepository.kt   # interface
│   └── usecase/
│       ├── note/
│       │   ├── CreateNoteUseCase.kt
│       │   ├── UpdateNoteUseCase.kt
│       │   ├── DeleteNoteUseCase.kt
│       │   ├── RestoreNoteUseCase.kt
│       │   ├── GetNotesUseCase.kt
│       │   ├── SearchNotesUseCase.kt
│       │   ├── GetTrashUseCase.kt
│       │   ├── PurgeExpiredTrashUseCase.kt
│       │   ├── EmptyTrashUseCase.kt
│       │   └── TogglePinUseCase.kt
│       └── tag/
│           ├── GetTagsUseCase.kt
│           ├── CreateTagUseCase.kt
│           ├── RenameTagUseCase.kt
│           └── DeleteTagUseCase.kt
│
├── data/                        # Android-dependent implementations
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── dao/
│   │   │   ├── NoteDao.kt
│   │   │   └── TagDao.kt
│   │   ├── entity/
│   │   │   ├── NoteEntity.kt
│   │   │   ├── TagEntity.kt
│   │   │   └── NoteTagCrossRef.kt
│   │   └── model/
│   │       └── NoteWithTags.kt
│   ├── auth/
│   │   └── GoogleAuthRepositoryImpl.kt
│   ├── drive/
│   │   ├── DriveRepositoryImpl.kt
│   │   └── NoteJsonSnapshot.kt
│   ├── sync/
│   │   └── SyncManager.kt
│   └── repository/
│       ├── NoteRepositoryImpl.kt
│       └── TagRepositoryImpl.kt
│
└── ui/                          # Jetpack Compose screens
    ├── theme/
    │   └── VNoteTheme.kt
    ├── navigation/
    │   ├── NavGraph.kt
    │   └── Routes.kt
    ├── notelist/
    │   ├── NoteListScreen.kt
    │   ├── NoteListViewModel.kt
    │   └── NoteListUiState.kt
    ├── editor/
    │   ├── NoteEditorScreen.kt
    │   ├── NoteEditorViewModel.kt
    │   └── NoteEditorUiState.kt
    ├── trash/
    │   ├── TrashScreen.kt
    │   ├── TrashViewModel.kt
    │   └── TrashUiState.kt
    ├── tags/
    │   ├── TagsScreen.kt
    │   ├── TagsViewModel.kt
    │   └── TagsUiState.kt
    ├── settings/
    │   ├── SettingsScreen.kt
    │   ├── SettingsViewModel.kt
    │   └── SettingsUiState.kt
    └── common/
        └── EmptyState.kt
```

---

## 5. Key Components

### 5.1 Room Database (`AppDatabase`)
- Single database with version tracking for migrations
- Entities: `NoteEntity`, `TagEntity`, `NoteTagCrossRef`
- DAOs expose Kotlin Flow for reactive queries
- In-memory version used in unit tests

### 5.2 Repository Pattern
- `NoteRepository` interface defined in domain layer
- `NoteRepositoryImpl` in data layer — reads from Room, optionally triggers Drive sync
- Hilt injects the implementation at runtime

### 5.3 ViewModels
- Each screen has a dedicated ViewModel
- ViewModels hold `StateFlow<UiState>` for the screen
- ViewModels call Use Cases, never DAOs directly
- ViewModels are tested with MockK (mocked repositories) and Turbine (Flow assertions)

### 5.4 Google Drive Sync
- Triggered by `SyncManager` on app start if user is signed in and online
- Reads/writes a single JSON file (`vnote_data.json`) in the app's Drive `appDataFolder`
- Merge strategy: compare `modifiedAt` timestamp per note; keep the newer version
- Drive API calls run on `Dispatchers.IO`

### 5.5 Authentication
- Uses Android Credential Manager API (the modern replacement for the deprecated `GoogleSignIn` library)
- Returns a Google ID token; user info (email, name, photo) is stored locally
- No user data is sent to a custom server

---

## 6. Data Flow

### 6.1 Creating a Note

```
User taps "Save" in NoteEditorScreen
        │
        ▼
NoteEditorViewModel.saveNote()
        │
        ▼
CreateNoteUseCase.invoke(title, body, tags)
        │
        ▼
NoteRepository.createNote(note)
        │
        ├──▶ NoteDao.insert(noteEntity)   [always]
        │
        └──▶ SyncManager.scheduleSync()   [if signed in]
                    │
                    ▼
             DriveDataSource.upload(json)  [background, on IO dispatcher]
```

### 6.2 App Launch (signed in, online)

```
App starts
    │
    ├──▶ PurgeExpiredTrashUseCase.invoke()  [delete trash > 3 days]
    │
    └──▶ SyncManager.sync()
              │
              ├──▶ DriveDataSource.download() → remoteDump
              ├──▶ NoteDao.getAll()           → localDump
              ├──▶ MergeStrategy.merge(local, remote)
              └──▶ NoteDao.upsertAll(mergedNotes)
                   DriveDataSource.upload(mergedDump)
```

---

## 7. Technology Decisions

| Technology | Alternative Considered | Reason for Choice |
|---|---|---|
| Room | SQLDelight | Room is more established in Android docs; better Hilt integration |
| Hilt | Koin, manual DI | Standard Google-recommended DI; better tooling support |
| Credential Manager | Legacy GoogleSignIn | Old API is deprecated; Credential Manager is the current standard |
| Google Drive REST | Firebase Firestore | No custom server; user owns their data; no cost; simpler for v1 |
| Navigation Compose | Voyager, Decompose | Official Jetpack library; familiar mental model |
| Flow | LiveData, RxJava | Kotlin-native; lifecycle-aware; easier to test with Turbine |

---

## 8. Security Considerations

- OAuth tokens managed by Android Credential Manager — not stored manually
- Drive appDataFolder is private to the app; no other app or user can access it
- No user passwords are collected or stored
- ProGuard/R8 enabled in release builds to obfuscate code
- No hardcoded API keys in source code — keys loaded from `local.properties` (git-ignored)

---

## 9. Constraints & Limitations (v1.0)

- **No real-time sync** — sync only happens on app launch
- **Last-write-wins** conflict resolution — no merge of concurrent edits from two devices
- **No rich text** — plain text only in v1.0
- **No image attachments** in v1.0
- **Single Google account** per installation in v1.0
