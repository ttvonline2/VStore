# VNote — Project Plan v1.0

## Do I need a server?

**No.** Here's how it works with zero server cost:

| User mode | Where data lives | Cost |
|---|---|---|
| Guest (not logged in) | Room DB on device only | Free |
| Google Sign-In | Room DB (local) + Google Drive appDataFolder (cloud) | Free — user's own Google Drive storage |

**Google Drive appDataFolder** is a special hidden folder that only your app can read. Users don't see it cluttering their Drive. It's free and requires no Firebase project, no backend, no monthly bill. The tradeoff is that notes sync only across devices where the user is signed in to the same Google account.

---

## Functional Requirements

### FR-A: User Management

| ID | Requirement |
|---|---|
| FR-A01 | App runs in **Guest mode** by default (no login required) |
| FR-A02 | User can sign in with Google account via Credential Manager API |
| FR-A03 | In Guest mode, all data is stored in local Room database only |
| FR-A04 | When signed in, data is stored locally **and** synced to Google Drive appDataFolder |
| FR-A05 | User can sign out; local data is retained |
| FR-A06 | When a Guest user signs in, their existing local notes are migrated/merged with Drive data |

### FR-B: Note Management

| ID | Requirement |
|---|---|
| FR-B01 | User can create a note with a **title** (optional) and **body** (plain text) |
| FR-B02 | User can edit a note |
| FR-B03 | User can delete a note — it moves to Trash with a `deletedAt` timestamp |
| FR-B04 | Notes show their **last modified date** |
| FR-B05 | Notes list is sorted by last modified (newest first) |
| FR-B06 | User can pin a note to the top of the list |

### FR-C: Tags

| ID | Requirement |
|---|---|
| FR-C01 | User can create tags and assign one or more tags to a note |
| FR-C02 | User can filter the note list by tag |
| FR-C03 | User can rename or delete a tag (removes it from all notes) |

### FR-D: Search

| ID | Requirement |
|---|---|
| FR-D01 | User can search notes by title and body text |
| FR-D02 | Search is performed locally (no network required) |

### FR-E: Trash

| ID | Requirement |
|---|---|
| FR-E01 | Deleted notes move to Trash; they are **not** permanently deleted immediately |
| FR-E02 | On every app launch, notes in Trash older than **3 days** are permanently deleted |
| FR-E03 | User can restore a note from Trash back to active notes |
| FR-E04 | User can permanently delete a single note from Trash |
| FR-E05 | User can empty the entire Trash |

### FR-F: Google Drive Sync

| ID | Requirement |
|---|---|
| FR-F01 | When signed in and online, app syncs notes to/from Google Drive on launch |
| FR-F02 | Notes are stored as a single JSON file in the app's Drive appDataFolder |
| FR-F03 | Conflict resolution: **last-write-wins** (simplest strategy for v1.0) |
| FR-F04 | App works fully offline; sync happens when connectivity is available |
| FR-F05 | A sync status indicator is visible to the user |

### FR-G: UI / UX

| ID | Requirement |
|---|---|
| FR-G01 | App follows system dark/light theme (Material 3) |
| FR-G02 | **Note List Screen** — shows all active notes, search bar, tag filter chips |
| FR-G03 | **Note Editor Screen** — full-screen plain text editor |
| FR-G04 | **Trash Screen** — list of deleted notes with days remaining |
| FR-G05 | **Settings Screen** — Google sign-in/out, account info, sync status |

---

## Non-Functional Requirements

| ID | Requirement |
|---|---|
| NFR-01 | Minimum SDK: **Android 8.0 (API 26)** |
| NFR-02 | Target SDK: **Android 15 (API 35)** |
| NFR-03 | Architecture: **MVVM + Clean Architecture** (3 layers: UI, Domain, Data) |
| NFR-04 | Unit tests for all ViewModels and Use Cases |
| NFR-05 | No paid backend/server costs |
| NFR-06 | App must not crash on first launch with no internet connection |
| NFR-07 | Code language: **Kotlin only** |

---

## Tech Stack

| Layer | Technology | Why |
|---|---|---|
| UI | Jetpack Compose + Material 3 | Modern declarative UI, you already know it |
| Navigation | Navigation Compose | Standard navigation for Compose |
| Architecture | MVVM | You already know it |
| DI | Hilt | Standard DI for Android, reduces boilerplate |
| Local DB | Room | SQLite wrapper, works with Flow |
| Async | Kotlin Coroutines + Flow | Reactive data, lifecycle-aware |
| Auth | Google Identity / Credential Manager | Modern replacement for old GoogleSignIn API |
| Cloud | Google Drive REST API (appDataFolder) | Free, no server needed |
| Testing | JUnit 4, MockK, Turbine | MockK = Kotlin-native mocking, Turbine = Flow testing |

