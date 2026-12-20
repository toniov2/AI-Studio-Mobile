package com.example.security

import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val APPCHECK_STORE_PREFIX = "com.google.firebase.appcheck.store."
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val DEBUG_FROM_INTENT_KEY = "com.example.appcheck.DEBUG_TOKEN_FROM_INTENT"
private const val CUSTOM_PREFS_NAME = "com.example.appcheck.CUSTOM_PREFS"
private const val KEY_PROVIDER_MODE = "provider_mode"
private const val KEY_LAST_INSTALLED_MODE = "last_installed_mode"
private const val KEY_LAST_STATUS = "last_status"
private const val KEY_LAST_ERROR = "last_error"
private const val KEY_LAST_REFRESH_AT = "last_refresh_at"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

// Firebase App Check emits Base64("{\"error\":\"UNKNOWN_ERROR\"}") = "eyJlcnJvciI..." when attestation fails internally.
private const val DUMMY_ERROR_TOKEN_PREFIX = "eyJlcnJvciI"
internal const val APP_CHECK_RECOVERY_COOLDOWN_MS = 25_000L
internal const val APP_CHECK_RATE_LIMIT_COOLDOWN_MS = 60_000L

@Volatile
private var installedProcessSignature: String? = null
@Volatile
private var lastRecoveryAttemptMs: Long = 0L
@Volatile
private var rateLimitedUntilMs: Long = 0L
private val appCheckInitLock = Any()
@Volatile
private var appCheckInitDeferred: CompletableDeferred<Unit>? = null
private val appCheckRecoveryMutex = Mutex()

/**
 * Pure helper to determine whether a forced App Check recovery pass is permitted outside cooldown.
 */
internal fun shouldAttemptAppCheckRecovery(
    nowMs: Long,
    lastAttemptMs: Long,
    rateLimitUntilMs: Long = 0L,
    cooldownMs: Long = APP_CHECK_RECOVERY_COOLDOWN_MS
): Boolean {
    if (nowMs < rateLimitUntilMs) return false
    if (lastAttemptMs <= 0L) return true
    return (nowMs - lastAttemptMs) >= cooldownMs
}

/**
 * Detects Firebase App Check / backend throttling messages that must NOT be immediately retried.
 */
internal fun isAppCheckRateLimitedError(message: String?): Boolean {
    if (message.isNullOrBlank()) return false
    val lower = message.lowercase()
    return "too many attempts" in lower ||
        "too_many_requests" in lower ||
        "too many requests" in lower ||
        "resource_exhausted" in lower ||
        "quota_exceeded" in lower ||
        "rate limit" in lower ||
        "429" in lower
}

enum class AppCheckProviderMode(val label: String, val subtitle: String) {
    RECAPTCHA_AUTO(
        label = "reCAPTCHA Enterprise (Авто)",
        subtitle = "Стандартный режим для обычных устройств с Google Play"
    ),
    DEBUG_TOKEN_MANUAL(
        label = "Debug Token (Для тестов)",
        subtitle = "Для устройств без reCAPTCHA/Play — требует добавить UUID в Firebase Console"
    );

    companion object {
        fun fromName(raw: String?): AppCheckProviderMode =
            entries.firstOrNull { it.name == raw } ?: RECAPTCHA_AUTO
    }
}

data class AppCheckDiagnosticStatus(
    val activeProviderLabel: String,
    val providerMode: AppCheckProviderMode,
    val recaptchaSiteKeyPresent: Boolean,
    val isIntentDebugToken: Boolean,
    val localDebugUuid: String?,
    val lastStatusText: String,
    val lastErrorText: String?,
    val lastRefreshEpochMs: Long
)

/**
 * Validates that [token] is a genuine 3-part Firebase App Check JWT (not empty, not Firebase's
 * Base64 dummy error payload `eyJlcnJvciI...`, and not expired).
 */
fun isValidAppCheckJwt(
    token: String?,
    expireTimeMillis: Long = Long.MAX_VALUE,
    nowMs: Long = System.currentTimeMillis()
): Boolean {
    val trimmed = token?.trim().orEmpty()
    if (trimmed.isEmpty()) return false
    if (trimmed.startsWith(DUMMY_ERROR_TOKEN_PREFIX)) return false
    val segments = trimmed.split('.')
    if (segments.size != 3 || segments.any { it.isBlank() }) return false
    if (expireTimeMillis in 1..nowMs) return false
    return true
}

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).trim().takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
        null
    }
}

