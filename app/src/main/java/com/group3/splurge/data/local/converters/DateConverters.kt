package com.group3.splurge.data.local.converters

import androidx.room.TypeConverter
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

/*
Room can only store primitive types in SQLite (strings, numbers, etc.).
TypeConverter turns:
- Kotlin type OffsetDateTime --> SQLite type Long for storage.
- Long --> OffsetDateTime for retrieval.
(Android Developers, n.d.)
*/

class DateConverters {
    @TypeConverter
    fun fromTimestamp(value: Long?): OffsetDateTime? {
        return value?.let {
            OffsetDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC) // (Banes, 2017)
        }
    }

    @TypeConverter
    fun dateToTimestamp(date: OffsetDateTime?): Long? {
        return date?.toInstant()?.toEpochMilli()
    }
}