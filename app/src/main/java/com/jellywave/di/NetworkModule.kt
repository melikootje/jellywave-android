package com.jellywave.di

import com.jellywave.data.remote.DeezerApi
import com.jellywave.data.remote.ListenBrainzApi
import com.jellywave.data.remote.LrclibApi
import com.jellywave.data.remote.MusicSeerrApiFactory
import com.jellywave.data.remote.SoulSyncApiFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideBaseOkHttpClient(): OkHttpClient {
        // Always use BODY logging for debug builds
        val logging = HttpLoggingInterceptor().apply { this.level = HttpLoggingInterceptor.Level.BODY }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // ── ListenBrainz ──────────────────────────────────────────────────

    @Provides
    @Singleton
    @Named("listenbrainz")
    fun provideListenBrainzRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.listenbrainz.org/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideListenBrainzApi(@Named("listenbrainz") retrofit: Retrofit): ListenBrainzApi =
        retrofit.create(ListenBrainzApi::class.java)

    // ── LRCLIB ────────────────────────────────────────────────────────

    @Provides
    @Singleton
    @Named("lrclib")
    fun provideLrclibRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://lrclib.net/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideLrclibApi(@Named("lrclib") retrofit: Retrofit): LrclibApi =
        retrofit.create(LrclibApi::class.java)

    // ── Deezer ────────────────────────────────────────────────────────

    @Provides
    @Singleton
    @Named("deezer")
    fun provideDeezerRetrofit(okHttpClient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.deezer.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideDeezerApi(@Named("deezer") retrofit: Retrofit): DeezerApi =
        retrofit.create(DeezerApi::class.java)

    // ── MusicSeerr factory (dynamic base URL) ─────────────────────────

    @Provides
    @Singleton
    fun provideMusicSeerrApiFactory(okHttpClient: OkHttpClient, json: Json): MusicSeerrApiFactory =
        MusicSeerrApiFactory(okHttpClient, json)

    // ── SoulSync factory (dynamic base URL) ─────────────────────────

    @Provides
    @Singleton
    fun provideSoulSyncApiFactory(okHttpClient: OkHttpClient, json: Json): SoulSyncApiFactory =
        SoulSyncApiFactory(okHttpClient, json)
}
