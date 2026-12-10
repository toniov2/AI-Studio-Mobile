package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomFunctionDef
import com.example.model.FewShotExample
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

private val Context.studioPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_studio_preferences"
)

data class StudioUserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val pinnedSessionIds: Set<String> = emptySet(),
    val ttsSpeed: Float = 1.0f,
    val autoSpeakReplies: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val compactDensity: Boolean = false,
    val fewShotExamples: List<FewShotExample> = emptyList(),
    val customFunctions: List<CustomFunctionDef> = emptyList()
)

class ThemePreferencesRepository(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val pinnedSessionsKey = stringSetPreferencesKey("pinned_session_ids")
    private val ttsSpeedKey = floatPreferencesKey("tts_speed")
    private val autoSpeakKey = booleanPreferencesKey("auto_speak_replies")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val compactDensityKey = booleanPreferencesKey("compact_density")
    private val fewShotKey = stringPreferencesKey("few_shot_examples_json")
    private val customFunctionsKey = stringPreferencesKey("custom_functions_json")

    val themeMode: Flow<ThemeMode> = context.studioPrefsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            ThemeMode.fromName(prefs[themeModeKey])
        }

    val userPreferences: Flow<StudioUserPreferences> = context.studioPrefsDataStore.data
        .catch { _ ->
            emit(emptyPreferences())
        }
        .map { prefs ->
            StudioUserPreferences(
                themeMode = ThemeMode.fromName(prefs[themeModeKey]),
                pinnedSessionIds = prefs[pinnedSessionsKey].orEmpty(),
                ttsSpeed = (prefs[ttsSpeedKey] ?: 1.0f).coerceIn(0.75f, 1.6f),
                autoSpeakReplies = prefs[autoSpeakKey] ?: false,
                hapticsEnabled = prefs[hapticsKey] ?: true,
                compactDensity = prefs[compactDensityKey] ?: false,
                fewShotExamples = decodeFewShotExamples(prefs[fewShotKey]),
                customFunctions = decodeCustomFunctions(prefs[customFunctionsKey])
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[themeModeKey] = mode.name
            }
        }
    }

    suspend fun togglePinnedSession(sessionId: String) {
        if (sessionId.isBlank()) return
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val current = prefs[pinnedSessionsKey].orEmpty().toMutableSet()
                if (sessionId in current) current.remove(sessionId) else current.add(sessionId)
                prefs[pinnedSessionsKey] = current
            }
        }
    }

    suspend fun setTtsSpeed(speed: Float) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[ttsSpeedKey] = speed.coerceIn(0.75f, 1.6f)
            }
        }
    }

    suspend fun setAutoSpeakReplies(enabled: Boolean) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[autoSpeakKey] = enabled
            }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[hapticsKey] = enabled
            }
        }
    }

    suspend fun setCompactDensity(enabled: Boolean) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[compactDensityKey] = enabled
            }
        }
    }

    suspend fun saveFewShotExamples(examples: List<FewShotExample>) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[fewShotKey] = encodeFewShotExamples(examples)
            }
        }
    }

    suspend fun saveCustomFunctions(functions: List<CustomFunctionDef>) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[customFunctionsKey] = encodeCustomFunctions(functions)
            }
        }
    }

    private fun encodeFewShotExamples(examples: List<FewShotExample>): String {
        val arr = JSONArray()
        examples.take(16).forEach { ex ->
            arr.put(JSONObject().apply {
                put("id", ex.id)
                put("userText", ex.userText)
                put("modelText", ex.modelText)
                put("enabled", ex.enabled)
            })
        }
        return arr.toString()
    }

    private fun decodeFewShotExamples(raw: String?): List<FewShotExample> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                FewShotExample(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    userText = obj.optString("userText"),
                    modelText = obj.optString("modelText"),
                    enabled = obj.optBoolean("enabled", true)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomFunctions(functions: List<CustomFunctionDef>): String {
        val arr = JSONArray()
        functions.take(12).forEach { fn ->
            arr.put(JSONObject().apply {
                put("id", fn.id)
                put("name", fn.name)
                put("description", fn.description)
                put("paramName", fn.paramName)
                put("paramDescription", fn.paramDescription)
                put("mockResponseJson", fn.mockResponseJson)
                put("enabled", fn.enabled)
            })
        }
        return arr.toString()
    }

    private fun decodeCustomFunctions(raw: String?): List<CustomFunctionDef> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                CustomFunctionDef(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    name = obj.optString("name"),
                    description = obj.optString("description"),
                    paramName = obj.optString("paramName", "query"),
                    paramDescription = obj.optString("paramDescription", "Параметр"),
                    mockResponseJson = obj.optString("mockResponseJson", "{\"status\":\"ok\"}"),
                    enabled = obj.optBoolean("enabled", true)
                )
            }
        }.getOrDefault(emptyList())
    }
}
