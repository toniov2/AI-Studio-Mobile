package com.example.data

import com.example.model.BuiltinToolId
import com.example.model.ChatMessage
import com.example.model.CustomFunctionDef
import com.example.model.ToolCallTrace
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.Schema
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.random.Random

data class WorkspaceRuntimeSnapshot(
    val modelId: String,
    val thinkingLevel: String,
    val temperature: Double,
    val topP: Double,
    val maxOutputTokens: Int,
    val runMode: String,
    val messageCount: Int,
    val activeTools: List<String>
)

object StudioToolsEngine {

    fun buildFunctionDeclarations(
        enabledBuiltins: Set<BuiltinToolId>,
        customFunctions: List<CustomFunctionDef>
    ): List<FunctionDeclaration> {
        val declarations = mutableListOf<FunctionDeclaration>()

        if (BuiltinToolId.DATETIME in enabledBuiltins) {
            declarations.add(
                FunctionDeclaration(
                    name = BuiltinToolId.DATETIME.functionName,
                    description = "Возвращает текущую локальную дату, время, день недели и часовой пояс устройства пользователя.",
                    parameters = emptyMap(),
                    optionalParameters = emptyList()
                )
            )
        }

        if (BuiltinToolId.CALCULATOR in enabledBuiltins) {
            declarations.add(
                FunctionDeclaration(
                    name = BuiltinToolId.CALCULATOR.functionName,
                    description = "Вычисляет математическое выражение с высокой точностью. Поддерживает + - * / % ^, скобки, sqrt(), sin(), cos(), tan(), log(), ln(), abs(), round(), pi, e.",
                    parameters = mapOf(
                        "expression" to Schema.string(description = "Математическое выражение, например: (150000 * 1.18^3) + sqrt(144)")
                    ),
                    optionalParameters = emptyList()
                )
            )
        }

        if (BuiltinToolId.RANDOM_UUID in enabledBuiltins) {
            declarations.add(
                FunctionDeclaration(
                    name = BuiltinToolId.RANDOM_UUID.functionName,
                    description = "Генерирует новый UUID v4 и случайное целое число в заданном диапазоне [min, max].",
                    parameters = mapOf(
                        "min" to Schema.integer(description = "Нижняя граница диапазона (по умолчанию 1)"),
                        "max" to Schema.integer(description = "Верхняя граница диапазона (по умолчанию 100)")
                    ),
                    optionalParameters = listOf("min", "max")
                )
            )
        }

        if (BuiltinToolId.WORKSPACE_INFO in enabledBuiltins) {
            declarations.add(
                FunctionDeclaration(
                    name = BuiltinToolId.WORKSPACE_INFO.functionName,
                    description = "Возвращает текущие параметры рабочего пространства AI Studio: активную модель, температуру, режим и количество сообщений.",
                    parameters = emptyMap(),
                    optionalParameters = emptyList()
                )
            )
        }

        if (BuiltinToolId.CHAT_SEARCH in enabledBuiltins) {
            declarations.add(
                FunctionDeclaration(
                    name = BuiltinToolId.CHAT_SEARCH.functionName,
                    description = "Ищет сообщения в текущем диалоге по ключевому слову или фразе.",
                    parameters = mapOf(
                        "query" to Schema.string(description = "Ключевое слово или фраза для поиска по истории чата")
                    ),
                    optionalParameters = emptyList()
                )
            )
        }

        customFunctions.filter { it.enabled && it.name.isNotBlank() }.forEach { custom ->
            val safeName = sanitizeFunctionName(custom.name)
            val paramKey = custom.paramName.trim().ifBlank { "input" }
            declarations.add(
                FunctionDeclaration(
                    name = safeName,
                    description = custom.description.ifBlank { "Пользовательская функция $safeName" },
                    parameters = mapOf(
                        paramKey to Schema.string(
                            description = custom.paramDescription.ifBlank { "Параметр функции" }
                        )
                    ),
                    optionalParameters = listOf(paramKey)
                )
            )
        }

        return declarations
    }

