package com.example.data

import com.example.model.FewShotExample
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.StudioAppPlatform
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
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
    val enableCodeExecution: Boolean,
    val enableFunctionCalling: Boolean = false,
    val fewShotExamples: List<FewShotExample> = emptyList(),
    val imageStylePreset: StudioImageStylePreset = StudioImageStylePreset.NONE,
    val safetyPreset: StudioSafetyPreset = StudioSafetyPreset.STANDARD,
    val appPlatform: StudioAppPlatform = StudioAppPlatform.REACT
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

    private fun effectiveImagePrompt(config: CodeExportConfig, prompt: String): String {
        val suffix = config.imageStylePreset.promptSuffix
        return if (suffix.isBlank()) prompt else "$prompt, $suffix"
    }

    private fun activeFewShots(config: CodeExportConfig): List<FewShotExample> =
        config.fewShotExamples.filter { it.enabled && it.userText.isNotBlank() && it.modelText.isNotBlank() }

    private fun buildKotlinSnippet(config: CodeExportConfig, prompt: String): String {
        val escapedPrompt = escapeString(
            if (config.runMode == StudioRunMode.IMAGE_GEN) effectiveImagePrompt(config, prompt) else prompt
        )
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
                appendLine("// Формат в студии: ${config.aspectRatio.label}, ${config.imageResolution.label}, стиль: ${config.imageStylePreset.label}")
                appendLine("val response = imageModel.generateContent(\"$escapedPrompt\")")
                appendLine("val bitmap = response.candidates.firstOrNull()")
                appendLine("    ?.content?.parts?.filterIsInstance<ImagePart>()")
                appendLine("    ?.firstOrNull()?.image")
            }.trimEnd()
        }

        val safeThinking = config.model.coerceThinkingLevel(config.thinkingLevel)
        val fewShots = activeFewShots(config)
        val useFunctions = config.enableFunctionCalling && config.runMode != StudioRunMode.STRUCTURED_JSON
        val toolsList = buildList {
            if (config.enableGoogleSearch) add("Tool.googleSearch()")
            if (config.enableUrlContext) add("Tool.urlContext()")
            if (config.enableCodeExecution) add("Tool.codeExecution()")
            if (useFunctions) add("Tool.functionDeclarations(listOf(sampleFunction))")
        }

        return buildString {
            appendLine("import com.google.firebase.Firebase")
            appendLine("import com.google.firebase.ai.ai")
            appendLine("import com.google.firebase.ai.type.ThinkingLevel")
            if (config.runMode == StudioRunMode.STRUCTURED_JSON || useFunctions) {
                appendLine("import com.google.firebase.ai.type.Schema")
            }
            if (useFunctions) {
                appendLine("import com.google.firebase.ai.type.FunctionDeclaration")
            }
            if (toolsList.isNotEmpty() && config.runMode != StudioRunMode.STRUCTURED_JSON) {
                appendLine("import com.google.firebase.ai.type.Tool")
            }
            if (config.safetyPreset != StudioSafetyPreset.STANDARD) {
                appendLine("import com.google.firebase.ai.type.HarmBlockThreshold")
                appendLine("import com.google.firebase.ai.type.HarmCategory")
                appendLine("import com.google.firebase.ai.type.SafetySetting")
            }
            if (escapedSys.isNotEmpty() || fewShots.isNotEmpty()) {
                appendLine("import com.google.firebase.ai.type.content")
            }
            appendLine("import com.google.firebase.ai.type.generationConfig")
            appendLine("import com.google.firebase.ai.type.thinkingConfig")
            appendLine()
            if (useFunctions) {
                appendLine("val sampleFunction = FunctionDeclaration(")
                appendLine("    name = \"calculate_math\",")
                appendLine("    description = \"Вычисляет математическое выражение\",")
                appendLine("    parameters = mapOf(\"expression\" to Schema.string(\"Формула для вычисления\"))")
                appendLine(")")
                appendLine()
            }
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
            if (config.safetyPreset != StudioSafetyPreset.STANDARD) {
                val thresholdConst = when (config.safetyPreset) {
                    StudioSafetyPreset.STANDARD -> "MEDIUM_AND_ABOVE"
                    StudioSafetyPreset.RELAXED -> "ONLY_HIGH"
                    StudioSafetyPreset.OFF -> "NONE"
                }
                appendLine(",")
                appendLine("    safetySettings = listOf(")
                append("        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.$thresholdConst)")
                appendLine()
                append("    )")
            }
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
            if (fewShots.isNotEmpty()) {
                appendLine("val chat = model.startChat(history = listOf(")
                fewShots.forEachIndexed { idx, ex ->
                    appendLine("    content(\"user\") { text(\"${escapeString(ex.userText)}\") },")
                    val comma = if (idx < fewShots.lastIndex) "," else ""
                    appendLine("    content(\"model\") { text(\"${escapeString(ex.modelText)}\") }$comma")
                }
                appendLine("))")
                appendLine("chat.sendMessageStream(\"$escapedPrompt\").collect { chunk ->")
            } else {
                appendLine("model.generateContentStream(\"$escapedPrompt\").collect { chunk ->")
            }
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
        val effectivePrompt = if (config.runMode == StudioRunMode.IMAGE_GEN) effectiveImagePrompt(config, prompt) else prompt
        val escapedPrompt = escapeString(effectivePrompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)
        val fewShots = if (config.runMode != StudioRunMode.IMAGE_GEN) activeFewShots(config) else emptyList()

        return buildString {
            appendLine("from google import genai")
            appendLine("from google.genai import types")
            appendLine()
            appendLine("client = genai.Client()")
            appendLine()
            if (fewShots.isNotEmpty()) {
                appendLine("contents = [")
                fewShots.forEach { ex ->
                    appendLine("    types.Content(role=\"user\", parts=[types.Part.from_text(text=\"${escapeString(ex.userText)}\")]),")
                    appendLine("    types.Content(role=\"model\", parts=[types.Part.from_text(text=\"${escapeString(ex.modelText)}\")]),")
                }
                appendLine("    types.Content(role=\"user\", parts=[types.Part.from_text(text=\"$escapedPrompt\")]),")
                appendLine("]")
                appendLine()
            }
            appendLine("response = client.models.generate_content_stream(")
            appendLine("    model=\"$modelId\",")
            appendLine(if (fewShots.isNotEmpty()) "    contents=contents," else "    contents=\"$escapedPrompt\",")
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
                    if (config.enableFunctionCalling) add("types.Tool(function_declarations=[...])")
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
        val effectivePrompt = if (config.runMode == StudioRunMode.IMAGE_GEN) effectiveImagePrompt(config, prompt) else prompt
        val escapedPrompt = escapeString(effectivePrompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)
        val fewShots = if (config.runMode != StudioRunMode.IMAGE_GEN) activeFewShots(config) else emptyList()

        return buildString {
            appendLine("import { GoogleGenAI } from \"@google/genai\";")
            appendLine()
            appendLine("const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });")
            appendLine()
            appendLine("const response = await ai.models.generateContentStream({")
            appendLine("  model: \"$modelId\",")
            if (fewShots.isNotEmpty()) {
                appendLine("  contents: [")
                fewShots.forEach { ex ->
                    appendLine("    { role: \"user\", parts: [{ text: \"${escapeString(ex.userText)}\" }] },")
                    appendLine("    { role: \"model\", parts: [{ text: \"${escapeString(ex.modelText)}\" }] },")
                }
                appendLine("    { role: \"user\", parts: [{ text: \"$escapedPrompt\" }] },")
                appendLine("  ],")
            } else {
                appendLine("  contents: \"$escapedPrompt\",")
            }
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
                    if (config.enableFunctionCalling) add("{ functionDeclarations: [] }")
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
        val effectivePrompt = if (config.runMode == StudioRunMode.IMAGE_GEN) effectiveImagePrompt(config, prompt) else prompt
        val escapedPrompt = escapeString(effectivePrompt)
        val escapedSys = escapeString(config.systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", config.temperature)
        val topPStr = String.format(Locale.US, "%.2f", config.topP)
        val fewShots = if (config.runMode != StudioRunMode.IMAGE_GEN) activeFewShots(config) else emptyList()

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
                    if (config.enableFunctionCalling) add("{\"functionDeclarations\": []}")
                }
                if (curlTools.isNotEmpty()) {
                    appendLine("    \"tools\": [${curlTools.joinToString(", ")}],")
                }
            }
            if (fewShots.isNotEmpty()) {
                appendLine("    \"contents\": [")
                fewShots.forEach { ex ->
                    appendLine("      {\"role\": \"user\", \"parts\": [{\"text\": \"${escapeString(ex.userText)}\"}]},")
                    appendLine("      {\"role\": \"model\", \"parts\": [{\"text\": \"${escapeString(ex.modelText)}\"}]},")
                }
                appendLine("      {\"role\": \"user\", \"parts\": [{\"text\": \"$escapedPrompt\"}]}")
                appendLine("    ],")
            } else {
                appendLine("    \"contents\": [{\"parts\": [{\"text\": \"$escapedPrompt\"}]}],")
            }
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
