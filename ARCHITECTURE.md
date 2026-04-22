# Architecture & Design

JellyWave follows Clean Architecture principles with clear separation of concerns across three main layers.

## Architecture Layers

```
┌─────────────────────────────────────────┐
│     Presentation Layer (UI)             │
│  Activities, Screens, ViewModels        │
└─────────────────────────────────────────┘
              ↓↑
┌─────────────────────────────────────────┐
│     Domain Layer (Business Logic)       │
│  Models, Repositories (Interfaces)      │
└─────────────────────────────────────────┘
              ↓↑
┌─────────────────────────────────────────┐
│     Data Layer (Data Access)            │
│  Database, APIs, Repository Impl        │
└─────────────────────────────────────────┘
```

## Module Structure

### `presentation/`

UI components using Jetpack Compose with Material Design 3.

```
presentation/
├── screens/              # Full-screen composables
│   ├── HomeScreen.kt    # Home with recommendations
│   ├── LibraryScreen.kt # Library browsing
│   ├── PlayerScreen.kt  # Full player
│   ├── LoginScreen.kt   # Authentication
│   └── SettingsScreen.kt
├── components/          # Reusable UI components
│   ├── WavyMusicSlider.kt
│   ├── MiniPlayer.kt
│   ├── PlaybackControls.kt
│   └── ...
├── viewmodels/          # ViewModel implementations
│   ├── PlayerViewModel.kt
│   ├── LibraryViewModel.kt
│   └── ...
├── navigation/          # Navigation graph & routing
│   └── JellyWaveNavGraph.kt
├── theme/              # Material theme
│   └── Theme.kt
└── MainActivity.kt     # Entry point
```

**Key Patterns:**
- `@Composable` functions for UI
- `ViewModel` with `StateFlow<UiState>`
- Navigation using `NavHost`
- Material 3 components and theming

### `domain/`

Business logic and contracts.

```
domain/
├── model/              # Domain entities
│   └── JellyWaveModels.kt
│       ├── JellyWaveMediaItem
│       ├── PlaybackState
│       ├── HomeSection
│       ├── Download
│       └── ...
├── repository/        # Repository interfaces
│   ├── MusicRepository
│   ├── RecommendationRepository
│   └── LyricsRepository
├── settings/          # Settings interfaces
│   └── SettingsManager
├── download/         # Download logic
│   └── DownloadCompletionReceiver
└── worker/          # Background task interfaces
    └── RecommendationRefreshWorker
```

**Key Patterns:**
- Data classes for immutability
- Repository interfaces for abstraction
- Coroutine suspension for async ops

### `data/`

Data access implementation.

```
data/
├── entity/             # Room entities
│   └── Entities.kt
│       ├── ServerEntity
│       ├── UserEntity
│       ├── DownloadEntity
│       └── ...
├── database/          # Room DAOs
│   ├── Daos.kt
│   ├── DatabaseConverters.kt
│   └── JellyWaveDatabase.kt
├── remote/            # API clients (Retrofit)
│   ├── JellyfinApiManager
│   ├── MusicSeerrApi.kt
│   ├── SoulSyncApi.kt
│   ├── ListenBrainzApi.kt
│   └── ...
├── repository/        # Repository implementations
│   ├── MusicRepository.kt
│   ├── RecommendationRepository.kt
│   └── ...
└── worker/           # WorkManager implementations
    ├── DownloadWorker.kt
    └── RecommendationRefreshWorker.kt
```

**Key Patterns:**
- Room for local persistence
- Retrofit for HTTP
- TypeConverters for complex types
- WorkManager for background tasks

### `di/`

Hilt dependency injection modules.

```
di/
├── DatabaseModule.kt        # Database bindings
├── NetworkModule.kt         # Retrofit/OkHttp
├── PlaybackModule.kt        # ExoPlayer/MediaController
├── RepositoryModule.kt      # Repository bindings
├── JellyfinModule.kt        # Jellyfin SDK
├── MediaControllerModule.kt # MediaController
└── PreferencesModule.kt     # DataStore
```

**Key Patterns:**
- `@Module` for Hilt configuration
- `@Provides` for complex object creation
- `@Binds` for interface binding
- Proper scope management (Singleton, ViewModelScoped)

## Data Flow

### Music Playback Flow

```
LibraryScreen
    ↓
LibraryViewModel
    ↓
MusicRepository.getAlbum(id)
    ↓
┌─────────────────┐
│  Local (Room)   │ ← Cache
│  Database       │
└─────────────────┘
    ↓
PlayerViewModel
    ↓
JellyWaveMediaService
    ↓
ExoPlayer
    ↓
Device Audio Output
```

### Recommendation Flow

```
HomeScreen
    ↓
HomeViewModel
    ↓
RecommendationRepository.getHomeSections()
    ├─→ MusicSeerr API (if enabled)
    ├─→ SoulSync API (if enabled)
    └─→ Local recommendations (Collaborative Filtering)
    ↓
HomeScreen (re-render)
```

### Download Flow

