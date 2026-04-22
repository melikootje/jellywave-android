package com.jellywave.domain.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        val ACTIVE_SERVER_ID = stringPreferencesKey("active_server_id")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val THEME_MODE = stringPreferencesKey("theme_mode") // LIGHT, DARK, SYSTEM
        val PLAYBACK_QUALITY = stringPreferencesKey("playback_quality") // 128, 192, 256, 320, FLAC
        val AUTO_TRANSCODE = booleanPreferencesKey("auto_transcode")
        val DAP_MODE = booleanPreferencesKey("dap_mode")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val STORAGE_BUDGET_GB = intPreferencesKey("storage_budget_gb")
        
        // Recommendation service selector
        val RECOMMENDATION_SERVICE = stringPreferencesKey("recommendation_service") // MUSICSEERR, SOULSYNC, BUILTIN
        val MUSICSEERR_ENABLED = booleanPreferencesKey("musicseerr_enabled")
        val MUSICSEERR_URL = stringPreferencesKey("musicseerr_url")
        val SOULSYNC_ENABLED = booleanPreferencesKey("soulsync_enabled")
        val SOULSYNC_URL = stringPreferencesKey("soulsync_url")
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    
    val activeServerId: Flow<UUID?> = dataStore.data.map { prefs ->
        prefs[ACTIVE_SERVER_ID]?.let { runCatching { UUID.fromString(it) }.getOrNull() }
    }

    val playbackQuality: Flow<String> = dataStore.data.map { it[PLAYBACK_QUALITY] ?: "320" }
    
    val isDapMode: Flow<Boolean> = dataStore.data.map { it[DAP_MODE] ?: false }
    
    val isOfflineMode: Flow<Boolean> = dataStore.data.map { it[OFFLINE_MODE] ?: false }
    
    val storageBudgetGb: Flow<Int> = dataStore.data.map { it[STORAGE_BUDGET_GB] ?: 10 }
    
    // Recommendation service flows
    val recommendationService: Flow<String> = dataStore.data.map { 
        it[RECOMMENDATION_SERVICE] ?: "BUILTIN" 
    }
    
    val musicSeerrUrl: Flow<String> = dataStore.data.map { 
        it[MUSICSEERR_URL] ?: "" 
    }
    
    val musicSeerrEnabled: Flow<Boolean> = dataStore.data.map { 
        it[MUSICSEERR_ENABLED] ?: false 
    }
    
    val soulSyncUrl: Flow<String> = dataStore.data.map { 
        it[SOULSYNC_URL] ?: "" 
    }
    
    val soulSyncEnabled: Flow<Boolean> = dataStore.data.map { 
        it[SOULSYNC_ENABLED] ?: false 
    }
}
