package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ZoomOutMap
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.AttachmentMeta
import com.example.model.ChatMessage
import com.example.model.DEFAULT_STARTER_CARDS
import com.example.model.StarterPromptCard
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
                    Text("System Prompt")
                }
            }
        }

        items(DEFAULT_STARTER_CARDS) { card ->
            val icon = when (card.kindHint) {
                "CODE" -> Icons.Outlined.Code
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
    speakingMessageId: String?,
    messageDurationsMs: Map<String, Long>,
    onToggleSpeak: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit,
    onDismissError: () -> Unit
) {
    val listState = rememberLazyListState()
    val streamingText = (generationState as? GenerationUiState.Streaming)?.text

    LaunchedEffect(messages.size, streamingText, generationState) {
        val targetIndex = (messages.size - 1).coerceAtLeast(0)
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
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
                    onOpenImage = onOpenImage
                )
            } else {
                ModelMessageCard(
                    messageId = msgKey,
                    text = msg.text,
                    modelId = msg.modelUsed,
                    attachments = msg.attachments,
                    durationMs = messageDurationsMs[msg.id],
                    isStreaming = false,
                    isSpeaking = speakingMessageId == msgKey,
                    showRegenerate = isLastModel && generationState is GenerationUiState.Idle,
                    onToggleSpeak = { onToggleSpeak(msgKey, msg.text) },
                    onOpenImage = onOpenImage,
                    onRegenerate = onRegenerate
                )
            }
        }

        when (generationState) {
            is GenerationUiState.Thinking -> {
                item(key = "thinking_indicator") {
                    if (generationState.modelId == StudioModelOption.IMAGE_MODEL_ID) {
                        ImageGeneratingCard()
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
                        modelId = generationState.modelId,
                        attachments = emptyList(),
                        durationMs = null,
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

@Composable
private fun ImageGeneratingCard() {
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
                    text = "Nano Banana 2.1 создает изображение…",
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
    onOpenImage: (FullscreenImagePayload) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp)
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
            modifier = Modifier.widthIn(max = 560.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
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
private fun ModelMessageCard(
    messageId: String,
    text: String,
    modelId: String,
    attachments: List<AttachmentMeta>,
    durationMs: Long?,
    isStreaming: Boolean,
    isSpeaking: Boolean,
    showRegenerate: Boolean,
    onToggleSpeak: () -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (modelId == StudioModelOption.IMAGE_MODEL_ID) {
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
                    } else if (durationMs != null && durationMs > 0L) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f с", durationMs / 1000.0),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (!isStreaming) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier
                                .size(40.dp)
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
                            modifier = Modifier.size(40.dp)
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
                                modifier = Modifier.size(40.dp)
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
        }
    }
}
