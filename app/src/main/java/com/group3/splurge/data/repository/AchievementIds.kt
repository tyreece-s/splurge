package com.group3.splurge.data.repository

import java.time.LocalDate
import java.util.UUID

/** Deterministic UUIDs so Room and Supabase share stable primary keys per user + key/date. */
internal object AchievementIds {
    fun achievementId(userId: String, key: String): String =
        UUID.nameUUIDFromBytes("$userId|achievement|$key".toByteArray(Charsets.UTF_8)).toString()

    fun activityId(userId: String, date: LocalDate): String =
        UUID.nameUUIDFromBytes("$userId|activity|$date".toByteArray(Charsets.UTF_8)).toString()
}
