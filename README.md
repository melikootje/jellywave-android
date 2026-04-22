# JellyWave 🎵

A modern Android music player for Jellyfin servers with Material You 3.5 design, offline downloads, Rockbox/DAP support, and dual-mode recommendations.

## Features

### 🎨 UI/UX
- Material You 3.5 Expressive design with dynamic color
- Animated wavy progress slider with spring physics
- Edge-to-edge layout
- Smooth navigation transitions
- Dark/Light theme support

### 🎵 Playback
- Media3 ExoPlayer integration
- Codec auto-detection (FLAC, Opus, Vorbis, AAC, MP3, ALAC)
- Device profile adaptive streaming
- High-quality audio support
- Background playback with MediaSessionService

### 📚 Library Management
- Browse songs, albums, artists, playlists
- Instant mix generation
- Full-text search
- Favorite management
- Library filtering by artist/album

### 💾 Offline Support
- Download tracks for offline playback
- Artwork caching
- Selective download management
- Resume capability
- Bitrate selection

### 🎛️ Advanced Features
- Finamp-style playback queue with "Play Next"
- Smart shuffle preserving queue order
- Listening history tracking
- Dual-mode recommendations:
  - Live: MusicSeerr/SoulSync (Navidrome plugin)
  - Built-in: Collaborative filtering algorithm
- Synchronized lyrics support (LRCLIB fallback)
- Device codec capability detection
- DAP/Rockbox compatibility (armeabi-v7a)

## Tech Stack

### Core
- **Kotlin 2.0** - Primary language
- **Jetpack Compose 1.7-beta03** - UI framework
- **Material Design 3** - Design system
- **Android API 30-35** - Target platforms

### Playback
- **Media3 1.3.0** (ExoPlayer) - Audio playback
- **Media3 Session** - MediaSessionService

### Data
- **Room 2.6** - Local database
- **DataStore** - Preferences management
- **WorkManager 2.9** - Background tasks
- **Kotlin Coroutines** - Async operations

### Networking
- **Retrofit 2.11** - HTTP client
- **OkHttp 4.12** - HTTP layer
- **kotlinx.serialization** - JSON parsing
- **Jellyfin SDK** - Jellyfin integration (when available)

### Dependency Injection
- **Hilt 2.52** - DI framework
- **Dagger 2** - DI compiler

### UI Components
- **Coil 3** - Image loading
- **Timber** - Logging

## Architecture

### Clean Architecture Layers

```
presentation/          # UI & ViewModels
├── screens/          # Screen composables
├── components/       # Reusable UI components
├── viewmodels/       # ViewModel implementations
├── navigation/       # Navigation graph
└── theme/           # Material theme configuration

domain/              # Business logic
├── model/          # Domain entities
├── repository/     # Repository interfaces
├── worker/         # Background workers
└── settings/       # Settings management

data/               # Data access layer
├── entity/        # Room entities
├── database/      # Room DAO
├── repository/    # Repository implementations
├── remote/        # API clients
└── worker/        # WorkManager implementations

di/                # Dependency injection
├── *Module.kt     # Hilt modules
```

### Key Components

**ViewModels:**
- `AuthViewModel` - Server connection and authentication
- `HomeViewModel` - Home screen recommendations
- `LibraryViewModel` - Library browsing
- `PlayerViewModel` - Playback control
- `SettingsViewModel` - User preferences

**Repositories:**
- `MusicRepository` - Library access
- `RecommendationRepository` - Recommendations
- `LyricsRepository` - Lyrics fetching
- `DownloadRepository` - Offline downloads
- `ListeningHistoryRepository` - Playback history

**Services:**
- `JellyWaveMediaService` - MediaSessionService
- `DownloadWorker` - Background downloads
- `RecommendationRefreshWorker` - Recommendation refresh

## Building & Running

### Prerequisites
- Android SDK 30+ (Target SDK 35)
- Gradle 8.7+
- Kotlin 2.0
- Java 17+

### Build Flavors

Two product flavors available:

**Libre (F-Droid)**
```bash
./gradlew assembleLibreDebug
./gradlew bundleLibreRelease
```

**Proprietary (Chromecast)**
```bash
./gradlew assembleProprietaryDebug
./gradlew bundleProprietaryRelease
```

### ABI Splits

Supports multiple architectures:
- `arm64-v8a` - Modern Android devices
- `armeabi-v7a` - Older devices, Rockbox, DAPs
- `x86_64` - Emulators and tablets
- `universal` - All architectures (debug only)

### Install & Debug

**Interactive Setup (Recommended):**
```bash
bash setup.sh
# Choose option 7 (Full Setup)
```

**Manual Steps:**
```bash
# Build
export ANDROID_SDK_ROOT=/path/to/Android/Sdk
./gradlew assembleDebug

# Install
adb install app/build/outputs/apk/libre/debug/app-libre-universal-debug.apk

# View Logs
adb logcat -s com.jellywave:V
```

## Debugging

Complete debugging tools included:

- **`setup.sh`** - Interactive installation and debugging
- **`diagnose.sh`** - Quick health check
- **`capture_logs.sh`** - Real-time log capture
- **`README_DEBUG.md`** - Full debugging guide
- **`DEBUGGING.md`** - Troubleshooting reference
- **`DEBUG_QUICK_START.md`** - Quick commands

