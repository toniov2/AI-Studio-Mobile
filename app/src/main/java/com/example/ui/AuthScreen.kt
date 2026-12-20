package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.AuthDiagnosticInfo
import com.example.auth.attemptAutoSignIn
import com.example.auth.collectAuthDiagnostics
import com.example.auth.onGoogleSignInClicked
import com.example.model.AppLanguage
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveCoralBadge
import com.example.ui.theme.ExpressiveDialogSurface
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphOutlinedButton
import com.example.ui.theme.ExpressiveOnCoralBadge
import com.example.ui.theme.ExpressiveOnPlumContainer
import com.example.ui.theme.ExpressiveOnSapphireBadge
import com.example.ui.theme.ExpressivePlumContainer
import com.example.ui.theme.ExpressiveSapphireBadge
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.StudioKineticShapesBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.absoluteValue

private const val ONBOARDING_PAGE_COUNT = 4

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    appLanguage: AppLanguage = AppLanguage.SYSTEM,
    blurEnabled: Boolean = true,
    onSelectLanguage: (AppLanguage) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalStudioStrings.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { ONBOARDING_PAGE_COUNT })

    var isLoading by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDiagnostics by remember { mutableStateOf(false) }
    val diagnostics by produceState<AuthDiagnosticInfo?>(initialValue = null, key1 = context) {
        value = withContext(Dispatchers.IO) { collectAuthDiagnostics(context) }
    }

    DisposableEffect(Unit) {
        onDispose {
            autoSignInJob?.cancel()
            autoSignInJob = null
        }
    }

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

    fun triggerGoogleSignIn(useFallbackDirectly: Boolean = false) {
        if (isLoading) return
        autoSignInJob?.cancel()
        autoSignInJob = null
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            useGoogleIdFallbackDirectly = useFallbackDirectly,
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
    }

    val bgColor = MaterialTheme.colorScheme.background
    val lowestColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val bgBrush = remember(bgColor, lowestColor) {
        Brush.verticalGradient(colors = listOf(bgColor, lowestColor, bgColor))
    }

    val isLastPage = pagerState.currentPage == ONBOARDING_PAGE_COUNT - 1
    val skipLabel = when (strings.langCode) {
        "ru" -> "Пропустить"
        "uk" -> "Пропустити"
        "de" -> "Überspringen"
        "es" -> "Omitir"
        else -> "Skip"
    }
    val nextLabel = when (strings.langCode) {
        "ru" -> "Далее"
        "uk" -> "Далі"
        "de" -> "Weiter"
        "es" -> "Siguiente"
        else -> "Next"
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .clipToBounds()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        val isWideTablet = maxWidth >= 780.dp

        // Calm, subtle GPU-composited M3 Expressive corner backdrop
        StudioKineticShapesBackdrop(
            enabled = true,
            intensity = 0.28f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideTablet) 720.dp else 520.dp)
                .padding(horizontal = if (isWideTablet) 32.dp else 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal, clean top bar (NO language strip clutter!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveBetaBadge(
                    label = strings.betaPillLabel,
                    onClick = { showDiagnostics = true },
                    modifier = Modifier.testTag("auth_beta_badge")
                )

                if (!isLastPage) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(ONBOARDING_PAGE_COUNT - 1)
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = skipLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (diagnostics?.sha1MatchesDebugKeystore == true) {
                    Surface(
                        onClick = { showDiagnostics = true },
                        shape = ExpressiveShapes.Pill,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, GeminiEmerald.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .expressivePress(pressedScale = 0.94f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                style = MaterialTheme.typography.labelSmall,
                                color = GeminiEmerald
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            // Multi-page onboarding carousel with smooth GPU parallax
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val contentAlpha = (1f - pageOffset * 0.55f).coerceIn(0.45f, 1f)
                val contentScale = (1f - pageOffset * 0.06f).coerceIn(0.94f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = contentAlpha
                            scaleX = contentScale
                            scaleY = contentScale
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when (page) {
                        0 -> OnboardingWelcomePage(
                            appTitle = strings.authAppTitle,
                            headline = strings.authHeroHeadline,
                            subtitle = strings.authHeroSubtitle,
                            betaNotice = strings.authBetaNotice,
                            isWideTablet = isWideTablet,
                            onBetaClick = { showDiagnostics = true }
                        )
                        1 -> OnboardingFeaturePage(
                            title = strings.authFeature2Title,
                            body = strings.authFeature2Body,
                            icon = Icons.Outlined.Code,
                            badgeShape = ExpressiveShapes.ScallopFlower,
                            badgeColor = ExpressiveSapphireBadge,
                            badgeContentColor = ExpressiveOnSapphireBadge,
                            accentShape = ExpressiveShapes.Clover,
                            accentColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            pills = listOf("Android Compose", "React · Node.js", "HTML5 Live Preview", "Termux Gradle APK"),
                            isWideTablet = isWideTablet
                        )
                        2 -> OnboardingFeaturePage(
                            title = strings.authFeature1Title,
                            body = strings.authFeature1Body,
                            icon = Icons.Outlined.PermMedia,
                            badgeShape = ExpressiveShapes.Clover,
                            badgeColor = ExpressivePlumContainer,
                            badgeContentColor = ExpressiveOnPlumContainer,
                            accentShape = ExpressiveShapes.Cookie7,
                            accentColor = ExpressiveCoralBadge.copy(alpha = 0.45f),
                            pills = listOf("Compare A/B", "Google Search", "URL Context", "Python & JSON", "Vision & Voice"),
                            isWideTablet = isWideTablet
                        )
                        else -> OnboardingLanguageAndSyncPage(
                            langCode = strings.langCode,
                            selectedLanguage = appLanguage,
                            cloudSyncTitle = strings.authFeature3Title,
                            cloudSyncBody = strings.authFeature3Body,
                            isWideTablet = isWideTablet,
                            onSelectLanguage = onSelectLanguage
                        )
                    }
                }
            }

            // Bottom dock: page dots + clean morphing CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Animated M3 Expressive expanding pill indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(ONBOARDING_PAGE_COUNT) { idx ->
                        val active = pagerState.currentPage == idx
                        val pillWidth by animateDpAsState(
                            targetValue = if (active) 26.dp else 8.dp,
                            animationSpec = StudioMotion.snappySpring(),
                            label = "pagerDotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            animationSpec = tween(200),
                            label = "pagerDotColor"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(pillWidth)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }

                val mismatchDiag = diagnostics
                if (mismatchDiag != null && !mismatchDiag.sha1MatchesDebugKeystore && isLastPage) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "SHA-1 APK (${mismatchDiag.appSha1}) ≠ Firebase. Add DEBUG_KEYSTORE_BASE64 to GitHub Secrets and rebuild.",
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = isLastPage,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.94f, animationSpec = StudioMotion.snappySpring()))
                            .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.96f))
                    },
                    label = "onboardingCtaSwap"
                ) { onFinalPage ->
                    if (!onFinalPage) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExpressiveMorphButton(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            (pagerState.currentPage + 1).coerceAtMost(ONBOARDING_PAGE_COUNT - 1)
                                        )
                                    }
                                },
                                restingRadius = 28.dp,
                                pressedRadius = 14.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_next_button")
                            ) {
                                Text(
                                    text = nextLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            TextButton(
                                onClick = { triggerGoogleSignIn(false) },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.authSigningIn)
                                } else {
                                    Text(
                                        text = strings.authSignInGoogle,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExpressiveMorphButton(
                                onClick = { triggerGoogleSignIn(false) },
                                enabled = !isLoading,
                                restingRadius = if (isLoading) 18.dp else 28.dp,
                                pressedRadius = 12.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                AnimatedContent(
                                    targetState = isLoading,
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + scaleIn(initialScale = 0.88f, animationSpec = StudioMotion.snappySpring()))
                                            .togetherWith(fadeOut(tween(140)) + scaleOut(targetScale = 0.92f))
                                    },
                                    label = "ctaContentMorph"
                                ) { loading ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (loading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.4.dp
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = strings.authSigningIn,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                        } else {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = strings.authSignInGoogle,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }

                            if (errorMessage != null) {
                                ExpressiveMorphOutlinedButton(
                                    onClick = { triggerGoogleSignIn(true) },
                                    enabled = !isLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("google_id_fallback_button")
                                ) {
                                    Text(
                                        text = "Google ID Fallback",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Text(
                                text = strings.authSyncFootnote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Surface(
                                onClick = { showDiagnostics = true },
                                shape = ExpressiveShapes.Pill,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePress(pressedScale = 0.94f)
                                    .testTag("auth_diagnostics_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BugReport,
                                        contentDescription = strings.authDiagnosticsLink,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.authDiagnosticsLink,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDiagnostics) {
        val resolvedInfo = diagnostics
        if (resolvedInfo != null) {
            AuthDiagnosticsDialog(
                info = resolvedInfo,
                blurEnabled = blurEnabled,
                onDismiss = { showDiagnostics = false }
            )
        }
    }
}

@Composable
private fun OnboardingWelcomePage(
    appTitle: String,
    headline: String,
    subtitle: String,
    betaNotice: String,
    isWideTablet: Boolean,
    onBetaClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "authHeroHalo")
    val haloScaleState = transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroHaloScale"
    )
    val haloAlphaState = transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroHaloAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isWideTablet) 18.dp else 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(if (isWideTablet) 172.dp else 148.dp)
        ) {
            // Subtle flanking geometric M3 Expressive accents
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 8.dp)
                    .size(28.dp)
                    .clip(ExpressiveShapes.Clover)
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 14.dp, start = 10.dp)
                    .size(24.dp)
                    .clip(ExpressiveShapes.ScallopFlower)
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f))
            )
            Box(
                modifier = Modifier
                    .size(if (isWideTablet) 136.dp else 118.dp)
                    .graphicsLayer {
                        val s = haloScaleState.value
                        scaleX = s
                        scaleY = s
                        alpha = haloAlphaState.value
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    .border(
                        width = 1.4.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        shape = CircleShape
                    )
            )
            Surface(
                shape = ExpressiveShapes.Squircle,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.52f)),
                modifier = Modifier.size(if (isWideTablet) 82.dp else 72.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_studio_mark),
                    contentDescription = appTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Surface(
            shape = ExpressiveShapes.Pill,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_studio_symbol),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = appTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            text = headline,
            style = (if (isWideTablet) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineLarge)
                .copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Surface(
            onClick = onBetaClick,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .expressivePress(pressedScale = 0.97f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.Starburst,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    size = 30.dp,
                    animateRotation = false
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = betaNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingFeaturePage(
    title: String,
    body: String,
    icon: ImageVector,
    badgeShape: androidx.compose.ui.graphics.Shape,
    badgeColor: Color,
    badgeContentColor: Color,
    accentShape: androidx.compose.ui.graphics.Shape,
    accentColor: Color,
    pills: List<String>,
    isWideTablet: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isWideTablet) 22.dp else 18.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(if (isWideTablet) 144.dp else 128.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 8.dp, end = 6.dp)
                    .size(44.dp)
                    .clip(accentShape)
                    .background(accentColor)
            )
            ExpressiveLivingShapeBadge(
                shape = badgeShape,
                containerColor = badgeColor,
                size = if (isWideTablet) 96.dp else 86.dp,
                animateRotation = false
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeContentColor,
                    modifier = Modifier.size(if (isWideTablet) 42.dp else 38.dp)
                )
            }
        }

        Text(
            text = title,
            style = (if (isWideTablet) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium)
                .copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 6.dp)
        ) {
            pills.forEach { label ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingLanguageAndSyncPage(
    langCode: String,
    selectedLanguage: AppLanguage,
    cloudSyncTitle: String,
    cloudSyncBody: String,
    isWideTablet: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val titleText = when (langCode) {
        "ru" -> "Выберите язык"
        "uk" -> "Оберіть мову"
        "de" -> "Sprache wählen"
        "es" -> "Elige tu idioma"
        else -> "Choose your language"
    }
    val subtitleText = when (langCode) {
        "ru" -> "Его можно изменить позже в настройках профиля."
        "uk" -> "Мову можна змінити пізніше в налаштуваннях профілю."
        "de" -> "Du kannst sie später in den Einstellungen ändern."
        "es" -> "Puedes cambiarlo luego en los ajustes del perfil."
        else -> "You can change this anytime in profile settings."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ExpressiveLivingShapeBadge(
            shape = ExpressiveShapes.WavyCircle,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            size = if (isWideTablet) 72.dp else 64.dp,
            animateRotation = false
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = titleText,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(if (isWideTablet) 32.dp else 28.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        // Clean 2×3 language grid (replaces the cramped top strip!)
        val langs = AppLanguage.entries
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            langs.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { lang ->
                        val selected = selectedLanguage == lang
                        val containerColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(180),
                            label = "langCardBg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            },
                            animationSpec = tween(180),
                            label = "langCardBorder"
                        )
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            shape = RoundedCornerShape(18.dp),
                            color = containerColor,
                            border = BorderStroke(if (selected) 1.4.dp else 0.75.dp, borderColor),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .expressivePress(pressedScale = 0.96f)
                                .testTag("auth_lang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lang.shortBadge,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Compact Cloud Sync & Free Spark Quotas info pill
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.Cookie7,
                    containerColor = ExpressiveCoralBadge,
                    size = 38.dp,
                    animateRotation = false
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudSync,
                        contentDescription = null,
                        tint = ExpressiveOnCoralBadge,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = cloudSyncTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = cloudSyncBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthDiagnosticsDialog(
    info: AuthDiagnosticInfo,
    blurEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val strings = LocalStudioStrings.current
    var copied by remember { mutableStateOf(false) }

    ExpressiveDialogSurface(
        onDismissRequest = onDismiss,
        blurEnabled = blurEnabled
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Outlined.BugReport,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = strings.authDiagnosticsTitle,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            ExpressiveBetaBadge(label = strings.betaBadgeShort)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DiagnosticRow("Package ID", info.packageName)
            DiagnosticRow("Firebase Project", info.firebaseProjectId ?: "—")
            DiagnosticRow(
                "Web Client ID",
                info.webClientId?.let { "...${it.takeLast(28)}" } ?: "—"
            )
            DiagnosticRow("Google Play Services", info.playServicesStatusText)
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
                    tint = if (info.sha1MatchesDebugKeystore) GeminiEmerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (info.sha1MatchesDebugKeystore) "SHA-1 OK" else "SHA-1 Mismatch!",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (info.sha1MatchesDebugKeystore) GeminiEmerald else MaterialTheme.colorScheme.error
                )
            }
            Surface(
                shape = ExpressiveShapes.SettingsCard,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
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
                        text = "Expected: ${info.expectedSha1}",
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
            Text(
                text = strings.authDiagnosticsBetaNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpressiveMorphOutlinedButton(onClick = onDismiss) {
                Text(
                    text = strings.close,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ExpressiveMorphButton(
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
                Text(if (copied) strings.copied else "${strings.copy} SHA-1")
            }
        }
    }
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
