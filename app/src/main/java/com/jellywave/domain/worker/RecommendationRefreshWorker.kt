package com.jellywave.domain.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jellywave.data.database.RecommendationDao
import com.jellywave.data.database.ServerDao
import com.jellywave.data.repository.RecommendationRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull
import timber.log.Timber

/**
 * Periodic WorkManager job that refreshes recommendation caches.
 * Runs every 6 hours when on WiFi.
 * Deletes stale recommendations and pre-fetches fresh ones.
 */
class RecommendationRefreshWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val recommendationRepository: RecommendationRepository,
    private val recommendationDao: RecommendationDao,
    private val serverDao: ServerDao
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Timber.d("RecommendationRefreshWorker: starting refresh")
        return try {
            // Clean up old recommendations
            recommendationDao.deleteOldRecommendations()

            // Get active server and refresh
            val activeServer = serverDao.getActiveServer().firstOrNull()
            if (activeServer != null) {
                recommendationRepository.getHomeSections(activeServer.id)
                Timber.d("RecommendationRefreshWorker: refresh complete")
            } else {
                Timber.d("RecommendationRefreshWorker: no active server, skipping")
            }
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "RecommendationRefreshWorker: failed")
            Result.retry()
        }
    }
}
