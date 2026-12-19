package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialCustomException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.security.MessageDigest

private const val TAG = "Auth"
private const val EXPECTED_DEBUG_SHA1 = "7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7"

data class AuthDiagnosticInfo(
    val packageName: String,
    val appSha1: String,
    val appSha256: String,
    val expectedSha1: String,
    val sha1MatchesDebugKeystore: Boolean,
    val webClientId: String?,
    val firebaseProjectId: String?,
    val playServicesAvailable: Boolean,
    val playServicesStatusText: String,
    val isDebugBuild: Boolean
)

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun collectAuthDiagnostics(context: Context): AuthDiagnosticInfo {
    val (sha1, sha256) = readAppSigningFingerprints(context)
    val webClientId = resolveWebClientId(context)
    val projectId = try {
        FirebaseApp.getApps(context).firstOrNull()?.options?.projectId
    } catch (_: Throwable) {
        null
    }
    val gmsCode = try {
        GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
    } catch (_: Throwable) {
        ConnectionResult.SERVICE_MISSING
    }
    val gmsAvailable = gmsCode == ConnectionResult.SUCCESS
    val gmsText = if (gmsAvailable) {
        "Доступны (Google Play Services OK)"
    } else {
        try {
            GoogleApiAvailability.getInstance().getErrorString(gmsCode)
        } catch (_: Throwable) {
            "Код ошибки: $gmsCode"
        }
    }

    return AuthDiagnosticInfo(
        packageName = context.packageName,
        appSha1 = sha1 ?: "Не удалось прочитать",
        appSha256 = sha256 ?: "Не удалось прочитать",
        expectedSha1 = EXPECTED_DEBUG_SHA1,
        sha1MatchesDebugKeystore = sha1.equals(EXPECTED_DEBUG_SHA1, ignoreCase = true),
        webClientId = webClientId,
        firebaseProjectId = projectId,
        playServicesAvailable = gmsAvailable,
        playServicesStatusText = gmsText,
        isDebugBuild = BuildConfig.DEBUG
    )
}

@Suppress("DEPRECATION")
private fun readAppSigningFingerprints(context: Context): Pair<String?, String?> {
    return try {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo
            if (signingInfo == null) null
            else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
            else signingInfo.signingCertificateHistory
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return null to null
        val sha1 = MessageDigest.getInstance("SHA-1").digest(certBytes)
            .joinToString(":") { byte -> "%02X".format(byte) }
        val sha256 = MessageDigest.getInstance("SHA-256").digest(certBytes)
            .joinToString(":") { byte -> "%02X".format(byte) }
        sha1 to sha256
    } catch (_: Throwable) {
        null to null
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit
): Job? {
    try {
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess()
            return null
        }
    } catch (_: Throwable) {
        onUnauthenticated()
        return null
    }

    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return null
    }

    val request = try {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        // Strictly one credential option per GetCredentialRequest
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    } catch (_: Throwable) {
        onUnauthenticated()
        return null
    }

    val hostContext = context.findActivity() ?: context
    return scope.launch {
        try {
            val response = withTimeout(2_500L) {
                credentialManager.getCredential(hostContext, request)
            }
            val signedIn = completeFirebaseSignIn(response.credential)
            if (signedIn) {
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Auto sign-in check timed out; waiting for interactive click", e)
            onUnauthenticated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    useGoogleIdFallbackDirectly: Boolean = false,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: (String?) -> Unit
) {
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        onAuthError("Конфигурация Google Sign-In отсутствует: не найден default_web_client_id (добавьте google-services.json при сборке).")
        return
    }

    val hostContext = context.findActivity() ?: context

    scope.launch {
        try {
            val credential = if (useGoogleIdFallbackDirectly) {
                requestViaGoogleIdSheet(hostContext, credentialManager, clientId)
            } else {
                try {
                    requestViaSignInWithGoogle(hostContext, credentialManager, clientId)
                } catch (primaryErr: Exception) {
                    if (shouldTryGoogleIdFallback(primaryErr)) {
                        Log.w(TAG, "Primary SignInWithGoogle failed (${primaryErr::class.simpleName}), trying GoogleId sheet fallback", primaryErr)
                        requestViaGoogleIdSheet(hostContext, credentialManager, clientId)
                    } else {
                        throw primaryErr
                    }
                }
            }

            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val signedIn = completeFirebaseSignIn(credential)
                if (signedIn) {
                    onAuthSuccess()
                } else {
                    onAuthError("Firebase не подтвердил учетные данные Google. Повторите попытку.")
                }
            } else {
                onAuthError("Получен неподдерживаемый тип учетных данных: ${credential.type}")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            val detail = e.message?.trim().orEmpty()
            val notice = if (detail.isBlank() || detail.contains("cancelled by the user", ignoreCase = true) ||
                detail.contains("canceled by the user", ignoreCase = true)
            ) {
                "Окно выбора аккаунта закрыто. Если вы нажали на аккаунт и вернулись назад — откройте «Диагностику входа» и проверьте SHA-1."
            } else {
                "Вход отклонен сервисом Google: $detail. Проверьте SHA-1 в «Диагностике входа»."
            }
            onAuthCancelled(notice)
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Interactive Google Sign-In timed out", e)
            onAuthError("Время ожидания ответа от Google истекло. Проверьте интернет-соединение и повторите попытку.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token payload", e)
            onAuthError("Получен некорректный токен Google ID. Обновите Google Play Сервисы и повторите вход.")
        } catch (e: FirebaseNetworkException) {
            Log.e(TAG, "Firebase network error during sign-in", e)
            onAuthError("Нет связи с серверами Firebase. Проверьте интернет-соединение или VPN и попробуйте снова.")
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Firebase Auth sign-in failed: ${e.errorCode}", e)
            onAuthError(formatFirebaseAuthError(e))
        } catch (e: Throwable) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(formatReadableAuthError(e, context))
        }
    }
}

