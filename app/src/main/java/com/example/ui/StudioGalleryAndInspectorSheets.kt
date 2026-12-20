package com.example.ui

import android.content.Intent
import android.graphics.Bitmap
import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.media.CachedGalleryItem
import com.example.media.LocalMediaCache
import com.example.model.ChatMessage
import com.example.model.MessageTelemetry
import com.example.model.StudioModelOption
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.PixelPlaySegmentedPillSwitch
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberNeighborBounceState
import com.example.ui.theme.studioShimmer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private sealed interface GalleryThumbState {
    data object Loading : GalleryThumbState
    data class Loaded(val bitmap: Bitmap) : GalleryThumbState
    data object Failed : GalleryThumbState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaGallerySheet(
    onOpenFullscreen: (Bitmap, File, String) -> Unit,
    onEditBitmapInImageMode: (Bitmap, String) -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf<List<CachedGalleryItem>>(emptyList()) }

    LaunchedEffect(refreshTrigger) {
        items = LocalMediaCache.listGalleryImages(context)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = ExpressiveShapes.ScallopFlower,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        size = 42.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.galleryTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ExpressiveBetaBadge(label = "${items.size}")
                        }
                        Text(
                            text = strings.betaPillLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    onClick = { refreshTrigger++ },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .expressivePress()
                ) {
                    Box(
                        modifier = Modifier.size(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = strings.previewReloadDesc
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                ExpressiveFrostedSectionCard(
                    blurEnabled = blurEnabled,
                    style = FrostedSurfaceStyle.GLASS_CARD
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.galleryTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = strings.galleryEmptyImages,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                ) {
                    items(
                        items = items,
                        key = { it.file.absolutePath },
                        contentType = { "gallery_thumb" }
                    ) { item ->
                        GalleryThumbCard(
                            item = item,
                            onTap = { bmp ->
                                onDismiss()
                                onOpenFullscreen(bmp, item.file, item.displayName)
                            },
                            onShare = {
                                runCatching {
                                    val intent = LocalMediaCache.createShareIntent(context, item.file)
                                    context.startActivity(Intent.createChooser(intent, strings.fullscreenShare))
                                }.onFailure { err ->
                                    onNotify(err.localizedMessage ?: strings.fullscreenShare)
                                }
                            },
                            onSave = {
                                scope.launch {
                                    LocalMediaCache.saveToGallery(
                                        context = context,
                                        sourceFile = item.file,
                                        displayName = "AI_Studio_${System.currentTimeMillis()}.jpg"
                                    ).onSuccess {
                                        onNotify(strings.fullscreenSave)
                                    }.onFailure { err ->
                                        onNotify(err.localizedMessage ?: strings.fullscreenSave)
                                    }
                                }
                            },
                            onDelete = {
                                scope.launch {
                                    if (LocalMediaCache.deleteGalleryFile(item.file)) {
                                        refreshTrigger++
                                        onNotify(strings.delete)
                                    }
                                }
                            },
                            onNotify = onNotify
                        )
                    }
                }
            }

            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.End)
                    .minimumInteractiveComponentSize()
                    .expressivePress()
            ) {
                Text(
                    text = strings.close,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun GalleryThumbCard(
    item: CachedGalleryItem,
    onTap: (Bitmap) -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStudioStrings.current
    val thumbState by produceState<GalleryThumbState>(
        initialValue = GalleryThumbState.Loading,
        key1 = item.file.absolutePath
    ) {
        val maxDim = if (com.example.perf.DevicePerformanceProfile.isLegacyOrLowRam) {
            256
        } else {
            com.example.perf.DevicePerformanceProfile.thumbnailMaxDimensionPx
        }
        val loaded = LocalMediaCache.loadThumbnailFromFile(item.file, maxDimension = maxDim)
        value = if (loaded != null) GalleryThumbState.Loaded(loaded) else GalleryThumbState.Failed
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                when (val s = thumbState) {
                    is GalleryThumbState.Loaded -> onTap(s.bitmap)
                    GalleryThumbState.Loading -> onNotify(strings.loadingCloud)
                    GalleryThumbState.Failed -> onNotify(strings.galleryEmptyImages)
                }
            }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                when (val state = thumbState) {
                    GalleryThumbState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .studioShimmer()
                        )
                    }
                    is GalleryThumbState.Loaded -> {
                        Image(
                            bitmap = state.bitmap.asImageBitmap(),
                            contentDescription = item.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    GalleryThumbState.Failed -> {
                        Icon(
                            imageVector = Icons.Outlined.BrokenImage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Text(
                    text = Formatter.formatShortFileSize(context, item.sizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onSave,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("gallery_save_${item.displayName}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = strings.gallerySaveToDevice,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("gallery_share_${item.displayName}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = strings.fullscreenShare,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("gallery_delete_${item.displayName}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MessageInspectorSheet(
    message: ChatMessage,
    telemetry: MessageTelemetry?,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var copiedFeedback by remember { mutableStateOf(false) }
    val footerBounce = rememberNeighborBounceState()

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1500L)
            copiedFeedback = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.Squircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    size = 42.dp
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.inspectorTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = StudioModelOption.shortLabelForAny(message.modelUsed.ifBlank { null }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (telemetry != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (telemetry.durationMs > 0L) {
                        InspectorStatPill(
                            strings.inspectorLatencyLabel,
                            String.format(Locale.US, "%.1f s", telemetry.durationMs / 1000.0)
                        )
                    }
                    telemetry.tokenUsage?.let { tok ->
                        InspectorStatPill("In", "${tok.promptTokens} tok")
                        InspectorStatPill("Out", "${tok.candidatesTokens} tok")
                        if (tok.thoughtsTokens > 0) {
                            InspectorStatPill("Think", "${tok.thoughtsTokens} tok")
                        }
                        InspectorStatPill(strings.tokensCountBtn, "${tok.totalTokens} tok")
                    }
                    if (telemetry.toolCalls.isNotEmpty()) {
                        InspectorStatPill(strings.toolFunctionsLabel, "${telemetry.toolCalls.size}")
                    }
                    if (telemetry.groundingSources.isNotEmpty()) {
                        InspectorStatPill(strings.groundingSourcesLabel, "${telemetry.groundingSources.size}")
                    }
                }
            }

            if (telemetry != null && telemetry.toolCalls.isNotEmpty()) {
                ExpressiveFrostedSectionCard(
                    blurEnabled = blurEnabled,
                    style = FrostedSurfaceStyle.GLASS_CARD
                ) {
                    Text(
                        text = strings.toolCallsTitle(telemetry.toolCalls.size),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    telemetry.toolCalls.forEach { call ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = call.name,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Args: ${call.argsJson}",
                                    style = StudioCodeTextStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Result: ${call.resultJson}",
                                    style = StudioCodeTextStyle,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = listOf(strings.inspectorRawTextLabel, "Markdown"),
                selectedIndex = selectedTab,
                onSelectIndex = { selectedTab = it },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                height = 48.dp
            )

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                if (selectedTab == 0) {
                    SelectionContainer {
                        Text(
                            text = message.text,
                            style = StudioCodeTextStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    StudioMarkdownContent(markdown = message.text)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        runCatching {
                            val intent = LocalMediaCache.createTextShareIntent(
                                subject = "AI Studio (${message.modelUsed})",
                                content = message.text
                            )
                            context.startActivity(Intent.createChooser(intent, strings.fullscreenShare))
                        }.onFailure {
                            onNotify(strings.fullscreenShare)
                        }
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .neighborBounce(footerBounce, 0)
                        .testTag("inspector_share_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.fullscreenShare,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ExpressiveMorphButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        copiedFeedback = true
                        onNotify(strings.copied)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .neighborBounce(footerBounce, 1)
                        .testTag("inspector_copy_button")
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedFeedback) strings.copied else strings.copy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectorStatPill(label: String, value: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
