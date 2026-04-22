package com.jellywave.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

// ─── Response models ──────────────────────────────────────────────────

@Serializable
data class LrclibSearchResult(
    @SerialName("id") val id: Int,
    @SerialName("trackName") val trackName: String,
    @SerialName("artistName") val artistName: String,
    @SerialName("albumName") val albumName: String? = null,
    @SerialName("duration") val durationSec: Double? = null,
    @SerialName("instrumental") val instrumental: Boolean = false,
    @SerialName("syncedLyrics") val syncedLyrics: String? = null,  // LRC format
    @SerialName("plainLyrics") val plainLyrics: String? = null
)

// ─── API interface ────────────────────────────────────────────────────

interface LrclibApi {

    /**
     * Search LRCLIB for lyrics by track/artist/album.
     * Returns a list of matching results.
     * https://lrclib.net/api/search
     */
    @GET("api/search")
    suspend fun searchLyrics(
        @Query("track_name") trackName: String,
        @Query("artist_name") artistName: String? = null,
        @Query("album_name") albumName: String? = null,
        @Query("q") query: String? = null
    ): List<LrclibSearchResult>

    /**
     * Get lyrics by LRCLIB ID.
     * https://lrclib.net/api/get/{id}
     */
    @GET("api/get/{id}")
    suspend fun getLyricsById(
        @retrofit2.http.Path("id") id: Int
    ): LrclibSearchResult
}
