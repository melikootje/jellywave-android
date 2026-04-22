package com.jellywave.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jellywave.data.database.ListeningHistoryDao
import com.jellywave.data.database.RecommendationDao
import com.jellywave.data.remote.ListenBrainzApi
import com.jellywave.data.remote.MusicSeerrApiFactory
import com.jellywave.data.remote.SoulSyncApiFactory
import com.jellywave.domain.model.HomeSection
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.playback.JellyfinApiManager
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stub Recommendation Repository (Jellyfin SDK not available).
 * Provides empty implementations - full functionality pending SDK availability.
 */
@Singleton
class RecommendationRepository @Inject constructor(
    private val jellyfinApiManager: JellyfinApiManager,
    private val listenBrainzApi: ListenBrainzApi,
    private val musicSeerrApiFactory: MusicSeerrApiFactory,
    private val soulSyncApiFactory: SoulSyncApiFactory,
    private val listeningHistoryDao: ListeningHistoryDao,
    private val recommendationDao: RecommendationDao,
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        val RECOMMENDATION_SERVICE_KEY = stringPreferencesKey("recommendation_service")
        val MUSICSEERR_URL_KEY = stringPreferencesKey("musicseerr_url")
        val MUSICSEERR_ENABLED_KEY = booleanPreferencesKey("musicseerr_enabled")
        val SOULSYNC_URL_KEY = stringPreferencesKey("soulsync_url")
        val SOULSYNC_ENABLED_KEY = booleanPreferencesKey("soulsync_enabled")
    }

    suspend fun getHomeSections(serverId: UUID): List<HomeSection> {
        Timber.d("getHomeSections: Jellyfin SDK stub - returning empty list")
        return emptyList()
    }

    suspend fun getHomeSectionsFromMusicSeerr(url: String, serverId: UUID): List<HomeSection> {
        Timber.d("getHomeSectionsFromMusicSeerr: stub")
        return emptyList()
    }

    suspend fun getHomeSectionsFromSoulSync(url: String, serverId: UUID): List<HomeSection> {
        Timber.d("getHomeSectionsFromSoulSync: stub")
        return emptyList()
    }

    suspend fun getHomeSectionsBuiltIn(serverId: UUID): List<HomeSection> {
        Timber.d("getHomeSectionsBuiltIn: stub")
        return emptyList()
    }

    suspend fun searchItems(
        serverId: UUID,
        itemIds: List<UUID>
    ): List<JellyWaveMediaItem> {
        Timber.d("searchItems: stub")
        return emptyList()
    }
}

