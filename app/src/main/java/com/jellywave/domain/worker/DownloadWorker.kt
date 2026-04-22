package com.jellywave.domain.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jellywave.data.database.DownloadDao
import com.jellywave.data.entity.DownloadStatus
import com.jellywave.domain.playback.JellyfinApiManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.util.UUID

/**
 * WorkManager job that downloads audio files to local storage.
 *
 * Input data expected:
 *  - "item_id" : String UUID of the item to download
 *  - "server_id" : String UUID of the server
 */
class DownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val downloadDao: DownloadDao,
    private val jellyfinApiManager: JellyfinApiManager
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val KEY_ITEM_ID = "item_id"
        const val KEY_SERVER_ID = "server_id"
    }

    override suspend fun doWork(): Result {
        val itemIdStr = inputData.getString(KEY_ITEM_ID) ?: return Result.failure()
        val itemId = runCatching { UUID.fromString(itemIdStr) }.getOrNull() ?: return Result.failure()

        val download = downloadDao.getDownload(itemId).firstOrNull() ?: return Result.failure()
        if (download.status == DownloadStatus.COMPLETED) return Result.success()

        return withContext(Dispatchers.IO) {
            try {
                // Mark as in-progress
                downloadDao.updateStatus(itemId, DownloadStatus.IN_PROGRESS)

                // Build stream URL
                val streamUrl = jellyfinApiManager.audioStreamUrl(
                    itemId = itemId,
                    maxBitrateKbps = 320
                )

                // Prepare local file
                val fileName = "${itemId}.audio"
                val outputFile = File(applicationContext.filesDir, "downloads/$fileName")
                outputFile.parentFile?.mkdirs()

                // Stream download
                val connection = URL(streamUrl).openConnection() as HttpURLConnection
                connection.connectTimeout = 15_000
                connection.readTimeout = 30_000
                connection.inputStream.use { input ->
                    FileOutputStream(outputFile).use { output ->
                        input.copyTo(output)
                    }
                }

                // Mark complete
                downloadDao.updateStatus(
                    itemId = itemId,
                    status = DownloadStatus.COMPLETED,
                    localPath = outputFile.absolutePath,
                    completedAt = Instant.now(),
                    fileSizeBytes = outputFile.length()
                )
                Timber.d("Download complete: $itemId at ${outputFile.absolutePath}")
                Result.success()
            } catch (e: Exception) {
                Timber.e(e, "Download failed for $itemId")
                downloadDao.updateStatus(itemId, DownloadStatus.FAILED)
                Result.retry()
            }
        }
    }
}
