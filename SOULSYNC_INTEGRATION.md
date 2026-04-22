# SoulSync Integration — Dual Recommendation Engine

## Overview

JellyWave now supports **three recommendation sources** with a user-selectable toggle:

1. **MUSICSEERR** — Live MusicSeerr instance (FastAPI + ListenBrainz + Last.fm)
2. **SOULSYNC** — Live SoulSync instance (Navidrome plugin + Spotify-like algorithm)
3. **BUILTIN** — Local ListenBrainz-based algorithm (fallback, always available)

Users can switch between services in **Settings → Recommendations** via a segmented chip selector.

---

## Architecture

### Data Layer

**New File: `data/remote/SoulSyncApi.kt`**
- SoulSync API interface (Retrofit-based)
- Endpoints: `/api/soulsync/homepage`, `/api/soulsync/recommendations`, `/api/soulsync/similar`
- Response models: `SoulSyncHomepage`, `SoulSyncSection`, `SoulSyncArtist`, `SoulSyncRecommendations`
- `SoulSyncApiFactory` — creates dynamic API instances with any base URL
- `testConnection(baseUrl)` — validates server connectivity

**Updated: `data/repository/RecommendationRepository.kt`**
- Added `SoulSyncApiFactory` injection
- Updated `companion object` with new keys:
  - `RECOMMENDATION_SERVICE_KEY` — selected service ("MUSICSEERR", "SOULSYNC", "BUILTIN")
  - `SOULSYNC_URL_KEY` — SoulSync server URL
  - `SOULSYNC_ENABLED_KEY` — SoulSync enable flag
- Modified `getHomeSections()` to route based on `RECOMMENDATION_SERVICE`:
  ```kotlin
  when {
      service == "MUSICSEERR" && musicSeerrEnabled && !musicSeerrUrl.isNullOrBlank() -> getHomeSectionsFromMusicSeerr()
      service == "SOULSYNC" && soulSyncEnabled && !soulSyncUrl.isNullOrBlank() -> getHomeSectionsFromSoulSync()
      else -> getHomeSectionsBuiltIn()
  }
  ```
- New method: `getHomeSectionsFromSoulSync(url, serverId)` — fetches sections from SoulSync, maps artists to Jellyfin items
- New method: `mapSectionTypeFromSoulSync(id)` — converts SoulSync section IDs to `HomeSectionType` (recent→RECENTLY_PLAYED, etc.)

**Updated: `domain/settings/AppSettingsRepository.kt`**
- Added DataStore preferences:
  - `RECOMMENDATION_SERVICE` (string)
  - `SOULSYNC_ENABLED` (boolean)
  - `SOULSYNC_URL` (string)
- Added Flow properties:
  - `recommendationService`
  - `soulSyncEnabled`
  - `soulSyncUrl`

### Presentation Layer

**Updated: `presentation/viewmodel/SettingsViewModel.kt`**
- Expanded `SettingsUiState` with:
  - `recommendationService: String`
  - `soulSyncEnabled: Boolean`
  - `soulSyncUrl: String`
  - `soulSyncStatus: String?`
- Injected `SoulSyncApiFactory`
- New methods:
  - `setRecommendationService(service)` — persist service choice
  - `setSoulSyncEnabled(enabled)` — toggle SoulSync (auto-selects service)
  - `setSoulSyncUrl(url)` — persist URL
  - `testSoulSync()` — validate connection and report status
- Updated `setMusicSeerrEnabled()` to auto-select MUSICSEERR service

**Updated: `presentation/ui/screen/settings/SettingsScreen.kt`**
- Added imports: `FilterChip`, `horizontalScroll`, `wrapContentWidth`
- New **Recommendations** section header with service selector:
  - Horizontal scrollable row of FilterChips: BUILTIN, MUSICSEERR, SOULSYNC
  - User toggles selection → updates `recommendationService` preference
- **MusicSeerr Configuration** section (only shown if `recommendationService == "MUSICSEERR"`):
  - Enable toggle, URL input, test button, connection status
- **SoulSync Configuration** section (only shown if `recommendationService == "SOULSYNC"`):
  - Enable toggle, URL input, test button, connection status
- Conditional visibility ensures clean UI (no clutter from unused service configs)

### DI Layer

**Updated: `di/NetworkModule.kt`**
- Added import: `SoulSyncApiFactory`
- New provider: `provideSoulSyncApiFactory(okHttpClient, json): SoulSyncApiFactory`
- Follows same pattern as MusicSeerr: @Provides, @Singleton, shared JSON serializer

---

## User Flow

1. **User opens Settings → Recommendations**
   - Sees chip selector: [BUILTIN] [MUSICSEERR] [SOULSYNC]
   - Currently selected service is highlighted

