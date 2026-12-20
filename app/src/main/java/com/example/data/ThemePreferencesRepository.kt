package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.BookmarkedReply
import com.example.model.CustomFunctionDef
import com.example.model.DictationLanguage
import com.example.model.FewShotExample
import com.example.model.SavedGoogleAccount
import com.example.model.StudioUsageStats
import com.example.model.TokenUsageSummary
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.studioPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_studio_preferences"
)

@Immutable
data class AppRootThemePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorsEnabled: Boolean = true,
    val ambientBlurEnabled: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM
)

@Immutable
data class StudioUserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorsEnabled: Boolean = true,
    val ambientBlurEnabled: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val dictationLanguage: DictationLanguage = DictationLanguage.AUTO,
    val pinnedSessionIds: Set<String> = emptySet(),
    val ttsSpeed: Float = 1.0f,
    val autoSpeakReplies: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val compactDensity: Boolean = false,
    val fewShotExamples: List<FewShotExample> = emptyList(),
    val customFunctions: List<CustomFunctionDef> = emptyList(),
    val savedAccounts: List<SavedGoogleAccount> = emptyList(),
    val bookmarkedReplies: List<BookmarkedReply> = emptyList()
)

private class RawJsonCache<T>(private val parser: (String) -> List<T>) {
    @Volatile
    private var lastRaw: String? = null
    @Volatile
    private var lastValue: List<T> = emptyList()

    fun get(raw: String?): List<T> {
        if (raw.isNullOrBlank()) {
            lastRaw = null
            lastValue = emptyList()
            return emptyList()
        }
        val cachedRaw = lastRaw
        if (cachedRaw == raw) return lastValue
        val parsed = parser(raw)
        lastRaw = raw
        lastValue = parsed
        return parsed
    }
}