    fun executeFunctionCall(
        call: FunctionCallPart,
        historyMessages: List<ChatMessage>,
        snapshot: WorkspaceRuntimeSnapshot,
        customFunctions: List<CustomFunctionDef>
    ): Pair<FunctionResponsePart, ToolCallTrace> {
        val argsMap = call.args
        val argsJson = buildJsonObject {
            argsMap.forEach { (k, v) -> put(k, v) }
        }.toString()

        val resultObject: JsonObject = when (call.name) {
            BuiltinToolId.DATETIME.functionName -> {
                val now = Date()
                val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US)
                val readableFmt = SimpleDateFormat("EEEE, d MMMM yyyy, HH:mm:ss", Locale.forLanguageTag("ru-RU"))
                val tz = TimeZone.getDefault()
                buildJsonObject {
                    put("iso", isoFmt.format(now))
                    put("formatted", readableFmt.format(now))
                    put("timezoneId", tz.id)
                    put("locale", Locale.getDefault().toLanguageTag())
                }
            }

            BuiltinToolId.CALCULATOR.functionName -> {
                val expr = extractStringArg(argsMap, "expression").orEmpty()
                val evalResult = MathExpressionEvaluator.evaluate(expr)
                evalResult.fold(
                    onSuccess = { value ->
                        val formatted = if (value % 1.0 == 0.0 && abs(value) < 1e15) {
                            value.toLong().toString()
                        } else {
                            String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
                        }
                        buildJsonObject {
                            put("expression", expr)
                            put("result", formatted)
                            put("numericValue", value)
                        }
                    },
                    onFailure = { err ->
                        buildJsonObject {
                            put("expression", expr)
                            put("error", err.message ?: "Ошибка вычисления")
                        }
                    }
                )
            }

            BuiltinToolId.RANDOM_UUID.functionName -> {
                val min = extractLongArg(argsMap, "min") ?: 1L
                val max = extractLongArg(argsMap, "max") ?: 100L
                val safeMin = minOf(min, max)
                val safeMax = maxOf(min, max).coerceAtMost(safeMin + 1_000_000_000L)
                val number = if (safeMin == safeMax) safeMin else Random.nextLong(safeMin, safeMax + 1L)
                buildJsonObject {
                    put("uuid", UUID.randomUUID().toString())
                    put("randomNumber", number)
                    put("range", "$safeMin..$safeMax")
                }
            }

            BuiltinToolId.WORKSPACE_INFO.functionName -> {
                buildJsonObject {
                    put("modelId", snapshot.modelId)
                    put("thinkingLevel", snapshot.thinkingLevel)
                    put("temperature", snapshot.temperature)
                    put("topP", snapshot.topP)
                    put("maxOutputTokens", snapshot.maxOutputTokens)
                    put("runMode", snapshot.runMode)
                    put("messageCount", snapshot.messageCount)
                    put("activeTools", buildJsonArray {
                        snapshot.activeTools.forEach { add(JsonPrimitive(it)) }
                    })
                }
            }

            BuiltinToolId.CHAT_SEARCH.functionName -> {
                val query = extractStringArg(argsMap, "query").orEmpty().trim()
                val matches = if (query.isBlank()) {
                    emptyList()
                } else {
                    historyMessages.filter {
                        it.text.contains(query, ignoreCase = true)
                    }.takeLast(6)
                }
                buildJsonObject {
                    put("query", query)
                    put("matchCount", matches.size)
                    put("matches", buildJsonArray {
                        matches.forEach { msg ->
                            add(buildJsonObject {
                                put("role", msg.role)
                                put("snippet", msg.text.take(280))
                            })
                        }
                    })
                }
            }

            else -> {
                val matchedCustom = customFunctions.firstOrNull {
                    it.enabled && sanitizeFunctionName(it.name) == call.name
                }
                if (matchedCustom != null) {
                    parseJsonObjectOrWrap(matchedCustom.mockResponseJson, argsJson)
                } else {
                    buildJsonObject {
                        put("error", "Функция '${call.name}' не зарегистрирована в студии.")
                    }
                }
            }
        }

