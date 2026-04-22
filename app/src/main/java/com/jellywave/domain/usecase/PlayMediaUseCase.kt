package com.jellywave.domain.usecase

import com.jellywave.data.repository.MusicRepository
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.playback.PlaybackQueue
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads media into the playback queue and triggers playback.
 */
@Singleton
class PlayMediaUseCase @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playbackQueue: PlaybackQueue
) {

    suspend fun playNow(item: JellyWaveMediaItem) {
        Timber.d("Playing: ${item.name}")
        playbackQueue.setQueue(listOf(item), startIndex = 0)
    }

    suspend fun playNow(items: List<JellyWaveMediaItem>, startIndex: Int = 0) {
        Timber.d("Playing queue: ${items.size} items, starting at $startIndex")
        playbackQueue.setQueue(items, startIndex = startIndex)
    }

    suspend fun playAlbum(albumId: UUID) {
        val songs = musicRepository.getSongsByAlbum(albumId)
        playNow(songs)
    }

    suspend fun playArtist(artistId: UUID) {
        val songs = musicRepository.getSongsByArtist(artistId)
        playNow(songs)
    }

    suspend fun playPlaylist(playlistId: UUID) {
        // TODO: implement via PlaylistsApi
        Timber.d("Play playlist $playlistId — not yet implemented")
    }

    suspend fun addToQueue(item: JellyWaveMediaItem) {
        playbackQueue.addToQueue(listOf(item))
    }

    suspend fun addToQueue(items: List<JellyWaveMediaItem>) {
        playbackQueue.addToQueue(items)
    }

    suspend fun playNext(item: JellyWaveMediaItem) {
        playbackQueue.insertNext(listOf(item))
    }

    suspend fun playNext(items: List<JellyWaveMediaItem>) {
        playbackQueue.insertNext(items)
    }

    suspend fun playInstantMix(seedItemId: UUID) {
        val mix = musicRepository.getInstantMixFromSong(seedItemId)
        playNow(mix)
    }
}
