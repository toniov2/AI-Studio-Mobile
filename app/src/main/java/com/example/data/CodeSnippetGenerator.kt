package com.example.data

import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioThinkingLevel
import java.util.Locale

enum class CodeLanguage(val label: String, val fenceLang: String) {
    KOTLIN("Kotlin", "kotlin"),
    PYTHON("Python", "python"),
    JAVASCRIPT("JS / TS", "javascript"),
    CURL("cURL", "bash")
}

data class CodeExportConfig(
    val model: StudioModelOption,
    val thinkingLevel: StudioThinkingLevel,
    val includeThoughts: Boolean,
    val temperature: Double,
    val topP: Double,
    val maxOutputTokens: Int,
    val stopSequences: List<String>,
    val systemInstruction: String,
    val runMode: StudioRunMode,
    val schemaFields: List<JsonSchemaField>,
    val imageModel: StudioImageModelOption,
    val aspectRatio: StudioAspectRatio,
    val imageResolution: StudioImageResolution,
    val enableGoogleSearch: Boolean,
    val enableUrlContext: Boolean,
    val enableCodeExecution: Boolean
)

object CodeSnippetGenerator {
    fun generate(
        language: CodeLanguage,
        config: CodeExportConfig,
        samplePrompt: String
    ): String {
        val prompt = samplePrompt.trim().ifEmpty { "Привет! Помоги разобраться с архитектурой приложения." }
        return when (language) {
            CodeLanguage.KOTLIN -> buildKotlinSnippet(config, prompt)
            CodeLanguage.PYTHON -> buildPythonSnippet(config, prompt)
            CodeLanguage.JAVASCRIPT -> buildJsSnippet(config, prompt)
            CodeLanguage.CURL -> buildCurlSnippet(config, prompt)
        }
    }

    private fun buildKotlinSnippet(config: CodeExportConfig, prompt: String): String {
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)

        if (config.runMode == StudioRunMode.IMAGE_GEN) {
            return buildString {
                appendLine("import com.google.firebase.Firebase")
                appendLine("import com.google.firebase.ai.ai")
                appendLine("import com.google.firebase.ai.type.ImageConfig")
                appendLine("import com.google.firebase.ai.type.ImagePart")
                appendLine("import com.google.firebase.ai.type.ImageSize")
                appendLine("import com.google.firebase.ai.type.ResponseModality")
                appendLine("import com.google.firebase.ai.type.generationConfig")
                appendLine()
                appendLine("val imageModel = Firebase.ai.generativeModel(")
                appendLine("    modelName = \"${config.imageModel.modelId}\",")
                appendLine("    generationConfig = generationConfig {")
                appendLine("        responseModalities = listOf(ResponseModality.IMAGE, ResponseModality.TEXT)")
                appendLine("        imageConfig = ImageConfig.builder()")
                appendLine("            .setImageSize(ImageSize.SIZE_${config.imageResolution.label})")
                appendLine("            .build()")
                appendLine("    }")
                appendLine(")")
                appendLine()
                appendLine("// Формат в студии: ${config.aspectRatio.label}, ${config.imageResolution.label}")
                appendLine("val response = imageModel.generateContent(\"$escapedPrompt\")")
                appendLine("val bitmap = response.candidates.firstOrNull()")
                appendLine("    ?.content?.parts?.filterIsInstance<ImagePart>()")
                appendLine("    ?.firstOrNull()?.image")
            }.trimEnd()
        }

        val safeThinking = config.model.coerceThinkingLevel(config.thinkingLevel)
        val toolsList = buildList {
            if (config.enableGoogleSearch) add("Tool.googleSearch()")
            if (config.enableUrlContext) add("Tool.urlContext()")
            if (config.enableCodeExecution) add("Tool.codeExecution()")
        }