See [debugging documentation](README_DEBUG.md) for detailed instructions.

## Known Limitations

### Jellyfin SDK Status
The Jellyfin SDK (0.9.0) is not available in Maven Central or public repositories. Current implementation uses stub methods returning empty data.

**Stubbed Features:**
- ❌ Jellyfin server connection
- ❌ Music library loading
- ❌ Server authentication
- ❌ Live recommendations
- ❌ Lyrics from Jellyfin

**Workarounds:**
- Implementation includes extension points for SDK integration
- Room database allows local content management
- External API clients (MusicSeerr, SoulSync) functional when configured

### Not Yet Implemented
- [ ] Android Auto integration
- [ ] Chromecast support (Proprietary flavor only)
- [ ] Gapless playback
- [ ] ReplayGain
- [ ] Equalizer
- [ ] Scrobbling (Last.fm, ListenBrainz)
- [ ] Advanced search
- [ ] Playlist creation UI
- [ ] Widget support
- [ ] Backup/restore settings

## Project Structure

```
.
├── app/
│   ├── build.gradle.kts           # App module config
│   └── src/main/
│       ├── AndroidManifest.xml    # App metadata
│       ├── java/com/jellywave/
│       │   ├── presentation/       # UI & ViewModels
│       │   ├── domain/            # Business logic
│       │   ├── data/              # Data access
│       │   └── di/                # DI config
│       ├── res/
│       │   ├── values/            # Strings, colors, styles
│       │   ├── drawable/          # Icons
│       │   └── mipmap/            # App icon
│
├── build.gradle.kts               # Root build config
├── settings.gradle.kts            # Gradle settings
├── gradle/
│   └── wrapper/                   # Gradle wrapper
├── libs.versions.toml             # Dependency versions
│
├── setup.sh                       # Interactive setup
├── diagnose.sh                    # Diagnostics
├── capture_logs.sh               # Log capture
│
├── README.md                      # This file
├── README_DEBUG.md               # Debugging guide
└── .gitignore                    # Git ignore rules
```

## Configuration

### Build Variants

Edit `app/build.gradle.kts`:
```kotlin
flavorDimensions = listOf("store")

productFlavors {
    create("libre") {
        dimension = "store"
        applicationIdSuffix = ".libre"
    }
    create("proprietary") {
        dimension = "store"
        // Includes Chromecast dependencies
    }
}
```

### Dependencies

Centralized in `libs.versions.toml`:
```toml
[versions]
kotlin = "2.0.0"
agp = "8.6.0"
compose = "1.7-beta03"
hilt = "2.52"
room = "2.6"
media3 = "1.3.0"
```

Update versions here and references auto-update across build.

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -am 'Add feature'`
4. Push to the branch: `git push origin feature/your-feature`
5. Submit a pull request

## Development

### Code Style
- Kotlin conventions
- No star imports
- Max line length: 120 characters
- Use `suspend` for coroutines

### Testing
```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest

# Coverage
./gradlew jacocoTestReport
```

### Linting
```bash
# Lint checks
./gradlew lint

# Ktlint
./gradlew ktlintFormat
```

## License

This project is licensed under the **GNU General Public License v3.0**.

See [LICENSE](LICENSE) file for details.

Jellyfin server compatibility requires the Jellyfin SDK which may have separate licensing terms.

## Support

### Resources
- [Jellyfin Project](https://jellyfin.org/)
- [Android Developers](https://developer.android.com/)
- [Compose Documentation](https://developer.android.com/jetpack/compose)
- [Kotlin Documentation](https://kotlinlang.org/docs/)

### Issues
For bugs, feature requests, or questions:
1. Check existing issues
2. Provide detailed reproduction steps
3. Include device info, Android version, logs
4. Use debugging tools: `bash diagnose.sh`

## Roadmap

### Phase 1: Core (Current)
- [x] UI screens and navigation
- [x] Database schema
- [x] ExoPlayer integration
- [x] Material You theme
- [ ] Jellyfin SDK integration

### Phase 2: Functionality
- [ ] Actual music loading
- [ ] Playback without stub
- [ ] Recommendation engine
- [ ] Offline download management

### Phase 3: Polish
- [ ] Performance optimization
- [ ] Comprehensive testing
- [ ] Android Auto support
- [ ] Chromecast support

### Phase 4: Features
- [ ] Advanced playback (gapless, crossfade)
- [ ] Audio processing (EQ, ReplayGain)
- [ ] Statistics and scrobbling
- [ ] Widget support

## Credits

Built with ❤️ using:
- Jetpack Compose
- Material Design 3
- Media3 ExoPlayer
- Room Database
- Hilt DI

## Changelog

### v0.1.0 (Initial Release)
- Initial project setup
- Material You 3.5 UI
- ExoPlayer integration
- Room database
- Hilt dependency injection
- Offline mode support
- Settings management
- Debugging tools

---

**Status:** 🚧 In Development  
**Min SDK:** API 30  
**Target SDK:** API 35  
**Language:** Kotlin 2.0  
**Last Updated:** April 2026
