package com.campus.findit.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Handles both gallery image persistence and FileProvider URIs for camera capture,
 * keeping Room-stored image URIs valid across app restarts.
 */
object ImageStorageHelper {

    suspend fun copyImageToAppStorage(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val imagesDir = File(context.filesDir, "item_images").apply {
                    if (!exists()) mkdirs()
                }
                val fileName = "findit_${System.currentTimeMillis()}.jpg"
                val destFile = File(imagesDir, fileName)
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(destFile).toString()
            }.getOrNull()
        }

    fun createCameraImageFileAndUri(context: Context): Pair<File, Uri> {
        val imagesDir = File(context.filesDir, "item_images").apply {
            if (!exists()) mkdirs()
        }
        val imageFile = File(imagesDir, "findit_cam_${System.currentTimeMillis()}.jpg")
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        return imageFile to contentUri
    }
}
