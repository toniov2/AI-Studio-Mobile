package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CodeExportConfig
import com.example.data.GeminiStudioRepository
import com.example.data.StreamEvent
import com.example.data.StudioCloudRepository
import com.example.data.StudioInferenceParams
import com.example.data.StudioUserPreferences
import com.example.data.ThemePreferencesRepository
import com.example.media.AttachmentLoader
import com.example.media.LocalMediaCache
import com.example.media.SpeechDictationController
import com.example.media.StudioTtsController
import com.example.model.AppLanguage
import com.example.model.AttachmentKind
import com.example.model.BookmarkedReply
import com.example.model.BuiltinToolId
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.CustomFunctionDef
import com.example.model.DEFAULT_JSON_SCHEMA_TEMPLATES
import com.example.model.DictationLanguage
import com.example.model.FewShotExample
import com.example.model.JsonSchemaField
import com.example.model.JsonSchemaTemplate
import com.example.model.MessageTelemetry
import com.example.model.PendingAttachment
import com.example.model.PromptPreset
import com.example.model.PromptVariableUtils
import com.example.model.QuickFollowUpAction
import com.example.model.SavedGoogleAccount
import com.example.model.StarterPromptCard
import com.example.model.StudioAppPlatform
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.model.StudioUsageStats
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

private const val TAG = "StudioViewModel"

@Immutable
sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

@Immutable
sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Thinking(val modelId: String) : GenerationUiState
    data class Streaming(
        val text: String,
        val thoughtsText: String,
        val modelId: String
    ) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

@Immutable
data class CompareCandidateState(
    val slotLabel: String,
    val model: StudioModelOption,
    val text: String = "",
    val thoughtsText: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
    val telemetry: MessageTelemetry? = null
)

@Immutable
data class CompareSessionState(
    val sessionId: String,
    val promptText: String,
    val left: CompareCandidateState,
    val right: CompareCandidateState,
    val winnerChosen: Boolean = false
)

