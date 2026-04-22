package com.jellywave.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellywave.data.repository.MusicRepository
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.model.JellyWaveItemType
import com.jellywave.domain.model.SearchResults
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

enum class LibraryTab { SONGS, ALBUMS, ARTISTS, PLAYLISTS }
enum class LibraryViewMode { LIST, GRID }

data class LibraryUiState(
    val activeTab: LibraryTab = LibraryTab.ALBUMS,
    val viewMode: LibraryViewMode = LibraryViewMode.GRID,
    val songs: List<JellyWaveMediaItem> = emptyList(),
    val albums: List<JellyWaveMediaItem> = emptyList(),
    val artists: List<JellyWaveMediaItem> = emptyList(),
    val playlists: List<JellyWaveMediaItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    // Detail state
    val selectedAlbumSongs: List<JellyWaveMediaItem> = emptyList(),
    val selectedArtistAlbums: List<JellyWaveMediaItem> = emptyList(),
    // Search
    val searchQuery: String = "",
    val searchResults: SearchResults? = null,
    val isSearching: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var searchJob: Job? = null

    init {
        loadCurrentTab()
        viewModelScope.launch {
            searchQueryFlow.debounce(300).collect { query ->
                if (query.isNotBlank()) performSearch(query)
                else _uiState.update { it.copy(searchResults = null) }
            }
        }
    }

    fun selectTab(tab: LibraryTab) {
        _uiState.update { it.copy(activeTab = tab) }
        loadCurrentTab()
    }

    fun toggleViewMode() {
        _uiState.update {
            it.copy(
                viewMode = if (it.viewMode == LibraryViewMode.GRID)
                    LibraryViewMode.LIST else LibraryViewMode.GRID
            )
        }
    }

    fun loadAlbumDetail(albumId: UUID) {
        viewModelScope.launch {
            try {
                val songs = musicRepository.getSongsByAlbum(albumId)
                _uiState.update { it.copy(selectedAlbumSongs = songs) }
            } catch (e: Exception) {
                Timber.e(e, "loadAlbumDetail failed")
            }
        }
    }

    fun loadArtistDetail(artistId: UUID) {
        viewModelScope.launch {
            try {
                val albums = musicRepository.getAlbumsByArtist(artistId)
                _uiState.update { it.copy(selectedArtistAlbums = albums) }
            } catch (e: Exception) {
                Timber.e(e, "loadArtistDetail failed")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "", searchResults = null) }
        searchQueryFlow.value = ""
    }

    private fun loadCurrentTab() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                when (_uiState.value.activeTab) {
                    LibraryTab.SONGS -> {
                        val songs = musicRepository.getSongs()
                        _uiState.update { it.copy(songs = songs, isLoading = false) }
                    }
                    LibraryTab.ALBUMS -> {
                        val albums = musicRepository.getAlbums()
                        _uiState.update { it.copy(albums = albums, isLoading = false) }
                    }
                    LibraryTab.ARTISTS -> {
                        val artists = musicRepository.getArtists()
                        _uiState.update { it.copy(artists = artists, isLoading = false) }
                    }
                    LibraryTab.PLAYLISTS -> {
                        val playlists = musicRepository.getPlaylists()
                        _uiState.update { it.copy(playlists = playlists, isLoading = false) }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "loadCurrentTab failed")
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            try {
                val results = musicRepository.search(query)
                _uiState.update { it.copy(searchResults = results, isSearching = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSearching = false) }
            }
        }
    }
}
