package com.example

import com.example.data.CodeLanguage
import com.example.data.CodeSnippetGenerator
import com.example.data.GeminiStudioRepository
import com.example.data.MathExpressionEvaluator
import com.example.data.StudioCloudRepository
import com.example.data.StudioUserPreferences
import com.example.data.ThemePreferencesRepository
import com.example.media.LocalMediaCache
import com.example.media.StudioTtsController
import com.example.model.AppLanguage
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.DEFAULT_STARTER_CARDS
import com.example.model.DictationLanguage
import com.example.model.FewShotExample
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.PromptVariableUtils
import com.example.model.SparkModelQuotaSpec
import com.example.model.StudioAspectRatio
import com.example.model.StudioUsageStats
import com.example.model.TokenUsageSummary
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.security.isValidAppCheckJwt
import com.example.ui.MarkdownBlock
import com.example.ui.PreviewArtifactExtractor
import com.example.ui.StudioWorkspaceConfig
import com.example.ui.i18n.resolveEffectiveLanguage
import com.example.ui.i18n.studioStringsFor
import com.example.ui.parseMarkdownBlocks
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.computeNeighborWaveTargets
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioLogicUnitTest {

    @Test
    fun `thinking level coercion forbids MINIMAL on non-supporting models`() {
        assertEquals(
            StudioThinkingLevel.LOW,
            StudioModelOption.GEMINI_4_HYDROGEN.coerceThinkingLevel(StudioThinkingLevel.MINIMAL)
        )
        assertEquals(
            StudioThinkingLevel.LOW,
            StudioModelOption.GEMINI_3_8_FLASH.coerceThinkingLevel(StudioThinkingLevel.MINIMAL)
        )
        assertEquals(
            StudioThinkingLevel.MINIMAL,
            StudioModelOption.GEMINI_3_5_FLASH_LITE.coerceThinkingLevel(StudioThinkingLevel.MINIMAL)
        )
    }

    @Test
    fun `model lookup resolves chat and image models with fallback`() {
        assertFalse(StudioModelOption.entries.any { it.modelId == "gemini-4-argon" })
        assertEquals(
            StudioModelOption.GEMINI_4_HYDROGEN,
            StudioModelOption.fromModelId("gemini-4-argon")
        )
        assertEquals(
            StudioModelOption.GEMINI_4_HYDROGEN,
            StudioModelOption.fromModelId("unknown-model")
        )
        assertEquals(
            "Nano Banana Pro",
            StudioModelOption.shortLabelForAny(StudioImageModelOption.NANO_BANANA_PRO.modelId)
        )
        assertEquals(
            StudioImageModelOption.NANO_BANANA_LITE,
            StudioImageModelOption.fromModelId("gemini-3.1-flash-lite-image")
        )
    }

    @Test
    fun `workspace stop sequences parse trims blanks and limits to 5`() {
        val config = StudioWorkspaceConfig(
            stopSequencesInput = " END , , ### , STOP_1 , STOP_2 , STOP_3 , EXTRA "
        )
        val parsed = config.parsedStopSequences()
        assertEquals(listOf("END", "###", "STOP_1", "STOP_2", "STOP_3"), parsed)
    }

    @Test
    fun `inference params coerce thinking and map safety preset`() {
        val config = StudioWorkspaceConfig(
            model = StudioModelOption.GEMINI_3_8_FLASH,
            thinkingLevel = StudioThinkingLevel.MINIMAL,
            includeThoughts = true,
            temperature = 0.7,
            topP = 0.9,
            maxOutputTokens = 2048,
            enableGoogleSearch = true,
            enableUrlContext = true,
            enableCodeExecution = true,
            enableFunctionCalling = true,
            safetyPreset = StudioSafetyPreset.RELAXED
        )
        val params = config.toInferenceParams()
        assertEquals(StudioThinkingLevel.LOW, params.thinkingLevel)
        assertTrue(params.includeThoughts)
        assertTrue(params.enableGoogleSearch)
        assertTrue(params.enableUrlContext)
        assertTrue(params.enableCodeExecution)
        assertTrue(params.enableFunctionCalling)
        assertEquals(4, params.safetyPreset.toSafetySettings().size)
    }

    @Test
    fun `code export generates valid snippets across kotlin python js and curl`() {
        val prefs = StudioUserPreferences(
            fewShotExamples = listOf(
                FewShotExample(userText = "Ping", modelText = "Pong", enabled = true),
                FewShotExample(userText = "Disabled", modelText = "Skip", enabled = false)
            )
        )
        val chatConfig = StudioWorkspaceConfig(
            model = StudioModelOption.GEMINI_4_HYDROGEN,
            thinkingLevel = StudioThinkingLevel.HIGH,
            includeThoughts = true,
            temperature = 0.8,
            topP = 0.92,
            maxOutputTokens = 4096,
            stopSequencesInput = "DONE",
            systemInstruction = "Be helpful",
            runMode = StudioRunMode.CHAT,
            enableGoogleSearch = true,
            enableUrlContext = true,
            enableCodeExecution = true,
            enableFunctionCalling = true,
            safetyPreset = StudioSafetyPreset.RELAXED
        ).toCodeExportConfig(prefs)

        val kotlinCode = CodeSnippetGenerator.generate(CodeLanguage.KOTLIN, chatConfig, "Hello")
        assertTrue(kotlinCode.contains("Tool.googleSearch()"))
        assertTrue(kotlinCode.contains("Tool.urlContext()"))
        assertTrue(kotlinCode.contains("Tool.codeExecution()"))
        assertTrue(kotlinCode.contains("Tool.functionDeclarations"))
        assertTrue(kotlinCode.contains("Ping"))
        assertFalse(kotlinCode.contains("Disabled"))
        assertTrue(kotlinCode.contains("includeThoughts = true"))
        assertTrue(kotlinCode.contains("stopSequences = listOf(\"DONE\")"))

        val pythonCode = CodeSnippetGenerator.generate(CodeLanguage.PYTHON, chatConfig, "Hello")
        assertTrue(pythonCode.contains("google_search"))
        assertTrue(pythonCode.contains("code_execution"))
        assertTrue(pythonCode.contains("function_declarations"))
        assertTrue(pythonCode.contains("include_thoughts=True"))

        val jsCode = CodeSnippetGenerator.generate(CodeLanguage.JAVASCRIPT, chatConfig, "Hello")
        assertTrue(jsCode.contains("@google/genai"))
        assertTrue(jsCode.contains("googleSearch"))

        val curlCode = CodeSnippetGenerator.generate(CodeLanguage.CURL, chatConfig, "Hello")
        assertTrue(curlCode.contains("generativelanguage.googleapis.com"))
        assertTrue(curlCode.contains("google_search"))
    }

    @Test
    fun `code export handles structured json and 4k image generation modes with style`() {
        val jsonConfig = StudioWorkspaceConfig(
            runMode = StudioRunMode.STRUCTURED_JSON,
            schemaFields = listOf(
                JsonSchemaField(name = "summary", type = JsonFieldType.STRING),
                JsonSchemaField(name = "score", type = JsonFieldType.NUMBER)
            )
        ).toCodeExportConfig()
        val jsonKotlin = CodeSnippetGenerator.generate(CodeLanguage.KOTLIN, jsonConfig, "Test JSON")
        assertTrue(jsonKotlin.contains("Schema.obj("))
        assertTrue(jsonKotlin.contains("responseMimeType = \"application/json\""))

        val imageConfig = StudioWorkspaceConfig(
            runMode = StudioRunMode.IMAGE_GEN,
            imageModel = StudioImageModelOption.NANO_BANANA_PRO,
            aspectRatio = StudioAspectRatio.LANDSCAPE_16_9,
            imageResolution = StudioImageResolution.RES_4K,
            imageStylePreset = StudioImageStylePreset.CINEMATIC
        ).toCodeExportConfig()
        val imgKotlin = CodeSnippetGenerator.generate(CodeLanguage.KOTLIN, imageConfig, "Sunset")
        assertTrue(imgKotlin.contains("gemini-3-pro-image"))
        assertTrue(imgKotlin.contains("ImageSize.SIZE_4K"))
        assertTrue(imgKotlin.contains("cinematic film still"))
        assertFalse(imgKotlin.contains("Tool.googleSearch()"))
    }

    @Test
    fun `markdown parser extracts prose nested plus lists table quote divider and code fence`() {
        val sample = """
            # Заголовок
            Текст с [ссылкой](https://ai.google.dev) и `кодом`.

            + Первый пункт
              - Вложенный пункт

            | Модель | Скорость |
            | --- | --- |
            | Gemini | Быстро |

            > Цитата

            ---

            ```kotlin
            val x = 42
            ```
        """.trimIndent()

        val blocks = parseMarkdownBlocks(sample)
        val proseText = blocks.filterIsInstance<MarkdownBlock.Prose>().joinToString("\n") { it.text }
        assertTrue(proseText.contains("+ Первый пункт"))
        assertTrue(proseText.contains("  - Вложенный пункт"))
        assertTrue(blocks.any { it is MarkdownBlock.Table && it.headers == listOf("Модель", "Скорость") })
        assertTrue(blocks.any { it is MarkdownBlock.Quote && it.text == "Цитата" })
        assertTrue(blocks.any { it === MarkdownBlock.Divider })
        assertTrue(blocks.any { it is MarkdownBlock.Code && it.language == "kotlin" && it.code == "val x = 42" })
    }

    @Test
    fun `math expression evaluator handles precedence functions constants and errors`() {
        assertEquals(14.0, MathExpressionEvaluator.evaluate("2 + 3 * 4").getOrThrow(), 1e-9)
        assertEquals(20.0, MathExpressionEvaluator.evaluate("(2 + 3) * 4").getOrThrow(), 1e-9)
        assertEquals(5.0, MathExpressionEvaluator.evaluate("sqrt(3^2 + 4^2)").getOrThrow(), 1e-9)
        assertEquals(-7.5, MathExpressionEvaluator.evaluate("-3 * 2.5").getOrThrow(), 1e-9)
        assertEquals(1.0, MathExpressionEvaluator.evaluate("cos(0)").getOrThrow(), 1e-9)
        assertEquals(Math.PI, MathExpressionEvaluator.evaluate("pi").getOrThrow(), 1e-9)

        val divZero = MathExpressionEvaluator.evaluate("10 / 0")
        assertTrue(divZero.isFailure)
        val emptyExpr = MathExpressionEvaluator.evaluate("   ")
        assertTrue(emptyExpr.isFailure)
    }

    @Test
    fun `prompt variable utils extract unique vars and substitute values`() {
        val prompt = "Переведи {{text}} на {{lang}} для {{text}} и оставь {{unknown}}"
        val sys = "Стиль: {{ tone }}"
        val vars = PromptVariableUtils.extractVariables(prompt, sys)
        assertEquals(listOf("text", "lang", "unknown", "tone"), vars)

        val substituted = PromptVariableUtils.substituteVariables(
            prompt,
            mapOf("text" to "Hello", "lang" to "русский", "tone" to "дружелюбный")
        )
        assertEquals("Переведи Hello на русский для Hello и оставь {{unknown}}", substituted)
    }

    @Test
    fun `error formatter translates technical errors to clear russian messages`() {
        val repo = GeminiStudioRepository()
        assertTrue(repo.formatReadableAiError(RuntimeException("App Check token invalid")).contains("App Check"))
        assertTrue(repo.formatReadableAiError(RuntimeException("403 forbidden")).contains("Ошибка доступа"))
        assertTrue(repo.formatReadableAiError(RuntimeException("HTTP 429 quota exceeded")).contains("лимит", ignoreCase = true))
        assertTrue(repo.formatReadableAiError(RuntimeException("503 service unavailable")).contains("503"))
        assertTrue(repo.formatReadableAiError(RuntimeException("504 deadline exceeded")).contains("ожидания", ignoreCase = true))
        assertEquals(AttachmentKind.IMAGE, AttachmentKind.fromName("IMAGE"))
        assertEquals(AttachmentKind.DOCUMENT, AttachmentKind.fromName("UNKNOWN"))
    }

    @Test
    fun `utf8 byte truncation keeps valid surrogate pairs and obeys byte limits`() {
        val cyrillic = "Привет".repeat(20) // 120 chars = 240 UTF-8 bytes
        val truncatedCyrillic = StudioCloudRepository.truncateUtf8Bytes(cyrillic, 15)
        assertTrue(truncatedCyrillic.toByteArray(Charsets.UTF_8).size <= 15)
        assertEquals(14, truncatedCyrillic.toByteArray(Charsets.UTF_8).size)

        val emojis = "🚀✨🎉🔥" // 4 bytes per emoji
        val truncatedEmoji = StudioCloudRepository.truncateUtf8Bytes(emojis, 6)
        assertEquals("🚀", truncatedEmoji)
        assertEquals(4, truncatedEmoji.toByteArray(Charsets.UTF_8).size)

        assertEquals("abc", StudioCloudRepository.truncateUtf8Bytes("abc", 10))
        assertEquals("", StudioCloudRepository.truncateUtf8Bytes("abc", 0))
    }

    @Test
    fun `tts cleaner strips markdown urls dividers and code fences cleanly`() {
        val raw = """
            ### План действий
            1. Проверь [документацию Gemini](https://ai.google.dev/docs) и https://example.com/test?a=1
            ---
            - **Важно:** *обратите внимание* на `countTokens`
            ```kotlin
            println("skip")
            ```
        """.trimIndent()
        val cleaned = StudioTtsController.cleanMarkdownForSpeech(raw)
        assertFalse(cleaned.contains("https://"))
        assertFalse(cleaned.contains("---"))
        assertFalse(cleaned.contains("**"))
        assertFalse(cleaned.contains("println"))
        assertTrue(cleaned.contains("План действий"))
        assertTrue(cleaned.contains("документацию Gemini"))
        assertTrue(cleaned.contains("countTokens"))
        assertTrue(cleaned.contains("Блок кода опущен."))
    }

    @Test
    fun `markdown parser supports compact blockquotes without space`() {
        val blocks = parseMarkdownBlocks(">Компактная цитата\n>Вторая строка")
        assertEquals(1, blocks.size)
        val quote = blocks.first() as MarkdownBlock.Quote
        assertEquals("Компактная цитата\nВторая строка", quote.text)
    }

    @Test
    fun `preview extractor recognizes html svg and combines css and js blocks`() {
        assertTrue(PreviewArtifactExtractor.isPreviewableLanguage("HTML"))
        assertTrue(PreviewArtifactExtractor.isPreviewableLanguage("svg"))
        assertFalse(PreviewArtifactExtractor.isPreviewableLanguage("kotlin"))

        val svgArtifact = PreviewArtifactExtractor.buildPreviewDocument("svg", "<svg><circle r=\"10\"/></svg>")
        assertTrue(svgArtifact.htmlDocument.contains("<!DOCTYPE html>"))
        assertTrue(svgArtifact.htmlDocument.contains("<circle r=\"10\"/>"))

        val messages = listOf(
            ChatMessage(id = "u1", role = "user", text = "Сделай карточку"),
            ChatMessage(
                id = "m1",
                role = "model",
                text = """
                    Готово:
                    ```html
                    <div class="card">AI Studio</div>
                    ```
                    ```css
                    .card { color: cyan; }
                    ```
                    ```js
                    console.log("ready");
                    ```
                """.trimIndent()
            )
        )
        val extracted = PreviewArtifactExtractor.extractLatestFromMessages(messages)
        assertTrue(extracted != null)
        assertEquals("html", extracted!!.language)
        assertTrue(extracted.htmlDocument.contains("<div class=\"card\">AI Studio</div>"))
        assertTrue(extracted.htmlDocument.contains(".card { color: cyan; }"))
        assertTrue(extracted.htmlDocument.contains("console.log(\"ready\");"))
    }

    @Test
    fun `starter cards are streamlined to 4 concise prompts`() {
        assertEquals(4, DEFAULT_STARTER_CARDS.size)
        assertTrue(DEFAULT_STARTER_CARDS.all { it.title.isNotBlank() && it.prompt.isNotBlank() })
    }

    @Test
    fun `dictation language cycles through AUTO RU EN`() {
        assertEquals(DictationLanguage.RU, DictationLanguage.AUTO.next())
        assertEquals(DictationLanguage.EN, DictationLanguage.RU.next())
        assertEquals(DictationLanguage.AUTO, DictationLanguage.EN.next())
    }

    @Test
    fun `usage stats increment respects daily reset RPM window and Spark remaining math`() {
        val modelId = StudioModelOption.GEMINI_4_HYDROGEN.modelId
        val spec = SparkModelQuotaSpec.forModelId(modelId)
        val t0 = 1_765_000_000_000L
        val first = ThemePreferencesRepository.applyUsageIncrement(
            current = StudioUsageStats(dateKey = "2026-12-10", requestsToday = 99, totalLifetimeRequests = 99),
            modelId = modelId,
            tokenUsage = TokenUsageSummary(promptTokens = 100, candidatesTokens = 250, thoughtsTokens = 50, totalTokens = 400),
            nowMs = t0,
            todayKey = "2026-12-11"
        )
        // Day changed -> resets daily count while keeping lifetime requests
        assertEquals("2026-12-11", first.dateKey)
        assertEquals(1, first.requestsToday)
        assertEquals(100, first.totalLifetimeRequests)
        assertEquals(400L, first.tokensToday)
        assertEquals(spec.rpdLimit - 1, first.remainingRpdEstimate(modelId))
        assertEquals(1, first.requestsInLastMinute(t0 + 10_000L))
        assertEquals(0, first.requestsInLastMinute(t0 + 70_000L))
    }

    @Test
    fun `app builder mode propagates selected platform to inference params and starter card`() {
        val builderCard = DEFAULT_STARTER_CARDS.first { it.recommendedMode == StudioRunMode.APP_BUILDER }
        assertEquals(com.example.model.StudioAppPlatform.REACT, builderCard.appPlatform)

        val reactParams = StudioWorkspaceConfig(
            runMode = StudioRunMode.APP_BUILDER,
            appPlatform = com.example.model.StudioAppPlatform.ANDROID
        ).toInferenceParams()
        assertEquals(com.example.model.StudioAppPlatform.ANDROID, reactParams.appPlatform)

        val chatParams = StudioWorkspaceConfig(
            runMode = StudioRunMode.CHAT,
            appPlatform = com.example.model.StudioAppPlatform.NODE_JS
        ).toInferenceParams()
        assertEquals(null, chatParams.appPlatform)

        val repo = GeminiStudioRepository()
        val androidSysPrompt = repo.buildEffectiveSystemInstruction(reactParams)
        assertTrue(androidSysPrompt.contains("Android"))
        assertTrue(androidSysPrompt.contains("Jetpack Compose"))
    }

    @Test
    fun `project file extractor parses multi-file markdown and wraps React live preview`() {
        val messages = listOf(
            ChatMessage(id = "u1", role = "user", text = "Сделай React-приложение"),
            ChatMessage(
                id = "m1",
                role = "model",
                text = """
                    Готовый проект:

                    ### `package.json`
                    ```json
                    { "name": "focus-app", "version": "1.0.0" }
                    ```

                    ### `src/App.jsx`
                    ```jsx
                    import React, { useState } from 'react';
                    export default function App() {
                      const [count, setCount] = useState(0);
                      return <button onClick={() => setCount(count + 1)}>{count}</button>;
                    }
                    ```

                    ### `src/styles.css`
                    ```css
                    button { border-radius: 999px; }
                    ```
                """.trimIndent()
            )
        )

        val files = PreviewArtifactExtractor.extractProjectFiles(messages)
        assertEquals(3, files.size)
        assertEquals("package.json", files[0].path)
        assertEquals("src/App.jsx", files[1].path)
        assertEquals("src/styles.css", files[2].path)

        val bundle = PreviewArtifactExtractor.formatProjectBundleText(files)
        assertTrue(bundle.contains("### `src/App.jsx`"))
        assertTrue(bundle.contains("useState(0)"))

        assertTrue(PreviewArtifactExtractor.isPreviewableLanguage("jsx"))
        val artifact = PreviewArtifactExtractor.extractLatestFromMessages(messages)
        assertTrue(artifact != null)
        assertEquals("jsx", artifact!!.language)
        assertTrue(artifact.htmlDocument.contains("text/babel"))
        assertTrue(artifact.htmlDocument.contains("border-radius: 999px;"))
        assertTrue(artifact.htmlDocument.contains("function App()"))
    }

    @Test
    fun `app check jwt validator rejects dummy error payload blanks malformed and expired tokens`() {
        assertFalse(isValidAppCheckJwt(null))
        assertFalse(isValidAppCheckJwt("   "))
        // Firebase dummy error payload: Base64("{\"error\":\"UNKNOWN_ERROR\"}")
        assertFalse(isValidAppCheckJwt("eyJlcnJvciI6IlVOS05PV05fRVJST1IifQ=="))
        assertFalse(isValidAppCheckJwt("single_segment_without_dots"))
        assertFalse(isValidAppCheckJwt("hdr..sig"))
        assertFalse(
            isValidAppCheckJwt(
                token = "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiIxMjMifQ.c2ln",
                expireTimeMillis = 1_000L,
                nowMs = 2_000L
            )
        )
        assertTrue(
            isValidAppCheckJwt(
                token = "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiIxMjMifQ.c2ln",
                expireTimeMillis = 5_000L,
                nowMs = 2_000L
            )
        )
    }

    @Test
    fun `pixelplay wave physics enlarges pressed item and glides neighbors horizontally at unit scale`() {
        val (heldScale, heldOffset) = computeNeighborWaveTargets(
            index = 2,
            activeIndex = 2,
            isHolding = true,
            enabled = true
        )
        assertEquals(1.12f, heldScale, 0.001f)
        assertEquals(0f, heldOffset, 0.001f)

        val (pulseScale, pulseOffset) = computeNeighborWaveTargets(
            index = 2,
            activeIndex = 2,
            isHolding = false,
            enabled = true
        )
        assertEquals(1.07f, pulseScale, 0.001f)
        assertEquals(0f, pulseOffset, 0.001f)

        val (leftScale, leftOffset) = computeNeighborWaveTargets(
            index = 1,
            activeIndex = 2,
            isHolding = false,
            enabled = true
        )
        assertEquals(1.0f, leftScale, 0.001f)
        assertTrue(leftOffset < 0f)

        val (rightScale, rightOffset) = computeNeighborWaveTargets(
            index = 3,
            activeIndex = 2,
            isHolding = false,
            enabled = true
        )
        assertEquals(1.0f, rightScale, 0.001f)
        assertTrue(rightOffset > 0f)
    }

    @Test
    fun `app language resolution and studioStringsFor cover all 5 locales with beta labels`() {
        assertEquals(AppLanguage.RU, resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("ru")))
        assertEquals(AppLanguage.UK, resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("uk")))
        assertEquals(AppLanguage.DE, resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("de")))
        assertEquals(AppLanguage.ES, resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("es")))
        assertEquals(AppLanguage.EN, resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("fr")))
        assertEquals(AppLanguage.DE, resolveEffectiveLanguage(AppLanguage.DE, Locale.forLanguageTag("ru")))

        val explicitLocales = listOf(
            AppLanguage.RU,
            AppLanguage.EN,
            AppLanguage.UK,
            AppLanguage.DE,
            AppLanguage.ES
        )
        val authSignInLabels = explicitLocales.map { lang ->
            val strings = studioStringsFor(lang)
            assertTrue("Beta pill empty for $lang", strings.betaPillLabel.isNotBlank())
            assertTrue("Beta changelog empty for $lang", strings.betaChangelogItems.isNotEmpty())
            assertTrue("Missing v1.8 mention for $lang", strings.betaPillLabel.contains("1.8"))
            assertEquals(StudioRunMode.entries.size, strings.runModeNames.size)
            assertEquals(ThemeMode.entries.size, strings.themeModeNames.size)
            assertEquals(StudioThinkingLevel.entries.size, strings.thinkingLevelNames.size)
            strings.authSignInGoogle
        }.toSet()
        assertEquals(5, authSignInLabels.size)
    }

    @Test
    fun `media cache calculateInSampleSize computes power of 2 downsampling cleanly`() {
        assertEquals(1, LocalMediaCache.calculateInSampleSize(300, 300, 512))
        assertEquals(2, LocalMediaCache.calculateInSampleSize(1024, 1024, 512))
        assertEquals(8, LocalMediaCache.calculateInSampleSize(4000, 3000, 512))
        assertEquals(1, LocalMediaCache.calculateInSampleSize(0, 0, 512))
    }

    @Test
    fun `gemini helium model option and quota spec are configured cleanly`() {
        val helium = StudioModelOption.fromModelId("gemini-helium")
        assertEquals(StudioModelOption.GEMINI_HELIUM, helium)
        assertEquals("Gemini Helium", helium.displayName)
        assertEquals(StudioThinkingLevel.MINIMAL, helium.coerceThinkingLevel(StudioThinkingLevel.MINIMAL))
        assertEquals(StudioThinkingLevel.HIGH, helium.coerceThinkingLevel(StudioThinkingLevel.HIGH))

        val spec = SparkModelQuotaSpec.forModelId("gemini-helium")
        assertEquals("Gemini Helium", spec.displayName)
        assertTrue(spec.rpmLimit > 0 && spec.rpdLimit > 0)
    }

    @Test
    fun `sanitizeConversationHistory enforces alternating roles and strips trailing failed user turns`() {
        val repo = com.example.data.GeminiStudioRepository()
        val fewShot = listOf(
            com.google.firebase.ai.type.content("user") { text("ex q") },
            com.google.firebase.ai.type.content("model") { text("ex a") }
        )
        val rawHistory = listOf(
            com.google.firebase.ai.type.content("model") { text("orphan leading model") },
            com.google.firebase.ai.type.content("user") { text("u1") },
            com.google.firebase.ai.type.content("user") { text("u2 consecutive") },
            com.google.firebase.ai.type.content("model") { text("m1") },
            com.google.firebase.ai.type.content("model") { text("m2 consecutive") },
            com.google.firebase.ai.type.content("user") { text("failed trailing user") }
        )

        val cleaned = repo.sanitizeConversationHistory(fewShot, rawHistory, dropTrailingUserTurn = true)
        assertEquals(4, cleaned.size)
        assertEquals("user", cleaned[0].role)
        assertEquals("model", cleaned[1].role)
        assertEquals("user", cleaned[2].role)
        assertEquals(2, cleaned[2].parts.size)
        assertEquals("model", cleaned[3].role)
        assertEquals(2, cleaned[3].parts.size)
    }

    @Test
    fun `formatReadableAiError explains 400, 404, Blaze billing, and DNS failures clearly`() {
        val repo = com.example.data.GeminiStudioRepository()
        assertTrue(repo.formatReadableAiError(IllegalStateException("HTTP 400 INVALID_ARGUMENT: thinking_level")).contains("400"))
        assertTrue(repo.formatReadableAiError(IllegalStateException("404 NOT_FOUND for api version")).contains("404"))
        assertTrue(repo.formatReadableAiError(IllegalStateException("FAILED_PRECONDITION: requires Blaze billing")).contains("Blaze"))
        assertTrue(repo.formatReadableAiError(java.net.UnknownHostException("firebase.googleapis.com")).contains("DNS"))
    }

    @Test
    fun `projectBuildVerifier passes clean android bundle with preview`() {
        val files = listOf(
            com.example.ui.GeneratedProjectFile("app/build.gradle.kts", "kts", "plugins { id(\"com.android.application\") }"),
            com.example.ui.GeneratedProjectFile(
                "app/src/main/AndroidManifest.xml",
                "xml",
                "<manifest><application><activity android:name=\".MainActivity\" /></application></manifest>"
            ),
            com.example.ui.GeneratedProjectFile(
                "app/src/main/java/com/example/app/MainActivity.kt",
                "kotlin",
                "package com.example.app\nimport androidx.compose.material3.Scaffold\nclass MainActivity { fun hi() { val s = \"}\" } }"
            ),
            com.example.ui.GeneratedProjectFile("preview.html", "html", "<html><body>OK</body></html>")
        )
        val report = com.example.ui.ProjectBuildVerifier.verify(
            files = files,
            appPlatform = com.example.model.StudioAppPlatform.ANDROID,
            hasWebPreview = true
        )
        assertEquals(0, report.errorCount)
        assertEquals(0, report.warningCount)
        assertTrue(report.isAndroidProject)
        assertTrue(report.steps.all { it.state == com.example.ui.BuildStepState.DONE })
    }

    @Test
    fun `projectBuildVerifier catches unbalanced braces missing package broken xml and duplicates`() {
        val files = listOf(
            com.example.ui.GeneratedProjectFile("MainActivity.kt", "kotlin", "class MainActivity { fun broken( {"),
            com.example.ui.GeneratedProjectFile("MainActivity.kt", "kotlin", "package a\nclass Dup {}"),
            com.example.ui.GeneratedProjectFile("AndroidManifest.xml", "xml", "<manifest><application></manifest>")
        )
        val report = com.example.ui.ProjectBuildVerifier.verify(
            files = files,
            appPlatform = com.example.model.StudioAppPlatform.ANDROID,
            hasWebPreview = false
        )
        assertTrue(report.errorCount >= 3)
        assertTrue(report.hasFixableIssues)
        val fixPrompt = com.example.ui.ProjectBuildVerifier.buildAutoFixPrompt(report, "Demo")
        assertTrue(fixPrompt.contains("preview.html"))
        assertTrue(fixPrompt.contains("MainActivity.kt"))
    }

    @Test
    fun `termuxGradleBridge sanitizes paths rejects traversal and synthesizes complete gradle scaffold`() {
        assertEquals(null, com.example.ui.TermuxGradleBridge.sanitizeRelativePath("../../etc/passwd"))
        assertEquals(null, com.example.ui.TermuxGradleBridge.sanitizeRelativePath("app/../secret.txt"))
        assertEquals(null, com.example.ui.TermuxGradleBridge.sanitizeRelativePath("   "))
        assertEquals(
            "app/src/main/java/com/example/MainActivity.kt",
            com.example.ui.TermuxGradleBridge.sanitizeRelativePath("/app\\src/main/java/com/example/MainActivity.kt")
        )

        val slug = com.example.ui.TermuxGradleBridge.sanitizeProjectSlug("Мой Compose App 2026!")
        assertTrue(slug.matches(Regex("[a-z0-9_-]+")))

        val scaffold = com.example.ui.TermuxGradleBridge.ensureGradleScaffold(
            files = listOf(
                com.example.ui.GeneratedProjectFile("MainActivity.kt", "kotlin", "class MainActivity"),
                com.example.ui.GeneratedProjectFile("../evil.sh", "bash", "rm -rf /")
            ),
            projectSlug = "demo_app"
        )
        val paths = scaffold.map { it.path }.toSet()
        assertTrue("app/src/main/java/com/example/app/MainActivity.kt" in paths)
        assertFalse(paths.any { it.contains("evil") })
        assertTrue("settings.gradle.kts" in paths)
        assertTrue("build.gradle.kts" in paths)
        assertTrue("gradle.properties" in paths)
        assertTrue("app/build.gradle.kts" in paths)
        assertTrue("app/src/main/AndroidManifest.xml" in paths)
        assertTrue("build-apk.sh" in paths)

        val buildScript = scaffold.first { it.path == "build-apk.sh" }.content
        assertTrue(buildScript.contains("assembleDebug"))
        assertTrue(buildScript.contains("app-debug.apk"))
    }

    @Test
    fun `devicePerformanceProfile adapts caches, dimensions, and stream throttling for legacy low-ram hardware`() {
        val mib = 1024L * 1024L
        val legacyTier = com.example.perf.DevicePerformanceProfile.resolveTier(
            maxHeapBytes = 128L * mib,
            isLowRamDevice = true,
            cpuCores = 2,
            totalRamBytes = 1024L * mib
        )
        assertEquals(com.example.perf.PerformanceTier.LEGACY_LOW_RAM, legacyTier)
        assertEquals(3 * 1024 * 1024, com.example.perf.DevicePerformanceProfile.computeThumbnailCacheBytes(128L * mib, true, 1024L * mib))
        assertEquals(288, com.example.perf.DevicePerformanceProfile.computeThumbnailMaxDimensionPx(legacyTier))
        assertEquals(960, com.example.perf.DevicePerformanceProfile.computeFullscreenImageMaxDimensionPx(legacyTier))
        assertEquals(1120, com.example.perf.DevicePerformanceProfile.computeAttachmentImageMaxDimensionPx(legacyTier))
        assertEquals(0.08, com.example.perf.DevicePerformanceProfile.computeCoilMemoryCachePercent(legacyTier), 0.001)
        assertEquals(12L * mib, com.example.perf.DevicePerformanceProfile.computeCoilDiskCacheBytes(legacyTier))
        assertEquals(150L, com.example.perf.DevicePerformanceProfile.computeStreamEmitIntervalMs(legacyTier, 2))

        // 2018 ultra-budget 2 GB RAM quad-core device (even when Android reports isLowRamDevice=false and 256MB heap)
        val budget2018Tier = com.example.perf.DevicePerformanceProfile.resolveTier(
            maxHeapBytes = 256L * mib,
            isLowRamDevice = false,
            cpuCores = 4,
            totalRamBytes = 2048L * mib
        )
        assertEquals(com.example.perf.PerformanceTier.LEGACY_LOW_RAM, budget2018Tier)
        assertEquals(3 * 1024 * 1024, com.example.perf.DevicePerformanceProfile.computeThumbnailCacheBytes(256L * mib, false, 2048L * mib))
        assertEquals(150L, com.example.perf.DevicePerformanceProfile.computeStreamEmitIntervalMs(budget2018Tier, 4))

        val midTier = com.example.perf.DevicePerformanceProfile.resolveTier(
            maxHeapBytes = 256L * mib,
            isLowRamDevice = false,
            cpuCores = 4,
            totalRamBytes = 3072L * mib
        )
        assertEquals(com.example.perf.PerformanceTier.MID_TIER, midTier)
        assertEquals(6 * 1024 * 1024, com.example.perf.DevicePerformanceProfile.computeThumbnailCacheBytes(256L * mib, false, 3072L * mib))
        assertEquals(125L, com.example.perf.DevicePerformanceProfile.computeStreamEmitIntervalMs(midTier, 4))

        val modernTier = com.example.perf.DevicePerformanceProfile.resolveTier(
            maxHeapBytes = 512L * mib,
            isLowRamDevice = false,
            cpuCores = 8,
            totalRamBytes = 8192L * mib
        )
        assertEquals(com.example.perf.PerformanceTier.MODERN, modernTier)
        assertEquals(16 * 1024 * 1024, com.example.perf.DevicePerformanceProfile.computeThumbnailCacheBytes(512L * mib, false, 8192L * mib))
        assertEquals(512, com.example.perf.DevicePerformanceProfile.computeThumbnailMaxDimensionPx(modernTier))
        assertEquals(1600, com.example.perf.DevicePerformanceProfile.computeFullscreenImageMaxDimensionPx(modernTier))
        assertEquals(100L, com.example.perf.DevicePerformanceProfile.computeStreamEmitIntervalMs(modernTier, 8))

        // Legacy 288px thumbnail bound aggressively downsamples 12MP camera images to avoid OOM
        val legacySample = LocalMediaCache.calculateInSampleSize(4000, 3000, com.example.perf.DevicePerformanceProfile.computeThumbnailMaxDimensionPx(legacyTier))
        assertEquals(16, legacySample)
    }

    @Test
    fun `appCheck cooldown and rate limit guards prevent too many attempts retry storms`() {
        assertTrue(com.example.security.shouldAttemptAppCheckRecovery(nowMs = 10_000L, lastAttemptMs = 0L))
        assertFalse(
            com.example.security.shouldAttemptAppCheckRecovery(
                nowMs = 20_000L,
                lastAttemptMs = 10_000L,
                cooldownMs = 25_000L
            )
        )
        assertTrue(
            com.example.security.shouldAttemptAppCheckRecovery(
                nowMs = 40_000L,
                lastAttemptMs = 10_000L,
                cooldownMs = 25_000L
            )
        )
        assertFalse(
            com.example.security.shouldAttemptAppCheckRecovery(
                nowMs = 50_000L,
                lastAttemptMs = 10_000L,
                rateLimitUntilMs = 70_000L
            )
        )

        assertTrue(com.example.security.isAppCheckRateLimitedError("Too many attempts. Please try again later."))
        assertTrue(com.example.security.isAppCheckRateLimitedError("HTTP 429 RESOURCE_EXHAUSTED"))
        assertFalse(com.example.security.isAppCheckRateLimitedError("Network unreachable"))

        val repo = com.example.data.GeminiStudioRepository()
        assertTrue(repo.isRateLimitOrTooManyAttempts("App Check failed: Too many attempts."))
        assertFalse(repo.isTransientAiFailure(IllegalStateException("Too many attempts")))
        assertFalse(repo.isTransientAiFailure(IllegalStateException("HTTP 429 RESOURCE_EXHAUSTED")))
        assertTrue(repo.formatReadableAiError(IllegalStateException("Too many attempts")).contains("30–60"))
    }
}
