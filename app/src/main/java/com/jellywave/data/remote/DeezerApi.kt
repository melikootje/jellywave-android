package com.jellywave.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

// ─── Response models ──────────────────────────────────────────────────

@Serializable
data class DeezerArtistSearchResponse(
    @SerialName("data") val data: List<DeezerArtist> = emptyList()
)

@Serializable
data class DeezerArtist(
    @SerialName("id") val id: Long,
    @SerialName("name") val name: String,
    @SerialName("picture") val picture: String? = null,
    @SerialName("picture_small") val pictureSmall: String? = null,
    @SerialName("picture_medium") val pictureMedium: String? = null,
    @SerialName("picture_big") val pictureBig: String? = null,
    @SerialName("picture_xl") val pictureXl: String? = null,
    @SerialName("nb_fan") val followers: Long = 0
)

// ─── API interface ────────────────────────────────────────────────────

interface DeezerApi {

    /**
     * Search for an artist on Deezer to retrieve their image.
     * https://api.deezer.com/search/artist?q={name}
     */
    @GET("search/artist")
    suspend fun searchArtist(
        @Query("q") query: String,
        @Query("limit") limit: Int = 1
    ): DeezerArtistSearchResponse
}
