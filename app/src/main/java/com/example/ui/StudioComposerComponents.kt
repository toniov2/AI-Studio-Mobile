package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.DictationLanguage
import com.example.model.PendingAttachment
import com.example.model.PromptVariableUtils
import com.example.model.StudioAppPlatform
import com.example.model.StudioImageStylePreset
import com.example.model.StudioRunMode
import com.example.perf.DevicePerformanceProfile
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.AnimatedVoiceEqualizerBars
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphIconButton
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.rememberGeminiAuroraBrush
import com.example.ui.theme.studioShimmer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Stable
internal data class FlyingMessageBubble(
    val id: Long,
    val text: String,
    val attachmentCount: Int = 0
)

/**
 * Full Material 3 Expressive redesign of the chat composer bar:
 * - Spacious floating rounded dock (28.dp) with calm hairline border & subtle active state
 * - Clean borderless BasicTextField above the action bar (no cramped single-line squeezing)
 * - Left: tactile '+' Attach button (opens Expressive ModalBottomSheet 2×2 grid) + Mic button + contextual utility pills
 * - Right: 48.dp morphing Send / Stop button with Apple iMessage-style flying bubble launch trigger
 */
@Composable
internal fun StudioComposerBar(
    runMode: StudioRunMode,
    appPlatform: StudioAppPlatform,
    systemInstruction: String,
    imageStylePreset: StudioImageStylePreset,
    promptVariables: Map<String, String>,
    promptInput: String,
    pendingAttachments: List<PendingAttachment>,
    generationState: GenerationUiState,
    isDictatingSpeech: Boolean,
    dictationLanguage: DictationLanguage,
    ambientBlurEnabled: Boolean,
    promptTokenCount: Int?,
    isCountingTokens: Boolean,
    isEnhancingPrompt: Boolean,
    canUndoPromptEnhance: Boolean,
    hapticsEnabled: Boolean,
    onPromptChange: (String) -> Unit,
    onSelectImageStyle: (StudioImageStylePreset) -> Unit,
    onUpdatePromptVariable: (String, String) -> Unit,
    onEnhancePrompt: () -> Unit,
    onUndoEnhancePrompt: () -> Unit,
    onCountTokens: () -> Unit,
    onSend: () -> Unit,
    onLaunchSendBubble: (previewText: String, attachmentCount: Int) -> Unit = { _, _ -> },
    onStop: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickAudio: () -> Unit,
    onToggleDictation: () -> Unit,
    onCycleDictationLanguage: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onOpenPendingImage: (FullscreenImagePayload) -> Unit
) {
    val strings = LocalStudioStrings.current
    val isGenerating = generationState is GenerationUiState.Thinking ||
        generationState is GenerationUiState.Streaming
    var attachSheetOpen by remember { mutableStateOf(false) }
    var isInputFocused by remember { mutableStateOf(false) }
    var sendRecoilTick by remember { mutableStateOf(0) }
    val dockRecoilScale = remember { Animatable(1f) }
    LaunchedEffect(sendRecoilTick) {
        if (sendRecoilTick > 0) {
            dockRecoilScale.snapTo(0.978f)
            dockRecoilScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 520f)
            )
        }
    }
    val haptics = LocalHapticFeedback.current
    val detectedVariables = remember(promptInput, systemInstruction) {
        PromptVariableUtils.extractVariables(promptInput, systemInstruction)
    }

    val composerAurora = rememberGeminiAuroraBrush(active = false, alpha = if (isGenerating) 0.72f else 0.16f)
    val dockShape = remember { RoundedCornerShape(28.dp) }
    val dockBorderColor by animateColorAsState(
        targetValue = when {
            isDictatingSpeech -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
            isInputFocused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(180),
        label = "composerBorderColor"
    )
    val dockBorder = if (isGenerating) {
        BorderStroke(1.dp, composerAurora)
    } else {
        BorderStroke(if (isDictatingSpeech || isInputFocused) 1.dp else 0.75.dp, dockBorderColor)
    }
    val dockBg = if (ambientBlurEnabled) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val canSend = promptInput.isNotBlank() || pendingAttachments.isNotEmpty()
    val placeholderText = when (runMode) {
        StudioRunMode.CHAT -> strings.promptHintChat
        StudioRunMode.APP_BUILDER -> strings.promptHintAppBuilder(appPlatform.label)
        StudioRunMode.COMPARE -> strings.promptHintCompare
        StudioRunMode.STRUCTURED_JSON -> strings.promptHintJson
        StudioRunMode.IMAGE_GEN -> strings.promptHintImage
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional image style selector row when in IMAGE_GEN mode
            AnimatedVisibility(
                visible = runMode == StudioRunMode.IMAGE_GEN,
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudioImageStylePreset.entries.forEach { preset ->
                        PixelPlayStadiumFilterPill(
                            selected = imageStylePreset == preset,
                            label = strings.imageStyleLabel(preset),
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectImageStyle(preset)
                            },
                            modifier = Modifier.testTag("image_style_${preset.name.lowercase()}")
                        )
                    }
                }
            }

            // Optional detected {{variable}} inputs
            AnimatedVisibility(
                visible = detectedVariables.isNotEmpty(),
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = detectedVariables,
                        key = { it },
                        contentType = { "prompt_var" }
                    ) { varName ->
                        OutlinedTextField(
                            value = promptVariables[varName].orEmpty(),
                            onValueChange = { onUpdatePromptVariable(varName, it) },
                            label = { Text("{{$varName}}") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .widthIn(min = 132.dp, max = 210.dp)
                                .testTag("prompt_var_$varName")
                        )
                    }
                }
            }

            // Floating Material 3 Expressive composer dock
            Surface(
                shape = dockShape,
                color = dockBg,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = dockBorder,
                tonalElevation = if (DevicePerformanceProfile.isLegacyOrLowRam) 0.dp else 2.dp,
                shadowElevation = if (DevicePerformanceProfile.isLegacyOrLowRam) 0.dp else 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = dockRecoilScale.value
                        scaleX = s
                        scaleY = s
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Pending attachments preview strip
                    AnimatedVisibility(
                        visible = pendingAttachments.isNotEmpty(),
                        enter = StudioMotion.panelExpandTransition,
                        exit = StudioMotion.panelCollapseTransition
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(
                                items = pendingAttachments,
                                key = { it.id },
                                contentType = { it.kind.name }
                            ) { attachment ->
                                if (attachment.kind == AttachmentKind.IMAGE) {
                                    PendingImageThumbnailChip(
                                        attachment = attachment,
                                        onClick = { bmp ->
                                            onOpenPendingImage(
                                                FullscreenImagePayload(
                                                    bitmap = bmp,
                                                    sourceFile = null,
                                                    title = attachment.name
                                                )
                                            )
                                        },
                                        onRemove = { onRemoveAttachment(attachment.id) }
                                    )
                                } else {
                                    val icon = when (attachment.kind) {
                                        AttachmentKind.IMAGE -> Icons.Outlined.Image
                                        AttachmentKind.DOCUMENT -> Icons.Outlined.Description
                                        AttachmentKind.AUDIO -> Icons.Outlined.AudioFile
                                    }
                                    InputChip(
                                        selected = true,
                                        onClick = { onRemoveAttachment(attachment.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        leadingIcon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "${attachment.name} (${formatFileSize(attachment.sizeBytes)})",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.widthIn(max = 180.dp)
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Удалить вложение",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Active voice dictation banner with expressive Clover icon badge
                    AnimatedVisibility(
                        visible = isDictatingSpeech,
                        enter = StudioMotion.panelExpandTransition,
                        exit = StudioMotion.panelCollapseTransition
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExpressiveLivingShapeBadge(
                                    shape = ExpressiveShapes.Clover,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    size = 30.dp,
                                    animateRotation = false
                                ) {
                                    AnimatedVoiceEqualizerBars(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        barCount = 3,
                                        maxHeight = 13.dp
                                    )
                                }
                                Text(
                                    text = dictationListeningLabel(strings.langCode, dictationLanguage.shortBadge),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = ExpressiveShapes.Pill,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .expressivePress(pressedScale = 0.94f)
                                        .clip(ExpressiveShapes.Pill)
                                        .clickable(onClick = onCycleDictationLanguage)
                                        .testTag("dictation_lang_button")
                                ) {
                                    Text(
                                        text = dictationLanguage.shortBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                TextButton(
                                    onClick = onToggleDictation,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text(strings.dictateStop)
                                }
                            }
                        }
                    }

                    // Spacious borderless multi-line input field
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 38.dp, max = 148.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (promptInput.isEmpty()) {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = promptInput,
                            onValueChange = onPromptChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            maxLines = 6,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Default
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isInputFocused = it.isFocused }
                                .testTag("prompt_input")
                        )
                    }

                    // Bottom action bar: (+) Attach, Mic, contextual utility chips | Send / Stop
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val plusRotation by animateFloatAsState(
                            targetValue = if (attachSheetOpen) 45f else 0f,
                            animationSpec = StudioMotion.snappySpring(),
                            label = "plusAttachRotation"
                        )
                        ExpressiveMorphIconButton(
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                attachSheetOpen = true
                            },
                            selected = attachSheetOpen,
                            enabled = !isGenerating,
                            visualSize = 40.dp,
                            restingRadius = 20.dp,
                            selectedRadius = 14.dp,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("attach_media_button")
                        ) { tint ->
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = strings.attachPhoto,
                                tint = tint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { rotationZ = plusRotation }
                            )
                        }

                        ExpressiveMorphIconButton(
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleDictation()
                            },
                            selected = isDictatingSpeech,
                            enabled = !isGenerating,
                            visualSize = 40.dp,
                            restingRadius = 20.dp,
                            selectedRadius = 14.dp,
                            containerColor = Color.Transparent,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.testTag("dictate_speech_button")
                        ) { tint ->
                            AnimatedContent(
                                targetState = isDictatingSpeech,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(initialScale = 0.78f, animationSpec = StudioMotion.snappySpring()))
                                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.78f))
                                },
                                label = "micMorph"
                            ) { dictating ->
                                Icon(
                                    imageVector = if (dictating) Icons.Outlined.Stop else Icons.Outlined.Mic,
                                    contentDescription = "${if (dictating) strings.dictateStop else strings.dictateStart} (${dictationLanguage.displayLabel})",
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        // Contextual utility chips (scrollable so small screens never crowd Send)
                        val showUtilities = promptInput.isNotBlank() ||
                            pendingAttachments.isNotEmpty() ||
                            promptTokenCount != null ||
                            canUndoPromptEnhance
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (showUtilities) {
                                if (promptInput.isNotBlank()) {
                                    ComposerUtilityChip(
                                        label = strings.improvePrompt,
                                        icon = Icons.Outlined.AutoAwesome,
                                        isLoading = isEnhancingPrompt,
                                        enabled = !isEnhancingPrompt && !isGenerating,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        onClick = {
                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onEnhancePrompt()
                                        },
                                        modifier = Modifier.testTag("enhance_prompt_button")
                                    )
                                }
                                if (canUndoPromptEnhance) {
                                    ComposerUtilityChip(
                                        label = strings.undoImprovePrompt,
                                        icon = Icons.AutoMirrored.Outlined.Undo,
                                        enabled = true,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        onClick = onUndoEnhancePrompt,
                                        modifier = Modifier.testTag("undo_enhance_button")
                                    )
                                }
                                if (runMode != StudioRunMode.IMAGE_GEN &&
                                    (promptInput.isNotBlank() || pendingAttachments.isNotEmpty() || promptTokenCount != null)
                                ) {
                                    ComposerUtilityChip(
                                        label = if (promptTokenCount != null) {
                                            strings.tokensCountValue(promptTokenCount)
                                        } else {
                                            strings.tokensCountBtn
                                        },
                                        icon = null,
                                        isLoading = isCountingTokens,
                                        enabled = !isCountingTokens && !isGenerating,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        onClick = onCountTokens,
                                        modifier = Modifier.testTag("count_tokens_button")
                                    )
                                }
                                if (promptInput.isNotBlank()) {
                                    ComposerUtilityChip(
                                        label = strings.clearPrompt,
                                        icon = null,
                                        enabled = true,
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        onClick = { onPromptChange("") },
                                        modifier = Modifier.testTag("clear_prompt_button")
                                    )
                                }
                            }
                        }

                        // Morphing 48.dp Send / Stop button
                        val sendCornerRadius by animateDpAsState(
                            targetValue = when {
                                isGenerating -> 14.dp
                                canSend -> 24.dp
                                else -> 18.dp
                            },
                            animationSpec = StudioMotion.snappySpring(),
                            label = "sendCornerMorph"
                        )
                        val sendBg by animateColorAsState(
                            targetValue = when {
                                isGenerating -> MaterialTheme.colorScheme.errorContainer
                                canSend -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            animationSpec = tween(180),
                            label = "sendBgAnim"
                        )
                        val sendTint by animateColorAsState(
                            targetValue = when {
                                isGenerating -> MaterialTheme.colorScheme.onErrorContainer
                                canSend -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            },
                            animationSpec = tween(180),
                            label = "sendTintAnim"
                        )
                        Surface(
                            shape = RoundedCornerShape(sendCornerRadius),
                            color = sendBg,
                            modifier = Modifier
                                .size(48.dp)
                                .expressivePress(enabled = isGenerating || canSend, pressedScale = 0.92f)
                        ) {
                            IconButton(
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isGenerating) {
                                        onStop()
                                    } else {
                                        val preview = promptInput.trim().ifEmpty {
                                            if (pendingAttachments.isNotEmpty()) {
                                                "Прикреплены материалы (${pendingAttachments.size})"
                                            } else {
                                                ""
                                            }
                                        }
                                        if (preview.isNotEmpty()) {
                                            sendRecoilTick += 1
                                            onLaunchSendBubble(preview, pendingAttachments.size)
                                        }
                                        onSend()
                                    }
                                },
                                enabled = isGenerating || canSend,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("send_prompt_button")
                            ) {
                                AnimatedContent(
                                    targetState = isGenerating,
                                    transitionSpec = {
                                        (fadeIn() + scaleIn(initialScale = 0.68f, animationSpec = StudioMotion.snappySpring()))
                                            .togetherWith(fadeOut() + scaleOut(targetScale = 0.68f))
                                    },
                                    label = "sendStopMorph"
                                ) { generating ->
                                    Icon(
                                        imageVector = if (generating) {
                                            Icons.Outlined.Stop
                                        } else {
                                            Icons.AutoMirrored.Outlined.Send
                                        },
                                        contentDescription = if (generating) strings.stopGeneration else strings.sendPrompt,
                                        tint = sendTint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (attachSheetOpen) {
        ComposerAttachmentPickerSheet(
            langCode = strings.langCode,
            cameraLabel = strings.attachCamera,
            photoLabel = strings.attachPhoto,
            documentLabel = strings.attachFile,
            audioLabel = strings.attachAudio,
            onDismiss = { attachSheetOpen = false },
            onTakePhoto = {
                attachSheetOpen = false
                onTakePhoto()
            },
            onPickPhoto = {
                attachSheetOpen = false
                onPickPhoto()
            },
            onPickDocument = {
                attachSheetOpen = false
                onPickDocument()
            },
            onPickAudio = {
                attachSheetOpen = false
                onPickAudio()
            }
        )
    }
}

@Composable
private fun ComposerUtilityChip(
    label: String,
    icon: ImageVector?,
    enabled: Boolean,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    strokeWidth = 1.6.dp,
                    color = contentColor
                )
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Material 3 Expressive 2×2 attachment picker sheet triggered by the composer '+' button.
 * Each option pairs a clean rounded card with a distinct static geometric shape badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComposerAttachmentPickerSheet(
    langCode: String,
    cameraLabel: String,
    photoLabel: String,
    documentLabel: String,
    audioLabel: String,
    onDismiss: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickAudio: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetTitle = when (langCode) {
        "ru" -> "Прикрепить материал"
        "uk" -> "Прикріпити матеріал"
        "de" -> "Material anhängen"
        "es" -> "Adjuntar material"
        else -> "Attach media"
    }
    val sheetSubtitle = when (langCode) {
        "ru" -> "Добавьте снимок, изображение, файл или аудио в запрос"
        "uk" -> "Додайте знімок, зображення, файл або аудіо до запиту"
        "de" -> "Foto, Bild, Datei oder Audio zum Prompt hinzufügen"
        "es" -> "Añade una foto, imagen, archivo o audio al prompt"
        else -> "Add a photo, image, document, or audio to your prompt"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = sheetTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = sheetSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AttachmentPickerTile(
                        title = cameraLabel,
                        subtitle = "Камера · JPG",
                        icon = Icons.Outlined.PhotoCamera,
                        badgeShape = ExpressiveShapes.Clover,
                        badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onTakePhoto,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_camera")
                    )
                    AttachmentPickerTile(
                        title = photoLabel,
                        subtitle = "PNG · JPG · WEBP",
                        icon = Icons.Outlined.Image,
                        badgeShape = ExpressiveShapes.WavyCircle,
                        badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onPickPhoto,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_photo")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AttachmentPickerTile(
                        title = documentLabel,
                        subtitle = "PDF · TXT · KT · JSON",
                        icon = Icons.Outlined.Description,
                        badgeShape = ExpressiveShapes.Squircle,
                        badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onPickDocument,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_document")
                    )
                    AttachmentPickerTile(
                        title = audioLabel,
                        subtitle = "MP3 · WAV · M4A",
                        icon = Icons.Outlined.AudioFile,
                        badgeShape = ExpressiveShapes.ScallopFlower,
                        badgeContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                        badgeContentColor = MaterialTheme.colorScheme.primary,
                        onClick = onPickAudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_audio")
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentPickerTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    badgeShape: Shape,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .heightIn(min = 112.dp)
            .expressivePress(pressedScale = 0.96f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ExpressiveLivingShapeBadge(
                shape = badgeShape,
                containerColor = badgeContainerColor,
                size = 48.dp,
                animateRotation = false
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = badgeContentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun PendingImageThumbnailChip(
    attachment: PendingAttachment,
    onClick: (Bitmap) -> Unit,
    onRemove: () -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = attachment.id) {
        value = withContext(Dispatchers.IO) {
            LocalMediaCache.decodeSampledBitmapFromBytes(attachment.bytes, maxDimension = 256)
        }
    }

    Box(modifier = Modifier.size(84.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, end = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = bitmap != null) {
                    bitmap?.let(onClick)
                }
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = attachment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .studioShimmer(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = attachment.name,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .clickable(onClick = onRemove)
                .testTag("remove_pending_image_${attachment.id}"),
            contentAlignment = Alignment.TopEnd
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .padding(2.dp)
                    .size(22.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Удалить изображение",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(3.dp)
                )
            }
        }
    }
}

private fun dictationListeningLabel(langCode: String, badge: String): String = when (langCode) {
    "ru" -> "Слушаю ($badge)…"
    "uk" -> "Слухаю ($badge)…"
    "de" -> "Höre zu ($badge)…"
    "es" -> "Escuchando ($badge)…"
    else -> "Listening ($badge)…"
}

/**
 * Apple iMessage-style flying bubble overlay rendered in GPU draw phase (`graphicsLayer`).
 * Lifts smoothly from the composer dock, arcs gently toward the trailing edge of the chat feed,
 * swells subtly mid-flight, and hands off cleanly to the real persisted user bubble.
 */
@Composable
internal fun StudioSendBubbleOverlay(
    bubble: FlyingMessageBubble?,
    onFinished: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (bubble == null) return
    val progress = remember(bubble.id) { Animatable(0f) }
    val bubbleShape = remember { RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp) }

    LaunchedEffect(bubble.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
        )
        onFinished(bubble.id)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .padding(bottom = 128.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            // Read Animatable strictly inside graphicsLayer so zero recompositions/relayouts occur per frame.
            Surface(
                shape = bubbleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = if (DevicePerformanceProfile.isLegacyOrLowRam) 1.dp else 6.dp,
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .graphicsLayer {
                        val p = progress.value
                        val travelCurve = if (p < 0.72f) {
                            val t = p / 0.72f
                            1f - (1f - t) * (1f - t) * (1f - t)
                        } else {
                            1f
                        }
                        val bubbleScale = when {
                            p < 0.25f -> 0.88f + (p / 0.25f) * 0.16f
                            p < 0.72f -> 1.04f - ((p - 0.25f) / 0.47f) * 0.04f
                            else -> 1f
                        }
                        val bubbleAlpha = when {
                            p < 0.12f -> p / 0.12f
                            p < 0.70f -> 1f
                            else -> (1f - ((p - 0.70f) / 0.30f)).coerceIn(0f, 1f)
                        }
                        val density = this.density
                        // Launches upward ~96dp from the composer dock into the bottom user message slot
                        translationY = (1f - travelCurve) * 96f * density
                        // Gentle iMessage horizontal arc from slightly left-of-center to right edge
                        translationX = -(1f - travelCurve) * 28f * density
                        scaleX = bubbleScale
                        scaleY = bubbleScale
                        alpha = bubbleAlpha
                    }
            ) {
                Text(
                    text = bubble.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    }
}
