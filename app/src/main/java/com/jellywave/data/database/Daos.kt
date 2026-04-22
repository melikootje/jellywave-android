package com.jellywave.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jellywave.data.entity.ServerEntity
import com.jellywave.data.entity.UserEntity
import com.jellywave.data.entity.DownloadEntity
import com.jellywave.data.entity.DownloadStatus
import java.time.Instant
import com.jellywave.data.entity.LyricsEntity
import com.jellywave.data.entity.ListeningHistoryEntity
import com.jellywave.data.entity.RecommendationEntity
import com.jellywave.data.entity.RecommendationItemEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface ServerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(server: ServerEntity)

    @Update
    suspend fun update(server: ServerEntity)

    @Delete
    suspend fun delete(server: ServerEntity)

    @Query("SELECT * FROM servers")
    fun getAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE isActive = 1 LIMIT 1")
    fun getActiveServer(): Flow<ServerEntity?>

    @Query("SELECT * FROM servers WHERE id = :id")
    fun getServerById(id: UUID): Flow<ServerEntity?>
}

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("SELECT * FROM users WHERE serverId = :serverId")
    fun getUsersByServer(serverId: UUID): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isActive = 1 LIMIT 1")
    fun getActiveUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id")
    fun getUserById(id: UUID): Flow<UserEntity?>
}

@Dao
interface DownloadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(download: DownloadEntity)

    @Update
    suspend fun update(download: DownloadEntity)

    @Delete
    suspend fun delete(download: DownloadEntity)

    @Query("SELECT * FROM downloads WHERE serverId = :serverId")
    fun getDownloadsByServer(serverId: UUID): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE itemId = :itemId")
    fun getDownloadByItem(itemId: UUID): Flow<DownloadEntity?>

    // Alias used by OfflineModeManager / DownloadWorker
    @Query("SELECT * FROM downloads WHERE itemId = :itemId")
    fun getDownload(itemId: UUID): Flow<DownloadEntity?>

    @Query("DELETE FROM downloads WHERE itemId = :itemId")
    suspend fun delete(itemId: UUID)

    @Query("UPDATE downloads SET status = :status WHERE itemId = :itemId")
    suspend fun updateStatus(itemId: UUID, status: DownloadStatus)

    @Query("UPDATE downloads SET status = :status, localPath = :localPath, completedAt = :completedAt, fileSizeBytes = :fileSizeBytes WHERE itemId = :itemId")
    suspend fun updateStatus(itemId: UUID, status: DownloadStatus, localPath: String, completedAt: Instant, fileSizeBytes: Long)

    @Query("DELETE FROM downloads WHERE enqueuedAt < datetime('now', '-30 days')")
    suspend fun deleteOldDownloads()
}

@Dao
interface LyricsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(lyrics: LyricsEntity)

    @Delete
    suspend fun delete(lyrics: LyricsEntity)

    @Query("SELECT * FROM lyrics WHERE itemId = :itemId")
    fun getLyricsByItem(itemId: UUID): Flow<LyricsEntity?>

    @Query("DELETE FROM lyrics WHERE fetchedAt < datetime('now', '-90 days')")
    suspend fun deleteOldLyrics()
}

@Dao
interface ListeningHistoryDao {
    @Insert
    suspend fun insert(entry: ListeningHistoryEntity)

    @Query("SELECT * FROM listening_history WHERE serverId = :serverId ORDER BY playedAt DESC LIMIT :limit")
    fun getRecentHistory(serverId: UUID, limit: Int = 100): Flow<List<ListeningHistoryEntity>>

    @Query("SELECT * FROM listening_history WHERE serverId = :serverId AND playedAt >= datetime('now', '-7 days') ORDER BY playedAt DESC")
    fun getWeeklyHistory(serverId: UUID): Flow<List<ListeningHistoryEntity>>

    @Query("DELETE FROM listening_history WHERE playedAt < datetime('now', '-90 days')")
    suspend fun deleteOldHistory()

    @Query("SELECT COUNT(*) FROM listening_history WHERE serverId = :serverId AND itemId = :itemId")
    suspend fun getPlayCount(serverId: UUID, itemId: UUID): Int
}

@Dao
interface RecommendationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendation(rec: RecommendationEntity): Long

    @Insert
    suspend fun insertRecommendationItems(items: List<RecommendationItemEntity>)

    @Query("SELECT * FROM recommendations WHERE type = :type ORDER BY generatedAt DESC LIMIT 1")
    fun getLatestByType(type: String): Flow<RecommendationEntity?>

    @Query("SELECT * FROM recommendation_items WHERE recommendationId = :recommendationId ORDER BY position")
    fun getRecommendationItems(recommendationId: Long): Flow<List<RecommendationItemEntity>>

    @Query("DELETE FROM recommendations WHERE generatedAt < datetime('now', '-6 hours')")
    suspend fun deleteOldRecommendations()
}
