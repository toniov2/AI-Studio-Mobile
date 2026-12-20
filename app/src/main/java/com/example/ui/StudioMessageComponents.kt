package com.example.ui

import android.content.Intent
import android.graphics.Bitmap
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.perf.DevicePerformanceProfile
import com.example.model.AttachmentKind
import com.example.model.AttachmentMeta
import com.example.model.ChatMessage
import com.example.model.MessageTelemetry
import com.example.model.QUICK_FOLLOW_UP_ACTIONS
import com.example.model.QuickFollowUpAction
import com.example.model.SparkModelQuotaSpec
import com.example.model.StarterPromptCard
import com.example.model.StudioAppPlatform
import com.example.model.StudioImageModelOption
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioUsageStats
import com.example.model.ToolCallTrace
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.AnimatedVoiceEqualizerBars
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveCoralBadge
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphIconButton
import com.example.ui.theme.ExpressiveMorphPill
import com.example.ui.theme.ExpressiveOnCoralBadge
import com.example.ui.theme.ExpressiveOnPlumContainer
import com.example.ui.theme.ExpressiveOnSapphireBadge
import com.example.ui.theme.ExpressiveOnTealBadge
import com.example.ui.theme.ExpressivePlumContainer
import com.example.ui.theme.ExpressiveSapphireBadge
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveStaggeredReveal
import com.example.ui.theme.ExpressiveTealBadge
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.NeighborBounceState
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.StudioFrostedChromeBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberAnimatedCounter
import com.example.ui.theme.rememberGeminiAuroraBrush
import com.example.ui.theme.rememberNeighborBounceState
import com.example.ui.theme.studioShimmer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class FullscreenImagePayload(
    val bitmap: Bitmap,
    val sourceFile: File?,
    val title: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyStudioWorkspace(
    modelOption: StudioModelOption,
    runMode: StudioRunMode = StudioRunMode.CHAT,
    appPlatform: StudioAppPlatform = StudioAppPlatform.REACT,
    usageStats: StudioUsageStats = StudioUsageStats(),
    blurEnabled: Boolean = true,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onSelectAppPlatform: (StudioAppPlatform) -> Unit = {},
    onApplyAppTemplate: (StudioAppPlatform) -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenPreview: () -> Unit = {},
    onOpenQuotaProfile: () -> Unit = {}
) {
    val strings = LocalStudioStrings.current
    val topClusterBounce = rememberNeighborBounceState()
    val starterBounce = rememberNeighborBounceState()
    val modelSpec = SparkModelQuotaSpec.forModelId(modelOption.modelId)
    val remainingToday = usageStats.remainingRpdEstimate(modelOption.modelId)
    val animatedRemaining = rememberAnimatedCounter(remainingToday)
    val targetQuotaRatio = (remainingToday.toFloat() / modelSpec.rpdLimit.coerceAtLeast(1)).coerceIn(0.04f, 1f)
    val animatedQuotaRatio by animateFloatAsState(
        targetValue = targetQuotaRatio,
        animationSpec = StudioMotion.gentleSpatialSpring(),
        label = "emptyQuotaRatio"
    )
    val starterCards = strings.localizedStarterCards

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTwoColumnGrid = maxWidth >= 600.dp
        val cardPairs = remember(starterCards) { starterCards.chunked(2) }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // PixelPlay top utility badge row: [ Beta Test v1.8 ]        ( ⚡ ) ( ⚙ )
            item(key = "pixelplay_top_badge_row") {
                ExpressiveStaggeredReveal(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveBetaBadge(
                            label = strings.betaPillLabel,
                            onClick = onOpenQuotaProfile,
                            modifier = Modifier
                                .neighborBounce(topClusterBounce, 0)
                                .testTag("empty_beta_pill")
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveMorphIconButton(
                                onClick = onOpenQuotaProfile,
                                visualSize = 38.dp,
                                restingRadius = 19.dp,
                                selectedRadius = 12.dp,
                                contentColor = MaterialTheme.colorScheme.primary
                            ) { tint ->
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = strings.quotaTooltip,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            ExpressiveMorphIconButton(
                                onClick = onOpenSettings,
                                visualSize = 38.dp,
                                restingRadius = 19.dp,
                                selectedRadius = 12.dp
                            ) { tint ->
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = strings.settingsShortcutDesc,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // PixelPlay Stacked Editorial Title + Floating Circular Action Button
            item(key = "pixelplay_hero_title_row") {
                ExpressiveStaggeredReveal(index = 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.emptyHeroTitle,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    lineHeight = 38.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${modelOption.displayName} • ${strings.quotaCardTier}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        ExpressiveMorphIconButton(
                            onClick = onOpenPreview,
                            visualSize = 58.dp,
                            restingRadius = 29.dp,
                            selectedRadius = 18.dp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .expressivePress(pressedScale = 0.88f)
                                .testTag("empty_open_preview_button")
                        ) { tint ->
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = strings.openPreviewButton,
                                tint = tint,
                                modifier = Modifier.size(25.dp)
                            )
                        }
                    }
                }
            }

            // PixelPlay Floating Geometric Shape Cluster (5 interactive drifting expressive shapes)
            item(key = "pixelplay_floating_cluster") {
                ExpressiveStaggeredReveal(index = 2) {
                    PixelPlayHeroFloatingCluster(
                        previewLabel = strings.previewLabel,
                        onClickStarterIndex = { idx ->
                            starterCards.getOrNull(idx)?.let(onStarterCardClick)
                        },
                        onOpenPreview = onOpenPreview
                    )
                }
            }

            // PixelPlay Horizontal Pastel Gradient Highlight Banner + Overlapping Mini Shapes
            item(key = "pixelplay_gradient_banner") {
                ExpressiveStaggeredReveal(index = 3) {
                    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
                    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
                    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
                    val bannerBrush = remember(primaryContainer, tertiaryContainer, secondaryContainer) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                primaryContainer,
                                tertiaryContainer.copy(alpha = 0.92f),
                                secondaryContainer
                            )
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressivePress()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenQuotaProfile)
                            .testTag("empty_quota_pill")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bannerBrush)
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.quotaCardTier.uppercase(),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${strings.quotaCardRemaining(animatedRemaining, modelSpec.rpdLimit)} • ${modelOption.shortBadge}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.84f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LinearProgressIndicator(
                                    progress = { animatedQuotaRatio },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                )
                            }

                            // Overlapping trio of PixelPlay mini Expressive shapes
                            Box(
                                modifier = Modifier
                                    .width(84.dp)
                                    .height(42.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                ExpressiveLivingShapeBadge(
                                    shape = ExpressiveShapes.ScallopFlower,
                                    containerColor = ExpressivePlumContainer,
                                    size = 34.dp,
                                    animateRotation = false,
                                    modifier = Modifier.offset(x = (-42).dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = ExpressiveOnPlumContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .offset(x = (-20).dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ExpressiveCoralBadge,
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_studio_symbol),
                                            contentDescription = null,
                                            tint = ExpressiveOnCoralBadge,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Google AI Studio App Builder Quick Platform Shelf (Frosted Glass Card)
            item(key = "app_builder_platform_shelf") {
                ExpressiveStaggeredReveal(index = 4) {
                    val platformBounce = rememberNeighborBounceState()
                    val shelfShape = RoundedCornerShape(22.dp)
                    Surface(
                        shape = shelfShape,
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.dp,
                            if (runMode == StudioRunMode.APP_BUILDER) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shelfShape)
                            .testTag("empty_app_builder_shelf")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            StudioFrostedChromeBackdrop(
                                enabled = blurEnabled,
                                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                style = FrostedSurfaceStyle.GLASS_CARD,
                                shape = shelfShape,
                                modifier = Modifier.matchParentSize()
                            )
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Apps,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.appBuilderTitle,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (runMode == StudioRunMode.APP_BUILDER) {
                                        TextButton(
                                            onClick = { onApplyAppTemplate(appPlatform) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(
                                                text = strings.appBuilderTemplateBtn,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StudioAppPlatform.entries.forEachIndexed { idx, platform ->
                                        val selected = runMode == StudioRunMode.APP_BUILDER && appPlatform == platform
                                        ExpressiveMorphPill(
                                            selected = selected,
                                            onClick = {
                                                onSelectAppPlatform(platform)
                                                onApplyAppTemplate(platform)
                                            },
                                            unselectedRadius = 12.dp,
                                            selectedRadius = 22.dp,
                                            pressedRadius = 9.dp,
                                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier
                                                .neighborBounce(platformBounce, idx, pressedScale = 1.05f)
                                                .testTag("empty_platform_${platform.name.lowercase()}")
                                        ) { tint ->
                                            Text(
                                                text = platform.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = tint
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // PixelPlay Stadium Pill Starter Rows
            if (isTwoColumnGrid) {
                itemsIndexed(
                    items = cardPairs,
                    key = { rowIdx, _ -> "row_$rowIdx" },
                    contentType = { _, _ -> "starter_row_pair" }
                ) { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, card ->
                            val globalIndex = rowIdx * 2 + colIdx
                            PixelPlayStarterPillRow(
                                card = card,
                                index = globalIndex,
                                highlighted = globalIndex == 0,
                                bounceState = starterBounce,
                                onClick = { onStarterCardClick(card) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = starterCards,
                    key = { idx, card -> "${idx}_${card.kindHint}" },
                    contentType = { _, _ -> "starter_row" }
                ) { index, card ->
                    PixelPlayStarterPillRow(
                        card = card,
                        index = index,
                        highlighted = index == 0,
                        bounceState = starterBounce,
                        onClick = { onStarterCardClick(card) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PixelPlayHeroFloatingCluster(
    previewLabel: String,
    onClickStarterIndex: (Int) -> Unit,
    onOpenPreview: () -> Unit
) {
    val auroraBrush = rememberGeminiAuroraBrush(active = false, alpha = 0.72f)
    val density = LocalDensity.current.density
    val lowRam = DevicePerformanceProfile.isLegacyOrLowRam
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val heroImageScrim = remember(primaryColor, tertiaryColor) {
        Brush.verticalGradient(
            colors = listOf(
                primaryColor.copy(alpha = 0.25f),
                tertiaryColor.copy(alpha = 0.42f)
            )
        )
    }

    // Calm single gentle drift for the hero cluster centerpiece
    val clusterTransition = rememberInfiniteTransition(label = "heroCluster")
    val driftState = clusterTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "clusterDrift"
    )
    val pulseState = remember { mutableStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp),
        contentAlignment = Alignment.Center
    ) {
        // Calm, subtle M3 Expressive tonal halos behind the interactive preview cards
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(196.dp)
                .graphicsLayer {
                    scaleX = pulseState.value
                    scaleY = pulseState.value
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.14f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 58.dp, y = 14.dp)
                .size(46.dp)
                .graphicsLayer {
                    translationY = driftState.value * 4f * density
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.24f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = (-62).dp, y = (-14).dp)
                .size(40.dp)
                .graphicsLayer {
                    translationY = -driftState.value * 3.5f * density
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.26f))
        )

        // 1. Center large tilted stadium pill (-32° angle) — Live Preview
        Surface(
            onClick = onOpenPreview,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = if (lowRam) 1.dp else 6.dp,
            border = BorderStroke(1.5.dp, auroraBrush),
            modifier = Modifier
                .width(114.dp)
                .height(164.dp)
                .graphicsLayer {
                    val p = driftState.value
                    translationY = p * 4.5f * density
                    rotationZ = -32f + p * 1.5f
                }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero),
                    contentDescription = "Центральное превью AI Studio",
                    contentScale = ContentScale.Crop,
                    alpha = 0.72f,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(heroImageScrim)
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer { rotationZ = 32f },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_studio_symbol),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = previewLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }

        // 2. Top-left floating Clover — Google Search
        Surface(
            onClick = { onClickStarterIndex(0) },
            shape = ExpressiveShapes.Clover,
            color = ExpressiveTealBadge,
            shadowElevation = if (lowRam) 1.dp else 4.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 12.dp, y = 12.dp)
                .size(58.dp)
                .graphicsLayer {
                    val p = -driftState.value
                    translationY = p * 5f * density
                    rotationZ = p * 5f
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.graphicsLayer { rotationZ = driftState.value * 5f }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Быстрый поиск Google",
                    tint = ExpressiveOnTealBadge,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // 3. Middle-right vivid Coral WavyCircle — Nano Banana Photo AI
        Surface(
            onClick = { onClickStarterIndex(3) },
            shape = ExpressiveShapes.WavyCircle,
            color = ExpressiveCoralBadge,
            shadowElevation = if (lowRam) 1.dp else 5.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-10).dp, y = (-8).dp)
                .size(64.dp)
                .graphicsLayer {
                    val p = driftState.value
                    translationY = p * 5f * density
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = "Фото AI Nano Banana",
                    tint = ExpressiveOnCoralBadge,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // 4. Bottom-left tilted Squircle — Code & Live HTML
        Surface(
            onClick = { onClickStarterIndex(1) },
            shape = ExpressiveShapes.Squircle,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = if (lowRam) 1.dp else 4.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 18.dp, y = (-8).dp)
                .size(72.dp)
                .graphicsLayer {
                    val p = -driftState.value
                    translationY = p * 4f * density
                    rotationZ = -13f + p * 2.5f
                }
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.graphicsLayer { rotationZ = 13f - (-driftState.value * 2.5f) }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Code,
                    contentDescription = "Код и Live Превью",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // 5. Bottom-right ScallopFlower seal — Functions & Math
        Surface(
            onClick = { onClickStarterIndex(2) },
            shape = ExpressiveShapes.ScallopFlower,
            color = ExpressiveSapphireBadge,
            shadowElevation = if (lowRam) 1.dp else 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-18).dp, y = (-4).dp)
                .size(84.dp)
                .graphicsLayer {
                    translationY = driftState.value * 4.5f * density
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Functions,
                    contentDescription = "Живые функции и калькулятор",
                    tint = ExpressiveOnSapphireBadge,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelPlayStarterPillRow(
    card: StarterPromptCard,
    index: Int,
    highlighted: Boolean,
    bounceState: NeighborBounceState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (card.kindHint) {
        "FUNCTIONS" -> Icons.Outlined.Functions
        "SEARCH" -> Icons.Outlined.Search
        "APP_BUILDER", "CODE" -> Icons.Outlined.Code
        "COMPARE" -> Icons.AutoMirrored.Outlined.CompareArrows
        "IMAGE_GEN" -> Icons.Outlined.AutoFixHigh
        "JSON" -> Icons.Outlined.DataObject
        "DOC" -> Icons.Outlined.Description
        else -> Icons.Outlined.AutoAwesome
    }
    val (badgeContainer, badgeTint) = when (index % 4) {
        0 -> MaterialTheme.colorScheme.surface.copy(alpha = 0.22f) to MaterialTheme.colorScheme.onPrimaryContainer
        1 -> ExpressivePlumContainer to ExpressiveOnPlumContainer
        2 -> ExpressiveTealBadge to ExpressiveOnTealBadge
        else -> ExpressiveCoralBadge to ExpressiveOnCoralBadge
    }

    val containerColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val titleColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val subtitleColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val badgeShape = when (index % 5) {
        0 -> ExpressiveShapes.Clover
        1 -> ExpressiveShapes.ScallopFlower
        2 -> ExpressiveShapes.Cookie7
        3 -> ExpressiveShapes.GemDiamond
        else -> ExpressiveShapes.SoftHexFlower
    }

    ExpressiveStaggeredReveal(index = index + 4, modifier = modifier) {
        Surface(
            onClick = onClick,
            color = containerColor,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = badgeShape,
                    containerColor = badgeContainer,
                    size = 42.dp,
                    animateRotation = false
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (highlighted) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = null,
                        tint = titleColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (highlighted) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Запустить ${card.title}",
                            tint = if (highlighted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageFeed(
    messages: List<ChatMessage>,
    generationState: GenerationUiState,
    compareState: CompareSessionState?,
    isWideLayout: Boolean,
    compactDensity: Boolean = false,
    speakingMessageId: String?,
    messageTelemetry: Map<String, MessageTelemetry>,
    onToggleSpeak: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit,
    onEditUserMessage: (ChatMessage) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onForkFromMessage: (ChatMessage) -> Unit = {},
    onBookmarkMessage: (ChatMessage) -> Unit = {},
    onInspectMessage: (ChatMessage, MessageTelemetry?) -> Unit = { _, _ -> },
    onOpenMessageActions: (ChatMessage, MessageTelemetry?) -> Unit = { _, _ -> },
    onQuickFollowUp: (QuickFollowUpAction) -> Unit = {},
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onRetryError: () -> Unit = {},
    onDismissError: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isBusy = generationState is GenerationUiState.Thinking ||
        generationState is GenerationUiState.Streaming
    val showScrollToBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()
            listState.canScrollForward &&
                lastVisible != null &&
                (lastVisible.index < layoutInfo.totalItemsCount - 1 ||
                    lastVisible.offset + lastVisible.size > layoutInfo.viewportEndOffset + 24)
        }
    }

    val feedRootId = messages.firstOrNull()?.id
    var trackedRootId by remember { mutableStateOf<String?>(null) }
    var knownLastUserId by remember { mutableStateOf<String?>(null) }
    var initializedFeed by remember { mutableStateOf(false) }
    var justSentUserMsgId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(feedRootId, messages.size, compareState != null, generationState is GenerationUiState.Error) {
        val newestUser = messages.lastOrNull { it.role == "user" }
        val isNewSession = initializedFeed && feedRootId != null && trackedRootId != null && feedRootId != trackedRootId
        val isInitialLoad = !initializedFeed || isNewSession
        if (isInitialLoad) {
            trackedRootId = feedRootId
            knownLastUserId = newestUser?.id
            justSentUserMsgId = null
            initializedFeed = true
        } else if (newestUser != null && newestUser.id.isNotBlank() && newestUser.id != knownLastUserId) {
            knownLastUserId = newestUser.id
            justSentUserMsgId = newestUser.id
        }
        val totalItems = messages.size + (if (compareState != null) 1 else 0) +
            (if (generationState is GenerationUiState.Error) 1 else 0)
        if (totalItems > 0) {
            val targetIdx = (totalItems - 1).coerceAtLeast(0)
            if (isInitialLoad) {
                // Instant jump avoids composing & laying out dozens of markdown messages during chat open.
                listState.scrollToItem(targetIdx)
            } else {
                val firstVisible = listState.firstVisibleItemIndex
                if (targetIdx - firstVisible > 6) {
                    listState.scrollToItem((targetIdx - 3).coerceAtLeast(0))
                }
                listState.animateScrollToItem(targetIdx)
            }
        }
    }

    LaunchedEffect(isBusy, compareState != null) {
        if (!isBusy && compareState == null) return@LaunchedEffect
        val pollMs = if (DevicePerformanceProfile.isLegacyOrLowRam) 220L else 180L
        while (true) {
            delay(pollMs)
            if (!showScrollToBottom && listState.canScrollForward) {
                val totalItems = listState.layoutInfo.totalItemsCount
                if (totalItems > 0) {
                    listState.scrollToItem(totalItems - 1, scrollOffset = Int.MAX_VALUE / 2)
                }
            }
        }
    }

    val strings = LocalStudioStrings.current

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (compactDensity) 12.dp else 16.dp,
                end = if (compactDensity) 12.dp else 16.dp,
                top = if (compactDensity) 10.dp else 16.dp,
                bottom = 84.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compactDensity) 10.dp else 16.dp)
        ) {
            itemsIndexed(
                items = messages,
                key = { idx, msg -> msg.id.ifBlank { "pending_${msg.role}_$idx" } },
                contentType = { _, msg -> msg.role }
            ) { idx, msg ->
                val msgKey = msg.id.ifBlank { "pending_${msg.role}_$idx" }
                val isLastModel = idx == messages.lastIndex && msg.role == "model"
                Box(
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        placementSpec = StudioMotion.placementSpring,
                        fadeOutSpec = null
                    )
                ) {
                    if (msg.role == "user") {
                        UserMessageBubble(
                            message = msg,
                            showActions = !isBusy,
                            animateEntrance = msg.id.isNotBlank() && msg.id == justSentUserMsgId,
                            onEdit = { onEditUserMessage(msg) },
                            onDelete = { onDeleteMessage(msg) },
                            onOpenImage = onOpenImage
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ModelMessageCard(
                                messageId = msgKey,
                                text = msg.text,
                                thoughtsText = messageTelemetry[msg.id]?.thoughtsText.orEmpty(),
                                modelId = msg.modelUsed,
                                attachments = msg.attachments,
                                telemetry = messageTelemetry[msg.id],
                                compactDensity = compactDensity,
                                isStreaming = false,
                                isSpeaking = speakingMessageId == msgKey,
                                showRegenerate = isLastModel && !isBusy,
                                showActions = !isBusy,
                                onToggleSpeak = { onToggleSpeak(msgKey, msg.text) },
                                onOpenImage = onOpenImage,
                                onRegenerate = onRegenerate,
                                onFork = { onForkFromMessage(msg) },
                                onBookmark = { onBookmarkMessage(msg) },
                                onInspect = { onInspectMessage(msg, messageTelemetry[msg.id]) },
                                onOpenActionSheet = { onOpenMessageActions(msg, messageTelemetry[msg.id]) }
                            )
                            if (isLastModel && !isBusy && compareState == null && msg.text.isNotBlank()) {
                                val localizedFollowUps = remember(strings.langCode) {
                                    strings.localizedFollowUps.mapNotNull { (id, label) ->
                                        QUICK_FOLLOW_UP_ACTIONS.firstOrNull { it.id == id }?.copy(label = label)
                                    }.ifEmpty { QUICK_FOLLOW_UP_ACTIONS }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    localizedFollowUps.forEach { action ->
                                        Surface(
                                            onClick = { onQuickFollowUp(action) },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("follow_up_${action.id}")
                                        ) {
                                            Text(
                                                text = action.label,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (compareState != null) {
                item(key = "compare_panel", contentType = "compare") {
                    Box(modifier = Modifier.animateItem(placementSpec = StudioMotion.placementSpring)) {
                        CompareSessionCard(
                            compareState = compareState,
                            isWideLayout = isWideLayout,
                            onChooseCandidate = onChooseCompareCandidate,
                            onDismiss = onDismissCompare
                        )
                    }
                }
            }

            if (compareState == null) {
                when (generationState) {
                    is GenerationUiState.Thinking -> {
                        item(key = "thinking_indicator", contentType = "thinking") {
                            val isImageModel = StudioImageModelOption.entries.any { it.modelId == generationState.modelId }
                            if (isImageModel) {
                                ImageGeneratingCard(modelName = StudioModelOption.shortLabelForAny(generationState.modelId))
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 10.dp)
                                        .animateItem(placementSpec = StudioMotion.placementSpring),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GeminiPulseDot(color = MaterialTheme.colorScheme.tertiary, size = 8.dp)
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = strings.modelThinkingText(
                                            StudioModelOption.shortLabelForAny(generationState.modelId)
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    is GenerationUiState.Streaming -> {
                        item(key = "streaming_card", contentType = "streaming") {
                            ModelMessageCard(
                                messageId = "streaming",
                                text = generationState.text,
                                thoughtsText = generationState.thoughtsText,
                                modelId = generationState.modelId,
                                attachments = emptyList(),
                                telemetry = null,
                                compactDensity = compactDensity,
                                isStreaming = true,
                                isSpeaking = false,
                                showRegenerate = false,
                                showActions = false,
                                onToggleSpeak = {},
                                onOpenImage = {},
                                onRegenerate = {},
                                onFork = {},
                                onInspect = {}
                            )
                        }
                    }
                    is GenerationUiState.Error -> {
                        item(key = "generation_error_card", contentType = "error") {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = generationState.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                    ) {
                                        TextButton(onClick = onDismissError) {
                                            Text(strings.dismiss)
                                        }
                                        ExpressiveMorphButton(
                                            onClick = onRetryError,
                                            modifier = Modifier.testTag("retry_error_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.retry)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    GenerationUiState.Idle -> Unit
                }
            }
        }

        AnimatedVisibility(
            visible = showScrollToBottom,
            enter = fadeIn() + scaleIn(initialScale = 0.72f, animationSpec = StudioMotion.snappySpring()),
            exit = fadeOut() + scaleOut(targetScale = 0.72f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 12.dp)
        ) {
            ExpressiveMorphIconButton(
                onClick = {
                    scope.launch {
                        val totalItems = messages.size + (if (compareState != null) 1 else 0)
                        val lastIdx = (totalItems - 1).coerceAtLeast(0)
                        listState.animateScrollToItem(lastIdx)
                    }
                },
                visualSize = 40.dp,
                restingRadius = 20.dp,
                selectedRadius = 14.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.primary,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.testTag("scroll_to_bottom_fab")
            ) { tint ->
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Прокрутить вниз",
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CompareSessionCard(
    compareState: CompareSessionState,
    isWideLayout: Boolean,
    onChooseCandidate: (CompareCandidateState) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Сравнение A/B",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dismiss_compare_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Закрыть сравнение"
                    )
                }
            }

            if (isWideLayout) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    CompareCandidatePane(
                        candidate = compareState.left,
                        onChoose = { onChooseCandidate(compareState.left) },
                        modifier = Modifier.weight(1f)
                    )
                    CompareCandidatePane(
                        candidate = compareState.right,
                        onChoose = { onChooseCandidate(compareState.right) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompareCandidatePane(
                        candidate = compareState.left,
                        onChoose = { onChooseCandidate(compareState.left) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CompareCandidatePane(
                        candidate = compareState.right,
                        onChoose = { onChooseCandidate(compareState.right) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareCandidatePane(
    candidate: CompareCandidateState,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${candidate.slotLabel} · ${candidate.model.displayName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    candidate.telemetry?.let { tel ->
                        val sec = String.format(Locale.US, "%.1f с", tel.durationMs / 1000.0)
                        val tokText = tel.tokenUsage?.let { " · ${it.totalTokens} ток." }.orEmpty()
                        Text(
                            text = "$sec$tokText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (candidate.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else if (candidate.text.isNotBlank()) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(candidate.text))
                            copied = true
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_compare_${candidate.model.modelId}")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = "Копировать вариант ${candidate.slotLabel}",
                            tint = if (copied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (candidate.thoughtsText.isNotBlank()) {
                ThoughtsAccordion(
                    thoughtsText = candidate.thoughtsText,
                    initiallyExpanded = false
                )
            }

            if (candidate.error != null) {
                Text(
                    text = candidate.error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (candidate.text.isNotBlank()) {
                StudioMarkdownContent(
                    markdown = candidate.text,
                    isStreaming = candidate.isLoading
                )
            } else if (candidate.isLoading) {
                Text(
                    text = LocalStudioStrings.current.compareCandidateWaiting,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!candidate.isLoading && candidate.text.isNotBlank()) {
                ExpressiveMorphButton(
                    onClick = onChoose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choose_compare_${candidate.model.modelId}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(LocalStudioStrings.current.compareChooseAnswer)
                }
            }
        }
    }
}

@Composable
private fun ImageGeneratingCard(modelName: String) {
    val strings = LocalStudioStrings.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoFixHigh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.imageGeneratingTitle(modelName),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
            )
            Text(
                text = strings.imageGeneratingSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun UserMessageBubble(
    message: ChatMessage,
    showActions: Boolean,
    animateEntrance: Boolean = false,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val entranceProgress = remember(message.id) {
        androidx.compose.animation.core.Animatable(if (animateEntrance) 0f else 1f)
    }

    LaunchedEffect(animateEntrance, message.id) {
        if (animateEntrance && entranceProgress.value < 1f) {
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = 0.72f,
                    stiffness = 380f
                )
            )
        }
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = entranceProgress.value
                if (p < 0.999f) {
                    translationY = (1f - p) * 26f * density
                    val s = 0.93f + 0.07f * p
                    scaleX = s
                    scaleY = s
                    alpha = (0.25f + 0.75f * p).coerceIn(0f, 1f)
                }
            },
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (message.attachments.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    items = message.attachments,
                    contentType = { AttachmentKind.fromName(it.kind).name }
                ) { meta ->
                    if (AttachmentKind.fromName(meta.kind) == AttachmentKind.IMAGE) {
                        CachedImageThumbnailCard(
                            meta = meta,
                            compactSize = 96.dp,
                            onOpenImage = onOpenImage
                        )
                    } else {
                        AttachmentMetaChip(meta = meta)
                    }
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 580.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        if (showActions) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-2).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        copied = true
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("copy_user_msg_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Копировать запрос",
                        tint = if (copied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_user_msg_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Изменить и переотправить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_user_msg_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Удалить сообщение",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private sealed interface CachedImageLoadState {
    data object Loading : CachedImageLoadState
    data class Loaded(val bitmap: Bitmap, val file: File) : CachedImageLoadState
    data object Missing : CachedImageLoadState
}

@Composable
private fun CachedImageThumbnailCard(
    meta: AttachmentMeta,
    compactSize: androidx.compose.ui.unit.Dp?,
    onOpenImage: (FullscreenImagePayload) -> Unit
) {
    val context = LocalContext.current
    val loadState by produceState<CachedImageLoadState>(
        initialValue = CachedImageLoadState.Loading,
        key1 = meta.name,
        key2 = meta.sizeBytes
    ) {
        value = withContext(Dispatchers.IO) {
            val file = LocalMediaCache.resolveCachedImageFile(context, meta)
            if (file != null) {
                val bmp = LocalMediaCache.loadThumbnailFromFile(file)
                if (bmp != null) {
                    CachedImageLoadState.Loaded(bmp, file)
                } else {
                    CachedImageLoadState.Missing
                }
            } else {
                CachedImageLoadState.Missing
            }
        }
    }

    val boxModifier = if (compactSize != null) {
        Modifier.size(compactSize)
    } else {
        Modifier
            .fillMaxWidth()
            .height(260.dp)
    }

    when (val state = loadState) {
        CachedImageLoadState.Loading -> {
            Box(
                modifier = boxModifier
                    .clip(MaterialTheme.shapes.medium)
                    .studioShimmer()
            )
        }
        is CachedImageLoadState.Loaded -> {
            Surface(
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = boxModifier
                    .clip(MaterialTheme.shapes.medium)
                    .expressivePress()
                    .clickable {
                        onOpenImage(FullscreenImagePayload(state.bitmap, state.file, meta.name))
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = state.bitmap.asImageBitmap(),
                        contentDescription = meta.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ZoomOutMap,
                            contentDescription = meta.name,
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
        }
        CachedImageLoadState.Missing -> {
            AttachmentMetaChip(meta = meta)
        }
    }
}

@Composable
private fun AttachmentMetaChip(meta: AttachmentMeta) {
    val kind = AttachmentKind.fromName(meta.kind)
    val icon = when (kind) {
        AttachmentKind.IMAGE -> Icons.Outlined.Image
        AttachmentKind.DOCUMENT -> Icons.Outlined.Description
        AttachmentKind.AUDIO -> Icons.Outlined.AudioFile
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = kind.label,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = meta.name,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp)
            )
            Text(
                text = formatFileSize(meta.sizeBytes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThoughtsAccordion(
    thoughtsText: String,
    initiallyExpanded: Boolean
) {
    val strings = LocalStudioStrings.current
    var expanded by remember(initiallyExpanded) { mutableStateOf(initiallyExpanded) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = StudioMotion.snappySpring(),
        label = "thoughtsChevronRotation"
    )
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.thoughtsTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = strings.thoughtsTitle,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = thoughtsText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolCallsAccordion(toolCalls: List<ToolCallTrace>) {
    val strings = LocalStudioStrings.current
    var expanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = StudioMotion.snappySpring(),
        label = "toolsChevronRotation"
    )
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Functions,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.toolCallsTitle(toolCalls.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = strings.toolCallsTitle(toolCalls.size),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                Column(
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    toolCalls.forEach { call ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${call.name}(${call.argsJson})",
                                style = StudioCodeTextStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "→ ${call.resultJson}",
                                style = StudioCodeTextStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelMessageCard(
    messageId: String,
    text: String,
    thoughtsText: String,
    modelId: String,
    attachments: List<AttachmentMeta>,
    telemetry: MessageTelemetry?,
    compactDensity: Boolean = false,
    isStreaming: Boolean,
    isSpeaking: Boolean,
    showRegenerate: Boolean,
    showActions: Boolean = true,
    onToggleSpeak: () -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit,
    onFork: () -> Unit = {},
    onBookmark: () -> Unit = {},
    onInspect: () -> Unit = {},
    onOpenActionSheet: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (compactDensity) 2.dp else 4.dp, vertical = if (compactDensity) 2.dp else 4.dp),
        verticalArrangement = Arrangement.spacedBy(if (compactDensity) 8.dp else 10.dp)
    ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    val isImageModel = StudioImageModelOption.entries.any { it.modelId == modelId }
                    val modelBadgeShape = remember(modelId, isImageModel) {
                        if (isImageModel) {
                            ExpressiveShapes.WavyCircle
                        } else {
                            when (StudioModelOption.fromModelId(modelId)) {
                                StudioModelOption.GEMINI_4_HYDROGEN -> ExpressiveShapes.ScallopFlower
                                StudioModelOption.GEMINI_HELIUM -> ExpressiveShapes.Clover
                                StudioModelOption.GEMINI_3_8_FLASH -> ExpressiveShapes.GemDiamond
                                StudioModelOption.GEMINI_3_5_FLASH_LITE -> ExpressiveShapes.SoftHexFlower
                            }
                        }
                    }
                    ExpressiveLivingShapeBadge(
                        shape = modelBadgeShape,
                        containerColor = if (isImageModel) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f)
                        },
                        size = 28.dp,
                        animateRotation = false,
                        continuousSpin = false
                    ) {
                        if (isImageModel) {
                            Icon(
                                imageVector = Icons.Outlined.AutoFixHigh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_studio_symbol),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = StudioModelOption.shortLabelForAny(modelId),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isStreaming) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimatedVoiceEqualizerBars(
                                color = MaterialTheme.colorScheme.tertiary,
                                barCount = 3,
                                maxHeight = 13.dp
                            )
                            Text(
                                text = "поток",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 1
                            )
                        }
                    } else if (isSpeaking) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimatedVoiceEqualizerBars(
                                color = MaterialTheme.colorScheme.primary,
                                barCount = 4,
                                maxHeight = 14.dp
                            )
                            Text(
                                text = "озвучка",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    } else if (telemetry != null && (telemetry.durationMs > 0L || telemetry.tokenUsage != null)) {
                        val metricsLabel = buildString {
                            if (telemetry.durationMs > 0L) {
                                append(String.format(Locale.US, "%.1f с", telemetry.durationMs / 1000.0))
                            }
                            telemetry.tokenUsage?.let { usage ->
                                if (isNotEmpty()) append(" · ")
                                append("↑${usage.promptTokens} ↓${usage.candidatesTokens}")
                            }
                        }
                        if (metricsLabel.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = metricsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (thoughtsText.isNotBlank()) {
                ThoughtsAccordion(
                    thoughtsText = thoughtsText,
                    initiallyExpanded = isStreaming && text.isBlank()
                )
            }

            if (telemetry != null && telemetry.toolCalls.isNotEmpty()) {
                ToolCallsAccordion(toolCalls = telemetry.toolCalls)
            }

            if (attachments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attachments.forEach { meta ->
                        if (AttachmentKind.fromName(meta.kind) == AttachmentKind.IMAGE) {
                            CachedImageThumbnailCard(
                                meta = meta,
                                compactSize = null,
                                onOpenImage = onOpenImage
                            )
                        } else {
                            AttachmentMetaChip(meta = meta)
                        }
                    }
                }
            }

            if (text.isNotBlank()) {
                StudioMarkdownContent(
                    markdown = text,
                    isStreaming = isStreaming
                )
            }

            if (telemetry != null && (telemetry.groundingSources.isNotEmpty() || telemetry.webSearchQueries.isNotEmpty() || telemetry.retrievedUrls.isNotEmpty())) {
                val strings = LocalStudioStrings.current
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (telemetry.webSearchQueries.isNotEmpty()) {
                        Text(
                            text = "${strings.searchQueriesLabel}: ${telemetry.webSearchQueries.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (telemetry.groundingSources.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            telemetry.groundingSources.forEach { source ->
                                Surface(
                                    onClick = { runCatching { uriHandler.openUri(source.uri) } },
                                    shape = ExpressiveShapes.Pill,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    modifier = Modifier.expressivePress()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                            contentDescription = strings.groundingSourcesLabel,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = source.domain.ifBlank { source.title },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 180.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (telemetry.retrievedUrls.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            telemetry.retrievedUrls.forEach { url ->
                                Surface(
                                    onClick = { runCatching { uriHandler.openUri(url) } },
                                    shape = ExpressiveShapes.Pill,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                    modifier = Modifier.expressivePress()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Link,
                                            contentDescription = strings.retrievedUrlsLabel,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = url.removePrefix("https://").removePrefix("http://"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 200.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!isStreaming) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleSpeak,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tts_button_$messageId")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) {
                                Icons.Outlined.Stop
                            } else {
                                Icons.AutoMirrored.Outlined.VolumeUp
                            },
                            contentDescription = if (isSpeaking) "Остановить озвучку" else "Озвучить ответ",
                            tint = if (isSpeaking) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(text))
                            copied = true
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("copy_model_msg_button_$messageId")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = "Копировать ответ",
                            tint = if (copied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (showRegenerate) {
                        IconButton(
                            onClick = onRegenerate,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("regenerate_model_msg_button_$messageId")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Повторить генерацию",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (showActions) {
                        IconButton(
                            onClick = onOpenActionSheet,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("more_actions_model_msg_button_$messageId")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "Быстрое меню действий",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
    }
}