fun getAppCheckProviderMode(context: Context): AppCheckProviderMode {
    val prefs = context.applicationContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    return AppCheckProviderMode.fromName(prefs.getString(KEY_PROVIDER_MODE, null))
}

fun getLastAppCheckDiagnosticError(context: Context): String? {
    val prefs = context.applicationContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString(KEY_LAST_ERROR, null)?.takeIf { it.isNotBlank() }
}

fun setAppCheckProviderMode(context: Context, mode: AppCheckProviderMode) {
    val appContext = context.applicationContext
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    customPrefs.edit()
        .putString(KEY_PROVIDER_MODE, mode.name)
        .remove(KEY_LAST_INSTALLED_MODE)
        .remove(KEY_LAST_ERROR)
        .commit()

    runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = appContext.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        debugPrefs.edit().putBoolean(DEBUG_FROM_INTENT_KEY, false).commit()
        clearCachedTokenStore(appContext, persistenceKey)
        installedProcessSignature = null
        lastRecoveryAttemptMs = 0L
        rateLimitedUntilMs = 0L
        installActiveProviderFactory(appContext, persistenceKey, forceReinstall = true)
    }
}

private fun clearCachedTokenStore(context: Context, persistenceKey: String) {
    runCatching {
        context.getSharedPreferences("$APPCHECK_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }
}

private fun ensureDebugSecretExists(context: Context, persistenceKey: String): String {
    val prefs = context.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
    val existing = prefs.getString(DEBUG_SECRET_KEY, null)
    if (!existing.isNullOrBlank()) return existing
    val generated = UUID.randomUUID().toString()
    prefs.edit()
        .putString(DEBUG_SECRET_KEY, generated)
        .putBoolean(DEBUG_FROM_INTENT_KEY, false)
        .commit()
    return generated
}

private fun installActiveProviderFactory(
    appContext: Context,
    persistenceKey: String,
    forceReinstall: Boolean = false
): String {
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    val debugPrefs = appContext.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
    val appCheck = FirebaseAppCheck.getInstance()
    appCheck.setTokenAutoRefreshEnabled(true)

    val hadTrustedIntentToken = BuildConfig.DEBUG &&
        debugPrefs.getBoolean(DEBUG_FROM_INTENT_KEY, false) &&
        !debugPrefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty()

    if (hadTrustedIntentToken) {
        val sig = "INTENT_DEBUG:${debugPrefs.getString(DEBUG_SECRET_KEY, "")}"
        if (forceReinstall || installedProcessSignature != sig) {
            appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            installedProcessSignature = sig
        }
        return sig
    }

    val selectedMode = getAppCheckProviderMode(appContext)
    val siteKey = resolveRecaptchaSiteKey(appContext)
    return if (BuildConfig.DEBUG && (selectedMode == AppCheckProviderMode.DEBUG_TOKEN_MANUAL || siteKey.isNullOrBlank())) {
        val sig = "MANUAL_DEBUG"
        if (customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != sig) {
            clearCachedTokenStore(appContext, persistenceKey)
            customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, sig).commit()
        }
        ensureDebugSecretExists(appContext, persistenceKey)
        if (forceReinstall || installedProcessSignature != sig) {
            appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
            installedProcessSignature = sig
        }
        sig
    } else if (!siteKey.isNullOrBlank()) {
        val sig = "RECAPTCHA:$siteKey"
        if (customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != "RECAPTCHA") {
            clearCachedTokenStore(appContext, persistenceKey)
            customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, "RECAPTCHA").commit()
        }
        if (forceReinstall || installedProcessSignature != sig) {
            appCheck.installAppCheckProviderFactory(RecaptchaAppCheckProviderFactory.getInstance(siteKey))
            installedProcessSignature = sig
        }
        sig
    } else {
        Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
        "UNCONFIGURED"
    }
}

fun hasDebugAppCheckIntentExtra(intent: Intent?): Boolean =
    BuildConfig.DEBUG && !intent?.getStringExtra(DEBUG_TOKEN_EXTRA).isNullOrEmpty()

/**
 * Starts App Check initialization on [Dispatchers.IO] without blocking Activity.onCreate()
 * or the first rendered frame. Subsequent [ensureValidAppCheckToken] calls await completion.
 */
