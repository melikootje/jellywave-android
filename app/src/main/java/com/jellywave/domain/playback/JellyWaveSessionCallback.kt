package com.jellywave.domain.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.exoplayer.ExoPlayer
import timber.log.Timber

/**
 * Stub callback (Media3 handles most callback logic automatically).
 * In production, would handle advanced media button commands and playback events.
 */
class JellyWaveSessionCallback(
    private val exoPlayer: ExoPlayer
) : MediaSession.Callback {
    // Media3 1.3.0 provides sensible defaults for all callbacks
    // Override only if custom behavior is needed
}
