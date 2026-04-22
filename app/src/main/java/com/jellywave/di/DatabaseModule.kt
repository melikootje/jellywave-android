package com.jellywave.di

import android.content.Context
import androidx.room.Room
import com.jellywave.data.database.JellyWaveDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideJellyWaveDatabase(
        @ApplicationContext context: Context
    ): JellyWaveDatabase {
        return Room.databaseBuilder(
            context,
            JellyWaveDatabase::class.java,
            "jellywave.db"
        )
            .fallbackToDestructiveMigration() // TODO: Implement proper migrations
            .build()
    }

    @Provides
    @Singleton
    fun provideServerDao(database: JellyWaveDatabase) = database.serverDao()

    @Provides
    @Singleton
    fun provideUserDao(database: JellyWaveDatabase) = database.userDao()

    @Provides
    @Singleton
    fun provideDownloadDao(database: JellyWaveDatabase) = database.downloadDao()

    @Provides
    @Singleton
    fun provideLyricsDao(database: JellyWaveDatabase) = database.lyricsDao()

    @Provides
    @Singleton
    fun provideListeningHistoryDao(database: JellyWaveDatabase) = database.listeningHistoryDao()

    @Provides
    @Singleton
    fun provideRecommendationDao(database: JellyWaveDatabase) = database.recommendationDao()
}
