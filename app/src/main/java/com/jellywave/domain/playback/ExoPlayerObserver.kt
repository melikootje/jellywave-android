package com.jellywave.domain.playback

import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Observes ExoPlayer state and emits periodic position updates.
 * Used by PlayerViewModel to keep UI in sync with actual playback.
 */
@Singleton
class ExoPlayerObserver @Inject constructor() {

    data class PlaybackState(
        val isPlaying: Boolean = false,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val bufferedMs: Long = 0L,
        val currentMediaItemIndex: Int = 0,
        val mediaItemCount: Int = 0
    )

    fun observePlaybackState(exoPlayer: ExoPlayer): Flow<PlaybackState> = callbackFlow {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                trySend(exoPlayer.toPlaybackState())
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                trySend(exoPlayer.toPlaybackState())
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                trySend(exoPlayer.toPlaybackState())
            }

            override fun onPositionDiscontinuity(oldPos: Player.PositionInfo, newPos: Player.PositionInfo, reason: Int) {
                trySend(exoPlayer.toPlaybackState())
            }

            override fun onPlaylistMetadataChanged(mediaMetadata: androidx.media3.common.MediaMetadata) {
                trySend(exoPlayer.toPlaybackState())
            }
        }

        exoPlayer.addListener(listener)

        // Emit periodic position updates (100ms cadence for smooth slider)
        val positionUpdater = Thread {
            while (!Thread.currentThread().isInterrupted) {
                try {
                    Thread.sleep(100)
                    trySend(exoPlayer.toPlaybackState())
                } catch (e: InterruptedException) {
                    break
                }
            }
        }.apply { isDaemon = true; start() }

        awaitClose {
            exoPlayer.removeListener(listener)
            positionUpdater.interrupt()
        }
    }

    private fun ExoPlayer.toPlaybackState() = PlaybackState(
        isPlaying = isPlaying && playbackState != Player.STATE_ENDED,
        positionMs = currentPosition.coerceAtLeast(0),
        durationMs = duration.coerceAtLeast(0),
        bufferedMs = bufferedPosition.coerceAtLeast(0),
        currentMediaItemIndex = currentMediaItemIndex,
        mediaItemCount = mediaItemCount
    )
}
