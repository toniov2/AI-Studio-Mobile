package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.AttachmentMeta
import com.example.model.ChatMessage
import com.example.model.DEFAULT_STARTER_CARDS
import com.example.model.MessageTelemetry
import com.example.model.StarterPromptCard
import com.example.model.StudioImageModelOption
import com.example.model.StudioModelOption
import java.io.File
import java.util.Locale

import android.content.Intent
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.example.model.QUICK_FOLLOW_UP_ACTIONS
import com.example.model.QuickFollowUpAction
import com.example.model.ToolCallTrace
import com.example.ui.theme.ExpressiveStaggeredReveal
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.rememberGeminiAuroraBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class FullscreenImagePayload(
    val bitmap: Bitmap,
    val sourceFile: File?,
    val title: String
)

@Composable
fun EmptyStudioWorkspace(
    modelOption: StudioModelOption,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPreview: () -> Unit = {}
) {
    val heroAurora = rememberGeminiAuroraBrush(active = true, alpha = 0.72f)
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 800.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ExpressiveStaggeredReveal(index = 0) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.2.dp, heroAurora),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.24f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
                                            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.76f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(15.dp),
                                    border = BorderStroke(1.dp, heroAurora),
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_studio_mark),
                                        contentDescription = "Логотип AI Studio",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "AI Studio Workspace",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        GeminiPulseDot(color = GeminiEmerald, size = 7.dp)
                                        Text(
                                            text = "Активная модель: ${modelOption.displayName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = onOpenPreview,
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(1.dp, heroAurora),
                                    modifier = Modifier
                                        .expressivePress()
                                        .testTag("empty_open_preview_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Превью проекта",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Surface(
                                    onClick = onOpenSettings,
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.expressivePress()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Tune,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Tools",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ExpressiveStaggeredReveal(index = 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Быстрый старт",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.expressivePress()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Настройки и Tools")
                    }
                }
            }
        }

        itemsIndexed(
            items = DEFAULT_STARTER_CARDS,
            key = { idx, card -> "${idx}_${card.title}" }
        ) { index, card ->
            val icon = when (card.kindHint) {
                "FUNCTIONS" -> Icons.Outlined.Functions
                "SEARCH" -> Icons.Outlined.Search
                "CODE" -> Icons.Outlined.Code
                "COMPARE" -> Icons.AutoMirrored.Outlined.CompareArrows
                "IMAGE_GEN" -> Icons.Outlined.AutoFixHigh
                "JSON" -> Icons.Outlined.DataObject
                "DOC" -> Icons.Outlined.Description
                else -> Icons.Outlined.AutoAwesome
            }
            ExpressiveStaggeredReveal(index = index + 2) {
                Card(
                    onClick = { onStarterCardClick(card) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = card.subtitle,
                                style = MaterialTheme.typography.bodySmall,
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
    onInspectMessage: (ChatMessage, MessageTelemetry?) -> Unit = { _, _ -> },
    onQuickFollowUp: (QuickFollowUpAction) -> Unit = {},
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onRetryError: () -> Unit = {},
    onDismissError: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val streamingText = (generationState as? GenerationUiState.Streaming)?.text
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

    LaunchedEffect(messages.size, streamingText, generationState, compareState?.left?.text, compareState?.right?.text) {
        val totalItems = messages.size + (if (compareState != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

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
                bottom = 68.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compactDensity) 10.dp else 16.dp)
        ) {
            items(
                items = messages,
                key = { msg -> msg.id.ifBlank { "${msg.role}_${msg.hashCode()}" } }
            ) { msg ->
                val msgKey = msg.id.ifBlank { "${msg.role}_${msg.hashCode()}" }
                val isLastModel = msg == messages.lastOrNull() && msg.role == "model"
                Box(modifier = Modifier.animateItem(placementSpec = StudioMotion.placementSpring)) {
                    if (msg.role == "user") {
                        UserMessageBubble(
                            message = msg,
                            showActions = !isBusy,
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
                                onInspect = { onInspectMessage(msg, messageTelemetry[msg.id]) }
                            )
                            if (isLastModel && !isBusy && compareState == null && msg.text.isNotBlank()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    QUICK_FOLLOW_UP_ACTIONS.forEach { action ->
                                        AssistChip(
                                            onClick = { onQuickFollowUp(action) },
                                            label = {
                                                Text(
                                                    text = action.label,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            },
                                            modifier = Modifier
                                                .expressivePress()
                                                .testTag("follow_up_${action.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (compareState != null) {
                item(key = "compare_panel") {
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
                        item(key = "thinking_indicator") {
                            val isImageModel = StudioImageModelOption.entries.any { it.modelId == generationState.modelId }
                            if (isImageModel) {
                                ImageGeneratingCard(modelName = StudioModelOption.shortLabelForAny(generationState.modelId))
                            } else {
                                val auroraBorder = rememberGeminiAuroraBrush(active = true, alpha = 0.85f)
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.3.dp, auroraBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem(placementSpec = StudioMotion.placementSpring)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        GeminiPulseDot(color = GeminiCyan, size = 10.dp)
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = "${StudioModelOption.shortLabelForAny(generationState.modelId)} формирует ответ…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is GenerationUiState.Streaming -> {
                        item(key = "streaming_card") {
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
                        item(key = "generation_error_card") {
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
                                            Text("Скрыть")
                                        }
                                        Button(
                                            onClick = onRetryError,
                                            modifier = Modifier.testTag("retry_error_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Повторить")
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
                .padding(16.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    scope.launch {
                        val totalItems = messages.size + (if (compareState != null) 1 else 0)
                        val lastIdx = (totalItems - 1).coerceAtLeast(0)
                        listState.animateScrollToItem(lastIdx)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .expressivePress()
                    .testTag("scroll_to_bottom_fab")
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Прокрутить вниз"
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
                StudioMarkdownContent(markdown = candidate.text)
            } else if (candidate.isLoading) {
                Text(
                    text = "Генерация ответа…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!candidate.isLoading && candidate.text.isNotBlank()) {
                Button(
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
                    Text("Выбрать этот ответ")
                }
            }
        }
    }
}

@Composable
private fun ImageGeneratingCard(modelName: String) {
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
                    text = "$modelName создает изображение…",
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
                text = "Обычно рендеринг занимает 5–15 секунд",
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
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (message.attachments.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(message.attachments) { meta ->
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
                horizontalArrangement = Arrangement.spacedBy((-4).dp),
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

@Composable
private fun CachedImageThumbnailCard(
    meta: AttachmentMeta,
    compactSize: androidx.compose.ui.unit.Dp?,
    onOpenImage: (FullscreenImagePayload) -> Unit
) {
    val context = LocalContext.current
    val cachedPair by produceState<Pair<Bitmap, File>?>(
        initialValue = null,
        key1 = meta.name,
        key2 = meta.sizeBytes
    ) {
        val file = LocalMediaCache.resolveCachedImageFile(context, meta)
        if (file != null) {
            val bmp = LocalMediaCache.loadBitmapFromFile(file)
            if (bmp != null) {
                value = bmp to file
            }
        }
    }

    val payload = cachedPair
    if (payload != null) {
        val (bitmap, file) = payload
        Surface(
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = (if (compactSize != null) {
                Modifier.size(compactSize)
            } else {
                Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            })
                .clip(MaterialTheme.shapes.medium)
                .clickable {
                    onOpenImage(FullscreenImagePayload(bitmap, file, meta.name))
                }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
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
                        contentDescription = "Открыть на весь экран",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    } else {
        AttachmentMetaChip(meta = meta)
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
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                        text = "Ход мыслей (Thinking)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть мысли" else "Развернуть мысли",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(chevronRotation)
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
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                        text = "Вызвано функций: ${toolCalls.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть функции" else "Развернуть функции",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(chevronRotation)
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
    onInspect: () -> Unit = {}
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

    val streamingAurora = if (isStreaming) rememberGeminiAuroraBrush(active = true, alpha = 0.9f) else null
    val cardBorder = if (streamingAurora != null) {
        BorderStroke(1.5.dp, streamingAurora)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = cardBorder,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Column(
            modifier = Modifier.padding(if (compactDensity) 12.dp else 16.dp),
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
                    if (isImageModel) {
                        Icon(
                            imageVector = Icons.Outlined.AutoFixHigh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_studio_symbol),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = StudioModelOption.shortLabelForAny(modelId),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isStreaming) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            GeminiPulseDot(color = GeminiCyan, size = 7.dp)
                            Text(
                                text = "поток",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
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
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = metricsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                if (!isStreaming) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-4).dp)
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
                        if (showActions) {
                            IconButton(
                                onClick = {
                                    runCatching {
                                        val intent = LocalMediaCache.createTextShareIntent(
                                            subject = "Ответ AI Studio",
                                            content = text
                                        )
                                        context.startActivity(Intent.createChooser(intent, "Поделиться ответом"))
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("share_model_msg_button_$messageId")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Поделиться ответом",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onFork,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fork_model_msg_button_$messageId")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AltRoute,
                                    contentDescription = "Ответвить чат с этого места",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onInspect,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("inspect_model_msg_button_$messageId")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Инспектор ответа и Raw",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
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
                                    modifier = Modifier.size(18.dp)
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
                StudioMarkdownContent(markdown = text)
            }

            if (telemetry != null && (telemetry.groundingSources.isNotEmpty() || telemetry.webSearchQueries.isNotEmpty() || telemetry.retrievedUrls.isNotEmpty())) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (telemetry.webSearchQueries.isNotEmpty()) {
                        Text(
                            text = "Запросы поиска: ${telemetry.webSearchQueries.joinToString(", ")}",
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
                                AssistChip(
                                    onClick = {
                                        runCatching { uriHandler.openUri(source.uri) }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = source.domain.ifBlank { source.title },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 180.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                    if (telemetry.retrievedUrls.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            telemetry.retrievedUrls.forEach { url ->
                                AssistChip(
                                    onClick = { runCatching { uriHandler.openUri(url) } },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Link,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = url.removePrefix("https://").removePrefix("http://"),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 200.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
