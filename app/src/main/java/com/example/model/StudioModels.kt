package com.example.model

import androidx.annotation.Keep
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
    COMPARE("Сравнить A/B"),
    STRUCTURED_JSON("JSON"),
    IMAGE_GEN("Фото AI")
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

data class TokenUsageSummary(
    val promptTokens: Int = 0,
    val candidatesTokens: Int = 0,
    val thoughtsTokens: Int = 0,
    val totalTokens: Int = 0
)

data class GroundingSource(
    val title: String,
    val domain: String,
    val uri: String
)

data class MessageTelemetry(
    val durationMs: Long = 0L,
    val thoughtsText: String = "",
    val tokenUsage: TokenUsageSummary? = null,
    val webSearchQueries: List<String> = emptyList(),
    val groundingSources: List<GroundingSource> = emptyList(),
    val retrievedUrls: List<String> = emptyList()
)

enum class JsonFieldType(val label: String, val jsonTypeName: String) {
    STRING("Текст", "string"),
    INTEGER("Целое число", "integer"),
    NUMBER("Число", "number"),
    BOOLEAN("Флаг (bool)", "boolean"),
    STRING_ARRAY("Список строк", "array<string>")
}

data class JsonSchemaField(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val type: JsonFieldType = JsonFieldType.STRING,
    val description: String = "",
    val required: Boolean = true
)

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
    ),
    GEMINI_4_ARGON(
        modelId = "gemini-4-argon",
        displayName = "Gemini 4 Argon",
        shortBadge = "4 Argon",
        description = "Максимальный интеллект для сложного анализа, математики и архитектуры",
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
        starterPrompt = "Переведи следующий текст:",
        modelName = StudioModelOption.GEMINI_3_5_FLASH_LITE.modelId,
        temperature = 0.3
    )
)

data class StarterPromptCard(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val systemInstruction: String,
    val kindHint: String,
    val recommendedMode: StudioRunMode = StudioRunMode.CHAT,
    val enableSearch: Boolean = false,
    val enableCodeExecution: Boolean = false
)

val DEFAULT_STARTER_CARDS = listOf(
    StarterPromptCard(
        title = "Поиск Google + живые источники",
        subtitle = "Grounding with Google Search со ссылками и проверкой фактов",
        prompt = "Какие главные новинки появились в Android 16 и Jetpack Compose? Собери краткую сводку в таблице.",
        systemInstruction = "Используй Google Поиск, отвечай кратко и структурно с таблицей сравнения.",
        kindHint = "SEARCH",
        recommendedMode = StudioRunMode.CHAT,
        enableSearch = true
    ),
    StarterPromptCard(
        title = "Выполнение Python-кода (Sandbox)",
        subtitle = "Code Execution: точные вычисления, алгоритмы и проверка данных",
        prompt = "Напиши и выполни Python-код, чтобы рассчитать сложный процент для вклада 150 000 ₽ под 18% годовых с ежемесячной капитализацией на 3 года и выведи таблицу по годам.",
        systemInstruction = "Используй инструмент выполнения кода Python для всех точных вычислений.",
        kindHint = "CODE",
        recommendedMode = StudioRunMode.CHAT,
        enableCodeExecution = true
    ),
    StarterPromptCard(
        title = "Сравнение двух моделей (A/B)",
        subtitle = "Запустите один промпт на двух моделях сразу и сравните скорость и качество",
        prompt = "Объясни разницу между StateFlow и SharedFlow в Kotlin с примерами из практики.",
        systemInstruction = "Отвечай четко, приводи практические примеры кода.",
        kindHint = "COMPARE",
        recommendedMode = StudioRunMode.COMPARE
    ),
    StarterPromptCard(
        title = "Генерация и правка фото AI",
        subtitle = "Nano Banana 2.1 / Pro: создайте изображение 1K–4K или измените фото",
        prompt = "Минималистичная футуристичная студия разработчика с неоновым кобальтовым освещением, изометрический 3D-рендер",
        systemInstruction = "",
        kindHint = "IMAGE_GEN",
        recommendedMode = StudioRunMode.IMAGE_GEN
    ),
    StarterPromptCard(
        title = "Строгий JSON по схеме",
        subtitle = "Извлечение данных с гарантированной JSON-структурой",
        prompt = "Извлеки структурированные данные из описания: Запуск мобильного релиза AI Studio запланирован на пятницу, команда из 4 инженеров готова к тестированию.",
        systemInstruction = "Возвращай точные значения согласно заданной JSON-схеме.",
        kindHint = "JSON",
        recommendedMode = StudioRunMode.STRUCTURED_JSON
    )
)