        val responsePart = FunctionResponsePart(
            name = call.name,
            response = resultObject,
            id = call.id
        )
        val trace = ToolCallTrace(
            name = call.name,
            argsJson = argsJson,
            resultJson = resultObject.toString()
        )
        return responsePart to trace
    }

    fun sanitizeFunctionName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_]"), "_")
        if (cleaned.isEmpty()) return "custom_function"
        return if (cleaned.first().isDigit()) "fn_$cleaned" else cleaned.take(48)
    }

    private fun extractStringArg(args: Map<String, JsonElement>, key: String): String? {
        val element = args[key] ?: return null
        return when (element) {
            is JsonPrimitive -> element.content
            is JsonNull -> null
            else -> element.toString()
        }
    }

    private fun extractLongArg(args: Map<String, JsonElement>, key: String): Long? {
        val raw = extractStringArg(args, key) ?: return null
        return raw.toLongOrNull() ?: raw.toDoubleOrNull()?.toLong()
    }

    private fun parseJsonObjectOrWrap(rawJson: String, inputArgsJson: String): JsonObject {
        return try {
            val orgObj = org.json.JSONObject(rawJson.trim())
            orgJsonToKotlinx(orgObj)
        } catch (_: Exception) {
            buildJsonObject {
                put("output", rawJson.trim())
                put("receivedArgs", inputArgsJson)
            }
        }
    }

    private fun orgJsonToKotlinx(obj: org.json.JSONObject): JsonObject {
        return buildJsonObject {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                put(key, orgAnyToElement(obj.opt(key)))
            }
        }
    }

    private fun orgAnyToElement(value: Any?): JsonElement = when (value) {
        null, org.json.JSONObject.NULL -> JsonNull
        is Boolean -> JsonPrimitive(value)
        is Number -> JsonPrimitive(value)
        is org.json.JSONObject -> orgJsonToKotlinx(value)
        is org.json.JSONArray -> JsonArray((0 until value.length()).map { orgAnyToElement(value.opt(it)) })
        else -> JsonPrimitive(value.toString())
    }
}

object MathExpressionEvaluator {
    fun evaluate(expression: String): Result<Double> {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Пустое выражение"))
        }
        return try {
            val parser = Parser(trimmed)
            val value = parser.parse()
            if (value.isNaN() || value.isInfinite()) {
                Result.failure(ArithmeticException("Недопустимое числовое значение"))
            } else {
                Result.success(value)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private class Parser(private val str: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            pos++
            ch = if (pos < str.length) str[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code || ch == '\t'.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            while (ch == ' '.code || ch == '\t'.code) nextChar()
            if (pos < str.length) {
                throw IllegalArgumentException("Неожиданный символ: '${ch.toChar()}'")
            }
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                when {
                    eat('*'.code) -> x *= parsePower()
                    eat('/'.code) -> {
                        val denom = parsePower()
                        if (denom == 0.0) throw ArithmeticException("Деление на ноль")
                        x /= denom
                    }
                    eat('%'.code) -> {
                        val denom = parsePower()
                        if (denom == 0.0) throw ArithmeticException("Деление на ноль")
                        x %= denom
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseFactor()
            return if (eat('^'.code)) {
                base.pow(parsePower())
            } else {
                base
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Отсутствует закрывающая скобка ')'")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                val token = str.substring(startPos, pos)
                x = token.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Некорректное число: '$token'")
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code || ch in '0'.code..'9'.code) {
                    nextChar()
                }
                val ident = str.substring(startPos, pos).lowercase(Locale.US)
                x = when (ident) {
                    "pi" -> Math.PI
                    "e" -> Math.E
                    else -> {
                        if (!eat('('.code)) {
                            throw IllegalArgumentException("Неизвестная константа: $ident")
                        }
                        val arg = parseExpression()
                        if (!eat(')'.code)) {
                            throw IllegalArgumentException("Ожидалась ')' после $ident(...)")
                        }
                        when (ident) {
                            "sqrt" -> {
                                if (arg < 0.0) throw ArithmeticException("Корень из отрицательного числа")
                                sqrt(arg)
                            }
                            "sin" -> sin(arg)
                            "cos" -> cos(arg)
                            "tan" -> tan(arg)
                            "abs" -> abs(arg)
                            "round" -> round(arg)
                            "floor" -> floor(arg)
                            "ceil" -> ceil(arg)
                            "ln" -> ln(arg)
                            "log" -> log10(arg)
                            else -> throw IllegalArgumentException("Неизвестная функция: $ident")
                        }
                    }
                }
            } else {
                throw IllegalArgumentException("Ошибка синтаксиса выражения около позиции $pos")
            }
            return x
        }
    }
}
