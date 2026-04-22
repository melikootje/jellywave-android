package com.jellywave.domain.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
@OptIn(UnstableApi::class)
class JellyWaveMediaService : MediaSessionService() {

    @Inject
    lateinit var exoPlayer: ExoPlayer

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        Timber.d("JellyWaveMediaService onCreate")

        // Create a MediaSession
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setCallback(JellyWaveSessionCallback(exoPlayer))
            .build()

        // Media3 MediaSessionService handles the foreground notification automatically
        // via DefaultMediaNotificationProvider — no manual startForeground needed.
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("onStartCommand: action=${intent?.action}")
        if (intent?.action == MediaSessionService.SERVICE_INTERFACE) {
            // Handle media button intent
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
        Timber.d("JellyWaveMediaService destroyed")
    }

    companion object {
        private const val NOTIFICATION_ID = 1
    }
}

