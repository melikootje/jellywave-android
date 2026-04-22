package com.jellywave.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber

// ─── Response models ──────────────────────────────────────────────────

@Serializable
data class MusicSeerrHomepageResponse(
    @SerialName("sections") val sections: List<MusicSeerrSection> = emptyList()
)

@Serializable
data class MusicSeerrSection(
    @SerialName("type") val type: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("seed_artist_name") val seedArtistName: String? = null,
    @SerialName("items") val items: List<MusicSeerrItem> = emptyList()
)

@Serializable
data class MusicSeerrItem(
    @SerialName("mbid") val mbid: String? = null,
    @SerialName("artist_name") val artistName: String,
    @SerialName("album_name") val albumName: String? = null,
    @SerialName("reason") val reason: String? = null
)

@Serializable
data class MusicSeerrRadioResponse(
    @SerialName("tracks") val tracks: List<MusicSeerrTrack> = emptyList()
)

@Serializable
data class MusicSeerrTrack(
    @SerialName("artist_name") val artistName: String,
    @SerialName("track_name") val trackName: String,
    @SerialName("release_mbid") val releaseMbid: String? = null
)

@Serializable
data class MusicSeerrSimilarArtistsResponse(
    @SerialName("artists") val artists: List<MusicSeerrSimilarArtist> = emptyList()
)

@Serializable
data class MusicSeerrSimilarArtist(
    @SerialName("artist_name") val artistName: String,
    @SerialName("mbid") val mbid: String? = null,
    @SerialName("score") val score: Double = 0.0
)

// ─── API interface ────────────────────────────────────────────────────

/**
 * Client for an optionally self-hosted MusicSeerr instance.
 * The base URL is user-configured at runtime via [MusicSeerrApiFactory].
 */
interface MusicSeerrApi {

    /**
     * GET /api/v1/discover/homepage
     * Returns personalised homepage sections from MusicSeerr.
     */
    @GET("api/v1/discover/homepage")
    suspend fun getHomepage(): MusicSeerrHomepageResponse

    /**
     * GET /api/v1/discover/radio
     * Seed-based radio queue for a given artist MBID.
     */
    @GET("api/v1/discover/radio")
    suspend fun getRadio(
        @Query("artist_mbid") artistMbid: String,
        @Query("limit") limit: Int = 50
    ): MusicSeerrRadioResponse

    /**
     * GET /api/v1/artists/similar
     * Similar artist lookup backed by ListenBrainz + Last.fm.
     */
    @GET("api/v1/artists/similar")
    suspend fun getSimilarArtists(
        @Query("artist_name") artistName: String,
        @Query("limit") limit: Int = 20
    ): MusicSeerrSimilarArtistsResponse
}

/**
 * Factory that creates a MusicSeerr Retrofit instance for a dynamically
 * configured base URL. Injected where needed, called with the user's URL.
 */
class MusicSeerrApiFactory @javax.inject.Inject constructor(
    private val okHttpClient: okhttp3.OkHttpClient,
    private val json: kotlinx.serialization.json.Json
) {
    fun create(baseUrl: String): MusicSeerrApi {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return retrofit2.Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(MusicSeerrApi::class.java)
    }

    suspend fun testConnection(baseUrl: String): Boolean = runCatching {
        val api = create(baseUrl)
        api.getHomepage()
        Timber.d("MusicSeerr connection successful to $baseUrl")
        true
    }.onFailure {
        Timber.e(it, "MusicSeerr connection failed to $baseUrl")
    }.getOrDefault(false)
}
