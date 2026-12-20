package com.example.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID

enum class StudioRunMode(val label: String) {
    CHAT("Чат"),
    APP_BUILDER("Приложения"),
    COMPARE("Сравнить A/B"),
    STRUCTURED_JSON("JSON"),
    IMAGE_GEN("Фото AI")
}

enum class StudioAppPlatform(
    val label: String,
    val shortBadge: String,
    val description: String,
    val stackHint: String,
    val starterPrompt: String
) {
    REACT(
        label = "React",
        shortBadge = "React",
        description = "SPA на React 18 + CSS с живым Web-превью",
        stackHint = "React 18 (JSX), Hooks, CSS, index.html, package.json",
        starterPrompt = "Создай современное React-приложение для трекера фокуса и задач (Pomodoro + список дел + статистика дня) в стиле Material You."
    ),
    ANDROID(
        label = "Android",
        shortBadge = "Android",
        description = "Kotlin + Jetpack Compose + Material 3 + ViewModel",
        stackHint = "Kotlin, Jetpack Compose, Material 3, StateFlow ViewModel, build.gradle.kts",
        starterPrompt = "Создай Android-приложение на Kotlin и Jetpack Compose (Material 3): трекер привычек и воды с ViewModel и карточками прогресса."
    ),
    NODE_JS(
        label = "Node.js",
        shortBadge = "Node.js",
        description = "Серверный API на Node.js + Express + .env",
        stackHint = "Node.js ESM, Express, REST маршруты, валидация, package.json",
        starterPrompt = "Создай Node.js REST API сервис на Express для умных заметок и тегов: server.js, маршруты CRUD, валидация и package.json."
    ),
    HTML_WEB(
        label = "Web",
        shortBadge = "Web",
        description = "Автономный HTML5 + CSS3 + JS (офлайн Live Preview)",
        stackHint = "HTML5, CSS3, Vanilla JavaScript в автономном виде для Live Preview",
        starterPrompt = "Создай стильный интерактивный веб-дашборд конвертера валют и аналитики на HTML + CSS + JS с графиком и фильтрами."
    )
}

enum class StudioAspectRatio(val label: String) {
    SQUARE_1_1("1:1"),
    LANDSCAPE_16_9("16:9"),
    PORTRAIT_9_16("9:16"),
    LANDSCAPE_4_3("4:3"),
    PORTRAIT_3_4("3:4")
}

enum class StudioImageResolution(val label: String, val sdkSize: ImageSize) {
    RES_1K("1K", ImageSize.SIZE_1K),
    RES_2K("2K", ImageSize.SIZE_2K),
    RES_4K("4K", ImageSize.SIZE_4K)
}

enum class StudioImageModelOption(
    val modelId: String,
    val displayName: String,
    val shortLabel: String
) {
    NANO_BANANA_2_1(
        modelId = "gemini-nano-banana-2.1",
        displayName = "Nano Banana 2.1",
        shortLabel = "NB 2.1"
    ),
    NANO_BANANA_PRO(
        modelId = "gemini-3-pro-image",
        displayName = "Nano Banana Pro",
        shortLabel = "NB Pro"
    ),
    NANO_BANANA_LITE(
        modelId = "gemini-3.1-flash-lite-image",
        displayName = "Nano Banana 2 Lite",
        shortLabel = "NB Lite"
    );

    companion object {
        fun fromModelId(id: String?): StudioImageModelOption =
            entries.firstOrNull { it.modelId == id } ?: NANO_BANANA_2_1
    }
}

