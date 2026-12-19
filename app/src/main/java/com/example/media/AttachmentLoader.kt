package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.AttachmentKind
import com.example.model.PendingAttachment
import com.example.perf.DevicePerformanceProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID

private const val MAX_INLINE_BYTES = 18 * 1024 * 1024L // Safe margin under 20MB inline limit
private const val MAX_RAW_IMAGE_COPY_BYTES = 36 * 1024 * 1024L

object AttachmentLoader {
    suspend fun loadFromUri(
        context: Context,
        uri: Uri,
        forcedKind: AttachmentKind? = null
    ): Result<PendingAttachment> = withContext(Dispatchers.IO) {
        try {
            DevicePerformanceProfile.init(context)
            val resolver = context.contentResolver
            val detectedMime = resolver.getType(uri) ?: "application/octet-stream"
            val name = queryDisplayName(context, uri) ?: defaultFileName(forcedKind, detectedMime)
            val kind = forcedKind ?: inferKind(detectedMime, name)
            val normalizedMime = normalizeMimeType(kind, detectedMime, name)

            val (finalBytes, finalMime) = if (kind == AttachmentKind.IMAGE) {
                loadAndCompressImageFromUri(context, uri, normalizedMime, name)
            } else {
                val rawBytes = resolver.openInputStream(uri)?.use { input ->
                    val buffer = ByteArrayOutputStream()
                    val chunk = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_INLINE_BYTES) {
                            throw IllegalArgumentException(
                                "Файл «$name» превышает лимит 18 МБ для встроенной передачи в Gemini."
                            )
                        }
                        buffer.write(chunk, 0, read)
                    }
                    buffer.toByteArray()
                } ?: throw IllegalStateException("Не удалось прочитать выбранный файл.")
                rawBytes to normalizedMime
            }

            if (finalBytes.size > MAX_INLINE_BYTES) {
                throw IllegalArgumentException(
                    "Размер «$name» превышает допустимый предел 18 МБ."
                )
            }

