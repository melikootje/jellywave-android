package com.jellywave.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.util.UUID

/**
 * Represents a Jellyfin server connection.
 * Supports multiple servers for user switching.
 */
@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey
    val id: UUID,
    val name: String,
    val url: String,
    val version: String = "",
    val isActive: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val lastSyncAt: Instant? = null
)

/**
 * Represents a Jellyfin user account on a server.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: UUID,
    val serverId: UUID,
    val name: String,
    val accessToken: String,
    val primaryImageUrl: String? = null,
    val isActive: Boolean = false,
    val createdAt: Instant = Instant.now(),
    val lastAuthAt: Instant? = null
)

/**
 * Tracks downloaded items for offline playback.
 */
@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey
    val itemId: UUID,
    val serverId: UUID,
    val itemName: String,
    val artistName: String?,
    val albumName: String?,
    val status: DownloadStatus = DownloadStatus.PENDING,
    val localPath: String?,
    val artworkLocalPath: String?,
    val bitrateKbps: Int?,
    val fileSizeBytes: Long?,
    val enqueuedAt: Instant = Instant.now(),
    val completedAt: Instant? = null
)

enum class DownloadStatus {
    PENDING, IN_PROGRESS, COMPLETED, FAILED, PAUSED
}

/**
 * Caches lyrics for offline access.
 */
@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey
    val itemId: UUID,
    val serverId: UUID,
    val content: String, // LRC format or plain text
    val isFromServer: Boolean, // true = Jellyfin, false = LRCLIB
    val fetchedAt: Instant = Instant.now()
)

/**
 * Tracks user's listening history for recommendations.
 */
@Entity(tableName = "listening_history")
data class ListeningHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemId: UUID,
    val serverId: UUID,
    val itemName: String,
    val artistName: String? = null,
    val albumName: String? = null,
    val genre: String? = null,
    val playedAt: Instant = Instant.now(),
    val durationMs: Long? = null,
    val positionMs: Long? = null // how far played
)

/**
 * Stores generated recommendations.
 */
@Entity(tableName = "recommendations")
data class RecommendationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "because_you_listen_to", "daily_mix", "similar_artist"
    val title: String,
    val description: String? = null,
    val seedItemId: UUID? = null,
    val seedItemName: String? = null,
    val generatedAt: Instant = Instant.now()
)

/**
 * Individual items within a recommendation.
 */
@Entity(tableName = "recommendation_items")
data class RecommendationItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recommendationId: Long,
    val itemId: UUID,
    val position: Int,
    val reason: String? = null // "Similar to X"
)
