package com.jellywave.data.repository

import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.model.SearchResults
import com.jellywave.domain.playback.JellyfinApiManager
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stub Music Repository (Jellyfin SDK not available in standard repos).
 * Provides empty implementations - full functionality pending SDK availability.
 */
@Singleton
class MusicRepository @Inject constructor(
    private val jellyfinApiManager: JellyfinApiManager
) {

    suspend fun getSongs(startIndex: Int = 0, limit: Int = 50): List<JellyWaveMediaItem> {
        Timber.d("getSongs: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getSongsByAlbum(albumId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getSongsByAlbum: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getSongsByArtist(artistId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getSongsByArtist: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getAlbums(startIndex: Int = 0, limit: Int = 50): List<JellyWaveMediaItem> {
        Timber.d("getAlbums: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getAlbumsByArtist(artistId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getAlbumsByArtist: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getArtists(startIndex: Int = 0, limit: Int = 50): List<JellyWaveMediaItem> {
        Timber.d("getArtists: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getPlaylists(): List<JellyWaveMediaItem> {
        Timber.d("getPlaylists: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getPlaylistItems(playlistId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getPlaylistItems: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun createPlaylist(name: String): UUID? {
        Timber.d("createPlaylist: Jellyfin SDK stub")
        return null
    }

    suspend fun getInstantMixFromSong(songId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getInstantMixFromSong: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getInstantMixFromAlbum(albumId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getInstantMixFromAlbum: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun getInstantMixFromArtist(artistId: UUID): List<JellyWaveMediaItem> {
        Timber.d("getInstantMixFromArtist: Jellyfin SDK stub")
        return emptyList()
    }

    suspend fun search(query: String): SearchResults {
        Timber.d("search: Jellyfin SDK stub")
        return SearchResults()
    }

    suspend fun toggleFavorite(itemId: UUID, isFavorite: Boolean) {
        Timber.d("toggleFavorite: Jellyfin SDK stub")
    }
}
