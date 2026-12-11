package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.auth.AuthDiagnosticInfo
import com.example.auth.attemptAutoSignIn
import com.example.auth.collectAuthDiagnostics
import com.example.auth.onGoogleSignInClicked
import com.example.ui.theme.ExpressiveCoralBadge
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveOnCoralBadge
import com.example.ui.theme.ExpressiveOnPlumContainer
import com.example.ui.theme.ExpressiveOnSapphireBadge
import com.example.ui.theme.ExpressivePlumContainer
import com.example.ui.theme.ExpressiveSapphireBadge
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveStaggeredReveal
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.expressivePress
import com.example.ui.theme.floatingDrift
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberNeighborBounceState

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDiagnostics by remember { mutableStateOf(false) }
    val diagnostics = remember(context) { collectAuthDiagnostics(context) }
    val ctaBounce = rememberNeighborBounceState()

    LaunchedEffect(Unit) {
        autoSignInJob = attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                autoSignInJob = null
                onAuthSuccess()
            },
            onUnauthenticated = {
                autoSignInJob = null
            }
        )
    }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimalist top status pill bar (PixelPlay x Android 17 style)
            ExpressiveStaggeredReveal(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GeminiPulseDot(color = GeminiEmerald, size = 7.dp)
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} • Spark",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (diagnostics.sha1MatchesDebugKeystore) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = GeminiEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "SHA-1 OK",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = GeminiEmerald
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Clean Editorial Hero: Refined smaller star mark + bold display title
            ExpressiveStaggeredReveal(index = 1) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = ExpressiveShapes.Squircle,
                        color = Color(0xFF08101D),
                        tonalElevation = 4.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(72.dp)
                            .floatingDrift(amplitudeDp = 3f, durationMs = 3800, rotationAmplitudeDeg = 2f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_studio_mark),
                            contentDescription = "Логотип AI Studio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.auth_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Clean PixelPlay Stacked Rounded Cards (no wallpaper, no faint radial blob)
            ExpressiveStaggeredReveal(index = 2) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AuthFeatureCard(
                        icon = Icons.Outlined.Code,
                        shape = ExpressiveShapes.ScallopFlower,
                        containerColor = ExpressiveSapphireBadge,
                        contentColor = ExpressiveOnSapphireBadge,
                        title = "Сборка приложений как в AI Studio",
                        subtitle = "Генерация проектов Android, React, Node.js и Live HTML Preview",
                        topRadius = 22.dp,
                        bottomRadius = 10.dp
                    )
                    AuthFeatureCard(
                        icon = Icons.Outlined.PermMedia,
                        shape = ExpressiveShapes.Clover,
                        containerColor = ExpressivePlumContainer,
                        contentColor = ExpressiveOnPlumContainer,
                        title = "Мультимодальный чат и Nano Banana",
                        subtitle = "Поиск Google, Python, JSON-схемы, диктовка и фото 1K–4K",
                        topRadius = 10.dp,
                        bottomRadius = 10.dp
                    )
                    AuthFeatureCard(
                        icon = Icons.Outlined.CloudSync,
                        shape = ExpressiveShapes.GemDiamond,
                        containerColor = ExpressiveCoralBadge,
                        contentColor = ExpressiveOnCoralBadge,
                        title = "Бесплатный тариф Spark и Облако",
                        subtitle = "Синхронизация чатов в аккаунте Google и контроль квоты",
                        topRadius = 10.dp,
                        bottomRadius = 22.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (!diagnostics.sha1MatchesDebugKeystore) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Подпись этого APK (${diagnostics.appSha1}) не зарегистрирована в Firebase. Добавьте секрет DEBUG_KEYSTORE_BASE64 в GitHub (из файла debug.keystore.base64) и пересоберите APK.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = {
                    autoSignInJob?.cancel()
                    autoSignInJob = null
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        useGoogleIdFallbackDirectly = false,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        onAuthCancelled = { notice ->
                            isLoading = false
                            errorMessage = notice
                        }
                    )
                },
                enabled = !isLoading,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .neighborBounce(ctaBounce, 0, enabled = !isLoading)
                    .expressivePress(enabled = !isLoading)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Вход через Google…",
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.auth_sign_in_google),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        autoSignInJob?.cancel()
                        autoSignInJob = null
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            useGoogleIdFallbackDirectly = true,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = { notice ->
                                isLoading = false
                                errorMessage = notice
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .neighborBounce(ctaBounce, 1, enabled = !isLoading)
                        .testTag("google_id_fallback_button")
                ) {
                    Text("Альтернативный вход (Google ID)")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.auth_sync_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            TextButton(
                onClick = { showDiagnostics = true },
                modifier = Modifier.testTag("auth_diagnostics_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.BugReport,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Диагностика входа (SHA-1 / Firebase)",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }

    if (showDiagnostics) {
        AuthDiagnosticsDialog(
            info = diagnostics,
            onDismiss = { showDiagnostics = false }
        )
    }
}

@Composable
private fun AuthFeatureCard(
    icon: ImageVector,
    shape: Shape,
    containerColor: Color,
    contentColor: Color,
    title: String,
    subtitle: String,
    topRadius: androidx.compose.ui.unit.Dp,
    bottomRadius: androidx.compose.ui.unit.Dp
) {
    Surface(
        shape = RoundedCornerShape(
            topStart = topRadius,
            topEnd = topRadius,
            bottomStart = bottomRadius,
            bottomEnd = bottomRadius
        ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = topRadius,
                    topEnd = topRadius,
                    bottomStart = bottomRadius,
                    bottomEnd = bottomRadius
                )
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveLivingShapeBadge(
                shape = shape,
                containerColor = containerColor,
                size = 42.dp,
                rotationDegreesAmplitude = 7f
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AuthDiagnosticsDialog(
    info: AuthDiagnosticInfo,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Диагностика входа") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DiagnosticRow("Package ID", info.packageName)
                DiagnosticRow("Firebase Project", info.firebaseProjectId ?: "Не инициализирован")
                DiagnosticRow(
                    "Web Client ID",
                    info.webClientId?.let { "...${it.takeLast(28)}" } ?: "Отсутствует"
                )
                DiagnosticRow("Google Play Сервисы", info.playServicesStatusText)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (info.sha1MatchesDebugKeystore) {
                            Icons.Outlined.CheckCircle
                        } else {
                            Icons.Outlined.ErrorOutline
                        },
                        contentDescription = null,
                        tint = if (info.sha1MatchesDebugKeystore) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (info.sha1MatchesDebugKeystore) {
                            "SHA-1 подписи совпадает с Firebase"
                        } else {
                            "SHA-1 НЕ совпадает с Firebase!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (info.sha1MatchesDebugKeystore) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SHA-1 APK: ${info.appSha1}",
                            style = StudioCodeTextStyle
                        )
                        Text(
                            text = "Ожидается: ${info.expectedSha1}",
                            style = StudioCodeTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "SHA-256: ${info.appSha256}",
                            style = StudioCodeTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    clipboard.setText(AnnotatedString(info.appSha1))
                    copied = true
                },
                modifier = Modifier.testTag("copy_sha1_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (copied) "Скопировано" else "Копировать SHA-1")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