enum class StudioImageStylePreset(
    val label: String,
    val promptSuffix: String
) {
    NONE("Без стиля", ""),
    PHOTOREAL("Фотореализм", "photorealistic, ultra detailed, natural lighting, 8k"),
    CINEMATIC("Кинокадр", "cinematic film still, dramatic lighting, shallow depth of field, anamorphic"),
    ISOMETRIC_3D("3D Изометрия", "clean isometric 3D render, soft studio lighting, smooth materials"),
    MINIMALIST("Минимализм", "minimalist flat vector design, clean lines, balanced negative space"),
    NEON_CYBER("Неон", "cyberpunk neon glow, cobalt and violet reflections, dark atmosphere"),
    WATERCOLOR("Акварель", "soft watercolor illustration, artistic brush strokes, textured paper"),
    UI_MOCKUP("UI-концепт", "modern mobile app UI concept, crisp typography, Material 3 aesthetic")
}

enum class StudioSafetyPreset(
    val label: String,
    val description: String,
    val sdkThreshold: HarmBlockThreshold
) {
    STANDARD(
        label = "Стандарт (Medium)",
        description = "Блокирует средний и высокий риск",
        sdkThreshold = HarmBlockThreshold.MEDIUM_AND_ABOVE
    ),
    RELAXED(
        label = "Только высокий",
        description = "Минимальные ограничения",
        sdkThreshold = HarmBlockThreshold.ONLY_HIGH
    ),
    OFF(
        label = "Без фильтров",
        description = "Отключена авто-блокировка",
        sdkThreshold = HarmBlockThreshold.NONE
    );

    fun toSafetySettings(): List<SafetySetting> = listOf(
        SafetySetting(HarmCategory.HARASSMENT, sdkThreshold),
        SafetySetting(HarmCategory.HATE_SPEECH, sdkThreshold),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, sdkThreshold),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, sdkThreshold)
    )
}

@Immutable
data class TokenUsageSummary(
    val promptTokens: Int = 0,
    val candidatesTokens: Int = 0,
    val thoughtsTokens: Int = 0,
    val totalTokens: Int = 0
)

@Immutable
data class GroundingSource(
    val title: String,
    val domain: String,
    val uri: String
)

@Immutable
data class ToolCallTrace(
    val name: String,
    val argsJson: String,
    val resultJson: String
)

@Immutable
data class MessageTelemetry(
    val durationMs: Long = 0L,
    val thoughtsText: String = "",
    val tokenUsage: TokenUsageSummary? = null,
    val webSearchQueries: List<String> = emptyList(),
    val groundingSources: List<GroundingSource> = emptyList(),
    val retrievedUrls: List<String> = emptyList(),
    val toolCalls: List<ToolCallTrace> = emptyList()
)

@Immutable
data class FewShotExample(
    val id: String = UUID.randomUUID().toString(),
    val userText: String,
    val modelText: String,
    val enabled: Boolean = true
)

enum class BuiltinToolId(
    val functionName: String,
    val title: String,
    val subtitle: String
) {
    DATETIME(
        functionName = "get_current_datetime",
        title = "Текущая дата и время",
        subtitle = "Точное время устройства, день недели и часовой пояс"
    ),
    CALCULATOR(
        functionName = "calculate_math",
        title = "Точный калькулятор",
        subtitle = "Безопасный движок формул (sin, cos, sqrt, степени)"
    ),
    RANDOM_UUID(
        functionName = "generate_random_and_uuid",
        title = "UUID и генератор чисел",
        subtitle = "Случайные числа в диапазоне и UUID v4"
    ),
    WORKSPACE_INFO(
        functionName = "get_studio_workspace_info",
        title = "Состояние студии",
        subtitle = "Модель, температура, режим и активные параметры"
    ),
    CHAT_SEARCH(
        functionName = "search_current_chat",
        title = "Поиск по текущему чату",
        subtitle = "Мгновенный поиск фактов в истории диалога"
    )
}

@Immutable
data class CustomFunctionDef(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val paramName: String = "query",
    val paramDescription: String = "Входной параметр запроса",
    val mockResponseJson: String = "{\"status\":\"ok\",\"data\":\"Пример ответа функции\"}",
    val enabled: Boolean = true
)

@Immutable
data class QuickFollowUpAction(
    val id: String,
    val label: String,
    val promptText: String
)

