package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.example.model.AttachmentKind
import com.example.model.PendingAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

private const val MAX_INLINE_BYTES = 18 * 1024 * 1024L // Safe margin under 20MB inline limit
private const val MAX_IMAGE_DIMENSION = 1600

object AttachmentLoader {
    suspend fun loadFromUri(
        context: Context,
        uri: Uri,
        forcedKind: AttachmentKind? = null
    ): Result<PendingAttachment> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val detectedMime = resolver.getType(uri) ?: "application/octet-stream"
            val name = queryDisplayName(context, uri) ?: defaultFileName(forcedKind, detectedMime)
            val kind = forcedKind ?: inferKind(detectedMime, name)

            val rawBytes = resolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(16 * 1024)
                var total = 0L
                while (true) {
                    val read = input.read(chunk)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_INLINE_BYTES && kind != AttachmentKind.IMAGE) {
                        throw IllegalArgumentException(
                            "Файл «$name» превышает лимит 18 МБ для встроенной передачи в Gemini."
                        )
                    }
                    buffer.write(chunk, 0, read)
                }
                buffer.toByteArray()
            } ?: throw IllegalStateException("Не удалось прочитать выбранный файл.")

            val (finalBytes, finalMime) = if (kind == AttachmentKind.IMAGE) {
                compressImageIfNeeded(rawBytes, detectedMime)
            } else {
                rawBytes to normalizeMimeType(kind, detectedMime, name)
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
        } catch (e: Exception) {
            Result.failure(e)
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

    private fun compressImageIfNeeded(rawBytes: ByteArray, originalMime: String): Pair<ByteArray, String> {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0) {
            return rawBytes to originalMime
        }

        val needsResize = width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION || rawBytes.size > 3 * 1024 * 1024
        if (!needsResize) {
            return rawBytes to originalMime
        }

        var sampleSize = 1
        while ((width / sampleSize) > MAX_IMAGE_DIMENSION * 2 || (height / sampleSize) > MAX_IMAGE_DIMENSION * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: return rawBytes to originalMime

        val scale = minOf(
            MAX_IMAGE_DIMENSION.toFloat() / decoded.width,
            MAX_IMAGE_DIMENSION.toFloat() / decoded.height,
            1f
        )
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        return out.toByteArray() to "image/jpeg"
    }
}

class AudioRecorderController(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    fun startRecording(): Result<Unit> {
        return try {
            stopAndCleanup()
            val file = File(context.cacheDir, "voice_prompt_${System.currentTimeMillis()}.m4a")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            outputFile = file
            Result.success(Unit)
        } catch (e: Exception) {
            stopAndCleanup()
            Result.failure(e)
        }
    }

    fun stopAndBuildAttachment(): Result<PendingAttachment> {
        return try {
            val activeRecorder = recorder
                ?: return Result.failure(IllegalStateException("Запись не была запущена."))
            val file = outputFile
                ?: return Result.failure(IllegalStateException("Аудиофайл не найден."))

            try {
                activeRecorder.stop()
            } finally {
                activeRecorder.release()
                recorder = null
            }

            val bytes = file.readBytes()
            file.delete()
            outputFile = null

            if (bytes.isEmpty()) {
                return Result.failure(IllegalStateException("Записанный аудиофайл пуст."))
            }

            Result.success(
                PendingAttachment(
                    id = UUID.randomUUID().toString(),
                    kind = AttachmentKind.AUDIO,
                    name = "Голосовая заметка.m4a",
                    mimeType = "audio/mp4",
                    bytes = bytes,
                    sizeBytes = bytes.size.toLong()
                )
            )
        } catch (e: Exception) {
            stopAndCleanup()
            Result.failure(e)
        }
    }

    fun stopAndCleanup() {
        try {
            recorder?.run {
                try {
                    stop()
                } catch (_: Exception) {
                }
                release()
            }
        } catch (_: Exception) {
        } finally {
            recorder = null
            outputFile?.delete()
            outputFile = null
        }
    }
}

fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes Б"
    bytes < 1024 * 1024 -> "${bytes / 1024} КБ"
    else -> String.format("%.1f МБ", bytes / (1024f * 1024f))
}
