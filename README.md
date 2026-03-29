# StorageSystem

Android inventory management app for fridges, cabinets, and other storage spaces.

## Features

- Multiple storage spaces with create, rename, delete, and switch support
- Compartments inside each storage space
- Food inventory add, edit, delete, stock in, stock out, and move between compartments
- Real-time transaction history and statistics
- Global fuzzy search with location display
- Vocabulary page showing all searchable terms in the system

## Tech Stack

- Kotlin
- Jetpack Compose
- MVVM + Repository
- Room
- Coroutines + Flow
- Hilt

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