suspend fun configureAppCheckAsync(context: Context, intent: Intent?) {
    val deferred = synchronized(appCheckInitLock) {
        appCheckInitDeferred ?: CompletableDeferred<Unit>().also { appCheckInitDeferred = it }
    }
    if (deferred.isCompleted) return
    val appContext = context.applicationContext
    withContext(Dispatchers.IO) {
        try {
            configureAppCheck(appContext, intent)
        } finally {
            deferred.complete(Unit)
        }
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val appContext = context.applicationContext
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = appContext.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )
        val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val previousToken = debugPrefs.getString(DEBUG_SECRET_KEY, null)
                // Synchronous commit() ensures the secret is written before DebugAppCheckProviderFactory reads it.
                debugPrefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .putBoolean(DEBUG_FROM_INTENT_KEY, true)
                    .commit()
                if (previousToken != debugToken ||
                    customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != "INTENT_DEBUG"
                ) {
                    clearCachedTokenStore(appContext, persistenceKey)
                    customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, "INTENT_DEBUG").commit()
                    installedProcessSignature = null
                }
                val sig = "INTENT_DEBUG:$debugToken"
                if (installedProcessSignature != sig) {
                    val appCheck = FirebaseAppCheck.getInstance()
                    appCheck.setTokenAutoRefreshEnabled(true)
                    appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
                    installedProcessSignature = sig
                }
                synchronized(appCheckInitLock) {
                    (appCheckInitDeferred ?: CompletableDeferred<Unit>().also { appCheckInitDeferred = it }).complete(Unit)
                }
                Log.d(TAG, "App Check debug secret configured from Intent; DebugAppCheckProviderFactory installed.")
                return
            }
        }

        val alreadyInstalled = installedProcessSignature != null
        val sig = installActiveProviderFactory(appContext, persistenceKey, forceReinstall = false)
        synchronized(appCheckInitLock) {
            (appCheckInitDeferred ?: CompletableDeferred<Unit>().also { appCheckInitDeferred = it }).complete(Unit)
        }
        if (!alreadyInstalled && sig.startsWith("RECAPTCHA:")) {
            warmUpAppCheckAsync(appContext)
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed & warming up.")
        }
    } catch (e: Throwable) {
        synchronized(appCheckInitLock) {
            appCheckInitDeferred?.complete(Unit)
        }
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun warmUpAppCheckAsync(appContext: Context) {
    runCatching {
        FirebaseAppCheck.getInstance().getAppCheckToken(false)
            .addOnSuccessListener { token ->
                val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
                if (isValidAppCheckJwt(token.token, token.expireTimeMillis)) {
                    customPrefs.edit()
                        .putString(KEY_LAST_STATUS, "Токен получен (${token.token.take(8)}…)")
                        .remove(KEY_LAST_ERROR)
                        .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
                        .apply()
                } else {
                    Log.w(TAG, "App Check warm-up returned non-JWT placeholder token.")
                    customPrefs.edit()
                        .putString(KEY_LAST_STATUS, "Ожидание повторной проверки")
                        .putString(
                            KEY_LAST_ERROR,
                            "Провайдер вернул пустой/тестовый ответ вместо JWT (проверьте сеть/reCAPTCHA)."
                        )
                        .apply()
                }
            }
            .addOnFailureListener { err ->
                Log.w(TAG, "App Check warm-up warning: ${err.message}")
                val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Требуется обновление токена")
                    .putString(KEY_LAST_ERROR, err.localizedMessage ?: err.message)
                    .apply()
            }
    }
}

private suspend fun probeRecaptchaFailureDetail(appContext: Context): String? {
    val siteKey = resolveRecaptchaSiteKey(appContext) ?: return null
    val app = appContext as? Application ?: return null
    return try {
        withTimeout(6_000L) {
            val client = com.google.android.recaptcha.Recaptcha.fetchTaskClient(app, siteKey).await()
            val tokenRes = client.executeTask(
                com.google.android.recaptcha.RecaptchaAction.custom("app_check_probe")
            ).await()
            if (tokenRes.isNullOrBlank()) {
                "reCAPTCHA вернула пустой токен"
            } else {
                null
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (t: Throwable) {
        val raw = t.localizedMessage ?: t.message ?: t::class.java.simpleName
        "reCAPTCHA Enterprise: $raw"
    }
}

/**
 * Ensures a genuine, non-dummy, non-expired App Check JWT is available.
 * Rate-limits forced recovery passes so repeated sends or 403 responses never trigger
 * Firebase App Check "Too many attempts" throttling storms.
 */
suspend fun ensureValidAppCheckToken(
    context: Context,
    forceRefresh: Boolean = false,
    ignoreCooldown: Boolean = false
): Result<String> {
    val appContext = context.applicationContext
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)

    val pendingInit = appCheckInitDeferred
    if (pendingInit != null && !pendingInit.isCompleted) {
        runCatching { withTimeout(6_000L) { pendingInit.await() } }
    }

    return appCheckRecoveryMutex.withLock {
        try {
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                FirebaseApp.initializeApp(appContext)
            }
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            installActiveProviderFactory(appContext, persistenceKey, forceReinstall = false)

            // Always try cached token first when not explicitly forcing refresh.
            if (!forceRefresh) {
                val cachedAttempt = runCatching {
                    withTimeout(8_000L) {
                        FirebaseAppCheck.getInstance().getAppCheckToken(false).await()
                    }
                }.getOrNull()

                if (cachedAttempt != null && isValidAppCheckJwt(cachedAttempt.token, cachedAttempt.expireTimeMillis)) {
                    val prefix = cachedAttempt.token.take(10)
                    rateLimitedUntilMs = 0L
                    customPrefs.edit()
                        .putString(KEY_LAST_STATUS, "Активен ($prefix…)")
                        .remove(KEY_LAST_ERROR)
                        .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
                        .apply()
                    return@withLock Result.success(cachedAttempt.token)
                }
            }

            val nowMs = System.currentTimeMillis()
            if (!ignoreCooldown && nowMs < rateLimitedUntilMs) {
                val waitSec = ((rateLimitedUntilMs - nowMs + 999L) / 1000L).coerceAtLeast(1L)
                val msg = "Слишком много попыток обновления App Check. Подождите ~$waitSec сек и повторите."
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Пауза защиты (лимит попыток)")
                    .putString(KEY_LAST_ERROR, msg)
                    .apply()
                return@withLock Result.failure(IllegalStateException(msg))
            }

            if (forceRefresh && !ignoreCooldown && !shouldAttemptAppCheckRecovery(nowMs, lastRecoveryAttemptMs, rateLimitedUntilMs)) {
                val prevError = customPrefs.getString(KEY_LAST_ERROR, null)
                    ?.takeIf { it.isNotBlank() }
                    ?: "Недавняя попытка обновления App Check не удалась. Подождите несколько секунд."
                return@withLock Result.failure(IllegalStateException(prevError))
            }

            lastRecoveryAttemptMs = nowMs

            // Step 1: Single clean refresh on the already-installed provider (never wipe store first).
            val directAttempt = runCatching {
                withTimeout(10_000L) {
                    FirebaseAppCheck.getInstance().getAppCheckToken(true).await()
                }
            }
            val directToken = directAttempt.getOrNull()
            if (directToken != null && isValidAppCheckJwt(directToken.token, directToken.expireTimeMillis)) {
                val prefix = directToken.token.take(10)
                rateLimitedUntilMs = 0L
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Активен (обновлен: $prefix…)")
                    .remove(KEY_LAST_ERROR)
                    .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
                    .apply()
                return@withLock Result.success(directToken.token)
            }

            val directError = directAttempt.exceptionOrNull()
            val directErrText = directError?.localizedMessage ?: directError?.message
            if (isAppCheckRateLimitedError(directErrText)) {
                rateLimitedUntilMs = System.currentTimeMillis() + APP_CHECK_RATE_LIMIT_COOLDOWN_MS
                val msg = "Слишком много попыток проверки App Check (Too many attempts). Подождите 1 минуту перед следующим запросом."
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Пауза защиты (лимит попыток)")
                    .putString(KEY_LAST_ERROR, msg)
                    .apply()
                return@withLock Result.failure(IllegalStateException(msg, directError))
            }

            // Step 2: At most ONE recovery reinstall pass (no double store wipe, no multi-attempt loop).
            clearCachedTokenStore(appContext, persistenceKey)
            val activeSig = installActiveProviderFactory(appContext, persistenceKey, forceReinstall = true)
            delay(400L)

            val recoveryRes = runCatching {
                withTimeout(12_000L) {
                    FirebaseAppCheck.getInstance().getAppCheckToken(true).await()
                }
            }
            val recoveryToken = recoveryRes.getOrNull()
            if (recoveryToken != null && isValidAppCheckJwt(recoveryToken.token, recoveryToken.expireTimeMillis)) {
                val prefix = recoveryToken.token.take(10)
                rateLimitedUntilMs = 0L
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Активен (обновлен: $prefix…)")
                    .remove(KEY_LAST_ERROR)
                    .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
                    .apply()
                return@withLock Result.success(recoveryToken.token)
            }

            val lastException = recoveryRes.exceptionOrNull() ?: directError
            val lastTokenRaw = recoveryToken?.token ?: directToken?.token
            val rawErrMsg = lastException?.localizedMessage ?: lastException?.message

            if (isAppCheckRateLimitedError(rawErrMsg)) {
                rateLimitedUntilMs = System.currentTimeMillis() + APP_CHECK_RATE_LIMIT_COOLDOWN_MS
            }

            val recaptchaDetail = if (ignoreCooldown && activeSig.startsWith("RECAPTCHA:") && lastException == null) {
                probeRecaptchaFailureDetail(appContext)
            } else {
                null
            }

            val diagnosticMessage = when {
                isAppCheckRateLimitedError(rawErrMsg) ->
                    "Слишком много попыток проверки App Check (Too many attempts). Подождите 1 минуту перед повтором."
                lastException != null -> rawErrMsg ?: "Ошибка App Check"
                !recaptchaDetail.isNullOrBlank() -> recaptchaDetail
                lastTokenRaw?.startsWith(DUMMY_ERROR_TOKEN_PREFIX) == true -> {
                    if (activeSig.startsWith("RECAPTCHA:")) {
                        "reCAPTCHA не выдала валидный токен (проверьте Google Play Сервисы, VPN, системное время или переключитесь на Debug UUID в Профиле)"
                    } else {
                        "Debug UUID не принят сервером Firebase App Check (добавьте UUID в Firebase Console → App Check)"
                    }
                }
                else -> "Не удалось получить валидный JWT-токен App Check"
            }

            customPrefs.edit()
                .putString(KEY_LAST_STATUS, "Ошибка аттестации")
                .putString(KEY_LAST_ERROR, diagnosticMessage)
                .apply()
            Result.failure(IllegalStateException(diagnosticMessage, lastException))
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val msg = t.localizedMessage ?: t.message ?: "Не удалось получить токен"
            if (isAppCheckRateLimitedError(msg)) {
                rateLimitedUntilMs = System.currentTimeMillis() + APP_CHECK_RATE_LIMIT_COOLDOWN_MS
            }
            customPrefs.edit()
                .putString(KEY_LAST_STATUS, "Ошибка аттестации")
                .putString(KEY_LAST_ERROR, msg)
                .apply()
            Result.failure(t)
        }
    }
}

suspend fun forceRefreshAppCheckToken(context: Context): Result<String> {
    return ensureValidAppCheckToken(context, forceRefresh = true, ignoreCooldown = true).map { token ->
        "Токен App Check подтвержден (${token.take(10)}…)"
    }
}

fun collectAppCheckDiagnostics(context: Context): AppCheckDiagnosticStatus {
    val appContext = context.applicationContext
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    val siteKeyPresent = !resolveRecaptchaSiteKey(appContext).isNullOrBlank()
    val providerMode = getAppCheckProviderMode(appContext)

    var isIntentDebug = false
    var localUuid: String? = null
    runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val debugPrefs = appContext.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        isIntentDebug = debugPrefs.getBoolean(DEBUG_FROM_INTENT_KEY, false)
        localUuid = if (BuildConfig.DEBUG) {
            debugPrefs.getString(DEBUG_SECRET_KEY, null) ?: ensureDebugSecretExists(appContext, persistenceKey)
        } else {
            null
        }
    }

    val activeLabel = when {
        isIntentDebug -> "Debug Intent Token (CI/Harness)"
        BuildConfig.DEBUG && providerMode == AppCheckProviderMode.DEBUG_TOKEN_MANUAL -> "Debug App Check Provider"
        siteKeyPresent -> "reCAPTCHA Enterprise"
        else -> "Fallback Debug Provider"
    }

    return AppCheckDiagnosticStatus(
        activeProviderLabel = activeLabel,
        providerMode = providerMode,
        recaptchaSiteKeyPresent = siteKeyPresent,
        isIntentDebugToken = isIntentDebug,
        localDebugUuid = localUuid,
        lastStatusText = customPrefs.getString(KEY_LAST_STATUS, null) ?: "Ожидание первой проверки",
        lastErrorText = customPrefs.getString(KEY_LAST_ERROR, null),
        lastRefreshEpochMs = customPrefs.getLong(KEY_LAST_REFRESH_AT, 0L)
    )
}
