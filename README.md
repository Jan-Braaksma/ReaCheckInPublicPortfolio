# Rea Check-In

[![nl](https://img.shields.io/badge/lang-Nederlands-orange.svg)](README.nl.md)

## Table of Contents

- [What is this app?](#what-is-this-app)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Troubleshooting](#troubleshooting)
- [Architecture](#architecture)
- [API Documentation](#api-documentation)
- [Backend URL Configuration](#backend-url-configuration)
- [Build Variants](#build-variants)
- [Maintenance](#maintenance)
- [Building the APK](#building-the-apk)

## What is this app?

Rea Check-In is a student attendance app for Rea College. It allows students to check in and out at different campus locations using tablets placed at each room. When a student checks in or out, the change appears instantly on all devices — no need to refresh. The app is designed to run continuously on tablets in a kiosk-like setup, keeping the screen always on and ready for use.

![App Screenshot](screenshots/app-preview.png)

## Features

- **Real-time synchronization** — Check-ins sync instantly across all devices via WebSocket
- **Location & room filtering** — View users by specific location or room
- **Deep link support** — Open the app directly to a specific location via URL
- **Kiosk mode ready** — Screen stays on, designed for dedicated tablet use
- **Offline-resilient** — Automatic reconnection with exponential backoff

## Tech Stack

| Technology                   | Purpose                                             |
|------------------------------|-----------------------------------------------------|
| **Kotlin**                   | Primary language                                    |
| **Jetpack Compose**          | Modern declarative UI                               |
| **Material 3**               | Design system                                       |
| **Retrofit + OkHttp**        | REST API communication                              |
| **WebSocket**                | Real-time updates                                   |
| **Kotlin Coroutines & Flow** | Asynchronous programming                            |
| **Clean Architecture**       | Project structure (presentation/domain/data layers) |

## Troubleshooting

### WebSocket connection failures
- Press the retry button in the app
- Verify the WebSocket server is running

### Deep links not working
> **Note:** Deep links do not work with Chrome "Add to Home screen" shortcuts due to Google security measures
- Ensure the correct URL format: `https://example.com/checkin?location={id}&room={name}`
- Verify App Links are verified in device settings
- Check `manifestPlaceholders["deepLinkHost"]` matches your domain
- If issues persist, use Android Studio's App Links Assistant (Tools → App Links Assistant) for debugging

### APK not installing
- For Intune-enrolled tablets: APK should auto-download via Intune
- Updates must be installed manually via the Play Store — tablets are always in foreground and don't meet auto-update requirements
- Device must run Android 14+ (SDK 34 minimum)
- Enable "Install from unknown sources" if sideloading manually
- Uninstall any existing version with a different signature

### Gradle sync issues
- File > Invalidate Caches and Restart
- Verify Android SDK 35 is installed
- Check internet connection for dependency downloads

### Still have issues?
If the above steps didn't help, try these:
1. Have you tried turning it off and on again?
2. Has the backend server been updated? This could break API endpoints or WebSocket connections
3. Is the device connected to the internet?
4. Are you using the correct build variant (debug vs release)?

## Architecture

The project follows **Clean Architecture** with three main layers:

```
app/src/main/java/net/reacollege/reacheckin/
├── presentation/    # UI layer
│   ├── components/  # Reusable Compose components
│   ├── list/        # User list screen + ViewModel
│   ├── select/      # Room selection screen + ViewModel
│   └── splash/      # Splash/deep link handling
├── domain/          # Business logic layer
│   ├── model/       # Data models (User, Location)
│   ├── repository/  # Repository interfaces
│   └── usecase/     # Business logic use cases
├── data/            # Data layer
│   ├── api/         # Retrofit API definitions
│   ├── local/       # Local preferences
│   ├── repository/  # Repository implementations
│   └── websocket/   # WebSocket manager
├── ui/theme/        # Compose theming
└── utils/           # Utility classes
```

## API Documentation

The app communicates with a backend server via REST API and WebSocket.

### REST Endpoints

| Method | Endpoint                                 | Description                              |
|--------|------------------------------------------|------------------------------------------|
| `GET`  | `rooms.php`                              | Returns list of all locations and rooms  |
| `GET`  | `students.php?location={id}&room={name}` | Returns filtered list of users           |
| `GET`  | `student.php?id={userId}`                | Returns a single user by ID              |
| `POST` | `update-check.php`                       | Updates user check-in status (JSON body) |

### WebSocket

- **URL**: `wss://example.com:443/` (production) or `wss://dev.example.com:80/` (debug)
- **Message types**:
  - `checkbox-changed` — User check-in status changed
  - `checkout-all` — All users checked out
  - `ping` / `pong` — Keepalive mechanism

## Backend URL Configuration

If the backend server changes, update URLs in [`app/build.gradle.kts`](app/build.gradle.kts):

```kotlin
buildTypes {
    debug {
        buildConfigField("String", "API_BASE_URL", "\"https://dev.example.com/\"")
        buildConfigField("String", "WS_BASE_URL", "\"ws://dev.example.com:80/\"")
        manifestPlaceholders["deepLinkHost"] = "dev.example.com"
    }
    release {
        buildConfigField("String", "API_BASE_URL", "\"https://example.com/\"")
        buildConfigField("String", "WS_BASE_URL", "\"wss://example.com:443/\"")
        manifestPlaceholders["deepLinkHost"] = "example.com"
    }
}
```

These values are accessed via `BuildConfig` in:
- [`InitializeRetrofit.kt`](app/src/main/java/net/reacollege/reacheckin/data/api/InitializeRetrofit.kt) — REST API base URL
- [`WebSocketManager.kt`](app/src/main/java/net/reacollege/reacheckin/data/websocket/WebSocketManager.kt) — WebSocket URL

If REST endpoint paths change (e.g., `rooms.php` renamed), update them in:
- [`CheckinApi.kt`](app/src/main/java/net/reacollege/reacheckin/data/api/CheckinApi.kt) — Retrofit interface definitions

## Build Variants

| Variant     | API Server           | WebSocket Server           | Deep Link Host       |
|-------------|----------------------|----------------------------|----------------------|
| **debug**   | `dev.example.com` | `ws://dev.example.com:80/` | `dev.example.com` |
| **release** | `example.com`     | `wss://example.com:443/`   | `example.com`     |

> **Note:** There is never a reason to build a debug APK for deployment. The debug variant is only intended for use within Android Studio during development. Deploying a debug build will cause issues due to the signing certificate mismatch.

Release builds also enable:
- Code minification (ProGuard/R8)
- Resource shrinking
- Release signing

## Maintenance

> **⚠️ Important:** Before pushing any changes to production, you **must** increment `versionCode` by 1 and update `versionName` in [`app/build.gradle.kts`](app/build.gradle.kts). This ensures proper app updates on devices.

### Version Constraints

Some dependencies are **pinned** and should not be updated without testing on target devices:

In [`gradle/libs.versions.toml`](gradle/libs.versions.toml):
```toml
coreKtx = "1.12.0"        # DO NOT UPDATE — requires SDK 36
activityCompose = "1.8.2" # DO NOT UPDATE — requires SDK 36
```

These are locked because newer versions require Android SDK 36, but the target tablets run SDK 35.

### Updating Dependencies

1. **Compose BOM** — Update `composeBom` version for coordinated Compose updates
2. **Gradle wrapper** — Run `./gradlew wrapper --gradle-version=X.X`
3. **Android Gradle Plugin** — Update `agp` in `libs.versions.toml`
4. **Kotlin** — Update `kotlin` version (ensure Compose compatibility)

### Dependency Audit

Periodically check for security vulnerabilities:
```powershell
./gradlew dependencyUpdates
```


## Building the APK

### Prerequisites

1. **Install Android Studio**
   - Download from [developer.android.com/studio](https://developer.android.com/studio)
   - Run the installer and follow the setup wizard
   - Install the recommended SDK components when prompted

2. **Install Android SDK 35**
   - Open Android Studio → Settings → Languages & Frameworks → Android SDK
   - Check "Android 15.0 (VanillaIceCream)" (API 35)
   - Click Apply and wait for download

### Setup

1. **Clone or open the project**
   ```
   git clone https://github.com/Jan-Braaksma/ReaCheckInPublicPortfolio.git
   ```
   Or: File → Open → select the project folder

2. **Configure signing (optional for release builds)**
   
   Release builds can be signed with your own keystore for distribution:
   - Copy `keystore.properties.template` to `keystore.properties`
   - Fill in your keystore details (path, passwords, alias)
   - Create or use an existing keystore file
   
   **Note:** Signing is optional. Debug builds work without any keystore configuration.

3. **Sync Gradle**
   - Android Studio should prompt to sync automatically
   - Or: File → Sync Project with Gradle Files

### Build Release APK

**Via Android Studio:**
1. Select "release" build variant (bottom left corner or Build → Select Build Variant)
2. Open main menu (alt + \\)
3. Build → Generate Signed Bundle / APK
4. Select APK → Next
5. Choose your keystore and enter credentials → Next
6. Select "release" as the build variant → Create
7. Wait for the build to complete
8. A success prompt will appear with a "locate" button — click it to open the APK location

**Via command line:**
```powershell
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`