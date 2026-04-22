package com.jellywave.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jellywave.data.database.ListeningHistoryDao
import com.jellywave.data.database.ServerDao
import com.jellywave.data.entity.ListeningHistoryEntity
import com.jellywave.data.repository.LyricsRepository
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.model.JellyWavePlaybackState
import com.jellywave.domain.model.JellyWaveLyrics
import com.jellywave.domain.model.RepeatMode
import com.jellywave.domain.model.ShuffleMode
import com.jellywave.domain.playback.JellyfinApiManager
import com.jellywave.domain.playback.PlaybackQueue
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
// import org.jellyfin.sdk.api.client.extensions.playStateApi  // SDK not available
import timber.log.Timber
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class PlayerUiState(
    val playbackState: JellyWavePlaybackState = JellyWavePlaybackState(),
    val lyrics: JellyWaveLyrics? = null,
    val currentLyricsLineIndex: Int = -1,
    val showLyrics: Boolean = false,
    val showQueue: Boolean = false,
    val sleepTimerMinutes: Int? = null
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playbackQueue: PlaybackQueue,
    private val jellyfinApiManager: JellyfinApiManager,
    private val lyricsRepository: LyricsRepository,
    private val listeningHistoryDao: ListeningHistoryDao,
    private val serverDao: ServerDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    // Mirrors the queue state for UI
    val queueState: StateFlow<PlaybackQueue.QueueState> = playbackQueue.state

    // Position tracking (updated by player callback)
    private val _positionMs = MutableStateFlow(0L)
    private var reportJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var progressTrackingJob: Job? = null

    // ── Queue-driven playback state updates ────────────────────────────

    init {
        viewModelScope.launch {
            playbackQueue.state.collect { queueState ->
                _uiState.update { ui ->
                    ui.copy(
                        playbackState = ui.playbackState.copy(
                            queue = queueState.items,
                            currentQueueIndex = queueState.currentIndex,
                            currentItem = queueState.currentItem?.mediaItem,
                            repeatMode = queueState.repeatMode,
                            shuffleMode = queueState.shuffleMode
                        )
                    )
                }
                // Fetch lyrics for new current item
                queueState.currentItem?.mediaItem?.let { item ->
                    fetchLyrics(item)
                }
            }
        }
    }

    // ── Playback controls ───────────────────────────────────────────────

    fun play() {
        _uiState.update { it.copy(playbackState = it.playbackState.copy(isPlaying = true)) }
        startProgressTracking()
        startJellyfinReporting()
    }

    fun pause() {
        _uiState.update { it.copy(playbackState = it.playbackState.copy(isPlaying = false)) }
        stopProgressTracking()
    }

    fun togglePlayPause() {
        if (_uiState.value.playbackState.isPlaying) pause() else play()
    }

    fun skipToNext() {
        playbackQueue.moveToNext()
        resetPosition()
    }

    fun skipToPrevious() {
        // If >3s into song, restart; else actually go previous
        if (_positionMs.value > 3_000) {
            seekTo(0L)
        } else {
            playbackQueue.moveToPrevious()
            resetPosition()
        }
    }

    fun seekTo(positionMs: Long) {
        _positionMs.value = positionMs
        _uiState.update {
            it.copy(playbackState = it.playbackState.copy(positionMs = positionMs))
        }
        updateCurrentLyricsLine(positionMs)
    }

    fun updatePosition(positionMs: Long, durationMs: Long, bufferedMs: Long) {
        _positionMs.value = positionMs
        _uiState.update {
            it.copy(
                playbackState = it.playbackState.copy(
                    positionMs = positionMs,
                    durationMs = durationMs,
                    bufferedPositionMs = bufferedMs
                )
            )
        }
        updateCurrentLyricsLine(positionMs)
    }

    fun toggleShuffle() = playbackQueue.toggleShuffle()

    fun cycleRepeat() = playbackQueue.cycleRepeatMode()

    fun toggleLyrics() = _uiState.update { it.copy(showLyrics = !it.showLyrics) }

    fun toggleQueue() = _uiState.update { it.copy(showQueue = !it.showQueue) }

    // ── Sleep timer ─────────────────────────────────────────────────────

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        _uiState.update { it.copy(sleepTimerMinutes = minutes) }
        sleepTimerJob = viewModelScope.launch {
            var remaining = minutes * 60_000L
            while (isActive && remaining > 0) {
                delay(1_000)
                remaining -= 1_000
                _uiState.update {
                    it.copy(
                        playbackState = it.playbackState.copy(
                            sleepTimerRemainingMs = remaining
                        )
                    )
                }
            }
            if (isActive) pause()
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _uiState.update {
            it.copy(
                sleepTimerMinutes = null,
                playbackState = it.playbackState.copy(sleepTimerRemainingMs = null)
            )
        }
    }

    // ── Lyrics ──────────────────────────────────────────────────────────

    private fun fetchLyrics(item: JellyWaveMediaItem) {
        viewModelScope.launch {
            try {
                val lyrics = lyricsRepository.getLyrics(
                    itemId = item.id,
                    trackName = item.name,
                    artistName = item.artistName,
                    albumName = item.albumName
                )
                _uiState.update { it.copy(lyrics = lyrics) }
            } catch (e: Exception) {
                Timber.d("Lyrics fetch failed: ${e.message}")
                _uiState.update { it.copy(lyrics = null) }
            }
        }
    }

    private fun updateCurrentLyricsLine(positionMs: Long) {
        val lyrics = _uiState.value.lyrics ?: return
        if (!lyrics.isSynced) return

        val index = lyrics.lines.indexOfLast { it.timestampMs <= positionMs }
        _uiState.update { it.copy(currentLyricsLineIndex = index) }
    }

    // ── Jellyfin Playback Reporting (Stub - SDK not available) ──────────

    private fun startJellyfinReporting() {
        Timber.d("startJellyfinReporting: Jellyfin SDK stub - not reporting playback")
        // Stub implementation - full Jellyfin reporting disabled
    }

    private suspend fun reportProgress(itemId: UUID) {
        Timber.d("reportProgress: Jellyfin SDK stub - not reporting progress")
        // Stub implementation - full Jellyfin reporting disabled
    }

    // ── History ─────────────────────────────────────────────────────────

    fun recordPlayFinished(item: JellyWaveMediaItem) {
        viewModelScope.launch {
            try {
                val server = serverDao.getActiveServer().collect { server ->
                    server ?: return@collect
                    listeningHistoryDao.insert(
                        ListeningHistoryEntity(
                            itemId = item.id,
                            serverId = server.id,
                            itemName = item.name,
                            artistName = item.artistName,
                            albumName = item.albumName,
                            genre = item.genres.firstOrNull(),
                            playedAt = Instant.now(),
                            durationMs = item.durationMs,
                            positionMs = _positionMs.value
                        )
                    )
                }
            } catch (e: Exception) {
                Timber.d("History record error: ${e.message}")
            }
        }
    }

    // ── Private helpers ─────────────────────────────────────────────────

    private fun resetPosition() {
        _positionMs.value = 0L
        _uiState.update { it.copy(playbackState = it.playbackState.copy(positionMs = 0)) }
    }

    private fun startProgressTracking() {
        progressTrackingJob?.cancel()
        progressTrackingJob = viewModelScope.launch {
            while (isActive) {
                delay(500)
                // Position is actually updated by the ExoPlayer listener in the service.
                // This just triggers periodic UI refresh if needed.
            }
        }
    }

    private fun stopProgressTracking() {
        progressTrackingJob?.cancel()
    }
}