2. **User selects MUSICSEERR**
   - Shows MusicSeerr Configuration section
   - Can enter URL (e.g., `http://192.168.1.50:5055`)
   - Can test connection (→ calls `musicSeerrApiFactory.testConnection()`)
   - On next app restart or manual home refresh, recommendations load from MusicSeerr

3. **User selects SOULSYNC**
   - Shows SoulSync Configuration section
   - Can enter Navidrome SoulSync plugin URL (e.g., `http://navidrome:4533`)
   - Can test connection (→ calls `soulSyncApiFactory.testConnection()`)
   - On next refresh, recommendations load from SoulSync

4. **User selects BUILTIN**
   - No configuration needed
   - Recommendations generated from local listening history + ListenBrainz MBID enrichment
   - Always works (no network dependency)

5. **Recommendations Load Failure**
   - If selected service unavailable, `RecommendationRepository` catches exception and falls back to `getHomeSectionsBuiltIn()`
   - User sees local recommendations + error in logs
   - No app crash

---

## Service Comparison

| Feature | MusicSeerr | SoulSync | Built-in |
|---------|------------|----------|----------|
| **Source** | FastAPI server | Navidrome plugin | Local DB + ListenBrainz |
| **Data** | ListenBrainz + Last.fm + MBrainz | Spotify-like taste ML | Jellyfin history + MBID |
| **Setup** | Separate Docker/VM | Navidrome plugin add-on | None (always available) |
| **Latency** | Network + server | Network + server | Instant (local) |
| **Offline** | ❌ No | ❌ No | ✅ Yes |
| **Best for** | Personalized, data-rich | Sophisticated taste analysis | Lightweight, reliable fallback |

---

## API Specifications

### SoulSync Endpoints

**GET `/api/soulsync/homepage`**
```json
{
  "sections": [
    {
      "id": "trending",
      "title": "Trending Now",
      "description": null,
      "artists": [
        {
          "id": "artist-uuid",
          "name": "Artist Name",
          "coverArt": "/rest/getCoverArt.view?id=...",
          "albumCount": 5
        }
      ]
    }
  ]
}
```

**GET `/api/soulsync/recommendations?artists=id1,id2&limit=50`**
```json
{
  "artists": [...],
  "seedArtist": "Seed Artist Name"
}
```

**GET `/api/soulsync/similar?id=artist-id&limit=20`**
```json
[
  {
    "id": "...",
    "name": "...",
    "coverArt": "...",
    "albumCount": 0
  }
]
```

---

## Code Changes Summary

| File | Changes |
|------|---------|
| `data/remote/SoulSyncApi.kt` | NEW: Complete SoulSync API + factory |
| `data/repository/RecommendationRepository.kt` | Added SoulSync routing, import, factory injection, two new methods |
| `domain/settings/AppSettingsRepository.kt` | Added 4 new DataStore keys + 3 Flow properties |
| `presentation/viewmodel/SettingsViewModel.kt` | Added SoulSync fields to state, injection, 4 new methods, updated init + MusicSeerr method |
| `presentation/ui/screen/settings/SettingsScreen.kt` | Added service selector chips, conditional section visibility, new imports |
| `di/NetworkModule.kt` | Added SoulSync factory provider |
| `data/remote/MusicSeerrApi.kt` | Added `testConnection()` method, added Timber import |

**Total new/modified files: 7**  
**No breaking changes** — existing MusicSeerr logic preserved, BUILTIN always available as fallback.

---

## Testing Checklist

- [ ] App builds without errors
- [ ] Settings → Recommendations shows three service chips
- [ ] Selecting MUSICSEERR shows MusicSeerr config, test succeeds/fails appropriately
- [ ] Selecting SOULSYNC shows SoulSync config, test succeeds/fails appropriately
- [ ] Selecting BUILTIN hides both, loads built-in recommendations
- [ ] Toggling between services persists selection
- [ ] Home screen recommendations reflect selected service
- [ ] Service unavailability falls back to built-in gracefully
- [ ] Offline mode: only BUILTIN recommendations available (MusicSeerr/SoulSync disabled)

---

## Future Enhancements

- [ ] Service status indicator on Home screen (green/yellow/red dot for connectivity)
- [ ] Cacheable recommendations (pre-fetch in background via WorkManager)
- [ ] Hybrid mode: merge MUSICSEERR + SOULSYNC recommendations
- [ ] User-weighted service blending (e.g., 70% MusicSeerr + 30% SOULSYNC)
- [ ] Per-section service override (e.g., daily mix from MUSICSEERR, trends from SOULSYNC)
