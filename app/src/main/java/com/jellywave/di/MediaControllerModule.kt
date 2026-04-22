package com.jellywave.di

import android.content.ComponentName
import android.content.Context
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.jellywave.domain.playback.JellyWaveMediaService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import timber.log.Timber
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaControllerModule {

    @Provides
    @Singleton
    fun provideMediaController(
        @ApplicationContext context: Context
    ): MediaController? {
        return try {
            Timber.d("Creating MediaController for JellyWaveMediaService")
            val sessionToken = SessionToken(context, ComponentName(context, JellyWaveMediaService::class.java))
            // For now, return null to avoid blocking. In production, use a separate initialization flow.
            null
        } catch (e: Exception) {
            Timber.e(e, "Failed to create MediaController")
            null
        }
    }
}
