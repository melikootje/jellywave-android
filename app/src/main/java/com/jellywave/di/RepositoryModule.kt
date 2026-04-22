package com.jellywave.di

import com.jellywave.data.repository.JellyfinRepository
import com.jellywave.data.repository.JellyfinRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindJellyfinRepository(
        impl: JellyfinRepositoryImpl
    ): JellyfinRepository
}
