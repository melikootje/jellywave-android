package com.jellywave.domain.playback

import com.jellywave.domain.model.JellyWaveMediaItem
import timber.log.Timber
import java.util.UUID
import javax.inject.Singleton

/**
 * Stub Jellyfin API Manager (SDK not available in standard repos).
 * Provides mock implementations to allow app compilation and testing.
 */
@Singleton
object JellyfinApiManager {

    fun connectToServer(serverUrl: String, accessToken: String, userId: UUID) {
        Timber.d("connectToServer: Jellyfin SDK stub")
    }

    suspend fun testServerConnection(serverUrl: String): Pair<String, String> {
        Timber.d("testServerConnection: Jellyfin SDK stub")
        return Pair("Jellyfin", "")
    }

    suspend fun authenticate(
        serverUrl: String,
        username: String,
        password: String
    ): Pair<UUID, String> {
        Timber.d("authenticate: Jellyfin SDK stub")
        return Pair(UUID.randomUUID(), "stub_token")
    }

    suspend fun initiateQuickConnect(serverUrl: String): Pair<String, String> {
        Timber.d("initiateQuickConnect: Jellyfin SDK stub")
        return Pair("stub_secret", "XXXX")
    }

    suspend fun checkQuickConnect(serverUrl: String, secret: String): Boolean {
        Timber.d("checkQuickConnect: Jellyfin SDK stub")
        return false
    }

    suspend fun authenticateWithQuickConnect(
        serverUrl: String,
        secret: String
    ): Pair<UUID, String> {
        Timber.d("authenticateWithQuickConnect: Jellyfin SDK stub")
        return Pair(UUID.randomUUID(), "stub_token")
    }

    fun primaryImageUrl(itemId: UUID, size: Int = 400): String {
        Timber.d("primaryImageUrl: Jellyfin SDK stub")
        return ""
    }

    fun backdropImageUrl(itemId: UUID): String {
        Timber.d("backdropImageUrl: Jellyfin SDK stub")
        return ""
    }

    fun audioStreamUrl(
        itemId: UUID,
        maxBitrateKbps: Int? = null,
        container: String = ""
    ): String {
        Timber.d("audioStreamUrl: Jellyfin SDK stub")
        return ""
    }
}
