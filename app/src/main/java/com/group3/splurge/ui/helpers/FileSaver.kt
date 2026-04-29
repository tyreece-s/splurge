package com.group3.splurge.ui.helpers

import android.content.Context
import android.net.Uri
import java.io.File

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