val QUICK_FOLLOW_UP_ACTIONS = listOf(
    QuickFollowUpAction("shorter", "Короче", "Сократи предыдущий ответ до 3–5 ключевых тезисов."),
    QuickFollowUpAction("deeper", "Подробнее", "Раскрой предыдущий ответ глубже с деталями и нюансами."),
    QuickFollowUpAction("code", "С кодом", "Добавь практический рабочий пример кода к предыдущему ответу."),
    QuickFollowUpAction("table", "В таблицу", "Представь ключевую информацию из предыдущего ответа в виде таблицы Markdown."),
    QuickFollowUpAction("translate_en", "На English", "Переведи предыдущий ответ на естественный технический английский язык.")
)

object PromptVariableUtils {
    private val VAR_REGEX = Regex("\\{\\{\\s*([a-zA-Z0-9_а-яА-ЯёЁ-]+)\\s*\\}\\}")

    fun extractVariables(vararg texts: String): List<String> {
        var found: LinkedHashSet<String>? = null
        for (txt in texts) {
            if (!txt.contains("{{")) continue
            VAR_REGEX.findAll(txt).forEach { match ->
                val name = match.groupValues[1].trim()
                if (name.isNotEmpty()) {
                    val set = found ?: linkedSetOf<String>().also { found = it }
                    set.add(name)
                }
            }
        }
        return found?.toList() ?: emptyList()
    }

    fun substituteVariables(text: String, values: Map<String, String>): String {
        if (values.isEmpty() || !text.contains("{{")) return text
        return VAR_REGEX.replace(text) { match ->
            val key = match.groupValues[1].trim()
            val replacement = values[key]
            if (!replacement.isNullOrBlank()) replacement else match.value
        }
    }
}

enum class JsonFieldType(val label: String, val jsonTypeName: String) {
    STRING("Текст", "string"),
    INTEGER("Целое число", "integer"),
    NUMBER("Число", "number"),
    BOOLEAN("Флаг (bool)", "boolean"),
    STRING_ARRAY("Список строк", "array<string>")
}

@Immutable
data class JsonSchemaField(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: JsonFieldType = JsonFieldType.STRING,
    val description: String = "",
    val required: Boolean = true
)

@Immutable
data class JsonSchemaTemplate(
    val id: String,
    val title: String,
    val description: String,
    val fields: List<JsonSchemaField>
)

val DEFAULT_JSON_SCHEMA_TEMPLATES = listOf(
    JsonSchemaTemplate(
        id = "summary_entities",
        title = "Анализ и сущности",
        description = "Краткий вывод, ключевые пункты и теги",
        fields = listOf(
            JsonSchemaField(name = "summary", type = JsonFieldType.STRING, description = "Краткое резюме ответа"),
            JsonSchemaField(name = "keyPoints", type = JsonFieldType.STRING_ARRAY, description = "Главные тезисы"),
            JsonSchemaField(name = "entities", type = JsonFieldType.STRING_ARRAY, description = "Упомянутые имена, технологии или термины"),
            JsonSchemaField(name = "confidence", type = JsonFieldType.NUMBER, description = "Оценка уверенности от 0.0 до 1.0", required = false)
        )
    ),
    JsonSchemaTemplate(
        id = "action_plan",
        title = "План задач",
        description = "Пошаговый план с приоритетом и оценкой",
        fields = listOf(
            JsonSchemaField(name = "goal", type = JsonFieldType.STRING, description = "Формулировка цели"),
            JsonSchemaField(name = "priority", type = JsonFieldType.STRING, description = "high, medium или low"),
            JsonSchemaField(name = "estimatedMinutes", type = JsonFieldType.INTEGER, description = "Оценка времени в минутах"),
            JsonSchemaField(name = "steps", type = JsonFieldType.STRING_ARRAY, description = "Конкретные шаги выполнения"),
            JsonSchemaField(name = "isReadyToStart", type = JsonFieldType.BOOLEAN, description = "Достаточно ли данных для старта")
        )
    ),
    JsonSchemaTemplate(
        id = "api_contract",
        title = "API-ответ / Модель",
        description = "Статус, сообщение и полезная нагрузка",
        fields = listOf(
            JsonSchemaField(name = "status", type = JsonFieldType.STRING, description = "ok или error"),
            JsonSchemaField(name = "title", type = JsonFieldType.STRING, description = "Заголовок ответа"),
            JsonSchemaField(name = "details", type = JsonFieldType.STRING, description = "Подробное описание"),
            JsonSchemaField(name = "tags", type = JsonFieldType.STRING_ARRAY, description = "Категории или теги")
        )
    )
)

