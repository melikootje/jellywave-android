package com.jellywave.presentation.viewmodel

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellywave.data.entity.ServerEntity
import com.jellywave.data.entity.UserEntity
import com.jellywave.data.repository.JellyfinRepository
import com.jellywave.domain.model.JellyWaveServer
import com.jellywave.domain.model.JellyWaveUser
import com.jellywave.domain.model.QuickConnectState
import com.jellywave.domain.playback.JellyfinApiManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val serverUrl: String = "",
    val serverName: String = "",
    val serverVersion: String = "",
    val isServerConnected: Boolean = false,
    val username: String = "",
    val password: String = "",
    val quickConnectState: QuickConnectState? = null,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val jellyfinApiManager: JellyfinApiManager,
    private val jellyfinRepository: JellyfinRepository,
    private val dataStore: DataStore<Preferences>
) : ViewModel() {

    companion object {
        val ACTIVE_SERVER_URL = stringPreferencesKey("active_server_url")
        val ACTIVE_TOKEN = stringPreferencesKey("active_token")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var quickConnectPollingJob: Job? = null

    /** Test if a URL points to a valid Jellyfin server. */
    fun testServerConnection(url: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val normalizedUrl = normalizeUrl(url)
                val (name, version) = jellyfinApiManager.testServerConnection(normalizedUrl)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        serverUrl = normalizedUrl,
                        serverName = name,
                        serverVersion = version,
                        isServerConnected = true
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "Server connection test failed")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isServerConnected = false,
                        error = "Cannot connect to server: ${e.message}"
                    )
                }
            }
        }
    }

    /** Authenticate with username + password. */
    fun login(serverUrl: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val normalizedUrl = normalizeUrl(serverUrl)
                val (userId, token) = jellyfinApiManager.authenticate(normalizedUrl, username, password)

                saveSession(normalizedUrl, userId, token, _uiState.value.serverName)
                jellyfinApiManager.connectToServer(normalizedUrl, token, userId)

                _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                Timber.d("Login success: user $userId")
            } catch (e: Exception) {
                Timber.e(e, "Login failed")
                _uiState.update {
                    it.copy(isLoading = false, error = "Login failed: ${e.message}")
                }
            }
        }
    }

    /** Start Quick Connect flow — polls every 2s until approved. */
    fun startQuickConnect(serverUrl: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val normalizedUrl = normalizeUrl(serverUrl)
                val (secret, code) = jellyfinApiManager.initiateQuickConnect(normalizedUrl)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        quickConnectState = QuickConnectState(secret = secret, code = code)
                    )
                }
                pollQuickConnect(normalizedUrl, secret)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Quick Connect failed: ${e.message}")
                }
            }
        }
    }

    private fun pollQuickConnect(serverUrl: String, secret: String) {
        quickConnectPollingJob?.cancel()
        quickConnectPollingJob = viewModelScope.launch {
            while (isActive) {
                delay(2_000)
                try {
                    val authenticated = jellyfinApiManager.checkQuickConnect(serverUrl, secret)
                    if (authenticated) {
                        val (userId, token) = jellyfinApiManager.authenticateWithQuickConnect(serverUrl, secret)
                        saveSession(serverUrl, userId, token, _uiState.value.serverName)
                        jellyfinApiManager.connectToServer(serverUrl, token, userId)
                        _uiState.update {
                            it.copy(
                                isLoggedIn = true,
                                quickConnectState = it.quickConnectState?.copy(isAuthenticated = true)
                            )
                        }
                        break
                    }
                } catch (e: Exception) {
                    Timber.d("Quick Connect poll: ${e.message}")
                }
            }
        }
    }

    fun cancelQuickConnect() {
        quickConnectPollingJob?.cancel()
        _uiState.update { it.copy(quickConnectState = null) }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
    fun updateServerUrl(url: String) = _uiState.update { it.copy(serverUrl = url, isServerConnected = false) }
    fun updateUsername(v: String) = _uiState.update { it.copy(username = v) }
    fun updatePassword(v: String) = _uiState.update { it.copy(password = v) }

    private suspend fun saveSession(url: String, userId: UUID, token: String, serverName: String) {
        val serverId = UUID.randomUUID()
        jellyfinRepository.addServer(
            ServerEntity(
                id = serverId,
                name = serverName,
                url = url,
                isActive = true,
                createdAt = Instant.now()
            )
        )
        jellyfinRepository.addUser(
            UserEntity(
                id = userId,
                serverId = serverId,
                name = "",
                accessToken = token,
                isActive = true,
                createdAt = Instant.now()
            )
        )
        dataStore.edit { prefs ->
            prefs[ACTIVE_SERVER_URL] = url
            prefs[ACTIVE_TOKEN] = token
            prefs[ACTIVE_USER_ID] = userId.toString()
            prefs[IS_LOGGED_IN] = true
        }
    }

    private fun normalizeUrl(url: String): String {
        return url.trim().trimEnd('/').let {
            if (!it.startsWith("http")) "http://$it" else it
        }
    }
}
