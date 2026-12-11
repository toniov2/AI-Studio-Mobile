package com.example.security

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import kotlinx.coroutines.tasks.await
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

fun setAppCheckProviderMode(context: Context, mode: AppCheckProviderMode) {
    val appContext = context.applicationContext
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    customPrefs.edit()
        .putString(KEY_PROVIDER_MODE, mode.name)
        .commit()

    runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        clearCachedTokenStore(appContext, persistenceKey)
        when (mode) {
            AppCheckProviderMode.RECAPTCHA_AUTO -> {
                val siteKey = resolveRecaptchaSiteKey(appContext)
                if (!siteKey.isNullOrBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                }
            }
            AppCheckProviderMode.DEBUG_TOKEN_MANUAL -> {
                if (BuildConfig.DEBUG) {
                    ensureDebugSecretExists(appContext, persistenceKey)
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                }
            }
        }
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
            val hasTrustedIntentToken = !debugToken.isNullOrEmpty()
            val hadTrustedIntentToken = debugPrefs.getBoolean(DEBUG_FROM_INTENT_KEY, false) &&
                !debugPrefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty()

            if (hasTrustedIntentToken) {
                // Synchronous commit() ensures the secret is written before DebugAppCheckProviderFactory reads it.
                debugPrefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .putBoolean(DEBUG_FROM_INTENT_KEY, true)
                    .commit()
                if (customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != "INTENT_DEBUG") {
                    clearCachedTokenStore(appContext, persistenceKey)
                    customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, "INTENT_DEBUG").commit()
                }
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "App Check debug secret configured from Intent; DebugAppCheckProviderFactory installed.")
                return
            }

            if (hadTrustedIntentToken) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "App Check debug secret retained from prior Intent; DebugAppCheckProviderFactory installed.")
                return
            }

            val selectedMode = getAppCheckProviderMode(appContext)
            val siteKey = resolveRecaptchaSiteKey(appContext)
            if (selectedMode == AppCheckProviderMode.DEBUG_TOKEN_MANUAL || siteKey.isNullOrBlank()) {
                if (customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != "MANUAL_DEBUG") {
                    clearCachedTokenStore(appContext, persistenceKey)
                    customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, "MANUAL_DEBUG").commit()
                }
                ensureDebugSecretExists(appContext, persistenceKey)
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed (manual/fallback mode).")
            } else {
                if (customPrefs.getString(KEY_LAST_INSTALLED_MODE, null) != "RECAPTCHA") {
                    clearCachedTokenStore(appContext, persistenceKey)
                    customPrefs.edit().putString(KEY_LAST_INSTALLED_MODE, "RECAPTCHA").commit()
                }
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                warmUpAppCheckAsync(appContext)
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed & warming up.")
            }
        } else {
            val siteKey = resolveRecaptchaSiteKey(appContext)
            if (!siteKey.isNullOrBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                warmUpAppCheckAsync(appContext)
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
            }
        }
    } catch (e: Throwable) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun warmUpAppCheckAsync(appContext: Context) {
    runCatching {
        FirebaseAppCheck.getInstance().getAppCheckToken(false)
            .addOnSuccessListener { token ->
                val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
                customPrefs.edit()
                    .putString(KEY_LAST_STATUS, "Токен получен (${token.token.take(8)}…)")
                    .remove(KEY_LAST_ERROR)
                    .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
                    .apply()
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

suspend fun forceRefreshAppCheckToken(context: Context): Result<String> {
    val appContext = context.applicationContext
    val customPrefs = appContext.getSharedPreferences(CUSTOM_PREFS_NAME, Context.MODE_PRIVATE)
    return try {
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val firstAttempt = runCatching {
            FirebaseAppCheck.getInstance().getAppCheckToken(true).await()
        }
        val tokenResult = if (firstAttempt.isSuccess) {
            firstAttempt.getOrThrow()
        } else {
            // Clear potentially corrupted cached App Check store and retry once
            clearCachedTokenStore(appContext, persistenceKey)
            FirebaseAppCheck.getInstance().getAppCheckToken(true).await()
        }
        val prefix = tokenResult.token.take(10)
        customPrefs.edit()
            .putString(KEY_LAST_STATUS, "Активен (обновлен: $prefix…)")
            .remove(KEY_LAST_ERROR)
            .putLong(KEY_LAST_REFRESH_AT, System.currentTimeMillis())
            .apply()
        Result.success("Токен App Check обновлен ($prefix…)")
    } catch (t: Throwable) {
        val msg = t.localizedMessage ?: t.message ?: "Не удалось получить токен"
        customPrefs.edit()
            .putString(KEY_LAST_STATUS, "Ошибка аттестации")
            .putString(KEY_LAST_ERROR, msg)
            .apply()
        Result.failure(t)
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
