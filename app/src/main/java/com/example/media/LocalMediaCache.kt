package com.example.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.AttachmentKind
import com.example.model.AttachmentMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

data class CachedGalleryItem(
    val file: File,
    val displayName: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

object LocalMediaCache {
    private const val MEDIA_DIR = "studio_media"
    private const val BINARY_DIR = "studio_attachments"

    private fun mediaDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, MEDIA_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun binaryDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, BINARY_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun cacheFileName(name: String, sizeBytes: Long): String {
        val sanitized = name.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
        return "${sizeBytes}_${sanitized}.jpg"
    }

    private fun binaryCacheFileName(name: String, sizeBytes: Long): String {
        val sanitized = name.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
        return "${sizeBytes}_${sanitized}.bin"
    }

    fun resolveCachedImageFile(context: Context, meta: AttachmentMeta): File? {
        if (AttachmentKind.fromName(meta.kind) != AttachmentKind.IMAGE) return null
        val candidate = File(mediaDir(context), cacheFileName(meta.name, meta.sizeBytes))
        return candidate.takeIf { it.exists() && it.length() > 0L }
    }

    fun resolveCachedBinaryFile(context: Context, meta: AttachmentMeta): File? {
        val candidate = File(binaryDir(context), binaryCacheFileName(meta.name, meta.sizeBytes))
        return candidate.takeIf { it.exists() && it.length() > 0L }
    }

    suspend fun saveImageBytes(
        context: Context,
        name: String,
        bytes: ByteArray
    ): File = withContext(Dispatchers.IO) {
        val file = File(mediaDir(context), cacheFileName(name, bytes.size.toLong()))
        file.writeBytes(bytes)
        file
    }

    suspend fun saveBinaryBytes(
        context: Context,
        name: String,
        bytes: ByteArray
    ): File? = withContext(Dispatchers.IO) {
        if (bytes.size > 4 * 1024 * 1024) return@withContext null
        runCatching {
            val file = File(binaryDir(context), binaryCacheFileName(name, bytes.size.toLong()))
            file.writeBytes(bytes)
            file
        }.getOrNull()
    }

    suspend fun saveGeneratedBitmap(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): Pair<AttachmentMeta, ByteArray> = withContext(Dispatchers.IO) {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        val bytes = out.toByteArray()
        val file = File(mediaDir(context), cacheFileName(fileName, bytes.size.toLong()))
        file.writeBytes(bytes)
        val meta = AttachmentMeta(
            kind = AttachmentKind.IMAGE.name,
            name = fileName,
            mimeType = "image/jpeg",
            sizeBytes = bytes.size.toLong()
        )
        meta to bytes
    }

    suspend fun listGalleryImages(context: Context): List<CachedGalleryItem> =
        withContext(Dispatchers.IO) {
            mediaDir(context).listFiles()
                ?.filter { it.isFile && it.length() > 0L }
                ?.sortedByDescending { it.lastModified() }
                ?.map { file ->
                    val strippedName = file.name
                        .substringAfter('_', file.name)
                        .removeSuffix(".jpg")
                        .ifBlank { file.name }
                    CachedGalleryItem(
                        file = file,
                        displayName = strippedName,
                        sizeBytes = file.length(),
                        lastModifiedMs = file.lastModified()
                    )
                }
                ?: emptyList()
        }

    suspend fun getCacheSizeBytes(context: Context): Long = withContext(Dispatchers.IO) {
        val imgBytes = mediaDir(context).listFiles()?.sumOf { it.length() } ?: 0L
        val binBytes = binaryDir(context).listFiles()?.sumOf { it.length() } ?: 0L
        imgBytes + binBytes
    }

    suspend fun clearAllCaches(context: Context) = withContext(Dispatchers.IO) {
        mediaDir(context).listFiles()?.forEach { runCatching { it.delete() } }
        binaryDir(context).listFiles()?.forEach { runCatching { it.delete() } }
    }

    suspend fun loadBitmapFromFile(file: File): Bitmap? = withContext(Dispatchers.IO) {
        try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveToGallery(context: Context, sourceFile: File, displayName: String): Result<Uri> =
        withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/AI Studio"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext Result.failure(IllegalStateException("Не удалось создать запись в Галерее."))
                    resolver.openOutputStream(uri)?.use { out ->
                        sourceFile.inputStream().use { input -> input.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Result.success(uri)
                } else {
                    Result.failure(
                        IllegalStateException("Используйте кнопку «Поделиться», чтобы экспортировать изображение.")
                    )
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun createShareIntent(context: Context, file: File): Intent {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createTextShareIntent(subject: String, content: String): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
        }
    }
}
