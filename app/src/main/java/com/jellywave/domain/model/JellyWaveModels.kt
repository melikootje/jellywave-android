package com.jellywave.domain.model

import java.util.UUID

// ─────────────────────────── Core Enums ───────────────────────────────

enum class JellyWaveItemType { SONG, ALBUM, ARTIST, PLAYLIST, GENRE }

enum class RepeatMode { NONE, ONE, ALL }

enum class ShuffleMode { NONE, SHUFFLED }

enum class PlaybackQuality(val displayName: String, val maxBitrateKbps: Int?) {
    ORIGINAL("Original (no transcode)", null),
    HIGH("High (320 kbps)", 320),
    MEDIUM("Medium (192 kbps)", 192),
    LOW("Low (96 kbps)", 96),
    MINIMUM("Minimum (64 kbps)", 64)
}

enum class HomeSectionType {
    RECENTLY_PLAYED,
    BECAUSE_YOU_LISTEN_TO,
    DAILY_MIX,
    RECENTLY_ADDED,
    MOST_PLAYED,
    INSTANT_RADIO
}

// ─────────────────────────── Core Media Item ──────────────────────────

/**
 * Universal domain model for any Jellyfin media item.
 * Maps from Jellyfin's BaseItemDto.
 */
data class JellyWaveMediaItem(
    val id: UUID,
    val serverId: UUID,
    val name: String,
    val type: JellyWaveItemType,
    val artistName: String? = null,
    val albumArtistName: String? = null,
    val albumName: String? = null,
    val albumId: UUID? = null,
    val artistId: UUID? = null,
    // Composed by JellyfinApiManager: <baseUrl>/Items/<id>/Images/Primary
    val primaryImageUrl: String? = null,
    val durationMs: Long? = null,
    val year: Int? = null,
    val genres: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val indexNumber: Int? = null,      // Track number
    val discNumber: Int? = null,
    val isDownloaded: Boolean = false,
    val downloadPath: String? = null,
    val container: String? = null,     // "flac", "mp3", "opus" etc.
    val bitrate: Int? = null,
    val sampleRate: Int? = null,
    val channels: Int? = null
)

// ─────────────────────────── Queue ────────────────────────────────────

/**
 * A single slot in the playback queue.
 * queueId is a monotonically increasing unique id per slot (not item id).
 * isInserted=true means this was "Play Next"-inserted, not shuffled in.
 */
data class QueueItem(
    val mediaItem: JellyWaveMediaItem,
    val queueId: Long,
    val isInserted: Boolean = false
)

// ─────────────────────────── Playback State ───────────────────────────

data class JellyWavePlaybackState(
    val currentItem: JellyWaveMediaItem? = null,
    val queue: List<QueueItem> = emptyList(),
    val currentQueueIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val shuffleMode: ShuffleMode = ShuffleMode.NONE,
    val volume: Float = 1f,
    val speed: Float = 1f,
    val sleepTimerRemainingMs: Long? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f

    val hasNext: Boolean
        get() = currentQueueIndex < queue.size - 1

    val hasPrevious: Boolean
        get() = currentQueueIndex > 0
}

// ─────────────────────────── Lyrics ───────────────────────────────────

data class LyricsLine(
    val timestampMs: Long,
    val text: String
)

data class JellyWaveLyrics(
    val itemId: UUID,
    val lines: List<LyricsLine>,
    val isSynced: Boolean    // LRC format with timestamps vs. plain text
)

// ─────────────────────────── Recommendations / Home ───────────────────

data class HomeSection(
    val type: HomeSectionType,
    val title: String,
    val description: String? = null,
    val items: List<JellyWaveMediaItem>,
    val seedArtistName: String? = null   // "Because you listen to X"
)

data class DailyMix(
    val id: Long,
    val title: String,
    val coverImageUrl: String?,
    val items: List<JellyWaveMediaItem>,
    val seedGenre: String?,
    val seedArtistName: String?
)

// ─────────────────────────── Server / Auth ────────────────────────────

data class JellyWaveServer(
    val id: UUID,
    val name: String,
    val url: String,
    val version: String = ""
)

data class JellyWaveUser(
    val id: UUID,
    val name: String,
    val serverId: UUID,
    val accessToken: String,
    val imageUrl: String? = null
)

data class QuickConnectState(
    val secret: String,
    val code: String,
    val isAuthenticated: Boolean = false
)

// ─────────────────────────── Offline ──────────────────────────────────

data class OfflineStatus(
    val isNetworkAvailable: Boolean,
    val isForcedOffline: Boolean
) {
    val isOffline: Boolean get() = !isNetworkAvailable || isForcedOffline
}

// ─────────────────────────── Artist Image ─────────────────────────────

data class ArtistImageResult(
    val imageUrl: String?,
    val source: ArtistImageSource
)

enum class ArtistImageSource { JELLYFIN, DEEZER, PLACEHOLDER }

// ─────────────────────────── Search ───────────────────────────────────

data class SearchResults(
    val songs: List<JellyWaveMediaItem> = emptyList(),
    val albums: List<JellyWaveMediaItem> = emptyList(),
    val artists: List<JellyWaveMediaItem> = emptyList(),
    val playlists: List<JellyWaveMediaItem> = emptyList()
)

// ─────────────────────────── Statistics ───────────────────────────────

data class ListeningStats(
    val totalPlayTimeMs: Long,
    val topArtists: List<Pair<String, Int>>,     // name to playCount
    val topAlbums: List<Pair<String, Int>>,
    val topGenres: List<Pair<String, Int>>,
    val recentPlays: List<JellyWaveMediaItem>
)
