package com.jellywave.data.remote

import kotlinx.serialization.Serializable
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * SoulSync: Navidrome recommendation plugin
 * Based on Spotify-like algorithms + music taste analysis
 */
interface SoulSyncApi {

    @GET("api/soulsync/homepage")
    suspend fun getHomepage(): SoulSyncHomepage

    @GET("api/soulsync/recommendations")
    suspend fun getRecommendations(
        @Query("artists") artistIds: String,
        @Query("limit") limit: Int = 50
    ): SoulSyncRecommendations

    @GET("api/soulsync/similar")
    suspend fun getSimilarArtists(
        @Query("id") artistId: String,
        @Query("limit") limit: Int = 20
    ): List<SoulSyncArtist>
}

@Serializable
data class SoulSyncHomepage(
    val sections: List<SoulSyncSection>
)

@Serializable
data class SoulSyncSection(
    val id: String,
    val title: String,
    val description: String? = null,
    val artists: List<SoulSyncArtist>
)

@Serializable
data class SoulSyncArtist(
    val id: String,
    val name: String,
    val coverArt: String? = null,
    val albumCount: Int = 0
)

@Serializable
data class SoulSyncRecommendations(
    val artists: List<SoulSyncArtist>,
    val seedArtist: String? = null
)

/**
 * Factory for creating SoulSync API instances with dynamic base URLs.
 */
class SoulSyncApiFactory(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    fun create(baseUrl: String): SoulSyncApi {
        val cleanUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

        val client = okHttpClient.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(cleanUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SoulSyncApi::class.java)
    }

    suspend fun testConnection(baseUrl: String): Boolean = runCatching {
        val api = create(baseUrl)
        api.getHomepage()
        Timber.d("SoulSync connection successful to $baseUrl")
        true
    }.onFailure {
        Timber.e(it, "SoulSync connection failed to $baseUrl")
    }.getOrDefault(false)
}
