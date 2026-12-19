package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.unit.Dp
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
import com.example.ui.theme.ExpressiveStaggeredReveal
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.StudioKineticShapesBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberExpressiveGroupShape
import com.example.ui.theme.rememberNeighborBounceState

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

    var isLoading by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDiagnostics by remember { mutableStateOf(false) }
    var selectedFeatureIndex by remember { mutableIntStateOf(0) }
    val diagnostics by produceState<AuthDiagnosticInfo?>(initialValue = null, key1 = context) {
        value = withContext(Dispatchers.IO) { collectAuthDiagnostics(context) }
    }
    val langBounce = rememberNeighborBounceState()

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

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.background
        )
    )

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

        // Calm, subtle GPU-composited M3 Expressive corner shapes backdrop (zero blur)
        StudioKineticShapesBackdrop(
            enabled = true,
            intensity = 0.30f
        )

        val topStatusAndLang: @Composable () -> Unit = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpressiveStaggeredReveal(index = 0) {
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

                        if (diagnostics?.sha1MatchesDebugKeystore == true) {
                            Surface(
                                onClick = { showDiagnostics = true },
                                shape = ExpressiveShapes.Pill,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, GeminiEmerald.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePress(pressedScale = 0.93f)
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
                        }
                    }
                }

                // Connected Material 3 Expressive Button Group for live language switching
                ExpressiveStaggeredReveal(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val langs = AppLanguage.entries
                        langs.forEachIndexed { idx, lang ->
                            val selected = appLanguage == lang
                            val langInteraction = remember { MutableInteractionSource() }
                            val pressed by langInteraction.collectIsPressedAsState()
                            val groupShape = rememberExpressiveGroupShape(
                                index = idx,
                                count = langs.size,
                                selected = selected,
                                pressed = pressed,
                                outerRadius = 20.dp,
                                innerRadius = 6.dp,
                                selectedRadius = 22.dp,
                                pressedRadius = 11.dp
                            )
                            val containerColor by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                animationSpec = tween(180),
                                label = "authLangBg"
                            )
                            val contentColor by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                animationSpec = tween(180),
                                label = "authLangFg"
                            )
                            Surface(
                                onClick = { onSelectLanguage(lang) },
                                interactionSource = langInteraction,
                                shape = groupShape,
                                color = containerColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .neighborBounce(langBounce, idx, pressedScale = 1.06f)
                                    .testTag("auth_lang_${lang.code}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = lang.shortBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = contentColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val heroSection: @Composable () -> Unit = {
            ExpressiveStaggeredReveal(index = 1) {
                AuthKineticHeroStage(
                    appTitle = strings.authAppTitle,
                    headline = strings.authHeroHeadline,
                    subtitle = strings.authHeroSubtitle,
                    isWideTablet = isWideTablet
                )
            }
        }

        val betaAndFeaturesSection: @Composable () -> Unit = {
            Column(
                verticalArrangement = Arrangement.spacedBy(if (isWideTablet) 14.dp else 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Compact beta pill row
                ExpressiveStaggeredReveal(index = 2) {
                    val betaInteraction = remember { MutableInteractionSource() }
                    val betaPressed by betaInteraction.collectIsPressedAsState()
                    val betaRadius by animateDpAsState(
                        targetValue = if (betaPressed) 14.dp else 22.dp,
                        animationSpec = StudioMotion.snappySpring(),
                        label = "authBetaBannerRadius"
                    )
                    Surface(
                        onClick = { showDiagnostics = true },
                        interactionSource = betaInteraction,
                        shape = RoundedCornerShape(betaRadius),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.34f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressivePress(pressedScale = 0.97f)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isWideTablet) 16.dp else 12.dp,
                                vertical = if (isWideTablet) 12.dp else 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveLivingShapeBadge(
                                shape = ExpressiveShapes.Starburst,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                size = if (isWideTablet) 34.dp else 28.dp,
                                continuousSpin = false
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Science,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(if (isWideTablet) 18.dp else 15.dp)
                                )
                            }
                            Text(
                                text = strings.authBetaNotice,
                                style = if (isWideTablet) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Connected M3 Expressive Bento Feature Cards
                ExpressiveStaggeredReveal(index = 2) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(if (isWideTablet) 6.dp else 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AuthFeatureCard(
                            icon = Icons.Outlined.Code,
                            shape = ExpressiveShapes.ScallopFlower,
                            containerColor = ExpressiveSapphireBadge,
                            contentColor = ExpressiveOnSapphireBadge,
                            title = strings.authFeature2Title,
                            subtitle = strings.authFeature2Body,
                            selected = selectedFeatureIndex == 0,
                            isWideTablet = isWideTablet,
                            baseTopRadius = 24.dp,
                            baseBottomRadius = 8.dp,
                            onClick = { selectedFeatureIndex = 0 }
                        )
                        AuthFeatureCard(
                            icon = Icons.Outlined.PermMedia,
                            shape = ExpressiveShapes.Clover,
                            containerColor = ExpressivePlumContainer,
                            contentColor = ExpressiveOnPlumContainer,
                            title = strings.authFeature1Title,
                            subtitle = strings.authFeature1Body,
                            selected = selectedFeatureIndex == 1,
                            isWideTablet = isWideTablet,
                            baseTopRadius = 8.dp,
                            baseBottomRadius = 8.dp,
                            onClick = { selectedFeatureIndex = 1 }
                        )
                        AuthFeatureCard(
                            icon = Icons.Outlined.CloudSync,
                            shape = ExpressiveShapes.Cookie7,
                            containerColor = ExpressiveCoralBadge,
                            contentColor = ExpressiveOnCoralBadge,
                            title = strings.authFeature3Title,
                            subtitle = strings.authFeature3Body,
                            selected = selectedFeatureIndex == 2,
                            isWideTablet = isWideTablet,
                            baseTopRadius = 8.dp,
                            baseBottomRadius = 24.dp,
                            onClick = { selectedFeatureIndex = 2 }
                        )
                    }
                }
            }
        }

        val ctaAndFooterSection: @Composable () -> Unit = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val mismatchDiag = diagnostics
                if (mismatchDiag != null && !mismatchDiag.sha1MatchesDebugKeystore) {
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

                ExpressiveMorphButton(
                    onClick = {
                        if (isLoading) return@ExpressiveMorphButton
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
                        onClick = {
                            if (isLoading) return@ExpressiveMorphOutlinedButton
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

                // Stacked footer so BOTH footnote and diagnostics chip display in full with zero truncation
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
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
                            .expressivePress(pressedScale = 0.92f)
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

        if (isWideTablet) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1080.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 36.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    topStatusAndLang()
                    heroSection()
                    ctaAndFooterSection()
                }
                Box(
                    modifier = Modifier.weight(1.04f),
                    contentAlignment = Alignment.Center
                ) {
                    betaAndFeaturesSection()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                topStatusAndLang()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    heroSection()
                    betaAndFeaturesSection()
                }
                ctaAndFooterSection()
            }
        }
    }

    if (showDiagnostics) {
        val resolvedInfo = diagnostics ?: remember(context) { collectAuthDiagnostics(context) }
        AuthDiagnosticsDialog(
            info = resolvedInfo,
            blurEnabled = blurEnabled,
            onDismiss = { showDiagnostics = false }
        )
    }
}

@Composable
private fun AuthKineticHeroStage(
    appTitle: String,
    headline: String,
    subtitle: String,
    isWideTablet: Boolean
) {
    val transition = rememberInfiniteTransition(label = "authHeroHalo")
    val haloScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroHaloScale"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heroHaloAlpha"
    )

    val outerHaloSize = if (isWideTablet) 114.dp else 94.dp
    val innerHaloSize = if (isWideTablet) 88.dp else 74.dp
    val markSize = if (isWideTablet) 64.dp else 56.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isWideTablet) 10.dp else 7.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Calm, clean Material 3 Expressive breathing circular halo around the steady app mark
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(outerHaloSize)
        ) {
            Box(
                modifier = Modifier
                    .size(outerHaloSize)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                        alpha = haloAlpha
                    }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    .border(
                        width = 1.2.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(innerHaloSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f))
            )
            Surface(
                shape = ExpressiveShapes.Squircle,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)),
                modifier = Modifier.size(markSize)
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_studio_symbol),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = appTitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Text(
            text = headline,
            style = if (isWideTablet) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = if (isWideTablet) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = if (isWideTablet) 12.dp else 6.dp)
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
    selected: Boolean,
    isWideTablet: Boolean,
    baseTopRadius: Dp,
    baseBottomRadius: Dp,
    onClick: () -> Unit
) {
    val cardInteraction = remember { MutableInteractionSource() }
    val pressed by cardInteraction.collectIsPressedAsState()
    val targetTop = when {
        pressed -> 14.dp
        selected -> 24.dp
        else -> baseTopRadius
    }
    val targetBottom = when {
        pressed -> 14.dp
        selected -> 24.dp
        else -> baseBottomRadius
    }
    // Smoothly animate BOTH selecting AND deselecting corners with zero snapping
    val topRadius by animateDpAsState(targetTop, StudioMotion.snappySpring(), label = "authFeatureTopR")
    val bottomRadius by animateDpAsState(targetBottom, StudioMotion.snappySpring(), label = "authFeatureBottomR")
    val cardShape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = tween(200),
        label = "authFeatureBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)
        },
        animationSpec = tween(200),
        label = "authFeatureBorder"
    )

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        shape = cardShape,
        color = bgColor,
        border = BorderStroke(if (selected) 1.3.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress(pressedScale = 0.97f)
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (isWideTablet) 16.dp else 12.dp,
                vertical = if (isWideTablet) 14.dp else 9.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isWideTablet) 14.dp else 11.dp)
        ) {
            ExpressiveLivingShapeBadge(
                shape = shape,
                containerColor = containerColor,
                size = if (isWideTablet) 46.dp else 38.dp,
                animateRotation = selected,
                continuousSpin = false,
                rotationDegreesAmplitude = 5f
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(if (isWideTablet) 22.dp else 18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = if (isWideTablet) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = if (isWideTablet) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
