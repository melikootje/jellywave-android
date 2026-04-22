package com.jellywave.presentation.viewmodel

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellywave.data.remote.MusicSeerrApiFactory
import com.jellywave.data.remote.SoulSyncApiFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class SettingsUiState(
    val recommendationService: String = "BUILTIN", // MUSICSEERR, SOULSYNC, BUILTIN
    val musicSeerrEnabled: Boolean = false,
    val musicSeerrUrl: String = "",
    val musicSeerrStatus: String? = null,
    val soulSyncEnabled: Boolean = false,
    val soulSyncUrl: String = "",
    val soulSyncStatus: String? = null,
    val listenBrainzToken: String = "",
    val isDapMode: Boolean = false,
    val offlineModeEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val musicSeerrApiFactory: MusicSeerrApiFactory,
    private val soulSyncApiFactory: SoulSyncApiFactory
) : ViewModel() {

    companion object {
        val RECOMMENDATION_SERVICE = stringPreferencesKey("recommendation_service")
        val MUSICSEERR_ENABLED = booleanPreferencesKey("musicseerr_enabled")
        val MUSICSEERR_URL = stringPreferencesKey("musicseerr_url")
        val SOULSYNC_ENABLED = booleanPreferencesKey("soulsync_enabled")
        val SOULSYNC_URL = stringPreferencesKey("soulsync_url")
        val LISTENBRAINZ_TOKEN = stringPreferencesKey("listenbrainz_token")
        val DAP_MODE = booleanPreferencesKey("dap_mode")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                _uiState.update {
                    it.copy(
                        recommendationService = prefs[RECOMMENDATION_SERVICE] ?: "BUILTIN",
                        musicSeerrEnabled = prefs[MUSICSEERR_ENABLED] ?: false,
                        musicSeerrUrl = prefs[MUSICSEERR_URL] ?: "",
                        soulSyncEnabled = prefs[SOULSYNC_ENABLED] ?: false,
                        soulSyncUrl = prefs[SOULSYNC_URL] ?: "",
                        listenBrainzToken = prefs[LISTENBRAINZ_TOKEN] ?: "",
                        isDapMode = prefs[DAP_MODE] ?: false,
                        offlineModeEnabled = prefs[OFFLINE_MODE] ?: false
                    )
                }
            }
        }
    }

    fun setRecommendationService(service: String) {
        viewModelScope.launch {
            dataStore.edit { it[RECOMMENDATION_SERVICE] = service }
        }
    }

    fun setMusicSeerrEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[MUSICSEERR_ENABLED] = enabled }
            if (enabled) {
                setRecommendationService("MUSICSEERR")
            }
        }
    }

    fun setMusicSeerrUrl(url: String) {
        _uiState.update { it.copy(musicSeerrUrl = url) }
        viewModelScope.launch {
            dataStore.edit { it[MUSICSEERR_URL] = url }
        }
    }

    fun testMusicSeerr() {
        viewModelScope.launch {
            val url = _uiState.value.musicSeerrUrl
            if (url.isBlank()) return@launch
            try {
                val success = musicSeerrApiFactory.testConnection(url)
                _uiState.update { 
                    it.copy(musicSeerrStatus = if (success) "Connected successfully" else "Connection failed")
                }
            } catch (e: Exception) {
                Timber.d("MusicSeerr test failed: ${e.message}")
                _uiState.update { it.copy(musicSeerrStatus = "Connection failed: ${e.message}") }
            }
        }
    }

    fun setSoulSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[SOULSYNC_ENABLED] = enabled }
            if (enabled) {
                setRecommendationService("SOULSYNC")
            }
        }
    }

    fun setSoulSyncUrl(url: String) {
        _uiState.update { it.copy(soulSyncUrl = url) }
        viewModelScope.launch {
            dataStore.edit { it[SOULSYNC_URL] = url }
        }
    }

    fun testSoulSync() {
        viewModelScope.launch {
            val url = _uiState.value.soulSyncUrl
            if (url.isBlank()) return@launch
            try {
                val success = soulSyncApiFactory.testConnection(url)
                _uiState.update { 
                    it.copy(soulSyncStatus = if (success) "Connected successfully" else "Connection failed")
                }
            } catch (e: Exception) {
                Timber.d("SoulSync test failed: ${e.message}")
                _uiState.update { it.copy(soulSyncStatus = "Connection failed: ${e.message}") }
            }
        }
    }

    fun setListenBrainzToken(token: String) {
        _uiState.update { it.copy(listenBrainzToken = token) }
        viewModelScope.launch {
            dataStore.edit { it[LISTENBRAINZ_TOKEN] = token }
        }
    }

    fun setDapMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[DAP_MODE] = enabled }
        }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[OFFLINE_MODE] = enabled }
        }
    }
}
