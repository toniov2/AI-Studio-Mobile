package com.example.data

import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.StudioAspectRatio
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioThinkingLevel
import java.util.Locale

enum class CodeLanguage(val label: String, val fenceLang: String) {
    KOTLIN("Kotlin", "kotlin"),
    PYTHON("Python", "python"),
    CURL("cURL", "bash")
}

object CodeSnippetGenerator {
    fun generate(
        language: CodeLanguage,
        model: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String,
        runMode: StudioRunMode,
        schemaFields: List<JsonSchemaField>,
        aspectRatio: StudioAspectRatio,
        samplePrompt: String
    ): String {
        val prompt = samplePrompt.trim().ifEmpty { "Привет! Помоги разобраться с архитектурой приложения." }
        return when (language) {
            CodeLanguage.KOTLIN -> buildKotlinSnippet(
                model, thinkingLevel, temperature, systemInstruction, runMode, schemaFields, aspectRatio, prompt
            )
            CodeLanguage.PYTHON -> buildPythonSnippet(
                model, thinkingLevel, temperature, systemInstruction, runMode, schemaFields, prompt
            )
            CodeLanguage.CURL -> buildCurlSnippet(
                model, temperature, systemInstruction, runMode, prompt
            )
        }
    }

    private fun buildKotlinSnippet(
        model: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String,
        runMode: StudioRunMode,
        schemaFields: List<JsonSchemaField>,
        aspectRatio: StudioAspectRatio,
        prompt: String
    ): String {
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", temperature)

        if (runMode == StudioRunMode.IMAGE_GEN) {
            return buildString {
                appendLine("import com.google.firebase.Firebase")
                appendLine("import com.google.firebase.ai.ai")
                appendLine("import com.google.firebase.ai.type.ImagePart")
                appendLine("import com.google.firebase.ai.type.ResponseModality")
                appendLine("import com.google.firebase.ai.type.generationConfig")
                appendLine()
                appendLine("val imageModel = Firebase.ai.generativeModel(")
                appendLine("    modelName = \"${StudioModelOption.IMAGE_MODEL_ID}\",")
                appendLine("    generationConfig = generationConfig {")
                appendLine("        responseModalities = listOf(ResponseModality.IMAGE, ResponseModality.TEXT)")
                appendLine("    }")
                appendLine(")")
                appendLine()
                appendLine("// Соотношение сторон в студии: ${aspectRatio.label}")
                appendLine("val response = imageModel.generateContent(\"$escapedPrompt\")")
                appendLine("val bitmap = response.candidates.firstOrNull()")
                appendLine("    ?.content?.parts?.filterIsInstance<ImagePart>()")
                appendLine("    ?.firstOrNull()?.image")
            }.trimEnd()
        }

        val safeThinking = model.coerceThinkingLevel(thinkingLevel)
        return buildString {
            appendLine("import com.google.firebase.Firebase")
            appendLine("import com.google.firebase.ai.ai")
            appendLine("import com.google.firebase.ai.type.ThinkingLevel")
            if (runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("import com.google.firebase.ai.type.Schema")
            }
            if (escapedSys.isNotEmpty()) {
                appendLine("import com.google.firebase.ai.type.content")
            }
            appendLine("import com.google.firebase.ai.type.generationConfig")
            appendLine("import com.google.firebase.ai.type.thinkingConfig")
            appendLine()
            if (runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("val responseSchema = Schema.obj(")
                appendLine("    properties = mapOf(")
                val validFields = schemaFields.filter { it.name.isNotBlank() }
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
            appendLine("    modelName = \"${model.modelId}\",")
            appendLine("    generationConfig = generationConfig {")
            appendLine("        temperature = ${tempStr}f")
            if (runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("        responseMimeType = \"application/json\"")
                appendLine("        responseSchema = responseSchema")
                appendLine("        maxOutputTokens = 4096")
            }
            appendLine("        thinkingConfig = thinkingConfig {")
            appendLine("            thinkingLevel = ThinkingLevel.${safeThinking.name}")
            appendLine("        }")
            append("    }")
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

    private fun buildPythonSnippet(
        model: StudioModelOption,
        thinkingLevel: StudioThinkingLevel,
        temperature: Double,
        systemInstruction: String,
        runMode: StudioRunMode,
        schemaFields: List<JsonSchemaField>,
        prompt: String
    ): String {
        val modelId = if (runMode == StudioRunMode.IMAGE_GEN) {
            StudioModelOption.IMAGE_MODEL_ID
        } else {
            model.modelId
        }
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", temperature)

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
            if (escapedSys.isNotEmpty()) {
                appendLine("        system_instruction=\"$escapedSys\",")
            }
            if (runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine("        response_mime_type=\"application/json\",")
                val names = schemaFields.filter { it.name.isNotBlank() }.joinToString(", ") { it.name }
                appendLine("        # Schema fields: $names")
            }
            if (runMode == StudioRunMode.IMAGE_GEN) {
                appendLine("        response_modalities=[\"IMAGE\", \"TEXT\"],")
            } else {
                appendLine("        thinking_config=types.ThinkingConfig(thinking_level=\"${thinkingLevel.name}\"),")
            }
            appendLine("    ),")
            appendLine(")")
            appendLine()
            appendLine("for chunk in response:")
            appendLine("    print(chunk.text or \"\", end=\"\")")
        }.trimEnd()
    }

    private fun buildCurlSnippet(
        model: StudioModelOption,
        temperature: Double,
        systemInstruction: String,
        runMode: StudioRunMode,
        prompt: String
    ): String {
        val modelId = if (runMode == StudioRunMode.IMAGE_GEN) {
            StudioModelOption.IMAGE_MODEL_ID
        } else {
            model.modelId
        }
        val escapedPrompt = escapeString(prompt)
        val escapedSys = escapeString(systemInstruction.trim())
        val tempStr = String.format(Locale.US, "%.2f", temperature)

        return buildString {
            appendLine("curl -s \"https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=\$GEMINI_API_KEY\" \\")
            appendLine("  -H \"Content-Type: application/json\" \\")
            appendLine("  -d '{")
            if (escapedSys.isNotEmpty()) {
                appendLine("    \"systemInstruction\": {\"parts\": [{\"text\": \"$escapedSys\"}]},")
            }
            appendLine("    \"contents\": [{\"parts\": [{\"text\": \"$escapedPrompt\"}]}],")
            appendLine("    \"generationConfig\": {")
            append("      \"temperature\": $tempStr")
            if (runMode == StudioRunMode.STRUCTURED_JSON) {
                appendLine(",")
                appendLine("      \"responseMimeType\": \"application/json\"")
            } else if (runMode == StudioRunMode.IMAGE_GEN) {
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
