package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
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

data class FullscreenImagePayload(
    val bitmap: Bitmap,
    val sourceFile: File?,
    val title: String
)

@Composable
fun EmptyStudioWorkspace(
    modelOption: StudioModelOption,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 800.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_studio_mark),
                            contentDescription = "Логотип AI Studio",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "AI Studio Workspace",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Активная модель: ${modelOption.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Быстрый старт",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onOpenSettings) {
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

        items(DEFAULT_STARTER_CARDS) { card ->
            val icon = when (card.kindHint) {
                "SEARCH" -> Icons.Outlined.Search
                "CODE" -> Icons.Outlined.Code
                "COMPARE" -> Icons.AutoMirrored.Outlined.CompareArrows
                "IMAGE_GEN" -> Icons.Outlined.AutoFixHigh
                "JSON" -> Icons.Outlined.DataObject
                "DOC" -> Icons.Outlined.Description
                else -> Icons.Outlined.AutoAwesome
            }
            Card(
                onClick = { onStarterCardClick(card) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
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

@Composable
fun MessageFeed(
    messages: List<ChatMessage>,
    generationState: GenerationUiState,
    compareState: CompareSessionState?,
    isWideLayout: Boolean,
    speakingMessageId: String?,
    messageTelemetry: Map<String, MessageTelemetry>,
    onToggleSpeak: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit,
    onEditUserMessage: (ChatMessage) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onDismissError: () -> Unit
) {
    val listState = rememberLazyListState()
    val streamingText = (generationState as? GenerationUiState.Streaming)?.text
    val isBusy = generationState is GenerationUiState.Thinking ||
        generationState is GenerationUiState.Streaming

    LaunchedEffect(messages.size, streamingText, generationState, compareState?.left?.text, compareState?.right?.text) {
        val totalItems = messages.size + (if (compareState != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 920.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(
            items = messages,
            key = { msg -> msg.id.ifBlank { "${msg.role}_${msg.hashCode()}" } }
        ) { msg ->
            val msgKey = msg.id.ifBlank { "${msg.role}_${msg.hashCode()}" }
            val isLastModel = msg == messages.lastOrNull() && msg.role == "model"
            if (msg.role == "user") {
                UserMessageBubble(
                    message = msg,
                    showActions = !isBusy,
                    onEdit = { onEditUserMessage(msg) },
                    onDelete = { onDeleteMessage(msg) },
                    onOpenImage = onOpenImage
                )
            } else {
                ModelMessageCard(
                    messageId = msgKey,
                    text = msg.text,
                    thoughtsText = messageTelemetry[msg.id]?.thoughtsText.orEmpty(),
                    modelId = msg.modelUsed,
                    attachments = msg.attachments,
                    telemetry = messageTelemetry[msg.id],
                    isStreaming = false,
                    isSpeaking = speakingMessageId == msgKey,
                    showRegenerate = isLastModel && !isBusy,
                    onToggleSpeak = { onToggleSpeak(msgKey, msg.text) },
                    onOpenImage = onOpenImage,
                    onRegenerate = onRegenerate
                )
            }
        }

        if (compareState != null) {
            item(key = "compare_panel") {
                CompareSessionCard(
                    compareState = compareState,
                    isWideLayout = isWideLayout,
                    onChooseCandidate = onChooseCompareCandidate,
                    onDismiss = onDismissCompare
                )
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
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "${StudioModelOption.shortLabelForAny(generationState.modelId)} формирует ответ…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        isStreaming = true,
                        isSpeaking = false,
                        showRegenerate = false,
                        onToggleSpeak = {},
                        onOpenImage = {},
                        onRegenerate = {}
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
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                            TextButton(onClick = onDismissError) {
                                Text("Скрыть")
                            }
                        }
                    }
                }
            }
                GenerationUiState.Idle -> Unit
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
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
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
                Column {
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
                    modifier = Modifier.fillMaxWidth()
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
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        copied = true
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Копировать запрос",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Изменить и переотправить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Удалить сообщение",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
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
                    imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть мысли" else "Развернуть мысли",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelMessageCard(
    messageId: String,
    text: String,
    thoughtsText: String,
    modelId: String,
    attachments: List<AttachmentMeta>,
    telemetry: MessageTelemetry?,
    isStreaming: Boolean,
    isSpeaking: Boolean,
    showRegenerate: Boolean,
    onToggleSpeak: () -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    var copied by remember { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = if (isStreaming) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Text(
                            text = "• поток",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier
                                .size(38.dp)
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
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                contentDescription = "Копировать ответ",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showRegenerate) {
                            IconButton(
                                onClick = onRegenerate,
                                modifier = Modifier.size(38.dp)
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
