package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.media.LocalMediaCache
import com.example.model.AttachmentKind
import com.example.model.BuiltinToolId
import com.example.model.ChatMessage
import com.example.model.CustomFunctionDef
import com.example.model.FewShotExample
import com.example.model.GroundingSource
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.MessageTelemetry
import com.example.model.PendingAttachment
import com.example.model.StudioAppPlatform
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.model.TokenUsageSummary
import com.example.model.ToolCallTrace
import com.example.perf.DevicePerformanceProfile
import com.example.security.ensureValidAppCheckToken
import com.example.security.getLastAppCheckDiagnosticError
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.CodeExecutionResultPart
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ContentBlockedException
import com.google.firebase.ai.type.ExecutableCodePart
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.TextPart
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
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
private const val DEFAULT_PRIMARY_TIMEOUT_MS = 32_000L
private const val COMPLEX_PRIMARY_TIMEOUT_MS = 50_000L
private const val APP_BUILDER_PRIMARY_TIMEOUT_MS = 80_000L
private const val FIRST_TOKEN_TIMEOUT_MS = 18_000L
private const val APP_BUILDER_FIRST_TOKEN_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 40_000L
private const val IMAGE_GEN_TIMEOUT_MS = 60_000L
private const val MAX_FUNCTION_CALL_ROUNDS = 4

private fun resolvePrimaryTimeoutMs(params: StudioInferenceParams): Long {
    return when {
        params.appPlatform != null -> APP_BUILDER_PRIMARY_TIMEOUT_MS
        params.thinkingLevel == StudioThinkingLevel.HIGH ||
            params.enableCodeExecution ||
            params.enableFunctionCalling -> COMPLEX_PRIMARY_TIMEOUT_MS
        else -> DEFAULT_PRIMARY_TIMEOUT_MS
    }
}

private fun resolveFirstTokenTimeoutMs(params: StudioInferenceParams): Long {
    return if (params.appPlatform != null || params.thinkingLevel == StudioThinkingLevel.HIGH) {
        APP_BUILDER_FIRST_TOKEN_TIMEOUT_MS
    } else {
        FIRST_TOKEN_TIMEOUT_MS
    }
}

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

data class StudioInferenceParams(
    val model: StudioModelOption,
    val thinkingLevel: StudioThinkingLevel,
    val includeThoughts: Boolean = false,
    val temperature: Double = 1.0,
    val topP: Double = 0.95,
    val maxOutputTokens: Int = 4096,
    val stopSequences: List<String> = emptyList(),
    val systemInstruction: String = "",
    val enableGoogleSearch: Boolean = false,
    val enableUrlContext: Boolean = false,
    val enableCodeExecution: Boolean = false,
    val enableFunctionCalling: Boolean = false,
    val enabledBuiltinTools: Set<BuiltinToolId> = BuiltinToolId.entries.toSet(),
    val customFunctions: List<CustomFunctionDef> = emptyList(),
    val fewShotExamples: List<FewShotExample> = emptyList(),
    val safetyPreset: StudioSafetyPreset = StudioSafetyPreset.STANDARD,
    val appPlatform: StudioAppPlatform? = null
)

sealed interface StreamEvent {
    data class Chunk(
        val accumulatedText: String,
        val accumulatedThoughts: String,
        val activeModelId: String
    ) : StreamEvent

    data class Completed(
        val fullText: String,
        val modelUsed: String,
        val telemetry: MessageTelemetry
    ) : StreamEvent
}

data class GeneratedImageResult(
    val bitmap: Bitmap,
    val caption: String,
    val modelUsed: String,
    val durationMs: Long,
    val tokenUsage: TokenUsageSummary?
)

class GeminiStudioRepository {
    // Lazy anchor ensures Firebase.ai is only evaluated upon inference, never at construction time.
    private val defaultModelAnchor: GenerativeModel by lazy {
        buildChatModel(
            StudioInferenceParams(
                model = StudioModelOption.GEMINI_4_HYDROGEN,
                thinkingLevel = StudioThinkingLevel.LOW
            )
        )
    }

