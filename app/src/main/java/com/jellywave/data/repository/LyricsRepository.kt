package com.jellywave.data.repository

import com.jellywave.data.database.LyricsDao
import com.jellywave.data.entity.LyricsEntity
import com.jellywave.data.remote.LrclibApi
import com.jellywave.domain.model.JellyWaveLyrics
import com.jellywave.domain.model.LyricsLine
import com.jellywave.domain.playback.JellyfinApiManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LyricsRepository @Inject constructor(
    private val jellyfinApiManager: JellyfinApiManager,
    private val lrclibApi: LrclibApi,
    private val lyricsDao: LyricsDao
) {

    /**
     * Stub implementation (Jellyfin SDK not available).
     * In production, would fetch from Jellyfin server or LRCLIB API.
     */
    suspend fun getLyrics(
        itemId: UUID,
        trackName: String,
        artistName: String?,
        albumName: String?
    ): JellyWaveLyrics? {
        Timber.d("getLyrics: Jellyfin SDK stub - returning null")
        return null
    }

    suspend fun cacheLyrics(itemId: UUID, lyrics: JellyWaveLyrics, fromServer: Boolean) {
        Timber.d("cacheLyrics: stub")
    }

    private suspend fun tryFetchFromJellyfin(itemId: UUID): JellyWaveLyrics? {
        return null
    }

    private suspend fun tryFetchFromLrclib(
        itemId: UUID,
        trackName: String,
        artistName: String?,
        albumName: String?
    ): JellyWaveLyrics? {
        return null
    }

    private fun parseCachedLyrics(entity: LyricsEntity): JellyWaveLyrics? {
        return null
    }

    suspend fun saveLyricsOverride(itemId: UUID, content: String) {
        Timber.d("saveLyricsOverride: stub")
    }
}
