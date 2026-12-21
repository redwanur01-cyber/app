package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object CompanyLogoHelper {
    private const val MAX_DIM = 512

    suspend fun saveLogoFromUri(context: Context, uri: Uri, oldPath: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return@withContext null

                val scale = max(original.width, original.height).toFloat() / MAX_DIM.toFloat()
                val resized = if (scale > 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width / scale).toInt().coerceAtLeast(1),
                        (original.height / scale).toInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    original
                }

                // Clean up previous logo file if stored in app filesDir
                if (oldPath.isNotBlank()) {
                    runCatching {
                        val oldFile = File(oldPath)
                        if (oldFile.exists() && oldFile.parentFile == context.filesDir) {
                            oldFile.delete()
                        }
                    }
                }

                val targetFile = File(context.filesDir, "company_logo_${System.currentTimeMillis()}.png")
                FileOutputStream(targetFile).use { out ->
                    resized.compress(Bitmap.CompressFormat.PNG, 92, out)
                }
                if (resized !== original) {
                    resized.recycle()
                }
                original.recycle()
                targetFile.absolutePath
            }.getOrNull()
        }

    fun deleteLogoFile(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile == context.filesDir) {
                file.delete()
            }
        }
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        return runCatching {
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }.getOrNull()
    }
}