---

## Checklist

Progress tracking: ✅ Done | 🔄 In Progress | ⬜ Not Started

---

### Phase 0 — Project Foundation
- ✅ P0-01: Review and finalize package name (`com.vnote.app` or similar)
- ✅ P0-02: Update `libs.versions.toml` with all required dependencies
- ✅ P0-03: Set up Hilt (plugin + Application class)
- ✅ P0-04: Configure Room database class
- ✅ P0-05: Set up Navigation Compose with route definitions
- ✅ P0-06: Set up Material 3 theme (color scheme, typography, dark/light)
- ✅ P0-07: Define project package structure (ui / domain / data)

### Phase 1 — Data Layer (Local)
- ✅ P1-01: Define `NoteEntity` (Room) — id, title, body, createdAt, modifiedAt, deletedAt, isPinned
- ✅ P1-02: Define `TagEntity` (Room) — id, name
- ✅ P1-03: Define `NoteTagCrossRef` join table
- ✅ P1-04: Create `NoteDao` — CRUD, search, trash queries, purge expired
- ✅ P1-05: Create `TagDao` — CRUD
- ✅ P1-06: Create `AppDatabase` (Room) with migrations strategy
- ✅ P1-07: Unit tests for `NoteDao` (using in-memory Room)
- ✅ P1-08: Unit tests for `TagDao`

### Phase 2 — Domain Layer
- ✅ P2-01: Define `Note` domain model
- ✅ P2-02: Define `Tag` domain model
- ✅ P2-03: Define `NoteRepository` interface
- ✅ P2-04: Implement `LocalNoteRepository`
- ✅ P2-05: Use case: `CreateNoteUseCase`
- ✅ P2-06: Use case: `UpdateNoteUseCase`
- ✅ P2-07: Use case: `DeleteNoteUseCase` (soft delete → trash)
- ✅ P2-08: Use case: `RestoreNoteUseCase`
- ✅ P2-09: Use case: `GetNotesUseCase` (active notes, with optional tag filter)
- ✅ P2-10: Use case: `SearchNotesUseCase`
- ✅ P2-11: Use case: `GetTrashUseCase`
- ✅ P2-12: Use case: `PurgeExpiredTrashUseCase` (delete notes older than 3 days)
- ✅ P2-13: Use case: `EmptyTrashUseCase`
- ✅ P2-14: Unit tests for all use cases

### Phase 3 — Core UI (Notes)
- ✅ P3-01: `NoteListScreen` — list, FAB to create, search bar, tag chips, pin indicator
- ✅ P3-02: `NoteListViewModel`
- ✅ P3-03: `NoteEditorScreen` — title field, body field, tag selector, save/delete actions
- ✅ P3-04: `NoteEditorViewModel`
- ✅ P3-05: `TrashScreen` — list with days-remaining label, restore/delete actions
- ✅ P3-06: `TrashViewModel`
- ✅ P3-07: Navigation wiring (List → Editor, List → Trash)
- ✅ P3-08: Unit tests for `NoteListViewModel`
- ✅ P3-09: Unit tests for `NoteEditorViewModel`
- ✅ P3-10: Unit tests for `TrashViewModel`

### Phase 4 — Tags UI
- ✅ P4-01: Tag creation dialog / bottom sheet
- ✅ P4-02: Tag filter chips on `NoteListScreen`
- ✅ P4-03: `TagsManagementScreen` (rename/delete tags)
- ✅ P4-04: Unit tests for tag ViewModel

### Phase 5 — Search
- ✅ P5-01: Search bar integrated into `NoteListScreen`
- ✅ P5-02: Real-time search with debounce using Flow

### Phase 6 — Authentication
- ✅ P6-01: Add Google Sign-In via Credential Manager API
- ✅ P6-02: `AuthRepository` interface + implementation
- ✅ P6-03: `AuthViewModel`
- ✅ P6-04: `SettingsScreen` — show account info, sign in / sign out button
- ✅ P6-05: Handle sign-in on first launch (optional prompt, not forced)
- ✅ P6-06: Unit tests for `AuthViewModel`