enum class StudioModelOption(
    val modelId: String,
    val displayName: String,
    val shortBadge: String,
    val description: String,
    val defaultThinking: StudioThinkingLevel,
    val supportedThinkingLevels: List<StudioThinkingLevel>
) {
    GEMINI_4_HYDROGEN(
        modelId = "gemini-4-hydrogen",
        displayName = "Gemini 4 Hydrogen",
        shortBadge = "4 Hydrogen",
        description = "Флагманская быстрая модель для кода, JSON, поиска и мультимодальных задач",
        defaultThinking = StudioThinkingLevel.LOW,
        supportedThinkingLevels = listOf(
            StudioThinkingLevel.LOW,
            StudioThinkingLevel.MEDIUM,
            StudioThinkingLevel.HIGH
        )
    ),
    GEMINI_HELIUM(
        modelId = "gemini-helium",
        displayName = "Gemini Helium",
        shortBadge = "Helium",
        description = "Лёгкая и быстрая универсальная модель нового поколения для чата, кода и рассуждений",
        defaultThinking = StudioThinkingLevel.LOW,
        supportedThinkingLevels = listOf(
            StudioThinkingLevel.MINIMAL,
            StudioThinkingLevel.LOW,
            StudioThinkingLevel.MEDIUM,
            StudioThinkingLevel.HIGH
        )
    ),
    GEMINI_3_5_FLASH_LITE(
        modelId = "gemini-3.5-flash-lite",
        displayName = "Gemini 3.5 Flash-Lite",
        shortBadge = "3.5 Flash-Lite",
        description = "Сверхбыстрая экономичная модель для мгновенных ответов",
        defaultThinking = StudioThinkingLevel.MINIMAL,
        supportedThinkingLevels = listOf(
            StudioThinkingLevel.MINIMAL,
            StudioThinkingLevel.LOW,
            StudioThinkingLevel.MEDIUM,
            StudioThinkingLevel.HIGH
        )
    ),
    GEMINI_3_8_FLASH(
        modelId = "gemini-3.8-flash",
        displayName = "Gemini 3.8 Flash",
        shortBadge = "3.8 Flash",
        description = "Сбалансированная модель общего назначения с высокой точностью",
        defaultThinking = StudioThinkingLevel.LOW,
        supportedThinkingLevels = listOf(
            StudioThinkingLevel.LOW,
            StudioThinkingLevel.MEDIUM,
            StudioThinkingLevel.HIGH
        )
    );

    fun coerceThinkingLevel(candidate: StudioThinkingLevel): StudioThinkingLevel =
        if (candidate in supportedThinkingLevels) candidate else defaultThinking

    companion object {
        const val IMAGE_MODEL_ID = "gemini-nano-banana-2.1"

        fun fromModelId(id: String?): StudioModelOption =
            entries.firstOrNull { it.modelId == id } ?: GEMINI_4_HYDROGEN

        fun shortLabelForAny(id: String?): String {
            StudioImageModelOption.entries.firstOrNull { it.modelId == id }?.let {
                return it.displayName
            }
            return fromModelId(id).shortBadge
        }
    }
}

enum class StudioThinkingLevel(val label: String) {
    MINIMAL("Минимальный"),
    LOW("Низкий"),
    MEDIUM("Средний"),
    HIGH("Глубокий");

