package com.jellywave.di

import com.jellywave.domain.playback.JellyfinApiManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object JellyfinModule {

    @Provides
    @Singleton
    fun provideJellyfinApiManager(): JellyfinApiManager {
        return JellyfinApiManager
    }
}
