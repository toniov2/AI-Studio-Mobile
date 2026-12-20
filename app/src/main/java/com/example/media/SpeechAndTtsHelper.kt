package com.example.media

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechDictationController(private val context: Context) {
    private var speechRecognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        languageTag: String? = null,
        onPartialResult: (String) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit,
        onEnded: () -> Unit
    ): Boolean {
        if (!isAvailable()) {
            onError("Голосовая диктовка недоступна на этом устройстве.")
            return false
        }

        stopAndDestroy()
        return try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Ошибка записи аудио"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Нет доступа к микрофону"
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Нет сети для распознавания речи"
                        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> null
                        else -> "Не удалось распознать речь"
                    }
                    if (msg != null) onError(msg)
                    onEnded()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty()) {
                        onFinalResult(text)
                    }
                    onEnded()
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    if (text.isNotEmpty()) {
                        onPartialResult(text)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val resolvedLang = languageTag?.takeIf { it.isNotBlank() } ?: Locale.getDefault().toLanguageTag()
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, resolvedLang)
            }
            recognizer.startListening(intent)
            true
        } catch (t: Throwable) {
            stopAndDestroy()
            onError("Не удалось запустить диктовку: ${t.localizedMessage ?: "ошибка сервиса"}")
            false
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
    }

    fun stopAndDestroy() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
        }
    }
}

class StudioTtsController(private val context: Context) {
    private data class PendingSpeak(
        val messageId: String,
        val rawText: String,
        val speechRate: Float,
        val preferredLanguageTag: String?,
        val codeBlockOmittedPhrase: String
    )

    private val _speakingMessageId = MutableStateFlow<String?>(null)
    val speakingMessageId: StateFlow<String?> = _speakingMessageId.asStateFlow()

    private var isReady = false
    private var isInitializing = false
    private var tts: TextToSpeech? = null
    private var pendingSpeak: PendingSpeak? = null

    private fun ensureInitialized() {
        if (tts != null || isInitializing) return
        isInitializing = true
        tts = try {
            TextToSpeech(context.applicationContext) { status ->
                isInitializing = false
                isReady = (status == TextToSpeech.SUCCESS)
                if (isReady) {
                    try {
                        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) = Unit
                            override fun onDone(utteranceId: String?) {
                                if (_speakingMessageId.value == utteranceId) {
                                    _speakingMessageId.value = null
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                if (_speakingMessageId.value == utteranceId) {
                                    _speakingMessageId.value = null
                                }
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                if (_speakingMessageId.value == utteranceId) {
                                    _speakingMessageId.value = null
                                }
                            }
                        })
                    } catch (_: Throwable) {
                    }
                    val queued = pendingSpeak
                    pendingSpeak = null
                    if (queued != null) {
                        speakInternal(queued)
                    }
                } else {
                    pendingSpeak = null
                    _speakingMessageId.value = null
                }
            }
        } catch (_: Throwable) {
            isInitializing = false
            isReady = false
            pendingSpeak = null
            null
        }
    }

    fun toggleSpeak(
        messageId: String,
        rawText: String,
        speechRate: Float = 1.0f,
        preferredLanguageTag: String? = null,
        codeBlockOmittedPhrase: String = " Блок кода опущен. "
    ): Result<Unit> {
        if (_speakingMessageId.value == messageId) {
            stop()
            return Result.success(Unit)
        }

        val request = PendingSpeak(
            messageId = messageId,
            rawText = rawText,
            speechRate = speechRate,
            preferredLanguageTag = preferredLanguageTag,
            codeBlockOmittedPhrase = codeBlockOmittedPhrase
        )

        if (!isReady) {
            val cleanPreview = cleanMarkdownForSpeech(rawText, codeBlockOmittedPhrase)
            if (cleanPreview.isBlank()) {
                return Result.failure(IllegalStateException("No text to speak."))
            }
            pendingSpeak = request
            _speakingMessageId.value = messageId
            ensureInitialized()
            return if (tts != null) {
                Result.success(Unit)
            } else {
                pendingSpeak = null
                _speakingMessageId.value = null
                Result.failure(IllegalStateException("TTS is not initialized."))
            }
        }

        return speakInternal(request)
    }

    private fun speakInternal(request: PendingSpeak): Result<Unit> {
        val engine = tts ?: return Result.failure(IllegalStateException("TTS is not initialized."))
        val cleanText = cleanMarkdownForSpeech(request.rawText, request.codeBlockOmittedPhrase)
        if (cleanText.isBlank()) {
            _speakingMessageId.value = null
            return Result.failure(IllegalStateException("No text to speak."))
        }

        val hasCyrillic = cleanText.any { it in '\u0400'..'\u04FF' }
        val preferredLanguageTag = request.preferredLanguageTag
        val targetLocale = when {
            !preferredLanguageTag.isNullOrBlank() && (hasCyrillic == (preferredLanguageTag.startsWith("ru") || preferredLanguageTag.startsWith("uk"))) ->
                Locale.forLanguageTag(preferredLanguageTag)
            hasCyrillic -> Locale.forLanguageTag("ru-RU")
            !preferredLanguageTag.isNullOrBlank() -> Locale.forLanguageTag(preferredLanguageTag)
            else -> Locale.US
        }
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.getDefault()
        }

        engine.setSpeechRate(request.speechRate.coerceIn(0.75f, 1.6f))
        _speakingMessageId.value = request.messageId
        engine.speak(cleanText.take(3800), TextToSpeech.QUEUE_FLUSH, null, request.messageId)
        return Result.success(Unit)
    }

    fun stop() {
        pendingSpeak = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        } finally {
            _speakingMessageId.value = null
        }
    }

    fun shutdown() {
        pendingSpeak = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
            isReady = false
            isInitializing = false
            _speakingMessageId.value = null
        }
    }

    companion object {
        private val CODE_FENCE_REGEX = Regex("```[\\s\\S]*?```")
        private val INLINE_CODE_REGEX = Regex("`([^`]*)`")
        private val MARKDOWN_IMAGE_REGEX = Regex("!\\[([^\\]]*)\\]\\([^)]+\\)")
        private val MARKDOWN_LINK_REGEX = Regex("\\[([^\\]]+)\\]\\((https?://[^)\\s]+)\\)")
        private val BARE_URL_REGEX = Regex("https?://\\S+")
        private val HEADING_REGEX = Regex("^#{1,6}\\s*", RegexOption.MULTILINE)
        private val DIVIDER_REGEX = Regex("^\\s*(?:---|\\*\\*\\*|___)\\s*$", RegexOption.MULTILINE)
        private val LIST_PREFIX_REGEX = Regex("^\\s*(?:[-*>+]|\\d+\\.)\\s+", RegexOption.MULTILINE)
        private val EMPHASIS_REGEX = Regex("(\\*\\*\\*|\\*\\*|__|~~|\\*)")

        internal fun cleanMarkdownForSpeech(
            raw: String,
            codeBlockOmittedPhrase: String = " Блок кода опущен. "
        ): String {
            return raw
                .replace(CODE_FENCE_REGEX, codeBlockOmittedPhrase)
                .replace(INLINE_CODE_REGEX, "$1")
                .replace(MARKDOWN_IMAGE_REGEX, "$1")
                .replace(MARKDOWN_LINK_REGEX, "$1")
                .replace(BARE_URL_REGEX, "")
                .replace(DIVIDER_REGEX, " ")
                .replace(HEADING_REGEX, "")
                .replace(LIST_PREFIX_REGEX, "")
                .replace(EMPHASIS_REGEX, "")
                .replace("|", ", ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