/**
 * Opens the Google account chooser to add or switch to another Google account without clearing
 * the current Firebase session first. If the user cancels, the existing session remains active.
 */
fun switchOrAddGoogleAccount(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSwitchSuccess: (FirebaseUser?) -> Unit,
    onSwitchError: (String) -> Unit,
    onSwitchCancelled: () -> Unit
) {
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
        onSwitchError("Отсутствует default_web_client_id в google-services.json.")
        return
    }
    val hostContext = context.findActivity() ?: context
    scope.launch {
        try {
            val credential = try {
                requestViaSignInWithGoogle(hostContext, credentialManager, clientId)
            } catch (primaryErr: Exception) {
                if (shouldTryGoogleIdFallback(primaryErr)) {
                    requestViaGoogleIdSheet(hostContext, credentialManager, clientId)
                } else {
                    throw primaryErr
                }
            }
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val ok = completeFirebaseSignIn(credential)
                if (ok) {
                    onSwitchSuccess(Firebase.auth.currentUser)
                } else {
                    onSwitchError("Не удалось подтвердить выбранный аккаунт в Firebase.")
                }
            } else {
                onSwitchError("Неподдерживаемый тип учетных данных Google.")
            }
        } catch (_: GetCredentialCancellationException) {
            onSwitchCancelled()
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Account switch timed out", e)
            onSwitchError("Время ожидания выбора аккаунта истекло. Попробуйте ещё раз.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token during switch", e)
            onSwitchError("Получен некорректный токен Google ID. Обновите Google Play Сервисы.")
        } catch (e: FirebaseNetworkException) {
            Log.e(TAG, "Network error during account switch", e)
            onSwitchError("Нет подключения к сети для переключения аккаунта.")
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Firebase Auth switch failed: ${e.errorCode}", e)
            onSwitchError(formatFirebaseAuthError(e))
        } catch (e: Throwable) {
            Log.e(TAG, "Account switch failed", e)
            onSwitchError(formatReadableAuthError(e, context))
        }
    }
}

private const val INTERACTIVE_CREDENTIAL_TIMEOUT_MS = 60_000L

private suspend fun requestViaSignInWithGoogle(
    hostContext: Context,
    credentialManager: CredentialManager,
    clientId: String
): Credential {
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    return withTimeout(INTERACTIVE_CREDENTIAL_TIMEOUT_MS) {
        credentialManager.getCredential(hostContext, request).credential
    }
}