            Result.success(
                PendingAttachment(
                    id = UUID.randomUUID().toString(),
                    kind = kind,
                    name = name,
                    mimeType = finalMime,
                    bytes = finalBytes,
                    sizeBytes = finalBytes.size.toLong()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: OutOfMemoryError) {
            LocalMediaCache.trimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
            Result.failure(IllegalArgumentException("Недостаточно памяти для обработки этого файла. Выберите файл меньшего размера."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun loadAndCompressImageFromUri(
        context: Context,
        uri: Uri,
        originalMime: String,
        displayName: String
    ): Pair<ByteArray, String> {
        val tempFile = File.createTempFile("studio_attach_", ".tmp", context.cacheDir)
        try {
            var copiedBytes = 0L
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    val chunk = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(chunk)
                        if (read <= 0) break
                        copiedBytes += read
                        if (copiedBytes > MAX_RAW_IMAGE_COPY_BYTES) {
                            throw IllegalArgumentException(
                                "Изображение «$displayName» слишком велико (лимит 36 МБ)."
                            )
                        }
                        output.write(chunk, 0, read)
                    }
                }
            } ?: throw IllegalStateException("Не удалось прочитать выбранный файл.")

            val maxDim = DevicePerformanceProfile.attachmentImageMaxDimensionPx
            val preferRgb565 = DevicePerformanceProfile.preferRgb565
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(tempFile.absolutePath, bounds)
            val width = bounds.outWidth
            val height = bounds.outHeight
            if (width <= 0 || height <= 0) {
                if (copiedBytes > MAX_INLINE_BYTES) {
                    throw IllegalArgumentException("Размер «$displayName» превышает допустимый предел 18 МБ.")
                }
                return tempFile.readBytes() to originalMime
            }

            val exifMatrix = buildOrientationMatrix(readExifOrientationFromFile(tempFile))
            val needsResize = width > maxDim || height > maxDim || copiedBytes > 3 * 1024 * 1024L
            if (!needsResize && exifMatrix == null && copiedBytes <= MAX_INLINE_BYTES) {
                return tempFile.readBytes() to originalMime
            }

            val baseSample = LocalMediaCache.calculateInSampleSize(width, height, maxDim)
            val preferredConfig = if (preferRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            var decoded: Bitmap? = null
            for (attempt in 0..1) {
                val sample = baseSample * (1 shl attempt)
                try {
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = preferredConfig
                        inDither = preferRgb565
                    }
                    decoded = BitmapFactory.decodeFile(tempFile.absolutePath, decodeOpts)
                    if (decoded != null) break
                } catch (_: OutOfMemoryError) {
                    LocalMediaCache.trimMemory(android.content.ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
                }
            }

            val safeDecoded = decoded
                ?: if (copiedBytes <= MAX_INLINE_BYTES) {
                    return tempFile.readBytes() to originalMime
                } else {
                    throw OutOfMemoryError("Cannot decode oversized bitmap")
                }

            val oriented = if (exifMatrix != null) {
                Bitmap.createBitmap(safeDecoded, 0, 0, safeDecoded.width, safeDecoded.height, exifMatrix, true).also {
                    if (it !== safeDecoded) safeDecoded.recycle()
                }
            } else {
                safeDecoded
            }

            val scale = minOf(
                maxDim.toFloat() / oriented.width,
                maxDim.toFloat() / oriented.height,
                1f
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    oriented,
                    (oriented.width * scale).toInt().coerceAtLeast(1),
                    (oriented.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                oriented
            }

            val quality = if (DevicePerformanceProfile.isLegacyOrLowRam) 85 else 88
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled !== oriented) scaled.recycle()
            oriented.recycle()
            return out.toByteArray() to "image/jpeg"
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun defaultFileName(kind: AttachmentKind?, mime: String): String = when (kind) {
        AttachmentKind.IMAGE -> "image_${System.currentTimeMillis()}.jpg"
        AttachmentKind.AUDIO -> "audio_${System.currentTimeMillis()}.m4a"
        else -> if (mime.contains("pdf")) "document.pdf" else "file_${System.currentTimeMillis()}"
    }

    private fun inferKind(mime: String, name: String): AttachmentKind {
        val lowerMime = mime.lowercase()
        val lowerName = name.lowercase()
        return when {
            lowerMime.startsWith("image/") -> AttachmentKind.IMAGE
            lowerMime.startsWith("audio/") ||
                lowerName.endsWith(".mp3") ||
                lowerName.endsWith(".wav") ||
                lowerName.endsWith(".m4a") ||
                lowerName.endsWith(".ogg") -> AttachmentKind.AUDIO
            else -> AttachmentKind.DOCUMENT
        }
    }

    private fun normalizeMimeType(kind: AttachmentKind, mime: String, name: String): String {
        if (mime != "application/octet-stream" && mime.isNotBlank()) return mime
        val lower = name.lowercase()
        return when (kind) {
            AttachmentKind.IMAGE -> "image/jpeg"
            AttachmentKind.AUDIO -> when {
                lower.endsWith(".mp3") -> "audio/mpeg"
                lower.endsWith(".wav") -> "audio/wav"
                lower.endsWith(".ogg") -> "audio/ogg"
                else -> "audio/mp4"
            }
            AttachmentKind.DOCUMENT -> when {
                lower.endsWith(".pdf") -> "application/pdf"
                lower.endsWith(".json") -> "application/json"
                lower.endsWith(".csv") -> "text/csv"
                lower.endsWith(".md") -> "text/markdown"
                else -> "text/plain"
            }
        }
    }

    private fun readExifOrientationFromFile(file: File): Int {
        return try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Throwable) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    private fun buildOrientationMatrix(orientation: Int): Matrix? {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return null
        }
        return matrix
    }
}

fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes Б"
    bytes < 1024 * 1024 -> "${bytes / 1024} КБ"
    else -> String.format(Locale.US, "%.1f МБ", bytes / (1024f * 1024f))
}
