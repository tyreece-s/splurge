package com.group3.splurge.data.remote

import android.util.Log
import com.group3.splurge.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReceiptPhotoUploader @Inject constructor(
    private val supabase: SupabaseClient
) {
    /**
     * Uploads a device-local receipt file and returns a public https URL for [expenses.photo_url].
     * Returns null when offline, file missing, or upload fails (caller should retry via pending sync).
     */
    suspend fun uploadLocalReceipt(
        localPath: String?,
        userId: String,
        expenseId: Int
    ): String? {
        if (localPath.isNullOrBlank() || !localPath.isLocalPhotoPath()) {
            return localPath.photoUrlForRemoteSync()
        }
        if (userId.isBlank() || expenseId <= 0) return null

        val file = File(localPath)
        if (!file.exists()) {
            Log.w(TAG, "Receipt file missing: $localPath")
            return null
        }

        val objectPath = "$userId/$expenseId.jpg"
        return runCatching {
            supabase.storage.from(BUCKET).upload(objectPath, file.readBytes()) {
                upsert = true
            }
            publicUrl(objectPath)
        }.onFailure { e ->
            Log.w(TAG, "Receipt upload failed: ${e.message}")
        }.getOrNull()
    }

    private fun publicUrl(objectPath: String): String {
        val base = BuildConfig.SUPABASE_URL.trim().removeSuffix("/")
            .replace(Regex("/rest/v1/?$"), "")
        return "$base/storage/v1/object/public/$BUCKET/$objectPath"
    }

    companion object {
        const val BUCKET = "expense-receipts"
        private const val TAG = "ReceiptPhotoUploader"
    }
}