private suspend fun requestViaGoogleIdSheet(
    hostContext: Context,
    credentialManager: CredentialManager,
    clientId: String
): Credential {
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(false)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return withTimeout(INTERACTIVE_CREDENTIAL_TIMEOUT_MS) {
        credentialManager.getCredential(hostContext, request).credential
    }
}

private fun shouldTryGoogleIdFallback(e: Exception): Boolean {
    return e is NoCredentialException ||
        e is GetCredentialUnsupportedException ||
        e is GetCredentialProviderConfigurationException ||
        e is GetCredentialCustomException ||
        e is GetCredentialUnknownException
}

private suspend fun completeFirebaseSignIn(credential: Credential): Boolean {
    if (credential !is CustomCredential || credential.type != TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        return false
    }
    val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
    if (token.isBlank()) return false
    val result = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
    return result.user != null || Firebase.auth.currentUser != null
}

private fun formatFirebaseAuthError(e: FirebaseAuthException): String {
    return when (e.errorCode) {
        "ERROR_USER_DISABLED" ->
            "Этот Google-аккаунт отключён администратором проекта Firebase."
        "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
            "Аккаунт с этим email уже привязан к другому способу входа."
        "ERROR_INVALID_CREDENTIAL", "ERROR_CREDENTIAL_ALREADY_IN_USE" ->
            "Срок действия учётных данных Google истёк. Нажмите «Войти через Google» ещё раз."
        "ERROR_NETWORK_REQUEST_FAILED" ->
            "Ошибка сети при подключении к Firebase Auth. Проверьте интернет или VPN."
        "ERROR_OPERATION_NOT_ALLOWED" ->
            "Вход через Google отключён в настройках Firebase Authentication."
        "ERROR_TOO_MANY_REQUESTS" ->
            "Слишком много попыток входа подряд. Подождите немного и повторите."
        else ->
            "Ошибка Firebase Auth (${e.errorCode}): ${e.localizedMessage ?: "не удалось войти"}"
    }
}

private fun formatReadableAuthError(e: Throwable, context: Context): String {
    val raw = e.localizedMessage ?: e.message ?: e::class.java.simpleName
    val diag = collectAuthDiagnostics(context)
    val isOAuthConfigError = raw.contains("28444") ||
        raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
        raw.contains("10:") ||
        raw.contains("reauth failed", ignoreCase = true)
    val shaHint = if (diag.isDebugBuild && !diag.sha1MatchesDebugKeystore) {
        " (SHA-1 APK ${diag.appSha1} ≠ $EXPECTED_DEBUG_SHA1 — проверьте DEBUG_KEYSTORE_BASE64)."
    } else ""

    return when {
        e is FirebaseNetworkException ||
            raw.contains("network", ignoreCase = true) ||
            raw.contains("Unable to resolve host", ignoreCase = true) ->
            "Нет связи с серверами Google / Firebase. Проверьте интернет-соединение и попробуйте снова."
        e is TimeoutCancellationException ->
            "Превышено время ожидания ответа Google Sign-In. Повторите попытку."
        !diag.playServicesAvailable ->
            "Google Play Сервисы недоступны или требуют обновления: ${diag.playServicesStatusText}."
        e is NoCredentialException ->
            "На устройстве не найден активный Google-аккаунт или отключены подсказки входа Google.$shaHint"
        e is GetCredentialProviderConfigurationException ->
            "Google Play Services не отвечает для Credential Manager. Обновите Google Play Сервисы на устройстве."
        e is GetCredentialUnknownException ->
            "Сервис входа Google вернул временную ошибку ($raw). Попробуйте «Google ID Fallback» или перезагрузите устройство.$shaHint"
        isOAuthConfigError ->
            "Ошибка конфигурации OAuth / SHA-1 в Google Cloud: $raw.$shaHint Откройте «Диагностику входа»."
        !diag.sha1MatchesDebugKeystore && diag.isDebugBuild ->
            "Несовпадение подписи APK (SHA-1): ${diag.appSha1}. Ожидается: $EXPECTED_DEBUG_SHA1. Проверьте, что DEBUG_KEYSTORE_BASE64 добавлен в GitHub Secrets. ($raw)"
        else ->
            "Не удалось войти через Google (${e::class.java.simpleName}): $raw"
    }
}

fun signOutFromStudio(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Throwable) {
                }
                onSignOutComplete()
            }
        }
    }
}
