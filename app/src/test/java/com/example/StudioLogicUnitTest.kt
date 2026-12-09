package com.example

import com.example.data.CodeLanguage
import com.example.data.CodeSnippetGenerator
import com.example.data.GeminiStudioRepository
import com.example.model.AttachmentKind
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.ui.MarkdownBlock
import com.example.ui.StudioWorkspaceConfig
import com.example.ui.parseMarkdownBlocks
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
            StudioThinkingLevel.LOW,
            StudioModelOption.GEMINI_4_ARGON.coerceThinkingLevel(StudioThinkingLevel.MINIMAL)
        )
        assertEquals(
            StudioThinkingLevel.MINIMAL,
            StudioModelOption.GEMINI_3_5_FLASH_LITE.coerceThinkingLevel(StudioThinkingLevel.MINIMAL)
        )
    }

    @Test
    fun `model lookup resolves chat and image models with fallback`() {
        assertEquals(
            StudioModelOption.GEMINI_4_ARGON,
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
            model = StudioModelOption.GEMINI_4_ARGON,
            thinkingLevel = StudioThinkingLevel.MINIMAL,
            includeThoughts = true,
            temperature = 0.7,
            topP = 0.9,
            maxOutputTokens = 2048,
            enableGoogleSearch = true,
            enableUrlContext = true,
            enableCodeExecution = true,
            safetyPreset = StudioSafetyPreset.RELAXED
        )
        val params = config.toInferenceParams()
        assertEquals(StudioThinkingLevel.LOW, params.thinkingLevel)
        assertTrue(params.includeThoughts)
        assertTrue(params.enableGoogleSearch)
        assertTrue(params.enableUrlContext)
        assertTrue(params.enableCodeExecution)
        assertEquals(4, params.safetyPreset.toSafetySettings().size)
    }

    @Test
    fun `code export generates valid snippets across kotlin python js and curl`() {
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
            enableCodeExecution = true
        ).toCodeExportConfig()

        val kotlinCode = CodeSnippetGenerator.generate(CodeLanguage.KOTLIN, chatConfig, "Hello")
        assertTrue(kotlinCode.contains("Tool.googleSearch()"))
        assertTrue(kotlinCode.contains("Tool.urlContext()"))
        assertTrue(kotlinCode.contains("Tool.codeExecution()"))
        assertTrue(kotlinCode.contains("includeThoughts = true"))
        assertTrue(kotlinCode.contains("stopSequences = listOf(\"DONE\")"))

        val pythonCode = CodeSnippetGenerator.generate(CodeLanguage.PYTHON, chatConfig, "Hello")
        assertTrue(pythonCode.contains("google_search"))
        assertTrue(pythonCode.contains("code_execution"))
        assertTrue(pythonCode.contains("include_thoughts=True"))

        val jsCode = CodeSnippetGenerator.generate(CodeLanguage.JAVASCRIPT, chatConfig, "Hello")
        assertTrue(jsCode.contains("@google/genai"))
        assertTrue(jsCode.contains("googleSearch"))

        val curlCode = CodeSnippetGenerator.generate(CodeLanguage.CURL, chatConfig, "Hello")
        assertTrue(curlCode.contains("generativelanguage.googleapis.com"))
        assertTrue(curlCode.contains("google_search"))
    }

    @Test
    fun `code export handles structured json and 4k image generation modes`() {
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
            imageResolution = StudioImageResolution.RES_4K
        ).toCodeExportConfig()
        val imgKotlin = CodeSnippetGenerator.generate(CodeLanguage.KOTLIN, imageConfig, "Sunset")
        assertTrue(imgKotlin.contains("gemini-3-pro-image"))
        assertTrue(imgKotlin.contains("ImageSize.SIZE_4K"))
        assertFalse(imgKotlin.contains("Tool.googleSearch()"))
    }

    @Test
    fun `markdown parser extracts prose table quote divider and code fence`() {
        val sample = """
            # Заголовок
            Текст с [ссылкой](https://ai.google.dev) и `кодом`.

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
        assertTrue(blocks.any { it is MarkdownBlock.Prose })
        assertTrue(blocks.any { it is MarkdownBlock.Table && it.headers == listOf("Модель", "Скорость") })
        assertTrue(blocks.any { it is MarkdownBlock.Quote && it.text == "Цитата" })
        assertTrue(blocks.any { it === MarkdownBlock.Divider })
        assertTrue(blocks.any { it is MarkdownBlock.Code && it.language == "kotlin" && it.code == "val x = 42" })
    }

    @Test
    fun `error formatter translates technical errors to clear russian messages`() {
        val repo = GeminiStudioRepository()
        assertTrue(repo.formatReadableAiError(RuntimeException("App Check token invalid")).contains("App Check"))
        assertTrue(repo.formatReadableAiError(RuntimeException("403 forbidden")).contains("Ошибка доступа"))
        assertTrue(repo.formatReadableAiError(RuntimeException("HTTP 429 quota exceeded")).contains("лимит", ignoreCase = true))
        assertEquals(AttachmentKind.IMAGE, AttachmentKind.fromName("IMAGE"))
        assertEquals(AttachmentKind.DOCUMENT, AttachmentKind.fromName("UNKNOWN"))
    }
}