### Phase 7 — Google Drive Sync
- ✅ P7-01: Configure Google Drive API in Google Cloud Console + add OAuth credentials
- ✅ P7-02: `DriveRepository` — upload JSON snapshot, download JSON snapshot
- ✅ P7-03: `SyncManager` — orchestrate sync on app start
- ✅ P7-04: Merge strategy: last-write-wins by `modifiedAt` timestamp
- ✅ P7-05: Sync status indicator in UI (syncing / synced / offline)
- ✅ P7-06: Handle no-internet gracefully (skip sync, show offline indicator)
- ✅ P7-07: Unit tests for merge logic

### Phase 8 — Polish & QA
- ✅ P8-01: App icon (adaptive icon, foreground + background layers)
- ✅ P8-02: Splash screen (SplashScreen API)
- ✅ P8-03: Empty state illustrations (no notes, empty trash)
- ✅ P8-04: Accessibility — content descriptions for icon buttons
- ✅ P8-05: Manual QA on physical device (test all flows end-to-end)
- ✅ P8-06: Fix any identified bugs

### Phase 9 — Documentation
- ✅ P9-01: Finalize `docs/SAD.md` (Software Architecture Document)
- ✅ P9-02: Finalize `docs/SDD.md` (Software Design Document)
- ✅ P9-03: Write `README.md` (project summary, build instructions, screenshots)

### Phase 10 — Play Store Release
- ✅ P10-01: Generate release keystore — saved at `F:\JKSFiles\vnote-release.jks`
- ✅ P10-02: Configure `signingConfigs` in `build.gradle.kts`
- ✅ P10-03: Enable R8/ProGuard minification for release builds
- ✅ P10-04: Generate signed **AAB** — output: `app/build/outputs/bundle/release/app-release.aab`
- ⬜ P10-05: Create Play Store listing: app name, short/long description
- ⬜ P10-06: Create Play Store assets: icon (512×512), feature graphic (1024×500), screenshots
- ⬜ P10-07: Complete content rating questionnaire
- ⬜ P10-08: Set up **Internal Testing** track and install on your device
- ⬜ P10-09: Promote to **Closed Testing** (optional)
- ⬜ P10-10: Submit for **Production** review

### Phase 11 — Pre-Release Fixes (Required before submitting)

#### Bug Fixes & Features
- ⬜ P11-01: Fix known bugs found during manual QA
- ⬜ P11-02: Test Google Sign-In flow on a release build (not debug)
- ⬜ P11-03: Test Google Drive sync on a release build
- ⬜ P11-04: Verify app works fully offline (no crash, shows offline indicator)
- ⬜ P11-05: Verify trash auto-purge works on first launch

#### Play Store Compliance (MANDATORY — will be rejected without these)
- ⬜ P11-06: **Create Privacy Policy** — use a free generator (e.g. app-privacy-policy-generator.firebaseapp.com), host on GitHub Pages or any public URL
- ⬜ P11-07: **Add Privacy Policy URL** to Play Store listing AND to OAuth consent screen in Google Cloud Console

#### Google Cloud Console (MANDATORY for Sign-In to work in production)
- ⬜ P11-08: **Add SHA-1 fingerprint of release keystore** to OAuth credentials in Google Cloud Console
  - Run: `keytool -list -v -keystore "F:\JKSFiles\vnote-release.jks" -alias vnote` → copy SHA-1
  - Go to: Cloud Console → APIs & Services → Credentials → OAuth 2.0 Client → Android app → add SHA-1
- ⬜ P11-09: **Publish OAuth consent screen** — change status from "Testing" → "In production"
  - Go to: Cloud Console → APIs & Services → OAuth consent screen → "PUBLISH APP"
  - ⚠️ Google Drive scope (`drive.appdata`) may require Google verification — prepare demo video/description
- ⬜ P11-10: Confirm OAuth Client ID in `GoogleAuthRepositoryImpl.kt` matches the one in Cloud Console

#### Final Build
- ⬜ P11-11: Bump `versionCode` and `versionName` in `app/build.gradle.kts` before each release
- ⬜ P11-12: Rebuild release AAB after all fixes: `./gradlew bundleRelease`

---

## Recommended Phase Order (Learning Path)

```
Phase 0 → Phase 1 → Phase 2 → Phase 3 → Phase 4 → Phase 5
         (stable core, no auth yet)
              ↓
         Phase 6 → Phase 7   (add cloud, learn APIs)
              ↓
         Phase 8 → Phase 9 → Phase 10   (ship it)
```

Start with phases 0–3. You will have a fully working note app with no cloud at that point — great milestone before introducing the complexity of OAuth and Drive API.