    fun toSdkThinkingLevel(): ThinkingLevel = when (this) {
        MINIMAL -> ThinkingLevel.MINIMAL
        LOW -> ThinkingLevel.LOW
        MEDIUM -> ThinkingLevel.MEDIUM
        HIGH -> ThinkingLevel.HIGH
    }

    companion object {
        fun fromName(raw: String?): StudioThinkingLevel =
            entries.firstOrNull { it.name == raw } ?: LOW
    }
}

enum class AttachmentKind(val label: String) {
    IMAGE("Фото"),
    DOCUMENT("Документ"),
    AUDIO("Аудио");

    companion object {
        fun fromName(raw: String?): AttachmentKind =
            entries.firstOrNull { it.name == raw } ?: DOCUMENT
    }
}

@Immutable
@Keep
@IgnoreExtraProperties
data class AttachmentMeta(
    val kind: String = AttachmentKind.DOCUMENT.name,
    val name: String = "",
    val mimeType: String = "application/octet-stream",
    val sizeBytes: Long = 0L
) {
    fun toMap(): Map<String, Any> = mapOf(
        "kind" to kind,
        "name" to name.take(240),
        "mimeType" to mimeType.take(120),
        "sizeBytes" to sizeBytes.coerceAtLeast(0L)
    )
}

@Immutable
data class PendingAttachment(
    val id: String,
    val kind: AttachmentKind,
    val name: String,
    val mimeType: String,
    val bytes: ByteArray,
    val sizeBytes: Long
) {
    fun toMeta(): AttachmentMeta = AttachmentMeta(
        kind = kind.name,
        name = name,
        mimeType = mimeType,
        sizeBytes = sizeBytes
    )
}

