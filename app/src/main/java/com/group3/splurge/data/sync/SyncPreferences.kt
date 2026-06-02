package com.group3.splurge.data.sync

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun markPendingUpload(userId: String) {
        if (userId.isBlank()) return
        prefs.edit().putBoolean(pendingKey(userId), true).apply()
    }

    fun hasPendingUpload(userId: String): Boolean =
        userId.isNotBlank() && prefs.getBoolean(pendingKey(userId), false)

    fun clearPendingUpload(userId: String) {
        if (userId.isBlank()) return
        prefs.edit().remove(pendingKey(userId)).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun pendingKey(userId: String) = "pending_upload_$userId"

    companion object {
        private const val PREFS_NAME = "splurge_sync"
    }
}
