package com.group3.splurge.data.local.converters

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

class DateConverters {
    @TypeConverter
    @RequiresApi(Build.VERSION_CODES.O)
    fun fromTimestamp(value: Long?): OffsetDateTime? {
        return value?.let {
            OffsetDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneOffset.UTC)
        }
    }

    @TypeConverter
    @RequiresApi(Build.VERSION_CODES.O)
    fun dateToTimestamp(date: OffsetDateTime?): Long? {
        return date?.toInstant()?.toEpochMilli()
    }
}