```
LibraryScreen
    ↓
User taps "Download"
    ↓
DownloadRepository.addDownload()
    ↓
WorkManager.enqueueDownload()
    ↓
DownloadWorker executes in background
    ├─→ Download file from Jellyfin
    ├─→ Download artwork
    └─→ Save to local storage
    ↓
DownloadCompletionReceiver
    ↓
Update DownloadEntity status
    ↓
LibraryScreen observes changes
```

## Design Patterns

### StateFlow Pattern (MVVM)

```kotlin
// ViewModel
class PlayerViewModel {
    private val _uiState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val uiState: StateFlow<PlaybackState> = _uiState.asStateFlow()
    
    fun play(item: JellyWaveMediaItem) {
        _uiState.value = PlaybackState.Playing(item)
    }
}

// Composable
@Composable
fun PlayerScreen(viewModel: PlayerViewModel) {
    val state by viewModel.uiState.collectAsState()
    PlayerContent(state)
}
```

### Repository Pattern

```kotlin
// Interface (Domain)
interface MusicRepository {
    suspend fun getAlbum(id: String): JellyWaveAlbum?
}

// Implementation (Data)
class MusicRepositoryImpl(
    private val jellyfin: JellyfinApiManager,
    private val database: JellyWaveDatabase
) : MusicRepository {
    override suspend fun getAlbum(id: String): JellyWaveAlbum? {
        return database.albumDao().getById(id)
            ?.toDomain()
    }
}
```

### Dependency Injection (Hilt)

```kotlin
@HiltAndroidApp
class JellyWaveApp : Application()

@AndroidEntryPoint
class MainActivity : ComponentActivity()

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Singleton
    @Provides
    fun provideDatabase(app: Application): JellyWaveDatabase {
        return Room.databaseBuilder(
            app,
            JellyWaveDatabase::class.java,
            "jellywave.db"
        ).build()
    }
}
```

## Component Lifecycle

### Activity Lifecycle
```
onCreate() → onStart() → onResume() → [User Interaction]
    ↓              ↓          ↓
onCreate effects, theme setup, database init
```

### Service Lifecycle (MediaSessionService)
```
onStartCommand() → onDestroy()
    ↓
ExoPlayer initialization
MediaSession setup
Notification management
```

### ViewModel Lifecycle
```
Created → [collect StateFlow] → Cleared
   ↓
Repository calls
Event handling
State management
```

## Threading Model

### Main Thread (UI)
- Composable rendering
- ViewModel updates
- State changes
- Navigation

### Coroutine Dispatchers
```kotlin
// Default (CPU-intensive)
withContext(Dispatchers.Default) {
    // Heavy computation
}

// IO (Database, Network)
withContext(Dispatchers.IO) {
    database.query()
    api.fetch()
}

// Main (UI updates)
withContext(Dispatchers.Main) {
    viewModel.updateState()
}
```

### Background (WorkManager)
- Download jobs
- Recommendation refresh
- Periodic tasks

## State Management

### Global State
- Authentication (Datastore + Hilt)
- User preferences
- Logged-in user info

### Screen State
- Current playback item
- Library view state
- Search results
- UI flags (loading, error)

### Transient State
- Scroll position
- Text input
- Animation states

## Database Schema

### Core Tables

**ServerEntity** - Jellyfin server config
```
id (PK)
name
url
certificateThumbprint
...
```

**UserEntity** - User account
```
id (PK)
serverId (FK)
name
token
...
```

**DownloadEntity** - Downloaded tracks
```
itemId (PK)
serverId
status (enum)
localPath
completedAt
...
```

**LyricsEntity** - Cached lyrics
```
itemId (PK)
source
content
...
```

**RecommendationEntity** - Recommendation batches
```
id (PK)
type
timestamp
...
```

## Error Handling

### Network Errors
```kotlin
try {
    val album = repository.getAlbum(id)
} catch (e: IOException) {
    // Network error - show offline message
    _uiState.value = UiState.OfflineMode
} catch (e: ApiException) {
    // Server error - show retry button
    _uiState.value = UiState.Error(e.message)
}
```

### Database Errors
```kotlin
try {
    database.albumDao().insert(album)
} catch (e: SQLiteException) {
    // Database error - log and notify
    Timber.e(e, "Database write failed")
}
```

### Validation
```kotlin
require(url.startsWith("http")) { "Invalid URL format" }
check(isLoggedIn) { "Not authenticated" }
```

## Testing Strategy

### Unit Tests
- ViewModel logic
- Repository behavior
- Utility functions
- Data transformations

### Integration Tests
- Database queries
- API responses
- State flows
- Navigation

### UI Tests
- Screen rendering
- User interactions
- State updates
- Animations

### Example
```kotlin
@Test
fun testPlayerViewModelPlayPause() = runTest {
    val viewModel = PlayerViewModel(repository)
    viewModel.play(mockItem)
    
    val state = viewModel.uiState.first()
    assertEquals(PlaybackState.Playing, state)
}
```

## Performance Considerations

### Memory
- Image caching with Coil
- Database result pagination
- ViewModel scope cleanup

### CPU
- Lazy composition
- Efficient recomposition
- Background thread workers

### Battery
- Wake lock management
- Efficient network batching
- Reasonable refresh rates

### Storage
- Selective download
- Artwork caching
- Database pruning

---

For implementation details, see specific module documentation and inline code comments.