    private val promptEnhancerModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId,
            generationConfig = generationConfig {
                temperature = 0.4f
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text(
                    "Ты — эксперт по промпт-инжинирингу в Google AI Studio. " +
                        "Перепиши черновой запрос пользователя так, чтобы он стал четким, структурированным и максимально эффективным для Gemini. " +
                        "Сохрани язык запроса пользователя и не добавляй лишних пояснений — верни только улучшенный текст промпта."
                )
            }
        )
    }

    private fun buildToolsList(params: StudioInferenceParams): List<Tool> {
        val tools = mutableListOf<Tool>()
        if (params.enableGoogleSearch) tools.add(Tool.googleSearch())
        if (params.enableUrlContext) tools.add(Tool.urlContext())
        if (params.enableCodeExecution) tools.add(Tool.codeExecution())
        if (params.enableFunctionCalling) {
            val declarations = StudioToolsEngine.buildFunctionDeclarations(
                enabledBuiltins = params.enabledBuiltinTools,
                customFunctions = params.customFunctions
            )
            if (declarations.isNotEmpty()) {
                tools.add(Tool.functionDeclarations(declarations))
            }
        }
        return tools
    }

    internal fun buildEffectiveSystemInstruction(params: StudioInferenceParams): String {
        val userSys = params.systemInstruction.trim()
        val platform = params.appPlatform ?: return userSys
        val builderDirectives = when (platform) {
            StudioAppPlatform.REACT -> """
                Стек: React 18 (JSX), функциональные компоненты и хуки, современный адаптивный CSS.
                Обязательно выведи структурированный проект файлами:
                1. `package.json`
                2. `src/styles.css`
                3. `src/App.jsx` (чистый самодостаточный компонент App без сторонних недоступных пакетов, использующий стандартный React.useState/useEffect)
                4. По возможности добавь единый автономный `index.html` с React 18 CDN / чистым рабочим рендером для мгновенного Live Preview.
            """.trimIndent()
            StudioAppPlatform.ANDROID -> """
                Стек: Android Kotlin + Jetpack Compose + Material 3 + ViewModel (StateFlow).
                Работай по циклу: **План → Код → Самопроверка → Исправление → Превью**.
                1. Краткий план (2–3 пункта: экраны, state, логика).
                2. Полный модульный проект файлами:
                   - `app/build.gradle.kts`
                   - `app/src/main/AndroidManifest.xml`
                   - `app/src/main/java/com/example/app/MainActivity.kt`
                   - `app/src/main/java/com/example/app/ui/AppViewModel.kt`
                   - `app/src/main/java/com/example/app/ui/AppScreen.kt`
                3. Раздел `### Самопроверка`: проверь package, импорты Compose/Material 3, сбалансированность скобок `{}`/`()` и корректность XML; если нашёл недочёт — сразу выведи исправленную версию файла.
                4. ОБЯЗАТЕЛЬНО выведи компактный автономный `preview.html` (HTML5 + CSS + Vanilla JS без внешних CDN, тёмная тема Obsidian, ширина мобильного экрана ~360px, рабочие кнопки/переходы) — это интерактивный макет интерфейса для Live Preview.
            """.trimIndent()
            StudioAppPlatform.NODE_JS -> """
                Стек: Node.js (ESM), Express/Fastify, чистая архитектура маршрутов и валидация.
                Выведи полноценный backend-проект файлами:
                1. `package.json` (с `"type": "module"` и scripts)
                2. `src/server.js`
                3. `src/routes/api.js`
                4. `.env.example`
                5. `README.md` с примерами curl-запросов.
            """.trimIndent()
            StudioAppPlatform.HTML_WEB -> """
                Стек: автономный Web-проект HTML5 + CSS3 + Vanilla JS без внешних сборщиков.
                Выведи файлы:
                1. `index.html` (или единый автономный `index.html` со встроенными стилями и JS для мгновенного запуска в Live Preview)
                2. `styles.css`
                3. `app.js`
                Убедись, что интерфейс интерактивен и красиво адаптируется под телефон и планшет.
            """.trimIndent()
        }
        val appBuilderHeader = """
            Ты — архитектор приложений Google AI Studio Build (платформа: ${platform.label}).
            Сначала дай краткое резюме архитектуры (2–3 предложения).
            Затем выведи КАЖДЫЙ файл проекта отдельным блоком кода с точным именем файла перед блоком строго в формате:
            ### `путь/к/файлу.ext`
            ```язык
            // полный рабочий код без пропусков
            ```
            $builderDirectives
        """.trimIndent()

        return if (userSys.isEmpty()) {
            appBuilderHeader
        } else {
            "$appBuilderHeader\n\nДополнительные требования пользователя:\n$userSys"
        }
    }

    private fun buildChatModel(params: StudioInferenceParams): GenerativeModel {
        val safeLevel = params.model.coerceThinkingLevel(params.thinkingLevel)
        val trimmedSystem = buildEffectiveSystemInstruction(params)
        val tools = buildToolsList(params)
        val stops = params.stopSequences.map { it.trim() }.filter { it.isNotEmpty() }.take(5)
        val thinkingMinTokens = when (safeLevel) {
            StudioThinkingLevel.HIGH -> 2048
            StudioThinkingLevel.MEDIUM -> 1024
            else -> 128
        }
        val baseMaxTokens = if (params.appPlatform != null) {
            params.maxOutputTokens.coerceIn(4096, 8192)
        } else {
            params.maxOutputTokens
        }
        val requestedMaxTokens = maxOf(baseMaxTokens, thinkingMinTokens)

        return Firebase.ai.generativeModel(
            modelName = params.model.modelId,
            generationConfig = generationConfig {
                temperature = params.temperature.coerceIn(0.0, 2.0).toFloat()
                topP = params.topP.coerceIn(0.05, 1.0).toFloat()
                maxOutputTokens = requestedMaxTokens.coerceIn(128, 16384)
                if (stops.isNotEmpty()) {
                    stopSequences = stops
                }
                thinkingConfig = thinkingConfig {
                    thinkingLevel = safeLevel.toSdkThinkingLevel()
                    includeThoughts = params.includeThoughts
                }
            },
            safetySettings = params.safetyPreset.toSafetySettings(),
            tools = tools.ifEmpty { null },
            systemInstruction = if (trimmedSystem.isNotEmpty()) {
                content { text(trimmedSystem) }
            } else {
                null
            }
        )
    }

    private fun buildStructuredJsonModel(
        params: StudioInferenceParams,
        schema: Schema
    ): GenerativeModel {
        val safeLevel = params.model.coerceThinkingLevel(params.thinkingLevel)
        val trimmedSystem = params.systemInstruction.trim()
        val stops = params.stopSequences.map { it.trim() }.filter { it.isNotEmpty() }.take(5)

        val thinkingMinTokens = when (safeLevel) {
            StudioThinkingLevel.HIGH -> 4096
            StudioThinkingLevel.MEDIUM -> 2048
            else -> 512
        }

        return Firebase.ai.generativeModel(
            modelName = params.model.modelId,
            generationConfig = generationConfig {
                temperature = params.temperature.coerceIn(0.0, 2.0).toFloat()
                topP = params.topP.coerceIn(0.05, 1.0).toFloat()
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxOf(params.maxOutputTokens, thinkingMinTokens).coerceIn(512, 8192)
                if (stops.isNotEmpty()) {
                    stopSequences = stops
                }
                thinkingConfig = thinkingConfig {
                    thinkingLevel = safeLevel.toSdkThinkingLevel()
                    includeThoughts = params.includeThoughts
                }
            },
            safetySettings = params.safetyPreset.toSafetySettings(),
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
            val baseKey = field.name.trim().replace(Regex("\\s+"), "_")
            if (baseKey.isEmpty()) continue
            var key = baseKey
            var suffix = 2
            while (key in properties) {
                key = "${baseKey}_$suffix"
                suffix++
            }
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

    internal fun isRateLimitOrTooManyAttempts(raw: String): Boolean {
        if (raw.isBlank()) return false
        val lower = raw.lowercase()
        return "too many attempts" in lower ||
            "too_many_requests" in lower ||
            "too many requests" in lower ||
            "resource_exhausted" in lower ||
            "quota_exceeded" in lower ||
            "rate limit" in lower ||
            "429" in lower
    }

    internal fun isTransientAiFailure(e: Exception): Boolean {
        // Never immediately fire a fallback request on quota / 429 / "too many attempts" throttling.
        if (e is QuotaExceededException) {
            return false
        }
        val chain = collectErrorChain(e)
        if (isRateLimitOrTooManyAttempts(chain)) {
            return false
        }
        if (e is RequestTimeoutException) {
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

    private fun isAppCheckOr403Failure(e: Throwable): Boolean {
        val raw = collectErrorChain(e)
        if (isRateLimitOrTooManyAttempts(raw)) {
            return false
        }
        return raw.contains("app check", ignoreCase = true) ||
            raw.contains("403") ||
            raw.contains("attestation", ignoreCase = true)
    }

    private fun resolveAppContext(): Context? =
        runCatching { FirebaseApp.getInstance().applicationContext }.getOrNull()

    private suspend fun ensureAppCheckReady(forceRefresh: Boolean = false) {
        val appContext = resolveAppContext() ?: return
        val result = ensureValidAppCheckToken(
            context = appContext,
            forceRefresh = forceRefresh,
            ignoreCooldown = false
        )
        if (result.isFailure) {
            val err = result.exceptionOrNull()
            Log.w(
                TAG,
                "App Check check failed (forceRefresh=$forceRefresh): ${err?.message}"
            )
            if (forceRefresh && err != null) {
                throw err
            }
        }
    }

    suspend fun enhancePrompt(draftPrompt: String): Result<String> {
        val clean = draftPrompt.trim()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Введите черновик промпта для улучшения."))
        }
        suspend fun executeOnce(): String = withTimeout(18_000L) {
            val buf = StringBuilder()
            promptEnhancerModel.generateContentStream(clean).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString().trim()
        }
        return try {
            ensureAppCheckReady(forceRefresh = false)
            val improved = try {
                executeOnce()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isAppCheckOr403Failure(e)) {
                    ensureAppCheckReady(forceRefresh = true)
                    executeOnce()
                } else {
                    throw e
                }
            }
            if (improved.isBlank()) {
                Result.failure(IllegalStateException("Не удалось улучшить промпт."))
            } else {
                Result.success(improved)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun streamChatTurn(
        historyMessages: List<ChatMessage>,
        promptText: String,
        attachments: List<PendingAttachment>,
        params: StudioInferenceParams,
        allowFallback: Boolean = true
    ): Flow<StreamEvent> = flow {
        val startedAt = System.currentTimeMillis()
        val isDefaultAnchor = params.model == StudioModelOption.GEMINI_4_HYDROGEN &&
            params.thinkingLevel == StudioThinkingLevel.LOW &&
            !params.includeThoughts &&
            params.temperature == 1.0 &&
            params.topP == 0.95 &&
            params.maxOutputTokens == 4096 &&
            params.stopSequences.isEmpty() &&
            params.systemInstruction.isBlank() &&
            params.appPlatform == null &&
            !params.enableGoogleSearch &&
            !params.enableUrlContext &&
            !params.enableCodeExecution &&
            !params.enableFunctionCalling &&
            params.safetyPreset == StudioSafetyPreset.STANDARD

        val primaryModel = if (isDefaultAnchor) defaultModelAnchor else buildChatModel(params)
        val fallbackOption = when (params.model) {
            StudioModelOption.GEMINI_4_HYDROGEN -> StudioModelOption.GEMINI_HELIUM
            StudioModelOption.GEMINI_3_5_FLASH_LITE -> null
            else -> StudioModelOption.GEMINI_3_5_FLASH_LITE
        }
        val fallbackModel = if (allowFallback && fallbackOption != null) {
            buildChatModel(
                params.copy(
                    model = fallbackOption,
                    thinkingLevel = StudioThinkingLevel.MINIMAL,
                    includeThoughts = false
                )
            )
        } else {
            null
        }

        val fewShotHistory = mapFewShotToSdk(params.fewShotExamples)
        val sdkHistory = sanitizeConversationHistory(
            fewShot = fewShotHistory,
            history = mapHistoryToSdk(historyMessages),
            dropTrailingUserTurn = true
        )
        val userContent = buildMultimodalUserContent(promptText, attachments)
        val runtimeSnapshot = WorkspaceRuntimeSnapshot(
            modelId = params.model.modelId,
            thinkingLevel = params.thinkingLevel.name,
            temperature = params.temperature,
            topP = params.topP,
            maxOutputTokens = params.maxOutputTokens,
            runMode = if (params.appPlatform != null) "APP_BUILDER:${params.appPlatform.name}" else "CHAT",
            messageCount = historyMessages.size,
            activeTools = buildList {
                if (params.enableGoogleSearch) add("google_search")
                if (params.enableUrlContext) add("url_context")
                if (params.enableCodeExecution) add("code_execution")
                if (params.enableFunctionCalling) add("function_calling")
            }
        )

        val thoughtsBuf = StringBuilder()
        val answerBuf = StringBuilder()
        var lastUsage: TokenUsageSummary? = null
        val searchQueries = linkedSetOf<String>()
        val groundingSources = linkedMapOf<String, GroundingSource>()
        val retrievedUrls = linkedSetOf<String>()
        val toolCallTraces = mutableListOf<ToolCallTrace>()

        val firstTokenTimeoutMs = resolveFirstTokenTimeoutMs(params)

        suspend fun runAttempt(
            model: GenerativeModel,
            modelId: String,
            timeoutMs: Long,
            enforceFirstTokenWatchdog: Boolean
        ): String {
            thoughtsBuf.clear()
            answerBuf.clear()
            lastUsage = null
            searchQueries.clear()
            groundingSources.clear()
            retrievedUrls.clear()
            toolCallTraces.clear()
            var lastFinishReasonName: String? = null
            var blockReasonName: String? = null
            var lastEmitMs = 0L
            var hasEmittedAny = false
            val attemptStartedMs = System.currentTimeMillis()

            return withTimeout(timeoutMs) {
                val chat = model.startChat(history = sdkHistory)
                var nextInput: Content = userContent
                var round = 0

                while (round <= MAX_FUNCTION_CALL_ROUNDS) {
                    val roundFunctionCalls = mutableListOf<FunctionCallPart>()

                    chat.sendMessageStream(nextInput).collect { chunk ->
                        if (enforceFirstTokenWatchdog && answerBuf.isEmpty() && thoughtsBuf.isEmpty() &&
                            (System.currentTimeMillis() - attemptStartedMs) > firstTokenTimeoutMs
                        ) {
                            throw IllegalStateException("Timeout waiting for first answer token from $modelId")
                        }
                        chunk.promptFeedback?.blockReason?.name?.let { blockReasonName = it }
                        val candidate = chunk.candidates.firstOrNull()
                        candidate?.finishReason?.name?.let { lastFinishReasonName = it }
                        val parts = candidate?.content?.parts.orEmpty()

                        if (parts.isNotEmpty()) {
                            for (part in parts) {
                                when (part) {
                                    is TextPart -> {
                                        if (part.isThought) {
                                            thoughtsBuf.append(part.text)
                                        } else {
                                            answerBuf.append(part.text)
                                        }
                                    }
                                    is ExecutableCodePart -> {
                                        val lang = part.language.lowercase().ifBlank { "python" }
                                        answerBuf.append("\n\n```$lang\n${part.code.trimEnd()}\n```\n")
                                    }
                                    is CodeExecutionResultPart -> {
                                        val label = if (part.executionSucceeded()) {
                                            "Результат выполнения"
                                        } else {
                                            "Ошибка выполнения (${part.outcome})"
                                        }
                                        if (part.output.isNotBlank()) {
                                            answerBuf.append("\n**$label:**\n```text\n${part.output.trimEnd()}\n```\n")
                                        }
                                    }
                                    is FunctionCallPart -> {
                                        roundFunctionCalls.add(part)
                                    }
                                    else -> Unit
                                }
                            }
                        } else {
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                answerBuf.append(delta)
                            }
                            chunk.thoughtSummary?.takeIf { it.isNotBlank() }?.let { summary ->
                                if (thoughtsBuf.isEmpty()) thoughtsBuf.append(summary)
                            }
                            if (chunk.functionCalls.isNotEmpty()) {
                                roundFunctionCalls.addAll(chunk.functionCalls)
                            }
                        }

                        chunk.usageMetadata?.let { u ->
                            lastUsage = TokenUsageSummary(
                                promptTokens = u.promptTokenCount,
                                candidatesTokens = u.candidatesTokenCount ?: 0,
                                thoughtsTokens = u.thoughtsTokenCount,
                                totalTokens = u.totalTokenCount
                            )
                        }

                        candidate?.groundingMetadata?.let { gm ->
                            gm.webSearchQueries.forEach { q ->
                                if (q.isNotBlank()) searchQueries.add(q)
                            }
                            gm.groundingChunks.forEach { gc ->
                                gc.web?.let { web ->
                                    val uri = web.uri
                                    if (!uri.isNullOrBlank()) {
                                        groundingSources[uri] = GroundingSource(
                                            title = web.title?.ifBlank { web.domain ?: uri } ?: uri,
                                            domain = web.domain.orEmpty(),
                                            uri = uri
                                        )
                                    }
                                }
                            }
                        }

                        candidate?.urlContextMetadata?.urlMetadata?.forEach { um ->
                            um.retrievedUrl?.takeIf { it.isNotBlank() }?.let { retrievedUrls.add(it) }
                        }

                        val nowMs = System.currentTimeMillis()
                        val emitIntervalMs = DevicePerformanceProfile.streamEmitIntervalMs
                        if ((answerBuf.isNotEmpty() || thoughtsBuf.isNotEmpty()) &&
                            (!hasEmittedAny || (nowMs - lastEmitMs) >= emitIntervalMs)
                        ) {
                            hasEmittedAny = true
                            lastEmitMs = nowMs
                            emit(
                                StreamEvent.Chunk(
                                    accumulatedText = answerBuf.toString(),
                                    accumulatedThoughts = thoughtsBuf.toString(),
                                    activeModelId = modelId
                                )
                            )
                        }
                    }

                    if (roundFunctionCalls.isEmpty() || !params.enableFunctionCalling || round == MAX_FUNCTION_CALL_ROUNDS) {
                        break
                    }

                    val responseParts = roundFunctionCalls.map { fnCall ->
                        val (respPart, trace) = StudioToolsEngine.executeFunctionCall(
                            call = fnCall,
                            historyMessages = historyMessages,
                            snapshot = runtimeSnapshot,
                            customFunctions = params.customFunctions
                        )
                        toolCallTraces.add(trace)
                        respPart
                    }

                    thoughtsBuf.append(
                        roundFunctionCalls.joinToString("\n") { call ->
                            "⚡ Вызов функции: ${call.name}(${call.args})"
                        } + "\n"
                    )
                    emit(
                        StreamEvent.Chunk(
                            accumulatedText = answerBuf.toString(),
                            accumulatedThoughts = thoughtsBuf.toString(),
                            activeModelId = modelId
                        )
                    )

                    nextInput = content("function") {
                        responseParts.forEach { part(it) }
                    }
                    round++
                }

                val trimmedAnswer = answerBuf.toString().trim()
                if (trimmedAnswer.isBlank()) {
                    throwBlankModelResponse(
                        blockReason = blockReasonName,
                        finishReason = lastFinishReasonName,
                        hasThoughts = thoughtsBuf.isNotBlank()
                    )
                }
                emit(
                    StreamEvent.Chunk(
                        accumulatedText = trimmedAnswer,
                        accumulatedThoughts = thoughtsBuf.toString(),
                        activeModelId = modelId
                    )
                )
                trimmedAnswer
            }
        }

        var usedModelId = params.model.modelId
        val primaryTimeout = resolvePrimaryTimeoutMs(params)
        val hasFallback = fallbackModel != null && fallbackOption != null
        val effectivePrimaryTimeout = if (hasFallback && params.model == StudioModelOption.GEMINI_4_HYDROGEN) {
            minOf(primaryTimeout, if (params.appPlatform != null) 45_000L else 24_000L)
        } else {
            primaryTimeout
        }
        val resultText = try {
            ensureAppCheckReady(forceRefresh = false)
            try {
                runAttempt(
                    model = primaryModel,
                    modelId = params.model.modelId,
                    timeoutMs = effectivePrimaryTimeout,
                    enforceFirstTokenWatchdog = hasFallback
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isAppCheckOr403Failure(e)) {
                    Log.w(TAG, "Primary hit 403/App Check; recovering token and retrying", e)
                    ensureAppCheckReady(forceRefresh = true)
                    runAttempt(
                        model = primaryModel,
                        modelId = params.model.modelId,
                        timeoutMs = effectivePrimaryTimeout,
                        enforceFirstTokenWatchdog = hasFallback
                    )
                } else {
                    throw e
                }
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            val partial = answerBuf.toString().trim()
            if (partial.length >= 250) {
                Log.w(TAG, "Primary model ${params.model.modelId} timed out late with ${partial.length} chars; returning partial output")
                partial
            } else if (fallbackModel == null || fallbackOption == null) {
                throw e
            } else {
                Log.w(TAG, "Primary model ${params.model.modelId} timed out; falling back to ${fallbackOption.modelId}", e)
                usedModelId = fallbackOption.modelId
                runAttempt(
                    model = fallbackModel,
                    modelId = usedModelId,
                    timeoutMs = FALLBACK_TIMEOUT_MS,
                    enforceFirstTokenWatchdog = false
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val isFirstTokenStall = e.message?.contains("first answer token") == true
            if (fallbackModel == null || fallbackOption == null || (!isFirstTokenStall && !isTransientAiFailure(e))) {
                throw e
            }
            Log.w(TAG, "Primary model ${params.model.modelId} failed/stalled; falling back to ${fallbackOption.modelId}", e)
            usedModelId = fallbackOption.modelId
            runAttempt(
                model = fallbackModel,
                modelId = usedModelId,
                timeoutMs = FALLBACK_TIMEOUT_MS,
                enforceFirstTokenWatchdog = false
            )
        }

        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        emit(
            StreamEvent.Completed(
                fullText = resultText,
                modelUsed = usedModelId,
                telemetry = MessageTelemetry(
                    durationMs = elapsed,
                    thoughtsText = thoughtsBuf.toString().trim(),
                    tokenUsage = lastUsage,
                    webSearchQueries = searchQueries.toList(),
                    groundingSources = groundingSources.values.toList(),
                    retrievedUrls = retrievedUrls.toList(),
                    toolCalls = toolCallTraces.toList()
                )
            )
        )
    }

    fun streamStructuredJsonTurn(
        promptText: String,
        attachments: List<PendingAttachment>,
        schemaFields: List<JsonSchemaField>,
        params: StudioInferenceParams
    ): Flow<StreamEvent> = flow {
        val startedAt = System.currentTimeMillis()
        val schema = buildSdkSchema(schemaFields)
        val primaryModel = buildStructuredJsonModel(params, schema)
        val fallbackModel = if (params.model != StudioModelOption.GEMINI_3_5_FLASH_LITE) {
            buildStructuredJsonModel(
                params.copy(
                    model = StudioModelOption.GEMINI_3_5_FLASH_LITE,
                    thinkingLevel = StudioThinkingLevel.MINIMAL,
                    includeThoughts = false
                ),
                schema
            )
        } else {
            null
        }

        val userContent = buildMultimodalUserContent(promptText, attachments)
        val thoughtsBuf = StringBuilder()
        var lastUsage: TokenUsageSummary? = null

        suspend fun runAttempt(model: GenerativeModel, modelId: String, timeoutMs: Long): String {
            thoughtsBuf.clear()
            lastUsage = null
            var lastFinishReasonName: String? = null
            var blockReasonName: String? = null
            return withTimeout(timeoutMs) {
                val buffer = StringBuilder()
                val chat = model.startChat(
                    history = sanitizeConversationHistory(
                        fewShot = mapFewShotToSdk(params.fewShotExamples),
                        history = emptyList(),
                        dropTrailingUserTurn = false
                    )
                )
                var lastEmitMs = 0L
                var hasEmittedAny = false
                chat.sendMessageStream(userContent).collect { chunk ->
                    chunk.promptFeedback?.blockReason?.name?.let { blockReasonName = it }
                    val candidate = chunk.candidates.firstOrNull()
                    candidate?.finishReason?.name?.let { lastFinishReasonName = it }
                    val parts = candidate?.content?.parts.orEmpty()
                    if (parts.isNotEmpty()) {
                        for (part in parts) {
                            if (part is TextPart) {
                                if (part.isThought) thoughtsBuf.append(part.text)
                                else buffer.append(part.text)
                            }
                        }
                    } else {
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) buffer.append(delta)
                    }
                    chunk.usageMetadata?.let { u ->
                        lastUsage = TokenUsageSummary(
                            promptTokens = u.promptTokenCount,
                            candidatesTokens = u.candidatesTokenCount ?: 0,
                            thoughtsTokens = u.thoughtsTokenCount,
                            totalTokens = u.totalTokenCount
                        )
                    }
                    val nowMs = System.currentTimeMillis()
                    val emitIntervalMs = DevicePerformanceProfile.streamEmitIntervalMs
                    if ((buffer.isNotEmpty() || thoughtsBuf.isNotEmpty()) &&
                        (!hasEmittedAny || (nowMs - lastEmitMs) >= emitIntervalMs)
                    ) {
                        hasEmittedAny = true
                        lastEmitMs = nowMs
                        emit(
                            StreamEvent.Chunk(
                                accumulatedText = "```json\n$buffer\n```",
                                accumulatedThoughts = thoughtsBuf.toString(),
                                activeModelId = modelId
                            )
                        )
                    }
                }
                val raw = buffer.toString().trim()
                if (raw.isBlank()) {
                    throwBlankModelResponse(
                        blockReason = blockReasonName,
                        finishReason = lastFinishReasonName,
                        hasThoughts = thoughtsBuf.isNotBlank(),
                        isJsonMode = true
                    )
                }
                raw
            }
        }

        var usedModelId = params.model.modelId
        val primaryTimeout = resolvePrimaryTimeoutMs(params)
        val rawJson = try {
            ensureAppCheckReady(forceRefresh = false)
            try {
                runAttempt(primaryModel, params.model.modelId, primaryTimeout)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isAppCheckOr403Failure(e)) {
                    ensureAppCheckReady(forceRefresh = true)
                    runAttempt(primaryModel, params.model.modelId, primaryTimeout)
                } else {
                    throw e
                }
            }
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

        if (rawJson.isBlank()) {
            throw IllegalStateException("Модель вернула пустой JSON. Попробуйте упростить схему или увеличить Max Tokens.")
        }
        val prettyJson = formatJsonSafely(rawJson)
        val formattedOutput = "```json\n$prettyJson\n```"
        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        emit(
            StreamEvent.Completed(
                fullText = formattedOutput,
                modelUsed = usedModelId,
                telemetry = MessageTelemetry(
                    durationMs = elapsed,
                    thoughtsText = thoughtsBuf.toString().trim(),
                    tokenUsage = lastUsage
                )
            )
        )
    }

    suspend fun generateOrEditImage(
        promptText: String,
        attachments: List<PendingAttachment>,
        imageModelOption: StudioImageModelOption,
        aspectRatio: StudioAspectRatio,
        resolution: StudioImageResolution,
        stylePreset: StudioImageStylePreset = StudioImageStylePreset.NONE,
        negativeHint: String = ""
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
            val imgBuilder = ImageConfig.builder().setImageSize(resolution.sdkSize)
            if (sdkAspect != null) {
                imgBuilder.setAspectRatio(sdkAspect)
            }
            imageConfig = imgBuilder.build()
        }

        val imageModel = Firebase.ai.generativeModel(
            modelName = imageModelOption.modelId,
            generationConfig = config
        )

        val inputImages = attachments.filter { it.kind == AttachmentKind.IMAGE }
        val basePrompt = promptText.trim().ifEmpty { "Улучши это изображение и сделай его выразительнее." }
        val fullPrompt = buildString {
            append(basePrompt)
            if (stylePreset != StudioImageStylePreset.NONE && stylePreset.promptSuffix.isNotBlank()) {
                append(", style: ")
                append(stylePreset.promptSuffix)
            }
            if (negativeHint.isNotBlank()) {
                append(". Avoid: ")
                append(negativeHint.trim())
            }
        }

        suspend fun runImageRequest() = withTimeout(IMAGE_GEN_TIMEOUT_MS) {
            if (inputImages.isEmpty()) {
                imageModel.generateContent(fullPrompt)
            } else {
                val requestContent = content {
                    for (img in inputImages) {
                        val bmp = LocalMediaCache.decodeSampledBitmapFromBytes(img.bytes, maxDimension = 1600)
                        if (bmp != null) image(bmp)
                    }
                    text(fullPrompt)
                }
                imageModel.generateContent(requestContent)
            }
        }

        ensureAppCheckReady(forceRefresh = false)
        val response = try {
            runImageRequest()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            if (isAppCheckOr403Failure(e)) {
                ensureAppCheckReady(forceRefresh = true)
                runImageRequest()
            } else {
                throw e
            }
        }

        val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
        val imagePart = parts.filterIsInstance<ImagePart>().firstOrNull()
            ?: throw IllegalStateException("Модель не вернула изображение. Попробуйте уточнить запрос.")
        val caption = parts.filterIsInstance<TextPart>()
            .filter { !it.isThought }
            .joinToString("\n") { it.text }
            .trim()
            .ifEmpty { "${imageModelOption.displayName} (${aspectRatio.label}, ${resolution.label})" }

        val usage = response.usageMetadata?.let { u ->
            TokenUsageSummary(
                promptTokens = u.promptTokenCount,
                candidatesTokens = u.candidatesTokenCount ?: 0,
                thoughtsTokens = u.thoughtsTokenCount,
                totalTokens = u.totalTokenCount
            )
        }

        val elapsed = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
        return GeneratedImageResult(
            bitmap = imagePart.image,
            caption = caption,
            modelUsed = imageModelOption.modelId,
            durationMs = elapsed,
            tokenUsage = usage
        )
    }

    suspend fun countPromptTokens(
        historyMessages: List<ChatMessage>,
        promptText: String,
        attachments: List<PendingAttachment>,
        params: StudioInferenceParams
    ): Result<Int> {
        return try {
            val model = buildChatModel(params)
            val sanitizedHistory = sanitizeConversationHistory(
                fewShot = mapFewShotToSdk(params.fewShotExamples),
                history = mapHistoryToSdk(historyMessages) + buildMultimodalUserContent(promptText, attachments),
                dropTrailingUserTurn = false
            )
            val allContents = sanitizedHistory
            ensureAppCheckReady(forceRefresh = false)
            val resp = try {
                withTimeout(10_000L) { model.countTokens(allContents) }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isAppCheckOr403Failure(e)) {
                    ensureAppCheckReady(forceRefresh = true)
                    withTimeout(10_000L) { model.countTokens(allContents) }
                } else {
                    throw e
                }
            }
            Result.success(resp.totalTokens)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun throwBlankModelResponse(
        blockReason: String?,
        finishReason: String?,
        hasThoughts: Boolean,
        isJsonMode: Boolean = false
    ): Nothing {
        if (!blockReason.isNullOrBlank()) {
            throw IllegalStateException("Запрос заблокирован фильтром безопасности ($blockReason). Попробуйте смягчить формулировку.")
        }
        when (finishReason) {
            "MAX_TOKENS" -> throw IllegalStateException(
                if (hasThoughts) {
                    "Модель исчерпала лимит Max Output Tokens на внутренние рассуждения. Увеличьте Max Tokens или снизьте глубину мышления."
                } else {
                    "Достигнут лимит Max Output Tokens до вывода ответа. Увеличьте Max Tokens в настройках."
                }
            )
            "SAFETY", "RECITATION", "PROHIBITED_CONTENT", "SPII", "BLOCKLIST" -> throw IllegalStateException(
                "Ответ остановлен политикой безопасности ($finishReason). Попробуйте переформулировать запрос."
            )
            else -> throw IllegalStateException(
                if (isJsonMode) {
                    "Модель вернула пустой JSON. Попробуйте упростить схему или увеличить Max Tokens."
                } else {
                    "Модель вернула пустой ответ. Попробуйте переформулировать запрос."
                }
            )
        }
    }

    private fun collectErrorChain(e: Throwable): String = buildString {
        var cur: Throwable? = e
        var depth = 0
        while (cur != null && depth < 6) {
            append(cur::class.java.simpleName).append(':').append(' ')
            append(cur.localizedMessage ?: cur.message.orEmpty()).append(' ')
            cur = cur.cause
            depth++
        }
    }

    private fun hasExceptionInChain(e: Throwable, simpleNames: Set<String>): Boolean {
        var cur: Throwable? = e
        var depth = 0
        while (cur != null && depth < 6) {
            if (cur::class.java.simpleName in simpleNames) return true
            cur = cur.cause
            depth++
        }
        return false
    }

    fun formatReadableAiError(e: Throwable): String {
        val raw = e.localizedMessage ?: e.message.orEmpty()
        val chain = collectErrorChain(e)
        return when {
            e is ContentBlockedException ->
                "Ответ заблокирован настройками безопасности. Попробуйте смягчить формулировку или изменить Safety Settings."
            e is ResponseStoppedException ->
                "Генерация остановлена (достигнут лимит Max Output Tokens или стоп-последовательность). Увеличьте Max Tokens в настройках."
            chain.contains("billing", ignoreCase = true) ||
                chain.contains("blaze", ignoreCase = true) ||
                chain.contains("pay-as-you-go", ignoreCase = true) ||
                chain.contains("failed_precondition", ignoreCase = true) ->
                "Эта модель или функция (например, генерация изображений Nano Banana) требует платного тарифа Firebase Blaze. Переключитесь на бесплатные текстовые модели Spark."
            chain.contains("too many attempts", ignoreCase = true) ||
                chain.contains("too_many_requests", ignoreCase = true) ||
                chain.contains("too many requests", ignoreCase = true) ->
                "Слишком много попыток запроса. Подождите 30–60 секунд перед следующей отправкой, чтобы сбросилась защита от повторов."
            chain.contains("403") ||
                chain.contains("app check", ignoreCase = true) ||
                chain.contains("recaptcha", ignoreCase = true) ||
                chain.contains("attestation", ignoreCase = true) -> {
                val rawDetail = raw.trim().take(200)
                val diagError = resolveAppContext()?.let(::getLastAppCheckDiagnosticError)
                val combined = when {
                    !diagError.isNullOrBlank() && !rawDetail.contains(diagError.take(24), ignoreCase = true) ->
                        if (rawDetail.isNotBlank()) "$rawDetail\nПричина: $diagError" else diagError
                    rawDetail.isNotBlank() -> rawDetail
                    else -> "Не удалось подтвердить подлинность приложения."
                }
                "Ошибка доступа / App Check (403): $combined\nСовет: проверьте время/VPN и Google Play Сервисы, нажмите «Обновить токен App Check» в Профиле или переключитесь на Debug UUID для тестовой сборки."
            }
            chain.contains("404") ||
                chain.contains("not_found", ignoreCase = true) ||
                chain.contains("is not found for api version", ignoreCase = true) ||
                chain.contains("does not exist", ignoreCase = true) ->
                "Выбранная модель временно недоступна или не активирована на сервере (404). Переключитесь на Gemini 4 Hydrogen, Gemini Helium, 3.8 Flash или 3.5 Flash-Lite."
            chain.contains("400") ||
                chain.contains("invalid_argument", ignoreCase = true) ||
                chain.contains("invalid argument", ignoreCase = true) ||
                chain.contains("thinking_level", ignoreCase = true) ||
                chain.contains("must alternate", ignoreCase = true) ->
                "Некорректный параметр запроса (400): ${raw.trim().take(180).ifBlank { "проверьте выбранную модель, JSON-схему или историю диалога." }}"
            e is QuotaExceededException || chain.contains("429") ->
                "Превышен лимит запросов (429). Подождите 30–60 секунд или переключитесь на Gemini 3.5 Flash-Lite."
            chain.contains("503") || chain.contains("unavailable", ignoreCase = true) || chain.contains("overloaded", ignoreCase = true) ->
                "Сервер Gemini временно перегружен (503). Повторите запрос через пару секунд или выберите Flash-Lite."
            e is TimeoutCancellationException || e is RequestTimeoutException || chain.contains("504") || chain.contains("deadline exceeded", ignoreCase = true) ->
                "Превышено время ожидания ответа от Gemini. Попробуйте еще раз или уменьшите глубину мышления."
            hasExceptionInChain(e, setOf("UnknownHostException", "ConnectException", "SSLException", "SocketTimeoutException", "SocketException")) ||
                chain.contains("unable to resolve host", ignoreCase = true) ||
                chain.contains("failed to connect", ignoreCase = true) ||
                chain.contains("network is unreachable", ignoreCase = true) ->
                "Проблема с сетью или DNS при подключении к Gemini. Проверьте интернет, системное время и VPN."
            else -> raw.ifBlank { "Ошибка генерации ответа Gemini." }
        }
    }

    private fun mapFewShotToSdk(examples: List<FewShotExample>): List<Content> {
        val enabled = examples.filter { it.enabled && it.userText.isNotBlank() && it.modelText.isNotBlank() }
        if (enabled.isEmpty()) return emptyList()
        return enabled.flatMap { ex ->
            listOf(
                content("user") { text(ex.userText.trim()) },
                content("model") { text(ex.modelText.trim()) }
            )
        }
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

    internal fun sanitizeConversationHistory(
        fewShot: List<Content>,
        history: List<Content>,
        dropTrailingUserTurn: Boolean = true
    ): List<Content> {
        val combined = (fewShot + history).filter { it.parts.isNotEmpty() }
        val merged = mutableListOf<Content>()
        for (item in combined) {
            val normalizedRole = if (item.role == "model") "model" else "user"
            if (merged.isEmpty() && normalizedRole == "model") {
                // Gemini chat history must start with a user turn.
                continue
            }
            val last = merged.lastOrNull()
            if (last != null && last.role == normalizedRole) {
                merged[merged.lastIndex] = content(normalizedRole) {
                    last.parts.forEach { part(it) }
                    item.parts.forEach { part(it) }
                }
            } else {
                merged.add(
                    if (item.role == normalizedRole) item
                    else content(normalizedRole) { item.parts.forEach { part(it) } }
                )
            }
        }
        if (dropTrailingUserTurn) {
            while (merged.lastOrNull()?.role == "user") {
                merged.removeAt(merged.lastIndex)
            }
        }
        return merged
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
                    val bitmap = LocalMediaCache.decodeSampledBitmapFromBytes(attachment.bytes, maxDimension = 1600)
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
            lowerName.endsWith(".py") ||
            lowerName.endsWith(".js") ||
            lowerName.endsWith(".ts")
    }
}
