package com.group3.splurge.data.remote

import java.io.File

/** Local filesystem paths are kept in Room only; Supabase stores http(s) URLs when available. */
fun String?.photoUrlForRemoteSync(): String? = this?.takeIf { url ->
    url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)
}

fun String?.isLocalPhotoPath(): Boolean = this != null && photoUrlForRemoteSync() == null

/**
 * Coil model: prefer on-device file (works offline). Remote https only when no local file.
 */
fun String?.toPhotoDisplayModel(): Any? {
    if (isNullOrBlank()) return null
    if (isLocalPhotoPath()) {
        val file = File(this)
        if (file.exists()) return file
    }
    val remote = photoUrlForRemoteSync()
    if (remote != null) return remote
    if (isLocalPhotoPath()) return File(this)
    return this
}
