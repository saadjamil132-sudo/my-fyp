package com.fyp.eventlens.data.local.converter

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Helpers shared by mappers to translate LocalDateTime <-> epoch millis (UTC). */
object DateTimeConverters {
    fun toEpoch(dateTime: LocalDateTime): Long =
        dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun fromEpoch(epochMillis: Long): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
}

/** Room TypeConverters. Currently the schema stores primitives directly, but this
 *  is wired into the database for forward-compatibility with nullable timestamps. */
class RoomConverters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDateTime? = value?.let(DateTimeConverters::fromEpoch)

    @TypeConverter
    fun toTimestamp(value: LocalDateTime?): Long? = value?.let(DateTimeConverters::toEpoch)
}
