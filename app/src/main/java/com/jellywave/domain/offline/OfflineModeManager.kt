package com.jellywave.domain.offline

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.jellywave.data.database.DownloadDao
import com.jellywave.data.entity.DownloadEntity
import com.jellywave.data.entity.DownloadStatus
import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.util.NetworkMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages offline playback mode and download tracking.
 *
 * Offline Mode behaviour:
 * - When enabled: only serve content from [DownloadDao] (local files).
 * - When disabled: serve from server; if network unavailable, fall back to local.
 *
 * Download tracking (actual file download is performed by DownloadWorker).
 */
@Singleton
class OfflineModeManager @Inject constructor(
    private val downloadDao: DownloadDao,
    private val networkMonitor: NetworkMonitor,
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        val OFFLINE_MODE_KEY = booleanPreferencesKey("offline_mode")
    }

    /** True when offline mode is force-enabled OR network is unavailable. */
    val isOffline: Flow<Boolean> = combine(
        dataStore.data,
        networkMonitor.isOnline
    ) { prefs, online ->
        val forceOffline = prefs[OFFLINE_MODE_KEY] ?: false
        forceOffline || !online
    }

    suspend fun isItemAvailableOffline(itemId: UUID): Boolean {
        val download = downloadDao.getDownload(itemId).firstOrNull() ?: return false
        return download.status == DownloadStatus.COMPLETED && download.localPath != null
    }

    fun getDownloadedItems(serverId: UUID): Flow<List<DownloadEntity>> =
        downloadDao.getDownloadsByServer(serverId)

    fun getDownload(itemId: UUID): Flow<DownloadEntity?> =
        downloadDao.getDownload(itemId)

    suspend fun enqueueDownload(item: JellyWaveMediaItem, serverId: UUID) {
        val existing = downloadDao.getDownload(item.id).firstOrNull()
        if (existing?.status == DownloadStatus.COMPLETED) {
            Timber.d("Item ${item.id} already downloaded")
            return
        }
        downloadDao.insert(
            DownloadEntity(
                itemId = item.id,
                serverId = serverId,
                itemName = item.name,
                artistName = item.artistName,
                albumName = item.albumName,
                status = DownloadStatus.PENDING,
                localPath = null,
                artworkLocalPath = null,
                bitrateKbps = null,
                fileSizeBytes = null,
                enqueuedAt = java.time.Instant.now(),
                completedAt = null
            )
        )
        Timber.d("Enqueued download for ${item.name}")
    }

    suspend fun deleteDownload(itemId: UUID) {
        val download = downloadDao.getDownload(itemId).firstOrNull() ?: return
        download.localPath?.let { path ->
            try {
                java.io.File(path).delete()
            } catch (e: Exception) {
                Timber.e(e, "Failed to delete local file: $path")
            }
        }
        downloadDao.delete(itemId)
        Timber.d("Deleted download for $itemId")
    }

    suspend fun setForceOffline(enabled: Boolean) {
        dataStore.edit { it[OFFLINE_MODE_KEY] = enabled }
    }
}
