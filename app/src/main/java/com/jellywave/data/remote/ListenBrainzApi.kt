package com.jellywave.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ─── Response models ──────────────────────────────────────────────────

@Serializable
data class LbSimilarArtist(
    @SerialName("artist_mbid") val artistMbid: String,
    @SerialName("artist_name") val artistName: String,
    @SerialName("score") val score: Double = 0.0
)

@Serializable
data class LbSimilarArtistsResponse(
    @SerialName("payload") val payload: LbSimilarArtistsPayload? = null
)

@Serializable
data class LbSimilarArtistsPayload(
    @SerialName("artist") val artist: LbArtistRef? = null,
    @SerialName("similar_artists") val similarArtists: List<LbSimilarArtist> = emptyList()
)

@Serializable
data class LbArtistRef(
    @SerialName("artist_mbid") val artistMbid: String? = null,
    @SerialName("artist_name") val artistName: String? = null
)

// ─── API interface ────────────────────────────────────────────────────

interface ListenBrainzApi {

    /**
     * Get similar artists for a given artist MBID.
     * https://api.listenbrainz.org/1/similarity/artist/{artist_mbid}
     */
    @GET("1/similarity/artist/{artistMbid}")
    suspend fun getSimilarArtists(
        @Path("artistMbid") artistMbid: String,
        @Query("algorithm") algorithm: String = "session_based_days_7500_session_300_contribution_5_threshold_10_limit_100_filter_True_skip_30",
        @Query("count") count: Int = 20
    ): LbSimilarArtistsResponse

    /**
     * Search for an artist by name to get their MBID.
     * Uses the ListenBrainz search endpoint.
     * https://api.listenbrainz.org/1/search/artists
     */
    @GET("1/search/artists")
    suspend fun searchArtist(
        @Query("artist_name") artistName: String,
        @Query("count") count: Int = 1
    ): LbArtistSearchResponse
}

@Serializable
data class LbArtistSearchResponse(
    @SerialName("artists") val artists: List<LbArtistSearchResult> = emptyList()
)

@Serializable
data class LbArtistSearchResult(
    @SerialName("artist_mbid") val artistMbid: String? = null,
    @SerialName("artist_credit_name") val artistName: String? = null
)
