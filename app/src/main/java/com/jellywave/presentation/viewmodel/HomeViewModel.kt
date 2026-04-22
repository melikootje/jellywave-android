package com.jellywave.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellywave.data.database.ServerDao
import com.jellywave.data.repository.MusicRepository
import com.jellywave.data.repository.RecommendationRepository
import com.jellywave.domain.model.HomeSection
import com.jellywave.domain.model.JellyWaveMediaItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val sections: List<HomeSection> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val recommendationRepository: RecommendationRepository,
    private val musicRepository: MusicRepository,
    private val serverDao: ServerDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHome()
    }

    fun loadHome() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val server = serverDao.getActiveServer().firstOrNull()
                    ?: return@launch _uiState.update {
                        it.copy(isLoading = false, error = "No server configured")
                    }
                val sections = recommendationRepository.getHomeSections(server.id)
                _uiState.update { it.copy(isLoading = false, sections = sections) }
            } catch (e: Exception) {
                Timber.e(e, "loadHome failed")
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun refresh() = loadHome()
}
