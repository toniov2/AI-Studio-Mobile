package com.example.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.PendingAttachment
import com.example.model.StudioAspectRatio
import com.example.model.StudioModelOption
import com.example.model.StudioThinkingLevel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.TextPart
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GeminiStudioRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed interface StreamEvent {
    data class Chunk(val accumulatedText: String, val activeModelId: String) : StreamEvent
    data class Completed(
        val fullText: String,
        val modelUsed: String,
        val durationMs: Long
    ) : StreamEvent
}

data class GeneratedImageResult(
    val bitmap: Bitmap,
    val caption: String,
    val modelUsed: String,
    val durationMs: Long
)

class GeminiStudioRepository {
    // Lazy anchor ensures Firebase.ai is only evaluated upon inference, never at construction time.
    private val defaultModelAnchor: GenerativeModel by lazy {
        buildChatModel(
            modelOption = StudioModelOption.GEMINI_4_HYDROGEN,
            thinkingLevel = StudioThinkingLevel.LOW,
            temperature = 1.0,
            systemInstruction = ""
        )
    }

    private fun buildChatModel(
        modelOption: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String
    ): GenerativeModel {
        val safeLevel = modelOption.coerceThinkingLevel(thinkingLevel)
        val trimmedSystem = systemInstruction.trim()
        return Firebase.ai.generativeModel(
            modelName = modelOption.modelId,
            generationConfig = generationConfig {
                this.temperature = temperature.coerceIn(0.0, 2.0).toFloat()
                thinkingConfig = thinkingConfig {
                    this.thinkingLevel = safeLevel.toSdkThinkingLevel()
                }
            },
            systemInstruction = if (trimmedSystem.isNotEmpty()) {
                content { text(trimmedSystem) }
            } else {
                null
            }
        )
    }

