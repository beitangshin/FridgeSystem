# FridgeSystem

An offline-first Android inventory application for fridges, cabinets, and other household storage spaces. It demonstrates a complete Compose product flow: structured inventory, searchable local data, transaction history, and optional LAN synchronization.

## Features

- Multiple storage spaces with create, rename, delete, and switch support
- Compartments inside each storage space
- Food inventory add, edit, delete, stock in, stock out, and move between compartments
- Real-time transaction history and statistics
- Global fuzzy search with location display
- Vocabulary page showing all searchable terms in the system
- Sync upload from phone to Raspberry Pi agent
- Periodic bidirectional sync between phone and Raspberry Pi on the same Wi-Fi
- Telegram-side inventory edits that sync back to the phone
- Dedicated remote debug screen for sync setup, connection testing, manual upload, and manual pull

## Tech Stack

- Kotlin
- Jetpack Compose
- MVVM + Repository
- Room
- Coroutines + Flow
- Hilt

## Architecture

```text
Jetpack Compose screens
        -> ViewModels
        -> Repository and domain use cases
        -> Room database
        -> optional LAN sync runtime / WorkManager
```

The domain layer owns inventory rules, search-index construction, snapshots, and time ranges. The UI remains state-driven through ViewModels, while Room provides durable local storage and Flow-backed updates.

## Build Debug APK

```bash
./gradlew assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

## Optional inventory sync

The app supports bidirectional inventory sync with a separately configured local agent on the same network. That agent and its credentials are intentionally not part of this public repository.

What it does:

- Any local storage, box, or item change triggers an automatic sync upload to the Pi.
- The app periodically checks the Pi for pending Telegram-side inventory changes.
- Telegram changes are applied once on the phone, then acknowledged back to the Pi.
- Sync avoids dead loops by treating Pi-originated changes as one-time queued operations.
- If the same data was changed on both sides and the phone has the newer local timestamp, the phone wins.

Current protocol rules:

- Phone data is the final source of truth when conflicts are detected.
- Pi keeps a change queue for Telegram-originated edits.
- The phone pulls queued changes, applies or skips them once, then uploads a fresh full snapshot with the latest acknowledged change sequence.
- A Pi-side change never generates another Pi-side change when it comes back from the phone.

### Phone Setup

1. Start a compatible inventory-sync agent on the Raspberry Pi with sync enabled.
2. Make sure the phone and Pi are on the same Wi-Fi.
3. Open the app main page and tap the cloud icon to enter `Remote Debug`.
4. Fill in the Pi URL, for example `http://192.168.1.20:8765`
5. Fill in the sync token if configured on the Pi.
6. Tap `Test connection` to verify the endpoint.
7. Tap `Upload now` once to establish the first snapshot.

After that:

- local edits auto-upload
- periodic remote checks run automatically in-app and also through background `WorkManager` scheduling
- remote Telegram edits sync back to the app
- the Remote Debug page shows the latest sync result, last successful sync time, and last applied remote sequence

The sync endpoint and token are user-provided at runtime; do not commit them to source control.

### Tested Sync-Related Code

- Snapshot building and hierarchy serialization
- Sync payload build and remote change parsing
- Background sync runtime and end-to-end build stability
- Existing inventory rules and search behavior

## Backup Notes

- App data is stored locally in the Room database file `fridge-system.db`.
- Normal app restarts do not remove data.
- Upgrading to a new APK with the same `applicationId` usually keeps app data, but database schema changes require proper Room migrations.
- The project currently uses Room local storage, so backup should be treated as a product feature rather than relying only on system behavior.

### Planned Backup Strategy

- Add an in-app manual backup feature.
- Add an in-app restore feature.
- Prefer JSON export/import for better forward compatibility across app versions.
- If future updates are installed from inside the app, perform an automatic backup before launching the APK installer.
- If users install APK files directly from outside the app, a guaranteed pre-install automatic backup is not possible.

## Project boundaries

This repository contains the Android client and its testable synchronization protocol only. It does not include a deployed sync service, household data, access tokens, or released APK artifacts.
