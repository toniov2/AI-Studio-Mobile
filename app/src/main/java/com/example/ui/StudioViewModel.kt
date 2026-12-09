package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GeminiStudioRepository
import com.example.data.StreamEvent
import com.example.data.StudioCloudRepository
import com.example.media.AttachmentLoader
import com.example.media.AudioRecorderController
import com.example.media.LocalMediaCache
import com.example.media.SpeechDictationController
import com.example.media.StudioTtsController
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.DEFAULT_JSON_SCHEMA_TEMPLATES
import com.example.model.JsonSchemaField
import com.example.model.JsonSchemaTemplate
import com.example.model.PendingAttachment
import com.example.model.PromptPreset
import com.example.model.StarterPromptCard
import com.example.model.StudioAspectRatio
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioThinkingLevel
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

private const val TAG = "StudioViewModel"

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Thinking(val modelId: String) : GenerationUiState
    data class Streaming(val text: String, val modelId: String) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

data class StudioWorkspaceConfig(
    val model: StudioModelOption = StudioModelOption.GEMINI_4_HYDROGEN,
    val thinkingLevel: StudioThinkingLevel = StudioThinkingLevel.LOW,
    val temperature: Double = 1.0,
    val systemInstruction: String = "",
    val runMode: StudioRunMode = StudioRunMode.CHAT,
    val aspectRatio: StudioAspectRatio = StudioAspectRatio.SQUARE_1_1,
    val schemaFields: List<JsonSchemaField> = DEFAULT_JSON_SCHEMA_TEMPLATES.first().fields
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
    private val appContext: Context,
    private val cloudRepository: StudioCloudRepository,
    private val geminiRepository: GeminiStudioRepository,
    val currentUserId: String
) : ViewModel() {

    private val speechDictationController = SpeechDictationController(appContext.applicationContext)
    private val ttsController = StudioTtsController(appContext.applicationContext)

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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _isDictatingSpeech = MutableStateFlow(false)
    val isDictatingSpeech: StateFlow<Boolean> = _isDictatingSpeech.asStateFlow()

    val speakingMessageId: StateFlow<String?> = ttsController.speakingMessageId

    private val _messageDurationsMs = MutableStateFlow<Map<String, Long>>(emptyMap())
    val messageDurationsMs: StateFlow<Map<String, Long>> = _messageDurationsMs.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var recordingTimerJob: Job? = null
    private var audioRecorderController: AudioRecorderController? = null

    val sessionsState: StateFlow<CloudUiState<List<ChatSession>>> =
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
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Loading
            )

    val presetsState: StateFlow<CloudUiState<List<PromptPreset>>> =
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
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudUiState.Loading
            )

    val activeMessagesState: StateFlow<CloudUiState<List<ChatMessage>>> =
        _activeSessionId.flatMapLatest { sessionId ->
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

    fun updatePromptInput(text: String) {
        _promptInput.value = text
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
        _pendingAttachments.value = emptyList()
        _generationState.value = GenerationUiState.Idle
        _workspaceConfig.value = StudioWorkspaceConfig()
    }

    fun selectSession(session: ChatSession) {
        if (_activeSessionId.value == session.id) return
        stopGeneration()
        stopVoiceDictation()
        ttsController.stop()
        _activeSessionId.value = session.id
        val model = StudioModelOption.fromModelId(session.modelName)
        val thinking = model.coerceThinkingLevel(StudioThinkingLevel.fromName(session.thinkingLevel))
        _workspaceConfig.value = _workspaceConfig.value.copy(
            model = model,
            thinkingLevel = thinking,
            temperature = session.temperature.coerceIn(0.0, 2.0),
            systemInstruction = session.systemInstruction
        )
        _generationState.value = GenerationUiState.Idle
    }

    fun updateRunMode(mode: StudioRunMode) {
        _workspaceConfig.value = _workspaceConfig.value.copy(runMode = mode)
    }

    fun updateAspectRatio(ratio: StudioAspectRatio) {
        _workspaceConfig.value = _workspaceConfig.value.copy(aspectRatio = ratio)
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

    fun removeSchemaField(fieldId: String) {
        val current = _workspaceConfig.value.schemaFields
        if (current.size <= 1) return
        _workspaceConfig.value = _workspaceConfig.value.copy(
            schemaFields = current.filterNot { it.id == fieldId }
        )
    }

    fun updateModel(model: StudioModelOption) {
        val current = _workspaceConfig.value
        val updated = current.copy(
            model = model,
            thinkingLevel = model.coerceThinkingLevel(current.thinkingLevel)
        )
        _workspaceConfig.value = updated
        persistActiveSessionSettings(updated)
    }

    fun updateThinkingLevel(level: StudioThinkingLevel) {
        val current = _workspaceConfig.value
        val coerced = current.model.coerceThinkingLevel(level)
        val updated = current.copy(thinkingLevel = coerced)
        _workspaceConfig.value = updated
        persistActiveSessionSettings(updated)
    }

    fun updateTemperature(temperature: Double) {
        val updated = _workspaceConfig.value.copy(temperature = temperature.coerceIn(0.0, 2.0))
        _workspaceConfig.value = updated
        persistActiveSessionSettings(updated)
    }

    fun updateSystemInstruction(instruction: String) {
        val updated = _workspaceConfig.value.copy(systemInstruction = instruction.take(8000))
        _workspaceConfig.value = updated
        persistActiveSessionSettings(updated)
    }

    private fun persistActiveSessionSettings(config: StudioWorkspaceConfig) {
        val sessionId = _activeSessionId.value ?: return
        viewModelScope.launch {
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
            runMode = card.recommendedMode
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
                    }
                    _pendingAttachments.value = _pendingAttachments.value + attachment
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
            _snackbarMessage.value = "Фото добавлено для правки в Nano Banana 2.1"
        }
    }

    fun removeAttachment(attachmentId: String) {
        _pendingAttachments.value = _pendingAttachments.value.filterNot { it.id == attachmentId }
    }

    fun startVoiceRecording(context: Context) {
        if (_isRecordingAudio.value) return
        stopVoiceDictation()
        val controller = audioRecorderController ?: AudioRecorderController(context.applicationContext).also {
            audioRecorderController = it
        }
        controller.startRecording()
            .onSuccess {
                _isRecordingAudio.value = true
                _recordingSeconds.value = 0
                recordingTimerJob?.cancel()
                recordingTimerJob = viewModelScope.launch {
                    while (_isRecordingAudio.value) {
                        delay(1000L)
                        _recordingSeconds.value += 1
                    }
                }
            }
            .onFailure { err ->
                _isRecordingAudio.value = false
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось начать запись звука"
            }
    }

    fun stopAndAttachVoiceRecording() {
        if (!_isRecordingAudio.value) return
        recordingTimerJob?.cancel()
        _isRecordingAudio.value = false
        _recordingSeconds.value = 0
        audioRecorderController?.stopAndBuildAttachment()
            ?.onSuccess { attachment ->
                if (_pendingAttachments.value.size < 10) {
                    _pendingAttachments.value = _pendingAttachments.value + attachment
                } else {
                    _snackbarMessage.value = "Достигнут лимит в 10 вложений"
                }
            }
            ?.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Не удалось сохранить запись"
            }
    }

    fun cancelVoiceRecording() {
        recordingTimerJob?.cancel()
        _isRecordingAudio.value = false
        _recordingSeconds.value = 0
        audioRecorderController?.stopAndCleanup()
    }

    fun toggleVoiceDictation() {
        if (_isDictatingSpeech.value) {
            speechDictationController.stopListening()
            _isDictatingSpeech.value = false
            return
        }
        val basePrompt = _promptInput.value.trimEnd()
        val started = speechDictationController.startListening(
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
        ttsController.toggleSpeak(messageId, text).onFailure { err ->
            _snackbarMessage.value = err.localizedMessage ?: "Не удалось озвучить ответ"
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming
        ) {
            _generationState.value = GenerationUiState.Idle
        }
    }

    fun sendPrompt() {
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming
        ) {
            return
        }

        stopVoiceDictation()

        val prompt = _promptInput.value.trim()
        val attachments = _pendingAttachments.value
        if (prompt.isEmpty() && attachments.isEmpty()) return

        val config = _workspaceConfig.value
        val currentHistory = (activeMessagesState.value as? CloudUiState.Success)?.data ?: emptyList()

        // Clear composer immediately for responsive studio feel
        _promptInput.value = ""
        _pendingAttachments.value = emptyList()

        activeGenerationJob = viewModelScope.launch {
            val initialModelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
                StudioModelOption.IMAGE_MODEL_ID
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
                    val newId = createdResult.getOrElse { err ->
                        throw err
                    }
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
                    StudioRunMode.IMAGE_GEN -> {
                        val generated = geminiRepository.generateOrEditImage(
                            promptText = prompt,
                            attachments = attachments,
                            aspectRatio = config.aspectRatio
                        )
                        val fileName = "ai_studio_${System.currentTimeMillis()}.jpg"
                        val (imageMeta, _) = LocalMediaCache.saveGeneratedBitmap(
                            context = appContext,
                            bitmap = generated.bitmap,
                            fileName = fileName
                        )
                        val savedResult = cloudRepository.appendMessage(
                            userId = currentUserId,
                            sessionId = sessionId,
                            role = "model",
                            text = generated.caption,
                            modelUsed = generated.modelUsed,
                            attachments = listOf(imageMeta)
                        )
                        savedResult.onSuccess { msgId ->
                            _messageDurationsMs.value = _messageDurationsMs.value + (msgId to generated.durationMs)
                        }.onFailure { err ->
                            _snackbarMessage.value = "Изображение создано, но не сохранено в облако: ${err.localizedMessage}"
                        }
                    }

                    StudioRunMode.STRUCTURED_JSON, StudioRunMode.CHAT -> {
                        var finalReply = ""
                        var usedModel = config.model.modelId
                        var durationMs = 0L

                        val flow = if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                            geminiRepository.streamStructuredJsonTurn(
                                promptText = prompt,
                                attachments = attachments,
                                schemaFields = config.schemaFields,
                                selectedModel = config.model,
                                thinkingLevel = config.thinkingLevel,
                                temperature = config.temperature,
                                systemInstruction = config.systemInstruction
                            )
                        } else {
                            geminiRepository.streamChatTurn(
                                historyMessages = currentHistory,
                                promptText = prompt,
                                attachments = attachments,
                                selectedModel = config.model,
                                thinkingLevel = config.thinkingLevel,
                                temperature = config.temperature,
                                systemInstruction = config.systemInstruction
                            )
                        }

                        flow.collect { event ->
                            when (event) {
                                is StreamEvent.Chunk -> {
                                    _generationState.value = GenerationUiState.Streaming(
                                        text = event.accumulatedText,
                                        modelId = event.activeModelId
                                    )
                                }
                                is StreamEvent.Completed -> {
                                    finalReply = event.fullText
                                    usedModel = event.modelUsed
                                    durationMs = event.durationMs
                                }
                            }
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
                            if (durationMs > 0L) {
                                _messageDurationsMs.value = _messageDurationsMs.value + (msgId to durationMs)
                            }
                        }.onFailure { err ->
                            _snackbarMessage.value = "Ответ получен, но не сохранен в облако: ${err.localizedMessage}"
                        }
                    }
                }

                _generationState.value = GenerationUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini request timed out", e)
                _generationState.value = GenerationUiState.Error(
                    "Превышено время ожидания ответа Gemini. Попробуйте еще раз."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini request failed", e)
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "Ошибка генерации ответа Gemini."
                )
            }
        }
    }

    fun regenerateLastResponse() {
        val sessionId = _activeSessionId.value ?: return
        val messages = (activeMessagesState.value as? CloudUiState.Success)?.data ?: return
        if (messages.isEmpty()) return
        if (_generationState.value is GenerationUiState.Thinking ||
            _generationState.value is GenerationUiState.Streaming
        ) {
            return
        }

        val lastModelMsg = messages.lastOrNull()?.takeIf { it.role == "model" }
        val priorMessages = if (lastModelMsg != null) messages.dropLast(1) else messages
        val lastUserMsg = priorMessages.lastOrNull { it.role == "user" } ?: return
        val historyBeforeTurn = priorMessages.dropLast(1)
        val config = _workspaceConfig.value

        activeGenerationJob = viewModelScope.launch {
            val initialModelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
                StudioModelOption.IMAGE_MODEL_ID
            } else {
                config.model.modelId
            }
            _generationState.value = GenerationUiState.Thinking(initialModelId)

            try {
                if (lastModelMsg != null && lastModelMsg.id.isNotBlank()) {
                    cloudRepository.deleteMessage(currentUserId, sessionId, lastModelMsg.id)
                }

                if (config.runMode == StudioRunMode.IMAGE_GEN) {
                    val generated = geminiRepository.generateOrEditImage(
                        promptText = lastUserMsg.text,
                        attachments = emptyList(),
                        aspectRatio = config.aspectRatio
                    )
                    val fileName = "ai_studio_${System.currentTimeMillis()}.jpg"
                    val (imageMeta, _) = LocalMediaCache.saveGeneratedBitmap(
                        context = appContext,
                        bitmap = generated.bitmap,
                        fileName = fileName
                    )
                    cloudRepository.appendMessage(
                        userId = currentUserId,
                        sessionId = sessionId,
                        role = "model",
                        text = generated.caption,
                        modelUsed = generated.modelUsed,
                        attachments = listOf(imageMeta)
                    ).onSuccess { msgId ->
                        _messageDurationsMs.value = _messageDurationsMs.value + (msgId to generated.durationMs)
                    }
                    _generationState.value = GenerationUiState.Idle
                    return@launch
                }

                var finalReply = ""
                var usedModel = config.model.modelId
                var durationMs = 0L

                val flow = if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                    geminiRepository.streamStructuredJsonTurn(
                        promptText = lastUserMsg.text,
                        attachments = emptyList(),
                        schemaFields = config.schemaFields,
                        selectedModel = config.model,
                        thinkingLevel = config.thinkingLevel,
                        temperature = config.temperature,
                        systemInstruction = config.systemInstruction
                    )
                } else {
                    geminiRepository.streamChatTurn(
                        historyMessages = historyBeforeTurn,
                        promptText = lastUserMsg.text,
                        attachments = emptyList(),
                        selectedModel = config.model,
                        thinkingLevel = config.thinkingLevel,
                        temperature = config.temperature,
                        systemInstruction = config.systemInstruction
                    )
                }

                flow.collect { event ->
                    when (event) {
                        is StreamEvent.Chunk -> {
                            _generationState.value = GenerationUiState.Streaming(
                                text = event.accumulatedText,
                                modelId = event.activeModelId
                            )
                        }
                        is StreamEvent.Completed -> {
                            finalReply = event.fullText
                            usedModel = event.modelUsed
                            durationMs = event.durationMs
                        }
                    }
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
                    if (durationMs > 0L) {
                        _messageDurationsMs.value = _messageDurationsMs.value + (msgId to durationMs)
                    }
                }
                _generationState.value = GenerationUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Regenerate timed out", e)
                _generationState.value = GenerationUiState.Error("Превышено время ожидания ответа.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regenerate failed", e)
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "Не удалось повторить генерацию."
                )
            }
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
        recordingTimerJob?.cancel()
        audioRecorderController?.stopAndCleanup()
        speechDictationController.stopAndDestroy()
        ttsController.shutdown()
    }
}