class ThemePreferencesRepository(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val dynamicColorsKey = booleanPreferencesKey("dynamic_colors_enabled")
    private val ambientBlurKey = booleanPreferencesKey("ambient_blur_enabled")
    private val appLanguageKey = stringPreferencesKey("app_language")
    private val dictationLangKey = stringPreferencesKey("dictation_language")
    private val pinnedSessionsKey = stringSetPreferencesKey("pinned_session_ids")
    private val ttsSpeedKey = floatPreferencesKey("tts_speed")
    private val autoSpeakKey = booleanPreferencesKey("auto_speak_replies")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val compactDensityKey = booleanPreferencesKey("compact_density")
    private val fewShotKey = stringPreferencesKey("few_shot_examples_json")
    private val customFunctionsKey = stringPreferencesKey("custom_functions_json")
    private val savedAccountsKey = stringPreferencesKey("saved_google_accounts_json")
    private val bookmarksKey = stringPreferencesKey("bookmarked_replies_json")
    private val usageStatsKey = stringPreferencesKey("studio_usage_stats_json")

    private val fewShotCache = RawJsonCache(::decodeFewShotExamples)
    private val customFunctionsCache = RawJsonCache(::decodeCustomFunctions)
    private val savedAccountsCache = RawJsonCache(::decodeSavedAccounts)
    private val bookmarksCache = RawJsonCache(::decodeBookmarkedReplies)

    val rootThemePreferences: Flow<AppRootThemePreferences> = context.studioPrefsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            AppRootThemePreferences(
                themeMode = ThemeMode.fromName(prefs[themeModeKey]),
                dynamicColorsEnabled = prefs[dynamicColorsKey] ?: true,
                ambientBlurEnabled = prefs[ambientBlurKey] ?: true,
                appLanguage = AppLanguage.fromName(prefs[appLanguageKey])
            )
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val themeMode: Flow<ThemeMode> = context.studioPrefsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> ThemeMode.fromName(prefs[themeModeKey]) }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val dynamicColorsEnabled: Flow<Boolean> = context.studioPrefsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs -> prefs[dynamicColorsKey] ?: true }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val userPreferences: Flow<StudioUserPreferences> = context.studioPrefsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            StudioUserPreferences(
                themeMode = ThemeMode.fromName(prefs[themeModeKey]),
                dynamicColorsEnabled = prefs[dynamicColorsKey] ?: true,
                ambientBlurEnabled = prefs[ambientBlurKey] ?: true,
                appLanguage = AppLanguage.fromName(prefs[appLanguageKey]),
                dictationLanguage = DictationLanguage.fromName(prefs[dictationLangKey]),
                pinnedSessionIds = prefs[pinnedSessionsKey].orEmpty(),
                ttsSpeed = (prefs[ttsSpeedKey] ?: 1.0f).coerceIn(0.75f, 1.6f),
                autoSpeakReplies = prefs[autoSpeakKey] ?: false,
                hapticsEnabled = prefs[hapticsKey] ?: true,
                compactDensity = prefs[compactDensityKey] ?: false,
                fewShotExamples = fewShotCache.get(prefs[fewShotKey]),
                customFunctions = customFunctionsCache.get(prefs[customFunctionsKey]),
                savedAccounts = savedAccountsCache.get(prefs[savedAccountsKey]),
                bookmarkedReplies = bookmarksCache.get(prefs[bookmarksKey])
            )
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    val usageStats: Flow<StudioUsageStats> = context.studioPrefsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            val decoded = decodeUsageStats(prefs[usageStatsKey])
            val today = todayDateKey()
            if (decoded.dateKey.isNotBlank() && decoded.dateKey != today) {
                StudioUsageStats(
                    dateKey = today,
                    totalLifetimeRequests = decoded.totalLifetimeRequests
                )
            } else if (decoded.dateKey.isBlank()) {
                decoded.copy(dateKey = today)
            } else {
                decoded
            }
        }
        .distinctUntilChanged()
        .flowOn(Dispatchers.Default)

    suspend fun setThemeMode(mode: ThemeMode) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[themeModeKey] = mode.name
            }
        }
    }

    suspend fun setDynamicColorsEnabled(enabled: Boolean) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[dynamicColorsKey] = enabled
            }
        }
    }

    suspend fun setAmbientBlurEnabled(enabled: Boolean) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[ambientBlurKey] = enabled
            }
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[appLanguageKey] = language.name
            }
        }
    }

    suspend fun setDictationLanguage(language: DictationLanguage) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[dictationLangKey] = language.name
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

    suspend fun upsertSavedAccount(account: SavedGoogleAccount) {
        if (account.uid.isBlank()) return
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val existing = decodeSavedAccounts(prefs[savedAccountsKey])
                    .filterNot { it.uid == account.uid || (account.email.isNotBlank() && it.email.equals(account.email, ignoreCase = true)) }
                val updated = (listOf(account) + existing)
                    .sortedByDescending { it.lastActiveEpochMs }
                    .take(8)
                prefs[savedAccountsKey] = encodeSavedAccounts(updated)
            }
        }
    }

    suspend fun removeSavedAccount(uid: String) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val updated = decodeSavedAccounts(prefs[savedAccountsKey]).filterNot { it.uid == uid }
                prefs[savedAccountsKey] = encodeSavedAccounts(updated)
            }
        }
    }

    suspend fun addBookmarkedReply(reply: BookmarkedReply) {
        if (reply.fullText.isBlank()) return
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val existing = decodeBookmarkedReplies(prefs[bookmarksKey])
                    .filterNot { it.fullText == reply.fullText }
                val updated = (listOf(reply) + existing).take(30)
                prefs[bookmarksKey] = encodeBookmarkedReplies(updated)
            }
        }
    }

    suspend fun deleteBookmarkedReply(replyId: String) {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val updated = decodeBookmarkedReplies(prefs[bookmarksKey]).filterNot { it.id == replyId }
                prefs[bookmarksKey] = encodeBookmarkedReplies(updated)
            }
        }
    }

    suspend fun recordAiUsage(
        modelId: String,
        tokenUsage: TokenUsageSummary?,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (modelId.isBlank()) return
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val current = decodeUsageStats(prefs[usageStatsKey])
                val updated = applyUsageIncrement(current, modelId, tokenUsage, nowMs, todayDateKey(nowMs))
                prefs[usageStatsKey] = encodeUsageStats(updated)
            }
        }
    }

    suspend fun resetTodayUsageStats() {
        runCatching {
            context.studioPrefsDataStore.edit { prefs ->
                val current = decodeUsageStats(prefs[usageStatsKey])
                val reset = StudioUsageStats(
                    dateKey = todayDateKey(),
                    totalLifetimeRequests = current.totalLifetimeRequests
                )
                prefs[usageStatsKey] = encodeUsageStats(reset)
            }
        }
    }

    companion object {
        fun todayDateKey(epochMs: Long = System.currentTimeMillis()): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMs))
        }

        fun applyUsageIncrement(
            current: StudioUsageStats,
            modelId: String,
            tokenUsage: TokenUsageSummary?,
            nowMs: Long,
            todayKey: String = todayDateKey(nowMs)
        ): StudioUsageStats {
            val base = if (current.dateKey == todayKey) {
                current
            } else {
                StudioUsageStats(
                    dateKey = todayKey,
                    totalLifetimeRequests = current.totalLifetimeRequests
                )
            }
            val cutoff = nowMs - 60_000L
            val recent = (base.recentRequestTimestampsMs.filter { it >= cutoff } + nowMs).takeLast(60)
            val promptTok = (tokenUsage?.promptTokens ?: 0).coerceAtLeast(0).toLong()
            val outTok = ((tokenUsage?.candidatesTokens ?: 0) + (tokenUsage?.thoughtsTokens ?: 0)).coerceAtLeast(0).toLong()
            val totalTok = (tokenUsage?.totalTokens ?: 0).coerceAtLeast(0).toLong().let {
                if (it > 0L) it else promptTok + outTok
            }
            val nextReqByModel = base.requestsByModel.toMutableMap().apply {
                this[modelId] = (this[modelId] ?: 0) + 1
            }
            val nextTokByModel = base.tokensByModel.toMutableMap().apply {
                this[modelId] = (this[modelId] ?: 0L) + totalTok
            }
            return base.copy(
                dateKey = todayKey,
                requestsToday = base.requestsToday + 1,
                tokensToday = base.tokensToday + totalTok,
                promptTokensToday = base.promptTokensToday + promptTok,
                outputTokensToday = base.outputTokensToday + outTok,
                recentRequestTimestampsMs = recent,
                requestsByModel = nextReqByModel,
                tokensByModel = nextTokByModel,
                totalLifetimeRequests = base.totalLifetimeRequests + 1
            )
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

    private fun encodeSavedAccounts(accounts: List<SavedGoogleAccount>): String {
        val arr = JSONArray()
        accounts.take(8).forEach { acc ->
            arr.put(JSONObject().apply {
                put("uid", acc.uid)
                put("email", acc.email)
                put("displayName", acc.displayName)
                if (!acc.photoUrl.isNullOrBlank()) put("photoUrl", acc.photoUrl)
                put("lastActiveEpochMs", acc.lastActiveEpochMs)
            })
        }
        return arr.toString()
    }

    private fun decodeSavedAccounts(raw: String?): List<SavedGoogleAccount> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val uid = obj.optString("uid")
                if (uid.isBlank()) return@mapNotNull null
                SavedGoogleAccount(
                    uid = uid,
                    email = obj.optString("email"),
                    displayName = obj.optString("displayName"),
                    photoUrl = obj.optString("photoUrl").takeIf { it.isNotBlank() },
                    lastActiveEpochMs = obj.optLong("lastActiveEpochMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeBookmarkedReplies(replies: List<BookmarkedReply>): String {
        val arr = JSONArray()
        replies.take(30).forEach { rep ->
            arr.put(JSONObject().apply {
                put("id", rep.id)
                put("title", rep.title)
                put("fullText", rep.fullText.take(12_000))
                put("modelId", rep.modelId)
                put("savedAtEpochMs", rep.savedAtEpochMs)
            })
        }
        return arr.toString()
    }

    private fun decodeBookmarkedReplies(raw: String?): List<BookmarkedReply> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val fullText = obj.optString("fullText")
                if (fullText.isBlank()) return@mapNotNull null
                BookmarkedReply(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = obj.optString("title", "Сохраненный ответ"),
                    fullText = fullText,
                    modelId = obj.optString("modelId"),
                    savedAtEpochMs = obj.optLong("savedAtEpochMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeUsageStats(stats: StudioUsageStats): String {
        return JSONObject().apply {
            put("dateKey", stats.dateKey)
            put("requestsToday", stats.requestsToday)
            put("tokensToday", stats.tokensToday)
            put("promptTokensToday", stats.promptTokensToday)
            put("outputTokensToday", stats.outputTokensToday)
            put("totalLifetimeRequests", stats.totalLifetimeRequests)
            put("recentRequestTimestampsMs", JSONArray().apply {
                stats.recentRequestTimestampsMs.forEach { put(it) }
            })
            put("requestsByModel", JSONObject().apply {
                stats.requestsByModel.forEach { (k, v) -> put(k, v) }
            })
            put("tokensByModel", JSONObject().apply {
                stats.tokensByModel.forEach { (k, v) -> put(k, v) }
            })
        }.toString()
    }

    private fun decodeUsageStats(raw: String?): StudioUsageStats {
        if (raw.isNullOrBlank()) return StudioUsageStats(dateKey = todayDateKey())
        return runCatching {
            val obj = JSONObject(raw)
            val recentArr = obj.optJSONArray("recentRequestTimestampsMs")
            val recent = if (recentArr != null) {
                (0 until recentArr.length()).map { recentArr.optLong(it, 0L) }.filter { it > 0L }
            } else emptyList()
            val reqObj = obj.optJSONObject("requestsByModel")
            val reqMap = buildMap<String, Int> {
                reqObj?.keys()?.forEach { key -> put(key, reqObj.optInt(key, 0)) }
            }
            val tokObj = obj.optJSONObject("tokensByModel")
            val tokMap = buildMap<String, Long> {
                tokObj?.keys()?.forEach { key -> put(key, tokObj.optLong(key, 0L)) }
            }
            StudioUsageStats(
                dateKey = obj.optString("dateKey"),
                requestsToday = obj.optInt("requestsToday", 0),
                tokensToday = obj.optLong("tokensToday", 0L),
                promptTokensToday = obj.optLong("promptTokensToday", 0L),
                outputTokensToday = obj.optLong("outputTokensToday", 0L),
                recentRequestTimestampsMs = recent,
                requestsByModel = reqMap,
                tokensByModel = tokMap,
                totalLifetimeRequests = obj.optInt("totalLifetimeRequests", 0)
            )
        }.getOrDefault(StudioUsageStats(dateKey = todayDateKey()))
    }
}
