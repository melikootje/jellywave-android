package com.jellywave.data.database

import androidx.room.TypeConverter
import java.time.Instant
import java.util.UUID

class DatabaseConverters {

    @TypeConverter
    fun fromUUID(value: UUID?): String? = value?.toString()

    @TypeConverter
    fun toUUID(value: String?): UUID? = value?.let { UUID.fromString(it) }

    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    @TypeConverter
    fun fromStringSet(value: Set<String>?): String? = value?.joinToString(",")

    @TypeConverter
    fun toStringSet(value: String?): Set<String>? = value?.split(",")?.toSet()
}
