package com.group3.splurge.ui.helpers

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun createCameraUri(context: Context): Uri {
    val file = File(context.cacheDir, "camera_temp_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

public fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val fileName = "expense_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        file.absolutePath
    } catch (e: Exception)
    {
        e.printStackTrace()
        null
    }
}