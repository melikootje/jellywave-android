package com.jellywave.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jellywave.data.entity.DownloadEntity
import com.jellywave.data.entity.ListeningHistoryEntity
import com.jellywave.data.entity.LyricsEntity
import com.jellywave.data.entity.RecommendationEntity
import com.jellywave.data.entity.RecommendationItemEntity
import com.jellywave.data.entity.ServerEntity
import com.jellywave.data.entity.UserEntity

@Database(
    entities = [
        ServerEntity::class,
        UserEntity::class,
        DownloadEntity::class,
        LyricsEntity::class,
        ListeningHistoryEntity::class,
        RecommendationEntity::class,
        RecommendationItemEntity::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class JellyWaveDatabase : RoomDatabase() {
    abstract fun serverDao(): ServerDao
    abstract fun userDao(): UserDao
    abstract fun downloadDao(): DownloadDao
    abstract fun lyricsDao(): LyricsDao
    abstract fun listeningHistoryDao(): ListeningHistoryDao
    abstract fun recommendationDao(): RecommendationDao
}