@Immutable
data class StudioWorkspaceConfig(
    val model: StudioModelOption = StudioModelOption.GEMINI_4_HYDROGEN,
    val compareModel: StudioModelOption = StudioModelOption.GEMINI_3_5_FLASH_LITE,
    val thinkingLevel: StudioThinkingLevel = StudioThinkingLevel.LOW,
    val includeThoughts: Boolean = false,
    val temperature: Double = 1.0,
    val topP: Double = 0.95,
    val maxOutputTokens: Int = 4096,
    val stopSequencesInput: String = "",
    val systemInstruction: String = "",
    val runMode: StudioRunMode = StudioRunMode.CHAT,
    val appPlatform: StudioAppPlatform = StudioAppPlatform.REACT,
    val imageModel: StudioImageModelOption = StudioImageModelOption.NANO_BANANA_2_1,
    val aspectRatio: StudioAspectRatio = StudioAspectRatio.SQUARE_1_1,
    val imageResolution: StudioImageResolution = StudioImageResolution.RES_1K,
    val imageStylePreset: StudioImageStylePreset = StudioImageStylePreset.NONE,
    val imageNegativeHint: String = "",
    val schemaFields: List<JsonSchemaField> = DEFAULT_JSON_SCHEMA_TEMPLATES.first().fields,
    val enableGoogleSearch: Boolean = false,
    val enableUrlContext: Boolean = false,
    val enableCodeExecution: Boolean = false,
    val enableFunctionCalling: Boolean = false,
    val enabledBuiltinTools: Set<BuiltinToolId> = BuiltinToolId.entries.toSet(),
    val safetyPreset: StudioSafetyPreset = StudioSafetyPreset.STANDARD,
    val promptVariables: Map<String, String> = emptyMap()
) {
    fun parsedStopSequences(): List<String> =
        stopSequencesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(5)

    fun toInferenceParams(
        overrideModel: StudioModelOption = model,
        prefs: StudioUserPreferences = StudioUserPreferences()
    ): StudioInferenceParams {
        val resolvedSystem = PromptVariableUtils.substituteVariables(systemInstruction, promptVariables)
        return StudioInferenceParams(
            model = overrideModel,
            thinkingLevel = overrideModel.coerceThinkingLevel(thinkingLevel),
            includeThoughts = includeThoughts,
            temperature = temperature,
            topP = topP,
            maxOutputTokens = maxOutputTokens,
            stopSequences = parsedStopSequences(),
            systemInstruction = resolvedSystem,
            enableGoogleSearch = enableGoogleSearch,
            enableUrlContext = enableUrlContext,
            enableCodeExecution = enableCodeExecution,
            enableFunctionCalling = enableFunctionCalling,
            enabledBuiltinTools = enabledBuiltinTools,
            customFunctions = prefs.customFunctions,
            fewShotExamples = prefs.fewShotExamples,
            safetyPreset = safetyPreset,
            appPlatform = if (runMode == StudioRunMode.APP_BUILDER) appPlatform else null
        )
    }

    fun toCodeExportConfig(prefs: StudioUserPreferences = StudioUserPreferences()): CodeExportConfig = CodeExportConfig(
        model = model,
        thinkingLevel = thinkingLevel,
        includeThoughts = includeThoughts,
        temperature = temperature,
        topP = topP,
        maxOutputTokens = maxOutputTokens,
        stopSequences = parsedStopSequences(),
        systemInstruction = systemInstruction,
        runMode = runMode,
        schemaFields = schemaFields,
        imageModel = imageModel,
        aspectRatio = aspectRatio,
        imageResolution = imageResolution,
        enableGoogleSearch = enableGoogleSearch,
        enableUrlContext = enableUrlContext,
        enableCodeExecution = enableCodeExecution,
        enableFunctionCalling = enableFunctionCalling,
        fewShotExamples = prefs.fewShotExamples,
        imageStylePreset = imageStylePreset,
        safetyPreset = safetyPreset,
        appPlatform = appPlatform
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
    private val appContext: Context,
    private val cloudRepository: StudioCloudRepository,
    private val geminiRepository: GeminiStudioRepository,
    private val prefsRepository: ThemePreferencesRepository,
    val currentUserId: String
) : ViewModel() {

    private val speechDictationController = SpeechDictationController(appContext.applicationContext)
    private val ttsController = StudioTtsController(appContext.applicationContext)

    val userPreferences: StateFlow<StudioUserPreferences> = prefsRepository.userPreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StudioUserPreferences()
        )

    val usageStats: StateFlow<StudioUsageStats> = prefsRepository.usageStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StudioUsageStats()
        )

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    private val _workspaceConfig = MutableStateFlow(StudioWorkspaceConfig())
    val workspaceConfig: StateFlow<StudioWorkspaceConfig> = _workspaceConfig.asStateFlow()

    private val _promptInput = MutableStateFlow("")
    val promptInput: StateFlow<String> = _promptInput.asStateFlow()

    private val _pendingAttachments = MutableStateFlow<List<PendingAttachment>>(emptyList())
    val pendingAttachments: StateFlow<List<PendingAttachment>> = _pendingAttachments.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _compareState = MutableStateFlow<CompareSessionState?>(null)
    val compareState: StateFlow<CompareSessionState?> = _compareState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isDictatingSpeech = MutableStateFlow(false)
    val isDictatingSpeech: StateFlow<Boolean> = _isDictatingSpeech.asStateFlow()

    val speakingMessageId: StateFlow<String?> = ttsController.speakingMessageId

    private val _messageTelemetry = MutableStateFlow<Map<String, MessageTelemetry>>(emptyMap())
    val messageTelemetry: StateFlow<Map<String, MessageTelemetry>> = _messageTelemetry.asStateFlow()

    private fun recordMessageTelemetry(msgId: String, telemetry: MessageTelemetry) {
        _messageTelemetry.update { current ->
            if (current.size < 60 || msgId in current) {
                current + (msgId to telemetry)
            } else {
                val trimmed = LinkedHashMap<String, MessageTelemetry>(60)
                current.entries.drop(current.size - 59).forEach { (k, v) -> trimmed[k] = v }
                trimmed[msgId] = telemetry
                trimmed
            }
        }
    }

    private val _promptTokenCount = MutableStateFlow<Int?>(null)
    val promptTokenCount: StateFlow<Int?> = _promptTokenCount.asStateFlow()

    private val _isCountingTokens = MutableStateFlow(false)
    val isCountingTokens: StateFlow<Boolean> = _isCountingTokens.asStateFlow()

    private val _isEnhancingPrompt = MutableStateFlow(false)
    val isEnhancingPrompt: StateFlow<Boolean> = _isEnhancingPrompt.asStateFlow()

    private val _previousDraftBeforeEnhance = MutableStateFlow<String?>(null)
    val canUndoPromptEnhance: StateFlow<Boolean> = _previousDraftBeforeEnhance
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    private val _mediaCacheSizeBytes = MutableStateFlow(0L)
    val mediaCacheSizeBytes: StateFlow<Long> = _mediaCacheSizeBytes.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var lastSendAttemptMs: Long = 0L
    private var persistSettingsJob: Job? = null
    private val cloudRetryTrigger = MutableStateFlow(0)
    private var pendingCameraUri: Uri? = null
    private var pendingCameraFile: File? = null
    private var lastRetryablePrompt: String = ""
    private var lastRetryableAttachments: List<PendingAttachment> = emptyList()

    init {
        refreshMediaCacheSize()
    }

    val sessionsState: StateFlow<CloudUiState<List<ChatSession>>> =
        cloudRetryTrigger.flatMapLatest {
            cloudRepository.observeSessions(currentUserId)
                .map<List<ChatSession>, CloudUiState<List<ChatSession>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Failed to observe sessions", root)
                    emit(CloudUiState.Error(root.localizedMessage ?: "Ошибка загрузки истории."))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val presetsState: StateFlow<CloudUiState<List<PromptPreset>>> =
        cloudRetryTrigger.flatMapLatest {
            cloudRepository.observePresets(currentUserId)
                .map<List<PromptPreset>, CloudUiState<List<PromptPreset>>> { CloudUiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Failed to observe presets", root)
                    emit(CloudUiState.Error(root.localizedMessage ?: "Ошибка загрузки пресетов."))
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val activeMessagesState: StateFlow<CloudUiState<List<ChatMessage>>> =
        combine(_activeSessionId, cloudRetryTrigger) { sessionId, _ -> sessionId }
            .flatMapLatest { sessionId ->
                if (sessionId.isNullOrBlank()) {
                    flowOf(CloudUiState.Success(emptyList()))
                } else {
                    cloudRepository.observeMessages(currentUserId, sessionId)
                        .map<List<ChatMessage>, CloudUiState<List<ChatMessage>>> { CloudUiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val root = firestoreError ?: error
                            Log.w(TAG, "Failed to observe messages", root)
                            emit(CloudUiState.Error(root.localizedMessage ?: "Ошибка загрузки сообщений."))
                        }
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Success(emptyList())
            )

    fun retryCloudSync() {
        cloudRetryTrigger.value += 1
    }

    fun updatePromptInput(text: String) {
        _promptInput.value = text
        _promptTokenCount.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearGenerationError() {
        if (_generationState.value is GenerationUiState.Error) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun startNewSession() {
        stopGeneration()
        stopVoiceDictation()
        ttsController.stop()
        _activeSessionId.value = null
        _promptInput.value = ""
        _previousDraftBeforeEnhance.value = null
        _pendingAttachments.value = emptyList()
        lastRetryableAttachments = emptyList()
        lastRetryablePrompt = ""
        _generationState.value = GenerationUiState.Idle
        _compareState.value = null
        _promptTokenCount.value = null
        _workspaceConfig.value = StudioWorkspaceConfig()
    }

    fun selectSession(session: ChatSession) {
        if (_activeSessionId.value == session.id) return
        stopGeneration()
        stopVoiceDictation()
        ttsController.stop()
        _activeSessionId.value = session.id
        _compareState.value = null
        _promptTokenCount.value = null
        _previousDraftBeforeEnhance.value = null
        val model = StudioModelOption.fromModelId(session.modelName)
        val thinking = model.coerceThinkingLevel(StudioThinkingLevel.fromName(session.thinkingLevel))
        val current = _workspaceConfig.value
        val safeCompare = if (current.compareModel == model) {
            StudioModelOption.entries.firstOrNull { it != model } ?: model
        } else {
            current.compareModel
        }
        val nextRunMode = if (current.runMode == StudioRunMode.IMAGE_GEN || current.runMode == StudioRunMode.COMPARE) {
            StudioRunMode.CHAT
        } else {
            current.runMode
        }
        _workspaceConfig.value = current.copy(
            model = model,
            compareModel = safeCompare,
            thinkingLevel = thinking,
            temperature = session.temperature.coerceIn(0.0, 2.0),
            systemInstruction = session.systemInstruction,
            runMode = nextRunMode
        )
        _generationState.value = GenerationUiState.Idle
    }

    fun updateRunMode(mode: StudioRunMode) {
        _workspaceConfig.value = _workspaceConfig.value.copy(runMode = mode)
        if (mode != StudioRunMode.COMPARE) {
            _compareState.value = null
        }
    }

    fun updateAppPlatform(platform: StudioAppPlatform) {
        _workspaceConfig.value = _workspaceConfig.value.copy(
            runMode = StudioRunMode.APP_BUILDER,
            appPlatform = platform
        )
    }

    fun applyAppPlatformTemplate(platform: StudioAppPlatform) {
        _workspaceConfig.value = _workspaceConfig.value.copy(
            runMode = StudioRunMode.APP_BUILDER,
            appPlatform = platform
        )
        _promptInput.value = platform.starterPrompt
    }

    fun updateCompareModel(model: StudioModelOption) {
        val current = _workspaceConfig.value
        if (model == current.model) {
            _snackbarMessage.value = "Для сравнения выберите модель, отличную от ${current.model.shortBadge}"
            return
        }
        _workspaceConfig.value = current.copy(compareModel = model)
    }

    fun updateImageModel(model: StudioImageModelOption) {
        _workspaceConfig.value = _workspaceConfig.value.copy(imageModel = model)
    }

    fun updateAspectRatio(ratio: StudioAspectRatio) {
        _workspaceConfig.value = _workspaceConfig.value.copy(aspectRatio = ratio)
    }

    fun updateImageResolution(res: StudioImageResolution) {
        _workspaceConfig.value = _workspaceConfig.value.copy(imageResolution = res)
    }

    fun updateImageStylePreset(style: StudioImageStylePreset) {
        _workspaceConfig.value = _workspaceConfig.value.copy(imageStylePreset = style)
    }

    fun updateImageNegativeHint(hint: String) {
        _workspaceConfig.value = _workspaceConfig.value.copy(imageNegativeHint = hint.take(240))
    }

    fun updateIncludeThoughts(include: Boolean) {
        _workspaceConfig.value = _workspaceConfig.value.copy(includeThoughts = include)
    }

    fun updateTopP(topP: Double) {
        _workspaceConfig.value = _workspaceConfig.value.copy(topP = topP.coerceIn(0.05, 1.0))
    }

    fun updateMaxOutputTokens(tokens: Int) {
        _workspaceConfig.value = _workspaceConfig.value.copy(maxOutputTokens = tokens.coerceIn(256, 16384))
    }

    fun updateStopSequencesInput(raw: String) {
        _workspaceConfig.value = _workspaceConfig.value.copy(stopSequencesInput = raw.take(160))
    }

    fun toggleGoogleSearch(enabled: Boolean) {
        _workspaceConfig.value = _workspaceConfig.value.copy(enableGoogleSearch = enabled)
    }

    fun toggleUrlContext(enabled: Boolean) {
        _workspaceConfig.value = _workspaceConfig.value.copy(enableUrlContext = enabled)
    }

    fun toggleCodeExecution(enabled: Boolean) {
        _workspaceConfig.value = _workspaceConfig.value.copy(enableCodeExecution = enabled)
    }

    fun toggleFunctionCalling(enabled: Boolean) {
        _workspaceConfig.value = _workspaceConfig.value.copy(enableFunctionCalling = enabled)
    }

    fun toggleBuiltinTool(tool: BuiltinToolId) {
        val current = _workspaceConfig.value.enabledBuiltinTools
        val updated = if (tool in current) {
            if (current.size <= 1) current else current - tool
        } else {
            current + tool
        }
        _workspaceConfig.value = _workspaceConfig.value.copy(enabledBuiltinTools = updated)
    }

    fun updatePromptVariable(name: String, value: String) {
        val current = _workspaceConfig.value.promptVariables.toMutableMap()
        if (value.isEmpty()) current.remove(name) else current[name] = value.take(500)
        _workspaceConfig.value = _workspaceConfig.value.copy(promptVariables = current)
    }

    fun updateSafetyPreset(preset: StudioSafetyPreset) {
        _workspaceConfig.value = _workspaceConfig.value.copy(safetyPreset = preset)
    }

    fun applySchemaTemplate(template: JsonSchemaTemplate) {
        _workspaceConfig.value = _workspaceConfig.value.copy(
            schemaFields = template.fields.map { it.copy(id = UUID.randomUUID().toString()) }
        )
        _snackbarMessage.value = "Применена схема «${template.title}»"
    }

    fun addSchemaField(field: JsonSchemaField) {
        val current = _workspaceConfig.value.schemaFields
        if (current.any { it.name.equals(field.name, ignoreCase = true) }) {
            _snackbarMessage.value = "Поле «${field.name}» уже существует"
            return
        }
        _workspaceConfig.value = _workspaceConfig.value.copy(
            schemaFields = current + field
        )
    }

    fun toggleSchemaFieldRequired(fieldId: String) {
        _workspaceConfig.value = _workspaceConfig.value.copy(
            schemaFields = _workspaceConfig.value.schemaFields.map { field ->
                if (field.id == fieldId) field.copy(required = !field.required) else field
            }
        )
    }

    fun removeSchemaField(fieldId: String) {
        val current = _workspaceConfig.value.schemaFields
        if (current.size <= 1) return
        _workspaceConfig.value = _workspaceConfig.value.copy(
            schemaFields = current.filterNot { it.id == fieldId }
        )
    }

    fun updateModel(model: StudioModelOption) {
        val current = _workspaceConfig.value
        val nextCompare = if (current.compareModel == model) {
            StudioModelOption.entries.firstOrNull { it != model } ?: model
        } else {
            current.compareModel
        }
        val updated = current.copy(
            model = model,
            compareModel = nextCompare,
            thinkingLevel = model.coerceThinkingLevel(current.thinkingLevel)
        )
        _workspaceConfig.value = updated
        persistActiveSessionSettingsDebounced(updated)
    }

    fun updateThinkingLevel(level: StudioThinkingLevel) {
        val current = _workspaceConfig.value
        val coerced = current.model.coerceThinkingLevel(level)
        val updated = current.copy(thinkingLevel = coerced)
        _workspaceConfig.value = updated
        persistActiveSessionSettingsDebounced(updated)
    }

    fun updateTemperature(temperature: Double) {
        val updated = _workspaceConfig.value.copy(temperature = temperature.coerceIn(0.0, 2.0))
        _workspaceConfig.value = updated
        persistActiveSessionSettingsDebounced(updated)
    }

    fun updateSystemInstruction(instruction: String) {
        val updated = _workspaceConfig.value.copy(systemInstruction = instruction.take(8000))
        _workspaceConfig.value = updated
        persistActiveSessionSettingsDebounced(updated)
    }

    private fun persistActiveSessionSettingsDebounced(config: StudioWorkspaceConfig) {
        val sessionId = _activeSessionId.value ?: return
        persistSettingsJob?.cancel()
        persistSettingsJob = viewModelScope.launch {
            delay(450L)
            cloudRepository.updateSessionSettings(
                userId = currentUserId,
                sessionId = sessionId,
                model = config.model,
                systemInstruction = config.systemInstruction,
                temperature = config.temperature,
                thinkingLevel = config.thinkingLevel
            )
        }
    }

    fun applyStarterCard(card: StarterPromptCard) {
        startNewSession()
        _workspaceConfig.value = _workspaceConfig.value.copy(
            systemInstruction = card.systemInstruction,
            runMode = card.recommendedMode,
            appPlatform = card.appPlatform ?: _workspaceConfig.value.appPlatform,
            enableGoogleSearch = card.enableSearch,
            enableCodeExecution = card.enableCodeExecution,
            enableFunctionCalling = card.enableFunctions
        )
        _promptInput.value = card.prompt
    }

    fun applyPreset(preset: PromptPreset) {
        startNewSession()
        val model = StudioModelOption.fromModelId(preset.modelName)
        _workspaceConfig.value = StudioWorkspaceConfig(
            model = model,
            thinkingLevel = model.defaultThinking,
            temperature = preset.temperature.coerceIn(0.0, 2.0),
            systemInstruction = preset.systemInstruction
        )
        if (preset.starterPrompt.isNotBlank()) {
            _promptInput.value = preset.starterPrompt
        }
        _snackbarMessage.value = "Пресет «${preset.title}» применен"
    }

    fun saveCurrentAsPreset(title: String, description: String) {
        val config = _workspaceConfig.value
        val starter = _promptInput.value.trim()
        viewModelScope.launch {
            val result = cloudRepository.savePreset(
                userId = currentUserId,
                title = title,
                description = description,
                systemInstruction = config.systemInstruction,
                starterPrompt = starter,
                model = config.model,
                temperature = config.temperature
            )
            result.onSuccess {
                _snackbarMessage.value = "Пресет сохранен в облако"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось сохранить пресет"
            }
        }
    }

    fun deletePreset(presetId: String) {
        viewModelScope.launch {
            cloudRepository.deletePreset(currentUserId, presetId)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Не удалось удалить пресет"
                }
        }
    }

    fun renameSession(sessionId: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            cloudRepository.updateSessionSettings(
                userId = currentUserId,
                sessionId = sessionId,
                title = clean
            ).onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Ошибка переименования"
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            if (_activeSessionId.value == sessionId) {
                startNewSession()
            }
            cloudRepository.deleteSession(currentUserId, sessionId)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Не удалось удалить чат"
                }
        }
    }

    fun prepareCameraCaptureUri(context: Context): Uri? {
        return try {
            val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            pendingCameraFile = file
            pendingCameraUri = uri
            uri
        } catch (e: Exception) {
            _snackbarMessage.value = "Не удалось открыть камеру: ${e.localizedMessage}"
            null
        }
    }

    fun handleCameraResult(context: Context, success: Boolean) {
        val uri = pendingCameraUri
        val file = pendingCameraFile
        pendingCameraUri = null
        pendingCameraFile = null
        if (success && uri != null) {
            attachFromUri(context, uri, AttachmentKind.IMAGE)
        } else {
            file?.delete()
        }
    }

    fun attachFromUri(context: Context, uri: Uri, forcedKind: AttachmentKind? = null) {
        if (_pendingAttachments.value.size >= 10) {
            _snackbarMessage.value = "Максимум 10 вложений на одно сообщение"
            return
        }
        viewModelScope.launch {
            AttachmentLoader.loadFromUri(context.applicationContext, uri, forcedKind)
                .onSuccess { attachment ->
                    if (attachment.kind == AttachmentKind.IMAGE) {
                        LocalMediaCache.saveImageBytes(appContext, attachment.name, attachment.bytes)
                    } else {
                        LocalMediaCache.saveBinaryBytes(appContext, attachment.name, attachment.bytes)
                    }
                    refreshMediaCacheSize()
                    _pendingAttachments.value = _pendingAttachments.value + attachment
                    _promptTokenCount.value = null
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Не удалось прикрепить файл"
                }
        }
    }

    fun editBitmapInImageMode(bitmap: Bitmap, sourceName: String) {
        if (_pendingAttachments.value.size >= 10) {
            _snackbarMessage.value = "Максимум 10 вложений на одно сообщение"
            return
        }
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                out.toByteArray()
            }
            val cleanName = if (sourceName.endsWith(".jpg", ignoreCase = true) ||
                sourceName.endsWith(".png", ignoreCase = true)
            ) {
                sourceName
            } else {
                "edit_${System.currentTimeMillis()}.jpg"
            }
            LocalMediaCache.saveImageBytes(appContext, cleanName, bytes)
            refreshMediaCacheSize()
            val attachment = PendingAttachment(
                id = UUID.randomUUID().toString(),
                kind = AttachmentKind.IMAGE,
                name = cleanName,
                mimeType = "image/jpeg",
                bytes = bytes,
                sizeBytes = bytes.size.toLong()
            )
            _pendingAttachments.value = _pendingAttachments.value + attachment
            _workspaceConfig.value = _workspaceConfig.value.copy(runMode = StudioRunMode.IMAGE_GEN)
            _snackbarMessage.value = "Фото добавлено для правки"
        }
    }

    fun removeAttachment(attachmentId: String) {
        _pendingAttachments.value = _pendingAttachments.value.filterNot { it.id == attachmentId }
        _promptTokenCount.value = null
    }

    fun countCurrentPromptTokens() {
        val rawPrompt = _promptInput.value.trim()
        val config = _workspaceConfig.value
        val prompt = PromptVariableUtils.substituteVariables(rawPrompt, config.promptVariables)
        val attachments = _pendingAttachments.value
        val history = (activeMessagesState.value as? CloudUiState.Success)?.data ?: emptyList()
        if (prompt.isEmpty() && attachments.isEmpty() && history.isEmpty()) {
            _promptTokenCount.value = 0
            return
        }
        if (_isCountingTokens.value) return
        _isCountingTokens.value = true
        viewModelScope.launch {
            val params = config.toInferenceParams(prefs = userPreferences.value)
            geminiRepository.countPromptTokens(history, prompt, attachments, params)
                .onSuccess { total ->
                    _promptTokenCount.value = total
                }
                .onFailure { err ->
                    _snackbarMessage.value = "Подсчет токенов: ${geminiRepository.formatReadableAiError(err)}"
                }
            _isCountingTokens.value = false
        }
    }

    fun enhanceDraftWithAi() {
        val currentDraft = _promptInput.value.trim()
        if (currentDraft.isBlank() || _isEnhancingPrompt.value) return
        _isEnhancingPrompt.value = true
        viewModelScope.launch {
            geminiRepository.enhancePrompt(currentDraft)
                .onSuccess { improved ->
                    _previousDraftBeforeEnhance.value = currentDraft
                    _promptInput.value = improved
                    _promptTokenCount.value = null
                    _snackbarMessage.value = "Промпт улучшен с помощью AI"
                }
                .onFailure { err ->
                    _snackbarMessage.value = "Не удалось улучшить промпт: ${geminiRepository.formatReadableAiError(err)}"
                }
            _isEnhancingPrompt.value = false
        }
    }

    fun undoEnhancedPrompt() {
        val prev = _previousDraftBeforeEnhance.value ?: return
        _promptInput.value = prev
        _previousDraftBeforeEnhance.value = null
        _promptTokenCount.value = null
    }

    fun toggleVoiceDictation() {
        if (_isDictatingSpeech.value) {
            speechDictationController.stopListening()
            _isDictatingSpeech.value = false
            return
        }
        val basePrompt = _promptInput.value.trimEnd()
        val prefs = userPreferences.value
        val languageTag = prefs.dictationLanguage.languageTag ?: prefs.appLanguage.bcp47Tag
        val started = speechDictationController.startListening(
            languageTag = languageTag,
            onPartialResult = { partial ->
                _promptInput.value = if (basePrompt.isEmpty()) partial else "$basePrompt $partial"
            },
            onFinalResult = { finalText ->
                _promptInput.value = if (basePrompt.isEmpty()) finalText else "$basePrompt $finalText"
            },
            onError = { err ->
                _snackbarMessage.value = err
            },
            onEnded = {
                _isDictatingSpeech.value = false
            }
        )
        _isDictatingSpeech.value = started
    }

    fun stopVoiceDictation() {
        if (_isDictatingSpeech.value) {
            speechDictationController.stopAndDestroy()
            _isDictatingSpeech.value = false
        }
    }

    fun toggleSpeakMessage(messageId: String, text: String) {
        val prefs = userPreferences.value
        ttsController.toggleSpeak(
            messageId = messageId,
            rawText = text,
            speechRate = prefs.ttsSpeed,
            preferredLanguageTag = prefs.appLanguage.bcp47Tag
        ).onFailure { err ->
            _snackbarMessage.value = err.localizedMessage ?: "TTS unavailable"
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        lastRetryableAttachments = emptyList()
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming
        ) {
            _generationState.value = GenerationUiState.Idle
        }
        _compareState.update { cmp ->
            if (cmp != null && (cmp.left.isLoading || cmp.right.isLoading)) {
                cmp.copy(
                    left = cmp.left.copy(isLoading = false),
                    right = cmp.right.copy(isLoading = false)
                )
            } else {
                cmp
            }
        }
    }

    fun sendPrompt() {
        sendPromptInternal(historyOverride = null, promptOverride = null, attachmentsOverride = null)
    }

    fun sendQuickFollowUp(action: QuickFollowUpAction) {
        sendPromptInternal(
            historyOverride = null,
            promptOverride = action.promptText,
            attachmentsOverride = emptyList()
        )
    }

    fun sendAutoFixPrompt(fixPrompt: String) {
        if (fixPrompt.isBlank()) return
        sendPromptInternal(
            historyOverride = null,
            promptOverride = fixPrompt,
            attachmentsOverride = emptyList()
        )
    }

    fun retryAfterError() {
        val messages = (activeMessagesState.value as? CloudUiState.Success)?.data.orEmpty()
        val lastMsg = messages.lastOrNull()
        if (lastMsg != null && lastMsg.role == "user") {
            regenerateLastResponse()
            return
        }
        if (lastRetryablePrompt.isNotBlank() || lastRetryableAttachments.isNotEmpty()) {
            sendPromptInternal(
                historyOverride = messages,
                promptOverride = lastRetryablePrompt,
                attachmentsOverride = lastRetryableAttachments,
                bypassDebounce = true
            )
        } else {
            _generationState.value = GenerationUiState.Idle
        }
    }

    private fun sendPromptInternal(
        historyOverride: List<ChatMessage>?,
        promptOverride: String?,
        attachmentsOverride: List<PendingAttachment>?,
        bypassDebounce: Boolean = false
    ) {
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming ||
            activeGenerationJob?.isActive == true
        ) {
            return
        }
        val nowMs = System.currentTimeMillis()
        if (!bypassDebounce && nowMs - lastSendAttemptMs < 550L) {
            return
        }
        lastSendAttemptMs = nowMs

        stopVoiceDictation()

        val config = _workspaceConfig.value
        val prefs = userPreferences.value
        val rawPrompt = (promptOverride ?: _promptInput.value).trim()
        val prompt = PromptVariableUtils.substituteVariables(rawPrompt, config.promptVariables)
        val attachments = attachmentsOverride ?: _pendingAttachments.value
        if (prompt.isEmpty() && attachments.isEmpty()) return

        lastRetryablePrompt = prompt
        lastRetryableAttachments = attachments

        val currentHistory = historyOverride
            ?: (activeMessagesState.value as? CloudUiState.Success)?.data
            ?: emptyList()

        if (promptOverride == null && attachmentsOverride == null) {
            _promptInput.value = ""
            _previousDraftBeforeEnhance.value = null
            _pendingAttachments.value = emptyList()
            _promptTokenCount.value = null
        }
        _compareState.value = null

        activeGenerationJob = viewModelScope.launch {
            val initialModelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
                config.imageModel.modelId
            } else {
                config.model.modelId
            }
            _generationState.value = GenerationUiState.Thinking(initialModelId)

            try {
                val sessionId = _activeSessionId.value ?: run {
                    val autoTitle = buildAutoTitle(prompt, attachments)
                    val createdResult = cloudRepository.createSession(
                        userId = currentUserId,
                        title = autoTitle,
                        model = config.model,
                        systemInstruction = config.systemInstruction,
                        temperature = config.temperature,
                        thinkingLevel = config.thinkingLevel
                    )
                    val newId = createdResult.getOrElse { err -> throw err }
                    _activeSessionId.value = newId
                    newId
                }

                val attachmentMetas = attachments.map { it.toMeta() }
                val userPersistText = prompt.ifEmpty {
                    "Прикреплены материалы (${attachments.size})"
                }
                cloudRepository.appendMessage(
                    userId = currentUserId,
                    sessionId = sessionId,
                    role = "user",
                    text = userPersistText,
                    modelUsed = "",
                    attachments = attachmentMetas
                ).getOrElse { err -> throw err }

                when (config.runMode) {
                    StudioRunMode.COMPARE -> {
                        runCompareTurn(
                            sessionId = sessionId,
                            history = currentHistory,
                            prompt = prompt,
                            attachments = attachments,
                            config = config,
                            prefs = prefs
                        )
                    }

                    StudioRunMode.IMAGE_GEN -> {
                        val generated = geminiRepository.generateOrEditImage(
                            promptText = prompt,
                            attachments = attachments,
                            imageModelOption = config.imageModel,
                            aspectRatio = config.aspectRatio,
                            resolution = config.imageResolution,
                            stylePreset = config.imageStylePreset,
                            negativeHint = config.imageNegativeHint
                        )
                        viewModelScope.launch {
                            prefsRepository.recordAiUsage(generated.modelUsed, generated.tokenUsage)
                        }
                        val fileName = "ai_studio_${System.currentTimeMillis()}.jpg"
                        val (imageMeta, _) = LocalMediaCache.saveGeneratedBitmap(
                            context = appContext,
                            bitmap = generated.bitmap,
                            fileName = fileName
                        )
                        refreshMediaCacheSize()
                        val savedResult = cloudRepository.appendMessage(
                            userId = currentUserId,
                            sessionId = sessionId,
                            role = "model",
                            text = generated.caption,
                            modelUsed = generated.modelUsed,
                            attachments = listOf(imageMeta)
                        )
                        savedResult.onSuccess { msgId ->
                            recordMessageTelemetry(
                                msgId,
                                MessageTelemetry(
                                    durationMs = generated.durationMs,
                                    tokenUsage = generated.tokenUsage
                                )
                            )
                        }.onFailure { err ->
                            _snackbarMessage.value = "Изображение создано, но не сохранено в облако: ${err.localizedMessage}"
                        }
                    }

                    StudioRunMode.STRUCTURED_JSON, StudioRunMode.CHAT, StudioRunMode.APP_BUILDER -> {
                        var finalReply = ""
                        var usedModel = config.model.modelId
                        var finalTelemetry = MessageTelemetry()
                        val params = config.toInferenceParams(prefs = prefs)

                        val flow = if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                            geminiRepository.streamStructuredJsonTurn(
                                promptText = prompt,
                                attachments = attachments,
                                schemaFields = config.schemaFields,
                                params = params
                            )
                        } else {
                            geminiRepository.streamChatTurn(
                                historyMessages = currentHistory,
                                promptText = prompt,
                                attachments = attachments,
                                params = params
                            )
                        }

                        flow.collect { event ->
                            when (event) {
                                is StreamEvent.Chunk -> {
                                    _generationState.value = GenerationUiState.Streaming(
                                        text = event.accumulatedText,
                                        thoughtsText = event.accumulatedThoughts,
                                        modelId = event.activeModelId
                                    )
                                }
                                is StreamEvent.Completed -> {
                                    finalReply = event.fullText
                                    usedModel = event.modelUsed
                                    finalTelemetry = event.telemetry
                                }
                            }
                        }

                        viewModelScope.launch {
                            prefsRepository.recordAiUsage(usedModel, finalTelemetry.tokenUsage)
                        }

                        if (finalReply.isBlank()) {
                            _generationState.value = GenerationUiState.Error(
                                "Модель вернула пустой ответ. Попробуйте переформулировать запрос."
                            )
                            return@launch
                        }

                        val savedResult = cloudRepository.appendMessage(
                            userId = currentUserId,
                            sessionId = sessionId,
                            role = "model",
                            text = finalReply,
                            modelUsed = usedModel,
                            attachments = emptyList()
                        )
                        savedResult.onSuccess { msgId ->
                            recordMessageTelemetry(msgId, finalTelemetry)
                            if (prefs.autoSpeakReplies) {
                                ttsController.toggleSpeak(msgId, finalReply, speechRate = prefs.ttsSpeed)
                            }
                        }.onFailure { err ->
                            _snackbarMessage.value = "Ответ получен, но не сохранен в облако: ${err.localizedMessage}"
                        }
                    }
                }

                lastRetryableAttachments = emptyList()
                _generationState.value = GenerationUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out", e)
                _generationState.value = GenerationUiState.Error(geminiRepository.formatReadableAiError(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini request failed", e)
                _generationState.value = GenerationUiState.Error(geminiRepository.formatReadableAiError(e))
            }
        }
    }

    private suspend fun runCompareTurn(
        sessionId: String,
        history: List<ChatMessage>,
        prompt: String,
        attachments: List<PendingAttachment>,
        config: StudioWorkspaceConfig,
        prefs: StudioUserPreferences = userPreferences.value
    ) {
        val leftModel = config.model
        val rightModel = if (config.compareModel != config.model) {
            config.compareModel
        } else {
            StudioModelOption.entries.firstOrNull { it != config.model } ?: config.model
        }

        _compareState.value = CompareSessionState(
            sessionId = sessionId,
            promptText = prompt,
            left = CompareCandidateState(slotLabel = "Модель A", model = leftModel),
            right = CompareCandidateState(slotLabel = "Модель B", model = rightModel)
        )
        _generationState.value = GenerationUiState.Streaming(
            text = "",
            thoughtsText = "",
            modelId = leftModel.modelId
        )

        suspend fun runSlot(isLeft: Boolean, targetModel: StudioModelOption) {
            try {
                val params = config.toInferenceParams(overrideModel = targetModel, prefs = prefs)
                geminiRepository.streamChatTurn(
                    historyMessages = history,
                    promptText = prompt,
                    attachments = attachments,
                    params = params,
                    allowFallback = false
                ).collect { event ->
                    when (event) {
                        is StreamEvent.Chunk -> {
                            _compareState.update { current ->
                                if (current == null || current.sessionId != sessionId) return@update current
                                val updatedSlot = (if (isLeft) current.left else current.right).copy(
                                    text = event.accumulatedText,
                                    thoughtsText = event.accumulatedThoughts,
                                    isLoading = true
                                )
                                if (isLeft) current.copy(left = updatedSlot) else current.copy(right = updatedSlot)
                            }
                        }
                        is StreamEvent.Completed -> {
                            viewModelScope.launch {
                                prefsRepository.recordAiUsage(targetModel.modelId, event.telemetry.tokenUsage)
                            }
                            _compareState.update { current ->
                                if (current == null || current.sessionId != sessionId) return@update current
                                val updatedSlot = (if (isLeft) current.left else current.right).copy(
                                    text = event.fullText,
                                    thoughtsText = event.telemetry.thoughtsText,
                                    isLoading = false,
                                    telemetry = event.telemetry
                                )
                                if (isLeft) current.copy(left = updatedSlot) else current.copy(right = updatedSlot)
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val errText = geminiRepository.formatReadableAiError(e)
                _compareState.update { current ->
                    if (current == null || current.sessionId != sessionId) return@update current
                    val updatedSlot = (if (isLeft) current.left else current.right).copy(
                        isLoading = false,
                        error = errText
                    )
                    if (isLeft) current.copy(left = updatedSlot) else current.copy(right = updatedSlot)
                }
            }
        }

        coroutineScope {
            awaitAll(
                async { runSlot(isLeft = true, targetModel = leftModel) },
                async { runSlot(isLeft = false, targetModel = rightModel) }
            )
        }
    }

    fun chooseCompareCandidate(candidate: CompareCandidateState) {
        val cmp = _compareState.value ?: return
        if (candidate.text.isBlank()) return
        stopGeneration()
        viewModelScope.launch {
            val savedResult = cloudRepository.appendMessage(
                userId = currentUserId,
                sessionId = cmp.sessionId,
                role = "model",
                text = candidate.text,
                modelUsed = candidate.model.modelId,
                attachments = emptyList()
            )
            savedResult.onSuccess { msgId ->
                candidate.telemetry?.let { tel ->
                    recordMessageTelemetry(msgId, tel)
                }
                _compareState.value = null
                _snackbarMessage.value = "Ответ ${candidate.model.shortBadge} сохранен в историю"
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось сохранить выбранный ответ"
            }
        }
    }

    fun dismissComparePanel() {
        stopGeneration()
        _compareState.value = null
    }

    fun editAndResendMessage(targetMessage: ChatMessage, newText: String) {
        val sessionId = _activeSessionId.value ?: return
        val clean = newText.trim()
        if (clean.isBlank()) return
        val messages = (activeMessagesState.value as? CloudUiState.Success)?.data ?: return
        val idx = messages.indexOfFirst { it.id == targetMessage.id }
        if (idx < 0) return

        stopGeneration()
        viewModelScope.launch {
            val cachedAttachments = loadCachedAttachmentsForMessage(targetMessage)
            val preservedHistory = messages.subList(0, idx)
            val toDelete = messages.subList(idx, messages.size).filter { it.id.isNotBlank() }
            if (toDelete.isNotEmpty()) {
                coroutineScope {
                    toDelete.map { msg ->
                        async { cloudRepository.deleteMessage(currentUserId, sessionId, msg.id) }
                    }.awaitAll()
                }
            }
            sendPromptInternal(
                historyOverride = preservedHistory,
                promptOverride = clean,
                attachmentsOverride = cachedAttachments,
                bypassDebounce = true
            )
        }
    }

    fun deleteSingleMessage(message: ChatMessage) {
        val sessionId = _activeSessionId.value ?: return
        if (message.id.isBlank()) return
        viewModelScope.launch {
            cloudRepository.deleteMessage(currentUserId, sessionId, message.id)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Не удалось удалить сообщение"
                }
        }
    }

    fun regenerateLastResponse() {
        val sessionId = _activeSessionId.value ?: return
        val messages = (activeMessagesState.value as? CloudUiState.Success)?.data ?: return
        if (messages.isEmpty()) return
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming ||
            activeGenerationJob?.isActive == true
        ) {
            return
        }
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastSendAttemptMs < 550L) {
            return
        }
        lastSendAttemptMs = nowMs

        val lastModelMsg = messages.lastOrNull()?.takeIf { it.role == "model" }
        val priorMessages = if (lastModelMsg != null) messages.dropLast(1) else messages
        val lastUserIndex = priorMessages.indexOfLast { it.role == "user" }
        if (lastUserIndex < 0) return
        val lastUserMsg = priorMessages[lastUserIndex]
        val historyBeforeTurn = priorMessages.subList(0, lastUserIndex)
        val config = _workspaceConfig.value
        val prefs = userPreferences.value

        activeGenerationJob = viewModelScope.launch {
            val initialModelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
                config.imageModel.modelId
            } else {
                config.model.modelId
            }
            _generationState.value = GenerationUiState.Thinking(initialModelId)

            try {
                if (lastModelMsg != null && lastModelMsg.id.isNotBlank()) {
                    cloudRepository.deleteMessage(currentUserId, sessionId, lastModelMsg.id)
                }

                val cachedAttachments = loadCachedAttachmentsForMessage(lastUserMsg)

                if (config.runMode == StudioRunMode.COMPARE) {
                    runCompareTurn(
                        sessionId = sessionId,
                        history = historyBeforeTurn,
                        prompt = lastUserMsg.text,
                        attachments = cachedAttachments,
                        config = config,
                        prefs = prefs
                    )
                    _generationState.value = GenerationUiState.Idle
                    return@launch
                }

                if (config.runMode == StudioRunMode.IMAGE_GEN) {
                    val generated = geminiRepository.generateOrEditImage(
                        promptText = lastUserMsg.text,
                        attachments = cachedAttachments,
                        imageModelOption = config.imageModel,
                        aspectRatio = config.aspectRatio,
                        resolution = config.imageResolution,
                        stylePreset = config.imageStylePreset,
                        negativeHint = config.imageNegativeHint
                    )
                    viewModelScope.launch {
                        prefsRepository.recordAiUsage(generated.modelUsed, generated.tokenUsage)
                    }
                    val fileName = "ai_studio_${System.currentTimeMillis()}.jpg"
                    val (imageMeta, _) = LocalMediaCache.saveGeneratedBitmap(
                        context = appContext,
                        bitmap = generated.bitmap,
                        fileName = fileName
                    )
                    refreshMediaCacheSize()
                    cloudRepository.appendMessage(
                        userId = currentUserId,
                        sessionId = sessionId,
                        role = "model",
                        text = generated.caption,
                        modelUsed = generated.modelUsed,
                        attachments = listOf(imageMeta)
                    ).onSuccess { msgId ->
                        recordMessageTelemetry(
                            msgId,
                            MessageTelemetry(
                                durationMs = generated.durationMs,
                                tokenUsage = generated.tokenUsage
                            )
                        )
                    }
                    _generationState.value = GenerationUiState.Idle
                    return@launch
                }

                var finalReply = ""
                var usedModel = config.model.modelId
                var finalTelemetry = MessageTelemetry()
                val params = config.toInferenceParams(prefs = prefs)

                val flow = if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                    geminiRepository.streamStructuredJsonTurn(
                        promptText = lastUserMsg.text,
                        attachments = cachedAttachments,
                        schemaFields = config.schemaFields,
                        params = params
                    )
                } else {
                    geminiRepository.streamChatTurn(
                        historyMessages = historyBeforeTurn,
                        promptText = lastUserMsg.text,
                        attachments = cachedAttachments,
                        params = params
                    )
                }

                flow.collect { event ->
                    when (event) {
                        is StreamEvent.Chunk -> {
                            _generationState.value = GenerationUiState.Streaming(
                                text = event.accumulatedText,
                                thoughtsText = event.accumulatedThoughts,
                                modelId = event.activeModelId
                            )
                        }
                        is StreamEvent.Completed -> {
                            finalReply = event.fullText
                            usedModel = event.modelUsed
                            finalTelemetry = event.telemetry
                        }
                    }
                }

                viewModelScope.launch {
                    prefsRepository.recordAiUsage(usedModel, finalTelemetry.tokenUsage)
                }

                if (finalReply.isBlank()) {
                    _generationState.value = GenerationUiState.Error("Модель вернула пустой ответ.")
                    return@launch
                }

                cloudRepository.appendMessage(
                    userId = currentUserId,
                    sessionId = sessionId,
                    role = "model",
                    text = finalReply,
                    modelUsed = usedModel,
                    attachments = emptyList()
                ).onSuccess { msgId ->
                    recordMessageTelemetry(msgId, finalTelemetry)
                    if (prefs.autoSpeakReplies) {
                        ttsController.toggleSpeak(msgId, finalReply, speechRate = prefs.ttsSpeed)
                    }
                }
                _generationState.value = GenerationUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Regenerate timed out", e)
                _generationState.value = GenerationUiState.Error(geminiRepository.formatReadableAiError(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regenerate failed", e)
                _generationState.value = GenerationUiState.Error(geminiRepository.formatReadableAiError(e))
            }
        }
    }

    fun forkSessionFromMessage(targetMessage: ChatMessage) {
        val currentMessages = (activeMessagesState.value as? CloudUiState.Success)?.data ?: return
        val idx = currentMessages.indexOfFirst { it.id == targetMessage.id }
        if (idx < 0) return
        val subset = currentMessages.subList(0, idx + 1)
        val config = _workspaceConfig.value
        val activeTitle = (sessionsState.value as? CloudUiState.Success)?.data
            ?.firstOrNull { it.id == _activeSessionId.value }?.title ?: "Чат"
        viewModelScope.launch {
            val newId = cloudRepository.createSession(
                userId = currentUserId,
                title = "Ветка: $activeTitle".take(160),
                model = config.model,
                systemInstruction = config.systemInstruction,
                temperature = config.temperature,
                thinkingLevel = config.thinkingLevel
            ).getOrElse { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось создать ветку"
                return@launch
            }
            for (msg in subset) {
                cloudRepository.appendMessage(
                    userId = currentUserId,
                    sessionId = newId,
                    role = msg.role,
                    text = msg.text,
                    modelUsed = msg.modelUsed,
                    attachments = msg.attachments
                )
            }
            _activeSessionId.value = newId
            _snackbarMessage.value = "Создана ветка чата (${subset.size} сообщ.)"
        }
    }

    fun duplicateSession(session: ChatSession) {
        viewModelScope.launch {
            val messages = cloudRepository.getMessagesOnce(currentUserId, session.id)
                .getOrElse { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Не удалось прочитать сообщения"
                    return@launch
                }
            val model = StudioModelOption.fromModelId(session.modelName)
            val thinking = model.coerceThinkingLevel(StudioThinkingLevel.fromName(session.thinkingLevel))
            val newId = cloudRepository.createSession(
                userId = currentUserId,
                title = "Копия: ${session.title}".take(160),
                model = model,
                systemInstruction = session.systemInstruction,
                temperature = session.temperature,
                thinkingLevel = thinking
            ).getOrElse { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось дублировать чат"
                return@launch
            }
            for (msg in messages) {
                cloudRepository.appendMessage(
                    userId = currentUserId,
                    sessionId = newId,
                    role = msg.role,
                    text = msg.text,
                    modelUsed = msg.modelUsed,
                    attachments = msg.attachments
                )
            }
            _activeSessionId.value = newId
            _workspaceConfig.value = _workspaceConfig.value.copy(
                model = model,
                thinkingLevel = thinking,
                temperature = session.temperature.coerceIn(0.0, 2.0),
                systemInstruction = session.systemInstruction
            )
            _snackbarMessage.value = "Чат дублирован"
        }
    }

    fun togglePinnedSession(sessionId: String) {
        viewModelScope.launch {
            prefsRepository.togglePinnedSession(sessionId)
        }
    }

    fun addFewShotExample(userText: String, modelText: String) {
        val current = userPreferences.value.fewShotExamples
        val next = current + FewShotExample(userText = userText, modelText = modelText)
        viewModelScope.launch {
            prefsRepository.saveFewShotExamples(next)
            _snackbarMessage.value = "Few-Shot пример добавлен"
        }
    }

    fun toggleFewShotExample(exampleId: String) {
        val next = userPreferences.value.fewShotExamples.map { ex ->
            if (ex.id == exampleId) ex.copy(enabled = !ex.enabled) else ex
        }
        viewModelScope.launch { prefsRepository.saveFewShotExamples(next) }
    }

    fun deleteFewShotExample(exampleId: String) {
        val next = userPreferences.value.fewShotExamples.filterNot { it.id == exampleId }
        viewModelScope.launch { prefsRepository.saveFewShotExamples(next) }
    }

    fun addCustomFunction(
        name: String,
        description: String,
        paramName: String,
        mockResponseJson: String
    ) {
        val cleanName = name.trim().replace(Regex("[^a-zA-Z0-9_]"), "_").take(48)
        if (cleanName.isBlank()) return
        val current = userPreferences.value.customFunctions
        val next = current + CustomFunctionDef(
            name = cleanName,
            description = description,
            paramName = paramName,
            mockResponseJson = mockResponseJson
        )
        viewModelScope.launch {
            prefsRepository.saveCustomFunctions(next)
            _workspaceConfig.value = _workspaceConfig.value.copy(enableFunctionCalling = true)
            _snackbarMessage.value = "Функция $cleanName() добавлена и включена"
        }
    }

    fun toggleCustomFunction(functionId: String) {
        val next = userPreferences.value.customFunctions.map { fn ->
            if (fn.id == functionId) fn.copy(enabled = !fn.enabled) else fn
        }
        viewModelScope.launch { prefsRepository.saveCustomFunctions(next) }
    }

    fun deleteCustomFunction(functionId: String) {
        val next = userPreferences.value.customFunctions.filterNot { it.id == functionId }
        viewModelScope.launch { prefsRepository.saveCustomFunctions(next) }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { prefsRepository.setTtsSpeed(speed) }
    }

    fun setAutoSpeakReplies(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAutoSpeakReplies(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setHapticsEnabled(enabled) }
    }

    fun setCompactDensity(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setCompactDensity(enabled) }
    }

    fun setDynamicColorsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDynamicColorsEnabled(enabled) }
    }

    fun setAmbientBlurEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setAmbientBlurEnabled(enabled) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepository.setAppLanguage(language) }
    }

    fun cycleDictationLanguage() {
        val next = userPreferences.value.dictationLanguage.next()
        viewModelScope.launch {
            prefsRepository.setDictationLanguage(next)
            _snackbarMessage.value = "Язык диктовки: ${next.displayLabel}"
        }
    }

    fun syncCurrentGoogleAccount(user: FirebaseUser?) {
        if (user == null) return
        viewModelScope.launch {
            prefsRepository.upsertSavedAccount(
                SavedGoogleAccount(
                    uid = user.uid,
                    email = user.email.orEmpty(),
                    displayName = user.displayName.orEmpty(),
                    photoUrl = user.photoUrl?.toString(),
                    lastActiveEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun removeSavedAccount(uid: String) {
        viewModelScope.launch { prefsRepository.removeSavedAccount(uid) }
    }

    fun bookmarkMessage(message: ChatMessage) {
        val raw = message.text.trim()
        if (raw.isEmpty()) return
        val firstLine = raw.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
            .replace(Regex("^[#>*\\s`]+"), "")
            .take(56)
            .ifBlank { "Сохраненный ответ" }
        viewModelScope.launch {
            prefsRepository.addBookmarkedReply(
                BookmarkedReply(
                    title = firstLine,
                    fullText = raw,
                    modelId = message.modelUsed.ifBlank { _workspaceConfig.value.model.modelId }
                )
            )
            _snackbarMessage.value = "Ответ сохранен в Закладки"
        }
    }

    fun deleteBookmarkedReply(replyId: String) {
        viewModelScope.launch { prefsRepository.deleteBookmarkedReply(replyId) }
    }

    fun resetTodayUsageStats() {
        viewModelScope.launch {
            prefsRepository.resetTodayUsageStats()
            _snackbarMessage.value = "Дневной счетчик лимитов сброшен"
        }
    }

    fun refreshMediaCacheSize() {
        viewModelScope.launch {
            _mediaCacheSizeBytes.value = LocalMediaCache.getCacheSizeBytes(appContext)
        }
    }

    fun clearMediaCache() {
        viewModelScope.launch {
            LocalMediaCache.clearAllCaches(appContext)
            refreshMediaCacheSize()
            _snackbarMessage.value = "Локальный кеш медиа очищен"
        }
    }

    fun buildSessionMarkdownExport(): String {
        val config = _workspaceConfig.value
        val messages = (activeMessagesState.value as? CloudUiState.Success)?.data.orEmpty()
        return formatSessionMarkdownExport(
            modelDisplayName = config.model.displayName,
            modelId = config.model.modelId,
            temperature = config.temperature,
            topP = config.topP,
            maxOutputTokens = config.maxOutputTokens,
            systemInstruction = config.systemInstruction,
            messages = messages
        )
    }

    suspend fun buildSessionMarkdownExportFor(session: ChatSession): String? {
        val messages = if (session.id == _activeSessionId.value) {
            (activeMessagesState.value as? CloudUiState.Success)?.data
        } else {
            null
        } ?: cloudRepository.getMessagesOnce(currentUserId, session.id)
            .getOrElse { err ->
                Log.w(TAG, "Failed to load session ${session.id} for export", err)
                return null
            }
        val model = StudioModelOption.fromModelId(session.modelName)
        val isCurrent = session.id == _activeSessionId.value
        return formatSessionMarkdownExport(
            modelDisplayName = model.displayName,
            modelId = model.modelId,
            temperature = session.temperature,
            topP = if (isCurrent) _workspaceConfig.value.topP else null,
            maxOutputTokens = if (isCurrent) _workspaceConfig.value.maxOutputTokens else null,
            systemInstruction = session.systemInstruction,
            messages = messages
        )
    }

    private fun formatSessionMarkdownExport(
        modelDisplayName: String,
        modelId: String,
        temperature: Double,
        topP: Double?,
        maxOutputTokens: Int?,
        systemInstruction: String,
        messages: List<ChatMessage>
    ): String = buildString {
        appendLine("# AI Studio Session Export")
        appendLine("- **Model:** $modelDisplayName (`$modelId`)")
        val paramsLine = buildList {
            add("**Temperature:** $temperature")
            if (topP != null) add("**Top-P:** $topP")
            if (maxOutputTokens != null) add("**Max Tokens:** $maxOutputTokens")
        }.joinToString(" | ")
        appendLine("- $paramsLine")
        if (systemInstruction.isNotBlank()) {
            appendLine()
            appendLine("## System Instruction")
            appendLine(systemInstruction.trim())
        }
        appendLine()
        appendLine("## Conversation")
        for (msg in messages) {
            val speaker = if (msg.role == "model") "Gemini (${msg.modelUsed.ifBlank { modelId }})" else "User"
            appendLine()
            appendLine("### $speaker")
            if (msg.attachments.isNotEmpty()) {
                appendLine("_Attachments: ${msg.attachments.joinToString(", ") { it.name }}_")
            }
            appendLine(msg.text)
        }
    }.trim()

    private suspend fun loadCachedAttachmentsForMessage(message: ChatMessage): List<PendingAttachment> =
        withContext(Dispatchers.IO) {
            message.attachments.mapNotNull { meta ->
                val kind = AttachmentKind.fromName(meta.kind)
                val file = if (kind == AttachmentKind.IMAGE) {
                    LocalMediaCache.resolveCachedImageFile(appContext, meta)
                } else {
                    LocalMediaCache.resolveCachedBinaryFile(appContext, meta)
                }
                if (file != null) {
                    val bytes = runCatching { file.readBytes() }.getOrNull()
                    if (bytes != null && bytes.isNotEmpty()) {
                        return@mapNotNull PendingAttachment(
                            id = UUID.randomUUID().toString(),
                            kind = kind,
                            name = meta.name,
                            mimeType = meta.mimeType,
                            bytes = bytes,
                            sizeBytes = bytes.size.toLong()
                        )
                    }
                }
                null
            }
        }

    private fun buildAutoTitle(prompt: String, attachments: List<PendingAttachment>): String {
        val base = if (prompt.isNotBlank()) {
            prompt.lineSequence().firstOrNull().orEmpty().trim()
        } else {
            attachments.firstOrNull()?.name ?: "Новый чат"
        }
        return if (base.length <= 44) base else base.take(41).trimEnd() + "…"
    }

    override fun onCleared() {
        super.onCleared()
        persistSettingsJob?.cancel()
        lastRetryableAttachments = emptyList()
        speechDictationController.stopAndDestroy()
        ttsController.shutdown()
    }
}
