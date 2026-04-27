# VNote

A personal note-taking Android app with Google Drive sync. No backend server required — notes live on your device and optionally sync to your own Google Drive.

---

## Features

- **Create, edit, delete notes** with optional title and plain-text body
- **Pin notes** to keep them at the top of the list
- **Tags** — create tags, assign multiple tags to a note, filter notes by tag
- **Search** — real-time search across titles and body text (with 300 ms debounce)
- **Trash** — deleted notes are kept for 3 days before auto-purge; restore or permanently delete at any time
- **Google Sign-In** (optional) — sign in with Google to enable cloud sync
- **Google Drive sync** — notes are stored as a single JSON file in your Drive `appDataFolder` (hidden from Drive UI, only your app can access it)
- **Offline-first** — the app works fully without internet; sync runs when connectivity is available
- **Material 3 design** — follows system dark/light theme

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture (UI / Domain / Data) |
| DI | Hilt |
| Local database | Room (SQLite) |
| Async | Kotlin Coroutines + Flow |
| Auth | Credential Manager API (Google Sign-In) |
| Cloud | Google Drive REST API (`appDataFolder`) |
| Networking | OkHttp |
| Serialization | kotlinx.serialization |
| Testing | JUnit 4, MockK, Turbine |

---

## Requirements

- Android 9.0+ (API 28+)
- Android Studio Hedgehog or later
- JDK 11+

---

## Build Instructions

### 1. Clone the repository

```bash
git clone https://github.com/your-username/vnote.git
cd vnote
```

### 2. Configure Google Sign-In

The app requires a Google Cloud project with the Google Drive API enabled.

1. Create a project at [console.cloud.google.com](https://console.cloud.google.com)
2. Enable **Google Drive API**
3. Create two OAuth 2.0 credentials:
   - **Web application** client — copy the client ID
   - **Android** client — use package name `vang.truong.vnote` and your debug SHA-1
4. Open [app/src/main/java/vang/truong/vnote/data/auth/GoogleAuthRepositoryImpl.kt](app/src/main/java/vang/truong/vnote/data/auth/GoogleAuthRepositoryImpl.kt) and set:

```kotlin
const val WEB_CLIENT_ID = "YOUR_WEB_CLIENT_ID.apps.googleusercontent.com"
```

5. Add your Google account as a **Test user** on the OAuth consent screen

To get your debug SHA-1:
```bash
./gradlew signingReport
```

### 3. Build and run

```bash
./gradlew assembleDebug
```

Or open the project in Android Studio and click **Run**.

---

## Project Structure

```
app/src/main/java/vang/truong/vnote/
├── di/               Hilt DI modules
├── domain/           Pure Kotlin — models, repository interfaces, use cases
├── data/             Room database, Drive API, auth, sync
└── ui/               Jetpack Compose screens and ViewModels
```

See [docs/SAD.md](docs/SAD.md) for the full architecture document and [docs/SDD.md](docs/SDD.md) for the detailed design document.

---

## Running Tests

```bash
# Unit tests
./gradlew test

# Specific test class
./gradlew test --tests "vang.truong.vnote.domain.SyncMergeTest"
```

---

## How Sync Works

1. On app launch, `SyncManager` checks if the user is signed in and the device is online
2. Downloads the `vnote_snapshot.json` file from Google Drive `appDataFolder`
3. Merges with local notes using **last-write-wins** per note by `modifiedAt` timestamp
4. Saves the merged result locally and uploads it back to Drive
5. Sync status is shown in the top bar of the note list (cloud icon)

The `appDataFolder` is a private, hidden folder — it does not appear in the user's Google Drive UI.

---

## Screens

| Screen | Description |
|---|---|
| Note List | All active notes, search bar, tag filter chips, sync status indicator |
| Note Editor | Full-screen title + body editor, tag assignment, auto-save on back |
| Trash | Deleted notes with days-until-auto-delete, restore/delete actions |
| Tags | Create, rename, delete tags |
| Settings | Google Sign-In / Sign-Out, account info, manual sync trigger |

---

## License

MIT License. See [LICENSE](LICENSE) for details.