    private fun buildStructuredJsonModel(
        modelOption: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String,
        schema: Schema
    ): GenerativeModel {
        val safeLevel = modelOption.coerceThinkingLevel(thinkingLevel)
        val trimmedSystem = systemInstruction.trim()
        return Firebase.ai.generativeModel(
            modelName = modelOption.modelId,
            generationConfig = generationConfig {
                this.temperature = temperature.coerceIn(0.0, 2.0).toFloat()
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    this.thinkingLevel = safeLevel.toSdkThinkingLevel()
                }
            },
            systemInstruction = if (trimmedSystem.isNotEmpty()) {
                content { text(trimmedSystem) }
            } else {
                null
            }
        )
    }

    private fun buildSdkSchema(fields: List<JsonSchemaField>): Schema {
        val cleanFields = fields.filter { it.name.trim().isNotEmpty() }
        if (cleanFields.isEmpty()) {
            return Schema.obj(
                properties = mapOf(
                    "answer" to Schema.string(description = "Основной ответ"),
                    "highlights" to Schema.array(
                        items = Schema.string(),
                        description = "Ключевые пункты"
                    )
                )
            )
        }
        val properties = linkedMapOf<String, Schema>()
        val optionalProperties = mutableListOf<String>()
        for (field in cleanFields) {
            val key = field.name.trim()
            val desc = field.description.trim().ifEmpty { null }
            val fieldSchema = when (field.type) {
                JsonFieldType.STRING -> Schema.string(description = desc)
                JsonFieldType.INTEGER -> Schema.integer(description = desc)
                JsonFieldType.NUMBER -> Schema.double(description = desc)
                JsonFieldType.BOOLEAN -> Schema.boolean(description = desc)
                JsonFieldType.STRING_ARRAY -> Schema.array(
                    items = Schema.string(),
                    description = desc
                )
            }
            properties[key] = fieldSchema
            if (!field.required) {
                optionalProperties.add(key)
            }
        }
        return Schema.obj(
            properties = properties,
            optionalProperties = optionalProperties
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamChatTurn(
        historyMessages: List<ChatMessage>,
        promptText: String,
        attachments: List<PendingAttachment>,
        selectedModel: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String
    ): Flow<StreamEvent> = flow {
        val startedAt = System.currentTimeMillis()
        val primaryModel = if (
            selectedModel == StudioModelOption.GEMINI_4_HYDROGEN &&
            thinkingLevel == StudioThinkingLevel.LOW &&
            temperature == 1.0 &&
            systemInstruction.isBlank()
        ) {
            defaultModelAnchor
        } else {
            buildChatModel(selectedModel, thinkingLevel, temperature, systemInstruction)
        }

        val fallbackModel = if (selectedModel != StudioModelOption.GEMINI_3_5_FLASH_LITE) {
            buildChatModel(
                modelOption = StudioModelOption.GEMINI_3_5_FLASH_LITE,
                thinkingLevel = StudioThinkingLevel.MINIMAL,
                temperature = temperature,
                systemInstruction = systemInstruction
            )
        } else {
            null
        }

        val sdkHistory = mapHistoryToSdk(historyMessages)
        val userContent = buildMultimodalUserContent(promptText, attachments)

        suspend fun runAttempt(model: GenerativeModel, modelId: String, timeoutMs: Long): String {
            return withTimeout(timeoutMs) {
                val chat = model.startChat(history = sdkHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(StreamEvent.Chunk(buffer.toString(), modelId))
                    }
                }
                buffer.toString()
            }
        }

        var usedModelId = selectedModel.modelId
        val resultText = try {
            runAttempt(primaryModel, selectedModel.modelId, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (fallbackModel == null) throw e
            Log.w(TAG, "Primary model ${selectedModel.modelId} timed out; falling back", e)
            usedModelId = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId
            runAttempt(fallbackModel, usedModelId, FALLBACK_TIMEOUT_MS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (fallbackModel == null || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model ${selectedModel.modelId} hit transient error; falling back", e)
            usedModelId = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId
            runAttempt(fallbackModel, usedModelId, FALLBACK_TIMEOUT_MS)
        }

        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        emit(StreamEvent.Completed(resultText, usedModelId, elapsed))
    }

    fun streamStructuredJsonTurn(
        promptText: String,
        attachments: List<PendingAttachment>,
        schemaFields: List<JsonSchemaField>,
        selectedModel: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String
    ): Flow<StreamEvent> = flow {
        val startedAt = System.currentTimeMillis()
        val schema = buildSdkSchema(schemaFields)
        val primaryModel = buildStructuredJsonModel(
            modelOption = selectedModel,
            thinkingLevel = thinkingLevel,
            temperature = temperature,
            systemInstruction = systemInstruction,
            schema = schema
        )
        val fallbackModel = if (selectedModel != StudioModelOption.GEMINI_3_5_FLASH_LITE) {
            buildStructuredJsonModel(
                modelOption = StudioModelOption.GEMINI_3_5_FLASH_LITE,
                thinkingLevel = StudioThinkingLevel.MINIMAL,
                temperature = temperature,
                systemInstruction = systemInstruction,
                schema = schema
            )
        } else {
            null
        }

        val userContent = buildMultimodalUserContent(promptText, attachments)

        suspend fun runAttempt(model: GenerativeModel, modelId: String, timeoutMs: Long): String {
            return withTimeout(timeoutMs) {
                val buffer = StringBuilder()
                model.generateContentStream(userContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(StreamEvent.Chunk("```json\n$buffer\n```", modelId))
                    }
                }
                buffer.toString()
            }
        }

        var usedModelId = selectedModel.modelId
        val rawJson = try {
            runAttempt(primaryModel, selectedModel.modelId, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (fallbackModel == null) throw e
            usedModelId = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId
            runAttempt(fallbackModel, usedModelId, FALLBACK_TIMEOUT_MS)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (fallbackModel == null || !isTransientAiFailure(e)) throw e
            usedModelId = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId
            runAttempt(fallbackModel, usedModelId, FALLBACK_TIMEOUT_MS)
        }

        val prettyJson = formatJsonSafely(rawJson)
        val formattedOutput = "```json\n$prettyJson\n```"
        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        emit(StreamEvent.Completed(formattedOutput, usedModelId, elapsed))
    }

    suspend fun generateOrEditImage(
        promptText: String,
        attachments: List<PendingAttachment>,
        aspectRatio: StudioAspectRatio
    ): GeneratedImageResult {
        val startedAt = System.currentTimeMillis()
        val sdkAspect = when (aspectRatio) {
            StudioAspectRatio.SQUARE_1_1 -> null
            StudioAspectRatio.LANDSCAPE_16_9 -> AspectRatio.LANDSCAPE_16x9
            StudioAspectRatio.PORTRAIT_9_16 -> AspectRatio.PORTRAIT_9x16
            StudioAspectRatio.LANDSCAPE_4_3 -> AspectRatio.LANDSCAPE_4x3
            StudioAspectRatio.PORTRAIT_3_4 -> AspectRatio.PORTRAIT_3x4
        }

        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE, ResponseModality.TEXT)
            if (sdkAspect != null) {
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(sdkAspect)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
        }

        val imageModel = Firebase.ai.generativeModel(
            modelName = StudioModelOption.IMAGE_MODEL_ID,
            generationConfig = config
        )

        val inputImages = attachments.filter { it.kind == AttachmentKind.IMAGE }
        val cleanPrompt = promptText.trim().ifEmpty { "Улучши это изображение и сделай его выразительнее." }

        val response = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            if (inputImages.isEmpty()) {
                imageModel.generateContent(cleanPrompt)
            } else {
                val requestContent = content {
                    for (img in inputImages) {
                        val bmp = BitmapFactory.decodeByteArray(img.bytes, 0, img.bytes.size)
                        if (bmp != null) image(bmp)
                    }
                    text(cleanPrompt)
                }
                imageModel.generateContent(requestContent)
            }
        }

        val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
        val imagePart = parts.filterIsInstance<ImagePart>().firstOrNull()
            ?: throw IllegalStateException("Модель не вернула изображение. Попробуйте уточнить запрос.")
        val caption = parts.filterIsInstance<TextPart>()
            .joinToString("\n") { it.text }
            .trim()
            .ifEmpty { "Сгенерировано моделью Nano Banana 2.1 (${aspectRatio.label})" }

        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        return GeneratedImageResult(
            bitmap = imagePart.image,
            caption = caption,
            modelUsed = StudioModelOption.IMAGE_MODEL_ID,
            durationMs = elapsed
        )
    }

    private fun mapHistoryToSdk(historyMessages: List<ChatMessage>): List<Content> {
        return historyMessages
            .filter { it.text.isNotBlank() || it.attachments.isNotEmpty() }
            .map { msg ->
                val role = if (msg.role == "model") "model" else "user"
                val attachmentSummary = if (msg.attachments.isNotEmpty()) {
                    msg.attachments.joinToString(prefix = "\n[Вложения: ", postfix = "]") { it.name }
                } else {
                    ""
                }
                content(role) {
                    text(msg.text + attachmentSummary)
                }
            }
    }

    private fun buildMultimodalUserContent(
        promptText: String,
        attachments: List<PendingAttachment>
    ): Content = content("user") {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isNotEmpty()) {
            text(cleanPrompt)
        } else if (attachments.isNotEmpty()) {
            text("Проанализируй прикрепленные материалы и ответь подробно.")
        }

        for (attachment in attachments) {
            when (attachment.kind) {
                AttachmentKind.IMAGE -> {
                    val bitmap = BitmapFactory.decodeByteArray(attachment.bytes, 0, attachment.bytes.size)
                    if (bitmap != null) {
                        image(bitmap)
                    } else {
                        inlineData(attachment.bytes, attachment.mimeType)
                    }
                }
                AttachmentKind.DOCUMENT -> {
                    if (isUtf8TextMimeType(attachment.mimeType, attachment.name)) {
                        val decoded = attachment.bytes.toString(Charsets.UTF_8).take(120_000)
                        text("\n--- Документ: ${attachment.name} ---\n$decoded\n--- Конец документа ---")
                    } else {
                        inlineData(attachment.bytes, attachment.mimeType)
                    }
                }
                AttachmentKind.AUDIO -> {
                    inlineData(attachment.bytes, attachment.mimeType)
                }
            }
        }
    }

    private fun formatJsonSafely(raw: String): String {
        val trimmed = raw.trim()
        return try {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
                trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
                else -> trimmed
            }
        } catch (_: Exception) {
            trimmed
        }
    }

    private fun isUtf8TextMimeType(mimeType: String, fileName: String): Boolean {
        val lowerMime = mimeType.lowercase()
        val lowerName = fileName.lowercase()
        return lowerMime.startsWith("text/") ||
            lowerMime == "application/json" ||
            lowerMime == "application/xml" ||
            lowerName.endsWith(".md") ||
            lowerName.endsWith(".txt") ||
            lowerName.endsWith(".csv") ||
            lowerName.endsWith(".json") ||
            lowerName.endsWith(".kt") ||
            lowerName.endsWith(".py")
    }
}
