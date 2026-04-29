package com.group3.splurge.data.local.converters

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset

@RunWith(AndroidJUnit4::class)
class DateConvertersTest {

    private val converters = DateConverters()

    @Test
    fun fromTimestamp_convertsCorrectly() {
        val timestamp = 1704110400000L
        val expectedDate = OffsetDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneOffset.UTC)
        val result = converters.fromTimestamp(timestamp)

        assertEquals(expectedDate, result)
        assertEquals(ZoneOffset.UTC, result?.offset)
    }

    @Test
    fun dateToTimestamp_convertsCorrectly() {
        val date = OffsetDateTime.of(2024, 1, 1, 12, 0, 0, 0, ZoneOffset.UTC)
        val expectedTimestamp = 1704110400000L
        val result = converters.dateToTimestamp(date)

        assertEquals(expectedTimestamp, result)
    }

    @Test
    fun roundTrip_isConsistent() {
        val originalDate = OffsetDateTime.now(ZoneOffset.UTC)
        val timestamp = converters.dateToTimestamp(originalDate)
        val resultDate = converters.fromTimestamp(timestamp)

        assertEquals(originalDate.toInstant().toEpochMilli(), resultDate?.toInstant()?.toEpochMilli())
    }

    @Test
    fun nullInputs_returnNull() {
        assertNull(converters.fromTimestamp(null))
        assertNull(converters.dateToTimestamp(null))
    }
}