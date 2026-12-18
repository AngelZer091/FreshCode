package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Copies a user-selected Android Photo Picker image into app-private storage
 * at a compact thumbnail resolution so it persists reliably across sessions
 * without requiring any storage permissions.
 */
object ImageStorageHelper {

    suspend fun copyPickedImageToInternalStorage(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val imagesDir = File(context.filesDir, "item_images").apply {
                    if (!exists()) mkdirs()
                }
                val targetFile = File(imagesDir, "item_${UUID.randomUUID()}.jpg")

                // Decode with sampling to keep storage lightweight (~384px max side)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                }
                var sampleSize = 1
                val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                while (maxSide / sampleSize > 512) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@runCatching null

                FileOutputStream(targetFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }
                bitmap.recycle()
                Uri.fromFile(targetFile).toString()
            }.getOrNull()
        }
}