@Immutable
@Keep
@IgnoreExtraProperties
data class ChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Новый чат",
    val modelName: String = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
    val systemInstruction: String = "",
    val temperature: Double = 1.0,
    val thinkingLevel: String = StudioThinkingLevel.LOW.name,
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionId: String = "",
    val role: String = "user",
    val text: String = "",
    val modelUsed: String = "",
    val attachments: List<AttachmentMeta> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class PromptPreset(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val systemInstruction: String = "",
    val starterPrompt: String = "",
    val modelName: String = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
    val temperature: Double = 0.7,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

val BUILTIN_QUICK_PRESETS = listOf(
    PromptPreset(
        id = "builtin_kotlin_architect",
        title = "Senior Kotlin & Compose",
        description = "Архитектурный ревьюер с упором на чистый код и производительность",
        systemInstruction = "Ты — Senior Android-инженер. Предлагай идиоматичные решения на Kotlin, Jetpack Compose и Coroutines. Всегда приводи краткие примеры кода и указывай на граничные случаи.",
        starterPrompt = "Помоги спроектировать или проверить следующий компонент:",
        modelName = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
        temperature = 0.4
    ),
    PromptPreset(
        id = "builtin_doc_analyst",
        title = "Аналитик документов",
        description = "Точный конспект PDF, таблиц и отчетов без домыслов",
        systemInstruction = "Анализируй прикрепленный текст или документ максимально точно. Оформляй вывод таблицами Markdown и маркированными списками. Если данных нет в источнике — прямо скажи об этом.",
        starterPrompt = "Сделай структурированный разбор прикрепленного материала.",
        modelName = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
        temperature = 0.2
    ),
    PromptPreset(
        id = "builtin_translator",
        title = "Технический переводчик",
        description = "Естественный перевод документации RU ↔ EN с сохранением терминов",
        systemInstruction = "Ты — профессиональный технический переводчик. Переводи текст точно, сохраняя Markdown-разметку, блоки кода и общепринятую IT-терминологию.",
        starterPrompt = "Переведи на {{язык}} следующий текст:",
        modelName = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId,
        temperature = 0.3
    ),
    PromptPreset(
        id = "builtin_security_auditor",
        title = "Аудитор кода и багов",
        description = "Поиск уязвимостей, утечек памяти и гонок данных",
        systemInstruction = "Ты — опытный инженер по безопасности и надежности. Находи реальные баги, гонки потоков, проблемы null-safety и уязвимости. Предлагай минимальные точные патчи.",
        starterPrompt = "Проверь этот код на баги и узкие места:",
        modelName = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
        temperature = 0.2
    ),
    PromptPreset(
        id = "builtin_prompt_vars",
        title = "Шаблон с переменными {{...}}",
        description = "Демонстрация переменных промпта для быстрой подстановки значений",
        systemInstruction = "Ты — продуктовый стратег. Готовь четкий план запуска с метриками и рисками.",
        starterPrompt = "Составь краткую концепцию продукта «{{продукт}}» для аудитории «{{аудитория}}» с главным акцентом на {{преимущество}}.",
        modelName = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
        temperature = 0.8
    ),
    PromptPreset(
        id = "builtin_sql_expert",
        title = "SQL и Базы данных",
        description = "Проектирование схем, индексов и оптимизация запросов",
        systemInstruction = "Ты — эксперт по PostgreSQL, SQLite и Firestore. Проектируй нормализованные схемы, объясняй выбор индексов и пиши оптимальные запросы.",
        starterPrompt = "Спроектируй схему и запросы для задачи:",
        modelName = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
        temperature = 0.3
    )
)

@Immutable
data class StarterPromptCard(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val systemInstruction: String,
    val kindHint: String,
    val recommendedMode: StudioRunMode = StudioRunMode.CHAT,
    val appPlatform: StudioAppPlatform? = null,
    val enableSearch: Boolean = false,
    val enableCodeExecution: Boolean = false,
    val enableFunctions: Boolean = false
)

val DEFAULT_STARTER_CARDS = listOf(
    StarterPromptCard(
        title = "Быстрый поиск и факты",
        subtitle = "Ответы с живым поиском Google и источниками",
        prompt = "Какие главные новинки вышли в Android 16–17 и Jetpack Compose?",
        systemInstruction = "Используй Google Поиск, отвечай кратко и структурно.",
        kindHint = "SEARCH",
        recommendedMode = StudioRunMode.CHAT,
        enableSearch = true
    ),
    StarterPromptCard(
        title = "Создать приложение",
        subtitle = "Android (Compose), React, Node.js и Web с файлами",
        prompt = StudioAppPlatform.REACT.starterPrompt,
        systemInstruction = "",
        kindHint = "CODE",
        recommendedMode = StudioRunMode.APP_BUILDER,
        appPlatform = StudioAppPlatform.REACT
    ),
    StarterPromptCard(
        title = "Инструменты и расчёты",
        subtitle = "Точное время, калькулятор и Function Calling",
        prompt = "Который сейчас час? Вычисли (150000 * 1.18^3) + sqrt(2025) и сгенерируй UUID.",
        systemInstruction = "Для времени, точных расчётов и UUID вызывай доступные инструменты-функции.",
        kindHint = "FUNCTIONS",
        recommendedMode = StudioRunMode.CHAT,
        enableFunctions = true
    ),
    StarterPromptCard(
        title = "Фото AI (Nano Banana)",
        subtitle = "Создание картинок 1K–4K и редактирование фото",
        prompt = "Футуристичная минималистичная студия с мягким неоновым освещением",
        systemInstruction = "",
        kindHint = "IMAGE_GEN",
        recommendedMode = StudioRunMode.IMAGE_GEN
    )
)

enum class DictationLanguage(
    val languageTag: String?,
    val shortBadge: String,
    val displayLabel: String
) {
    AUTO(null, "AUTO", "Системный язык"),
    RU("ru-RU", "RU", "Русский"),
    EN("en-US", "EN", "English");

    fun next(): DictationLanguage = when (this) {
        AUTO -> RU
        RU -> EN
        EN -> AUTO
    }

    companion object {
        fun fromName(raw: String?): DictationLanguage =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val bcp47Tag: String?
) {
    SYSTEM("system", "Auto", "AUTO", null),
    RU("ru", "Русский", "RU", "ru-RU"),
    EN("en", "English", "EN", "en-US"),
    UK("uk", "Українська", "UK", "uk-UA"),
    DE("de", "Deutsch", "DE", "de-DE"),
    ES("es", "Español", "ES", "es-ES");

    companion object {
        fun fromName(raw: String?): AppLanguage =
            entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) || it.code.equals(raw, ignoreCase = true)
            } ?: SYSTEM
    }
}