        return buildString {
            appendLine("import com.google.firebase.Firebase")
            appendLine("import com.google.firebase.ai.ai")
            appendLine("import com.google.firebase.ai.type.ThinkingLevel")
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("import com.google.firebase.ai.type.Schema")
            }
            if (toolsList.isNotEmpty() && config.runMode != StudioRunMode.STRUCTURED_JSON) {
                appendLine("import com.google.firebase.ai.type.Tool")
            }
            if (escapedSys.isNotEmpty()) {
                appendLine("import com.google.firebase.ai.type.content")
            }
            appendLine("import com.google.firebase.ai.type.generationConfig")
            appendLine("import com.google.firebase.ai.type.thinkingConfig")
            appendLine()
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("val responseSchema = Schema.obj(")
                appendLine("    properties = mapOf(")
                val validFields = config.schemaFields.filter { it.name.isNotBlank() }
                validFields.forEachIndexed { idx, field ->
                    val schemaCall = when (field.type) {
                        JsonFieldType.STRING -> "Schema.string()"
                        JsonFieldType.INTEGER -> "Schema.integer()"
                        JsonFieldType.NUMBER -> "Schema.double()"
                        JsonFieldType.BOOLEAN -> "Schema.boolean()"
                        JsonFieldType.STRING_ARRAY -> "Schema.array(items = Schema.string())"
                    }
                    val comma = if (idx < validFields.lastIndex) "," else ""
                    appendLine("        \"${escapeString(field.name.trim())}\" to $schemaCall$comma")
                }
                appendLine("    )")
                appendLine(")")
                appendLine()
            }
            appendLine("val model = Firebase.ai.generativeModel(")
            appendLine("    modelName = \"${config.model.modelId}\",")
            appendLine("    generationConfig = generationConfig {")
            appendLine("        temperature = ${tempStr}f")
            appendLine("        topP = ${topPStr}f")
            appendLine("        maxOutputTokens = ${config.maxOutputTokens}")
            if (config.stopSequences.isNotEmpty()) {
                val joined = config.stopSequences.joinToString(", ") { "\"${escapeString(it)}\"" }
                appendLine("        stopSequences = listOf($joined)")
            }
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("        responseMimeType = \"application/json\"")
                appendLine("        responseSchema = responseSchema")
            }
            appendLine("        thinkingConfig = thinkingConfig {")
            appendLine("            thinkingLevel = ThinkingLevel.${safeThinking.name}")
            if (config.includeThoughts) {
                appendLine("            includeThoughts = true")
            }
            appendLine("        }")
            append("    }")
            if (toolsList.isNotEmpty() && config.runMode != StudioRunMode.STRUCTURED_JSON) {
                appendLine(",")
                append("    tools = listOf(${toolsList.joinToString(", ")})")
            }
            if (escapedSys.isNotEmpty()) {
                appendLine(",")
                appendLine("    systemInstruction = content { text(\"$escapedSys\") }")
            } else {
                appendLine()
            }
            appendLine(")")
            appendLine()
            appendLine("model.generateContentStream(\"$escapedPrompt\").collect { chunk ->")
            appendLine("    print(chunk.text.orEmpty())")
            appendLine("}")
        }.trimEnd()
    }

    private fun buildPythonSnippet(config: CodeExportConfig, prompt: String): String {
        val modelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
            config.imageModel.modelId
        } else {
            config.model.modelId
        }
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)

        return buildString {
            appendLine("from google import genai")
            appendLine("from google.genai import types")
            appendLine()
            appendLine("client = genai.Client()")
            appendLine()
            appendLine("response = client.models.generate_content_stream(")
            appendLine("    model=\"$modelId\",")
            appendLine("    contents=\"$escapedPrompt\",")
            appendLine("    config=types.GenerateContentConfig(")
            appendLine("        temperature=$tempStr,")
            appendLine("        top_p=$topPStr,")
            appendLine("        max_output_tokens=${config.maxOutputTokens},")
            if (escapedSys.isNotEmpty()) {
                appendLine("        system_instruction=\"$escapedSys\",")
            }
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("        response_mime_type=\"application/json\",")
                val names = config.schemaFields.filter { it.name.isNotBlank() }.joinToString(", ") { it.name }
                appendLine("        # Schema fields: $names")
            } else if (config.runMode == StudioRunMode.IMAGE_GEN) {
                appendLine("        response_modalities=[\"IMAGE\", \"TEXT\"],")
                appendLine("        image_config=types.ImageConfig(aspect_ratio=\"${config.aspectRatio.label}\", image_size=\"${config.imageResolution.label}\"),")
            } else {
                val safeThinking = config.model.coerceThinkingLevel(config.thinkingLevel)
                appendLine("        thinking_config=types.ThinkingConfig(thinking_level=\"${safeThinking.name}\", include_thoughts=${if (config.includeThoughts) "True" else "False"}),")
                val pyTools = buildList {
                    if (config.enableGoogleSearch) add("{\"google_search\": {}}")
                    if (config.enableUrlContext) add("{\"url_context\": {}}")
                    if (config.enableCodeExecution) add("{\"code_execution\": {}}")
                }
                if (pyTools.isNotEmpty()) {
                    appendLine("        tools=[${pyTools.joinToString(", ")}],")
                }
            }
            appendLine("    ),")
            appendLine(")")
            appendLine()
            appendLine("for chunk in response:")
            appendLine("    print(chunk.text or \"\", end=\"\")")
        }.trimEnd()
    }

    private fun buildJsSnippet(config: CodeExportConfig, prompt: String): String {
        val modelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
            config.imageModel.modelId
        } else {
            config.model.modelId
        }
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)

        return buildString {
            appendLine("import { GoogleGenAI } from \"@google/genai\";")
            appendLine()
            appendLine("const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });")
            appendLine()
            appendLine("const response = await ai.models.generateContentStream({")
            appendLine("  model: \"$modelId\",")
            appendLine("  contents: \"$escapedPrompt\",")
            appendLine("  config: {")
            appendLine("    temperature: $tempStr,")
            appendLine("    topP: $topPStr,")
            appendLine("    maxOutputTokens: ${config.maxOutputTokens},")
            if (escapedSys.isNotEmpty()) {
                appendLine("    systemInstruction: \"$escapedSys\",")
            }
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("    responseMimeType: \"application/json\",")
            } else if (config.runMode == StudioRunMode.IMAGE_GEN) {
                appendLine("    responseModalities: [\"IMAGE\", \"TEXT\"],")
            } else {
                val jsTools = buildList {
                    if (config.enableGoogleSearch) add("{ googleSearch: {} }")
                    if (config.enableUrlContext) add("{ urlContext: {} }")
                    if (config.enableCodeExecution) add("{ codeExecution: {} }")
                }
                if (jsTools.isNotEmpty()) {
                    appendLine("    tools: [${jsTools.joinToString(", ")}],")
                }
            }
            appendLine("  },")
            appendLine("});")
            appendLine()
            appendLine("for await (const chunk of response) {")
            appendLine("  process.stdout.write(chunk.text ?? \"\");")
            appendLine("}")
        }.trimEnd()
    }

    private fun buildCurlSnippet(config: CodeExportConfig, prompt: String): String {
        val modelId = if (config.runMode == StudioRunMode.IMAGE_GEN) {
            config.imageModel.modelId
        } else {
            config.model.modelId
        }
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)

        return buildString {
            appendLine("curl -s \"https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=\$GEMINI_API_KEY\" \\")
            appendLine("  -H \"Content-Type: application/json\" \\")
            appendLine("  -d '{")
            if (escapedSys.isNotEmpty()) {
                appendLine("    \"systemInstruction\": {\"parts\": [{\"text\": \"$escapedSys\"}]},")
            }
            if (config.runMode != StudioRunMode.STRUCTURED_JSON && config.runMode != StudioRunMode.IMAGE_GEN) {
                val curlTools = buildList {
                    if (config.enableGoogleSearch) add("{\"google_search\": {}}")
                    if (config.enableUrlContext) add("{\"url_context\": {}}")
                    if (config.enableCodeExecution) add("{\"code_execution\": {}}")
                }
                if (curlTools.isNotEmpty()) {
                    appendLine("    \"tools\": [${curlTools.joinToString(", ")}],")
                }
            }
            appendLine("    \"contents\": [{\"parts\": [{\"text\": \"$escapedPrompt\"}]}],")
            appendLine("    \"generationConfig\": {")
            appendLine("      \"temperature\": $tempStr,")
            appendLine("      \"topP\": $topPStr,")
            append("      \"maxOutputTokens\": ${config.maxOutputTokens}")
            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine(",")
                appendLine("      \"responseMimeType\": \"application/json\"")
            } else if (config.runMode == StudioRunMode.IMAGE_GEN) {
                appendLine(",")
                appendLine("      \"responseModalities\": [\"IMAGE\", \"TEXT\"]")
            } else {
                appendLine()
            }
            appendLine("    }")
            appendLine("  }'")
        }.trimEnd()
    }

    private fun escapeString(value: String): String =
        value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
}