@Immutable
data class SparkModelQuotaSpec(
    val modelId: String,
    val displayName: String,
    val rpmLimit: Int,
    val rpdLimit: Int,
    val tpmLimit: Int
) {
    companion object {
        val ALL_SPECS = listOf(
            SparkModelQuotaSpec("gemini-4-hydrogen", "Gemini 4 Hydrogen", rpmLimit = 10, rpdLimit = 500, tpmLimit = 250_000),
            SparkModelQuotaSpec("gemini-helium", "Gemini Helium", rpmLimit = 10, rpdLimit = 500, tpmLimit = 250_000),
            SparkModelQuotaSpec("gemini-3.8-flash", "Gemini 3.8 Flash", rpmLimit = 15, rpdLimit = 1_500, tpmLimit = 1_000_000),
            SparkModelQuotaSpec("gemini-3.5-flash-lite", "Gemini 3.5 Flash-Lite", rpmLimit = 30, rpdLimit = 1_500, tpmLimit = 1_000_000),
            SparkModelQuotaSpec("gemini-nano-banana-2.1", "Nano Banana 2.1", rpmLimit = 5, rpdLimit = 100, tpmLimit = 128_000)
        )

        fun forModelId(modelId: String): SparkModelQuotaSpec =
            ALL_SPECS.firstOrNull { it.modelId == modelId }
                ?: if ("image" in modelId || "banana" in modelId) {
                    SparkModelQuotaSpec(modelId, StudioModelOption.shortLabelForAny(modelId), 5, 100, 128_000)
                } else {
                    SparkModelQuotaSpec(modelId, StudioModelOption.shortLabelForAny(modelId), 15, 1_000, 250_000)
                }
    }
}

@Immutable
data class StudioUsageStats(
    val dateKey: String = "",
    val requestsToday: Int = 0,
    val tokensToday: Long = 0L,
    val promptTokensToday: Long = 0L,
    val outputTokensToday: Long = 0L,
    val recentRequestTimestampsMs: List<Long> = emptyList(),
    val requestsByModel: Map<String, Int> = emptyMap(),
    val tokensByModel: Map<String, Long> = emptyMap(),
    val totalLifetimeRequests: Int = 0
) {
    fun requestsInLastMinute(nowMs: Long = System.currentTimeMillis()): Int {
        val cutoff = nowMs - 60_000L
        return recentRequestTimestampsMs.count { it >= cutoff }
    }

    fun remainingRpdEstimate(modelId: String): Int {
        val spec = SparkModelQuotaSpec.forModelId(modelId)
        val used = requestsByModel[modelId] ?: 0
        return (spec.rpdLimit - used).coerceAtLeast(0)
    }

    fun remainingRpmEstimate(modelId: String, nowMs: Long = System.currentTimeMillis()): Int {
        val spec = SparkModelQuotaSpec.forModelId(modelId)
        return (spec.rpmLimit - requestsInLastMinute(nowMs)).coerceAtLeast(0)
    }
}

@Immutable
data class SavedGoogleAccount(
    val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val lastActiveEpochMs: Long = 0L
)

@Immutable
data class BookmarkedReply(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val fullText: String,
    val modelId: String,
    val savedAtEpochMs: Long = System.currentTimeMillis()
)

