package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.signOutFromStudio
import com.example.data.StudioUserPreferences
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.MessageTelemetry
import com.example.model.PendingAttachment
import com.example.model.PromptVariableUtils
import com.example.model.QuickFollowUpAction
import com.example.model.StarterPromptCard
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.expressivePress
import com.example.ui.theme.rememberGeminiAuroraBrush
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class PendingAudioAction {
    RECORD_MEMO,
    DICTATE_SPEECH
}

@Composable
fun StudioWorkspaceScreen(
    viewModel: StudioViewModel,
    currentUser: FirebaseUser?,
    themeMode: ThemeMode,
    onChangeThemeMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val workspaceConfig by viewModel.workspaceConfig.collectAsStateWithLifecycle()
    val promptInput by viewModel.promptInput.collectAsStateWithLifecycle()
    val pendingAttachments by viewModel.pendingAttachments.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val compareState by viewModel.compareState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val presetsState by viewModel.presetsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isRecordingAudio by viewModel.isRecordingAudio.collectAsStateWithLifecycle()
    val recordingSeconds by viewModel.recordingSeconds.collectAsStateWithLifecycle()
    val isDictatingSpeech by viewModel.isDictatingSpeech.collectAsStateWithLifecycle()
    val speakingMessageId by viewModel.speakingMessageId.collectAsStateWithLifecycle()
    val messageTelemetry by viewModel.messageTelemetry.collectAsStateWithLifecycle()
    val promptTokenCount by viewModel.promptTokenCount.collectAsStateWithLifecycle()
    val isCountingTokens by viewModel.isCountingTokens.collectAsStateWithLifecycle()
    val userPreferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val isEnhancingPrompt by viewModel.isEnhancingPrompt.collectAsStateWithLifecycle()
    val canUndoPromptEnhance by viewModel.canUndoPromptEnhance.collectAsStateWithLifecycle()
    val mediaCacheSizeBytes by viewModel.mediaCacheSizeBytes.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showRunSettingsSheet by remember { mutableStateOf(false) }
    var isTabletInspectorOpen by remember { mutableStateOf(true) }
    var showCodeExportSheet by remember { mutableStateOf(false) }
    var showSchemaBuilderSheet by remember { mutableStateOf(false) }
    var showFewShotSheet by remember { mutableStateOf(false) }
    var showFunctionsSheet by remember { mutableStateOf(false) }
    var showGallerySheet by remember { mutableStateOf(false) }
    var inspectedMessagePair by remember { mutableStateOf<Pair<ChatMessage, MessageTelemetry?>?>(null) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showPreviewSheet by remember { mutableStateOf(false) }
    var previewArtifactOverride by remember { mutableStateOf<PreviewArtifact?>(null) }
    var sessionToRename by remember { mutableStateOf<ChatSession?>(null) }
    var sessionToDelete by remember { mutableStateOf<ChatSession?>(null) }
    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var fullscreenImage by remember { mutableStateOf<FullscreenImagePayload?>(null) }
    var pendingAudioAction by remember { mutableStateOf(PendingAudioAction.RECORD_MEMO) }
    var inChatSearchOpen by remember { mutableStateOf(false) }
    var inChatSearchQuery by remember { mutableStateOf("") }

    LaunchedEffect(activeSessionId) {
        inChatSearchOpen = false
        inChatSearchQuery = ""
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.attachFromUri(context, uri, AttachmentKind.IMAGE)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        viewModel.handleCameraResult(context, success)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.attachFromUri(context, uri, AttachmentKind.DOCUMENT)
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.attachFromUri(context, uri, AttachmentKind.AUDIO)
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (pendingAudioAction) {
                PendingAudioAction.RECORD_MEMO -> viewModel.startVoiceRecording(context)
                PendingAudioAction.DICTATE_SPEECH -> viewModel.toggleVoiceDictation()
            }
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Доступ к микрофону отклонен.")
            }
        }
    }

    val requestAudioThen = { action: PendingAudioAction, onGranted: () -> Unit ->
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            onGranted()
        } else {
            pendingAudioAction = action
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    CompositionLocalProvider(
        LocalCodePreviewHandler provides { lang, code ->
            previewArtifactOverride = PreviewArtifactExtractor.buildPreviewDocument(lang, code)
            showPreviewSheet = true
        }
    ) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isCompactWidth = maxWidth < 600.dp
        val isExpandedLayout = maxWidth >= 840.dp
        val isDesktopInspectorAvailable = maxWidth >= 1120.dp

        if (!isExpandedLayout) {
            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }
        }

        val sidebarContent: @Composable (Modifier) -> Unit = { sidebarModifier ->
            StudioSidebar(
                sessionsState = sessionsState,
                presetsState = presetsState,
                activeSessionId = activeSessionId,
                pinnedSessionIds = userPreferences.pinnedSessionIds,
                searchQuery = searchQuery,
                onSearchChange = viewModel::updateSearchQuery,
                onNewChat = {
                    viewModel.startNewSession()
                    if (!isExpandedLayout) scope.launch { drawerState.close() }
                },
                onSelectSession = { session ->
                    viewModel.selectSession(session)
                    if (!isExpandedLayout) scope.launch { drawerState.close() }
                },
                onRenameSession = { session -> sessionToRename = session },
                onTogglePinSession = { session -> viewModel.togglePinnedSession(session.id) },
                onDuplicateSession = { session ->
                    viewModel.duplicateSession(session)
                    if (!isExpandedLayout) scope.launch { drawerState.close() }
                },
                onDeleteSession = { session -> sessionToDelete = session },
                onSelectPreset = { preset ->
                    viewModel.applyPreset(preset)
                    if (!isExpandedLayout) scope.launch { drawerState.close() }
                },
                onDeletePreset = { preset -> viewModel.deletePreset(preset.id) },
                modifier = sidebarModifier
            )
        }

        val workspaceScaffold: @Composable () -> Unit = {
            StudioMainScaffold(
                isCompactWidth = isCompactWidth,
                isExpandedLayout = isExpandedLayout,
                currentUser = currentUser,
                workspaceConfig = workspaceConfig,
                userPreferences = userPreferences,
                messagesState = messagesState,
                generationState = generationState,
                compareState = compareState,
                promptInput = promptInput,
                pendingAttachments = pendingAttachments,
                isRecordingAudio = isRecordingAudio,
                recordingSeconds = recordingSeconds,
                isDictatingSpeech = isDictatingSpeech,
                speakingMessageId = speakingMessageId,
                messageTelemetry = messageTelemetry,
                promptTokenCount = promptTokenCount,
                isCountingTokens = isCountingTokens,
                isEnhancingPrompt = isEnhancingPrompt,
                canUndoPromptEnhance = canUndoPromptEnhance,
                inChatSearchOpen = inChatSearchOpen,
                inChatSearchQuery = inChatSearchQuery,
                snackbarHostState = snackbarHostState,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onNewChat = viewModel::startNewSession,
                onToggleInChatSearch = {
                    inChatSearchOpen = !inChatSearchOpen
                    if (!inChatSearchOpen) inChatSearchQuery = ""
                },
                onInChatSearchChange = { inChatSearchQuery = it },
                onSelectModel = viewModel::updateModel,
                onSelectCompareModel = viewModel::updateCompareModel,
                onSelectRunMode = viewModel::updateRunMode,
                onSelectImageModel = viewModel::updateImageModel,
                onSelectAspectRatio = viewModel::updateAspectRatio,
                onSelectImageResolution = viewModel::updateImageResolution,
                onSelectImageStyle = viewModel::updateImageStylePreset,
                onToggleGoogleSearch = viewModel::toggleGoogleSearch,
                onToggleUrlContext = viewModel::toggleUrlContext,
                onToggleCodeExecution = viewModel::toggleCodeExecution,
                onToggleFunctionCalling = viewModel::toggleFunctionCalling,
                onOpenSchemaBuilder = { showSchemaBuilderSheet = true },
                onOpenFewShotSheet = { showFewShotSheet = true },
                onOpenFunctionsSheet = { showFunctionsSheet = true },
                onOpenGallery = { showGallerySheet = true },
                onOpenCodeExport = { showCodeExportSheet = true },
                onExportChatMarkdown = {
                    val md = viewModel.buildSessionMarkdownExport()
                    clipboard.setText(AnnotatedString(md))
                    viewModel.showMessage("Диалог скопирован в формате Markdown")
                },
                onShareChatMarkdown = {
                    val md = viewModel.buildSessionMarkdownExport()
                    runCatching {
                        val intent = LocalMediaCache.createTextShareIntent(
                            subject = "AI Studio Chat Export",
                            content = md
                        )
                        context.startActivity(Intent.createChooser(intent, "Поделиться диалогом"))
                    }.onFailure {
                        viewModel.showMessage("Не удалось открыть меню отправки")
                    }
                },
                onOpenRunSettings = {
                    if (isDesktopInspectorAvailable) {
                        isTabletInspectorOpen = !isTabletInspectorOpen
                    } else {
                        showRunSettingsSheet = true
                    }
                },
                onOpenAccount = {
                    viewModel.refreshMediaCacheSize()
                    showAccountDialog = true
                },
                onOpenPreview = {
                    previewArtifactOverride = null
                    showPreviewSheet = true
                },
                onStarterCardClick = viewModel::applyStarterCard,
                onPromptChange = viewModel::updatePromptInput,
                onUpdatePromptVariable = viewModel::updatePromptVariable,
                onEnhancePrompt = viewModel::enhanceDraftWithAi,
                onUndoEnhancePrompt = viewModel::undoEnhancedPrompt,
                onCountTokens = viewModel::countCurrentPromptTokens,
                onSendPrompt = viewModel::sendPrompt,
                onStopGeneration = viewModel::stopGeneration,
                onRegenerate = viewModel::regenerateLastResponse,
                onEditUserMessage = { msg -> messageToEdit = msg },
                onDeleteMessage = viewModel::deleteSingleMessage,
                onForkFromMessage = viewModel::forkSessionFromMessage,
                onInspectMessage = { msg, telemetry -> inspectedMessagePair = msg to telemetry },
                onQuickFollowUp = viewModel::sendQuickFollowUp,
                onChooseCompareCandidate = viewModel::chooseCompareCandidate,
                onDismissCompare = viewModel::dismissComparePanel,
                onRetryError = viewModel::retryAfterError,
                onDismissGenError = viewModel::clearGenerationError,
                onToggleSpeakMessage = viewModel::toggleSpeakMessage,
                onOpenImage = { payload -> fullscreenImage = payload },
                onTakePhoto = {
                    val uri = viewModel.prepareCameraCaptureUri(context)
                    if (uri != null) {
                        cameraLauncher.launch(uri)
                    }
                },
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPickDocument = {
                    documentPickerLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "text/plain",
                            "text/markdown",
                            "text/csv",
                            "application/json"
                        )
                    )
                },
                onPickAudio = {
                    audioPickerLauncher.launch(arrayOf("audio/*"))
                },
                onToggleDictation = {
                    if (isDictatingSpeech) {
                        viewModel.toggleVoiceDictation()
                    } else {
                        requestAudioThen(PendingAudioAction.DICTATE_SPEECH) {
                            viewModel.toggleVoiceDictation()
                        }
                    }
                },
                onStartVoiceRecord = {
                    requestAudioThen(PendingAudioAction.RECORD_MEMO) {
                        viewModel.startVoiceRecording(context)
                    }
                },
                onStopVoiceRecord = viewModel::stopAndAttachVoiceRecording,
                onCancelVoiceRecord = viewModel::cancelVoiceRecording,
                onRemoveAttachment = viewModel::removeAttachment
            )
        }

        if (isExpandedLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                Surface(
                    modifier = Modifier
                        .width(296.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp
                ) {
                    sidebarContent(Modifier.statusBarsPadding())
                }
                HorizontalDivider(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Box(modifier = Modifier.weight(1f)) {
                    workspaceScaffold()
                }
                if (isDesktopInspectorAvailable && isTabletInspectorOpen) {
                    HorizontalDivider(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Surface(
                        modifier = Modifier
                            .width(332.dp)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp
                    ) {
                        RunSettingsPanelContent(
                            config = workspaceConfig,
                            themeMode = themeMode,
                            isDockedInspector = true,
                            fewShotCount = userPreferences.fewShotExamples.count { it.enabled },
                            customFunctionsCount = userPreferences.customFunctions.size,
                            onOpenFewShotSheet = { showFewShotSheet = true },
                            onOpenFunctionsSheet = { showFunctionsSheet = true },
                            onSelectRunMode = viewModel::updateRunMode,
                            onSelectCompareModel = viewModel::updateCompareModel,
                            onSelectImageModel = viewModel::updateImageModel,
                            onSelectAspectRatio = viewModel::updateAspectRatio,
                            onSelectImageResolution = viewModel::updateImageResolution,
                            onSelectImageStyle = viewModel::updateImageStylePreset,
                            onChangeImageNegativeHint = viewModel::updateImageNegativeHint,
                            onOpenSchemaBuilder = { showSchemaBuilderSheet = true },
                            onSelectModel = viewModel::updateModel,
                            onSelectThinking = viewModel::updateThinkingLevel,
                            onToggleIncludeThoughts = viewModel::updateIncludeThoughts,
                            onToggleGoogleSearch = viewModel::toggleGoogleSearch,
                            onToggleUrlContext = viewModel::toggleUrlContext,
                            onToggleCodeExecution = viewModel::toggleCodeExecution,
                            onToggleFunctionCalling = viewModel::toggleFunctionCalling,
                            onChangeTemperature = viewModel::updateTemperature,
                            onChangeTopP = viewModel::updateTopP,
                            onChangeMaxOutputTokens = viewModel::updateMaxOutputTokens,
                            onChangeStopSequences = viewModel::updateStopSequencesInput,
                            onChangeSafetyPreset = viewModel::updateSafetyPreset,
                            onChangeSystemInstruction = viewModel::updateSystemInstruction,
                            onChangeThemeMode = onChangeThemeMode,
                            onSaveAsPresetClick = { showSavePresetDialog = true },
                            onCloseInspector = { isTabletInspectorOpen = false },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.widthIn(max = 320.dp)
                    ) {
                        sidebarContent(Modifier)
                    }
                },
                content = workspaceScaffold
            )
        }
        }
    }

    if (showPreviewSheet) {
        val activeMessages = (messagesState as? CloudUiState.Success)?.data.orEmpty()
        val activeSessionTitle = (sessionsState as? CloudUiState.Success)?.data
            ?.firstOrNull { it.id == activeSessionId }
            ?.title
            .orEmpty()
        StudioProjectPreviewSheet(
            projectTitle = activeSessionTitle.ifBlank { "AI Studio Mobile" },
            workspaceConfig = workspaceConfig,
            messages = activeMessages,
            fewShotCount = userPreferences.fewShotExamples.count { it.enabled },
            explicitArtifact = previewArtifactOverride,
            onGenerateHtmlDemo = {
                showPreviewSheet = false
                previewArtifactOverride = null
                viewModel.updateRunMode(StudioRunMode.CHAT)
                viewModel.updatePromptInput(
                    "Создай стильный интерактивный HTML+CSS+JS мини-интерфейс в одном блоке кода ```html (темная тема Obsidian, карточки с метриками и интерактивная кнопка) для Live Preview."
                )
                viewModel.sendPrompt()
            },
            onCopyMessage = viewModel::showMessage,
            onDismiss = {
                showPreviewSheet = false
                previewArtifactOverride = null
            }
        )
    }

    if (showRunSettingsSheet) {
        RunSettingsSheet(
            config = workspaceConfig,
            themeMode = themeMode,
            fewShotCount = userPreferences.fewShotExamples.count { it.enabled },
            customFunctionsCount = userPreferences.customFunctions.size,
            onOpenFewShotSheet = {
                showRunSettingsSheet = false
                showFewShotSheet = true
            },
            onOpenFunctionsSheet = {
                showRunSettingsSheet = false
                showFunctionsSheet = true
            },
            onSelectRunMode = viewModel::updateRunMode,
            onSelectCompareModel = viewModel::updateCompareModel,
            onSelectImageModel = viewModel::updateImageModel,
            onSelectAspectRatio = viewModel::updateAspectRatio,
            onSelectImageResolution = viewModel::updateImageResolution,
            onSelectImageStyle = viewModel::updateImageStylePreset,
            onChangeImageNegativeHint = viewModel::updateImageNegativeHint,
            onOpenSchemaBuilder = {
                showRunSettingsSheet = false
                showSchemaBuilderSheet = true
            },
            onSelectModel = viewModel::updateModel,
            onSelectThinking = viewModel::updateThinkingLevel,
            onToggleIncludeThoughts = viewModel::updateIncludeThoughts,
            onToggleGoogleSearch = viewModel::toggleGoogleSearch,
            onToggleUrlContext = viewModel::toggleUrlContext,
            onToggleCodeExecution = viewModel::toggleCodeExecution,
            onToggleFunctionCalling = viewModel::toggleFunctionCalling,
            onChangeTemperature = viewModel::updateTemperature,
            onChangeTopP = viewModel::updateTopP,
            onChangeMaxOutputTokens = viewModel::updateMaxOutputTokens,
            onChangeStopSequences = viewModel::updateStopSequencesInput,
            onChangeSafetyPreset = viewModel::updateSafetyPreset,
            onChangeSystemInstruction = viewModel::updateSystemInstruction,
            onChangeThemeMode = onChangeThemeMode,
            onSaveAsPresetClick = {
                showRunSettingsSheet = false
                showSavePresetDialog = true
            },
            onDismiss = { showRunSettingsSheet = false }
        )
    }

    if (showCodeExportSheet) {
        CodeExportSheet(
            config = workspaceConfig,
            samplePrompt = promptInput,
            userPreferences = userPreferences,
            onCopyMessage = viewModel::showMessage,
            onDismiss = { showCodeExportSheet = false }
        )
    }

    if (showSchemaBuilderSheet) {
        JsonSchemaBuilderSheet(
            schemaFields = workspaceConfig.schemaFields,
            onApplyTemplate = viewModel::applySchemaTemplate,
            onAddField = viewModel::addSchemaField,
            onToggleFieldRequired = viewModel::toggleSchemaFieldRequired,
            onRemoveField = viewModel::removeSchemaField,
            onCopySchema = viewModel::showMessage,
            onDismiss = { showSchemaBuilderSheet = false }
        )
    }

    if (showFewShotSheet) {
        FewShotExamplesSheet(
            examples = userPreferences.fewShotExamples,
            onAddExample = viewModel::addFewShotExample,
            onToggleExample = viewModel::toggleFewShotExample,
            onDeleteExample = viewModel::deleteFewShotExample,
            onDismiss = { showFewShotSheet = false }
        )
    }

    if (showFunctionsSheet) {
        FunctionCallingSheet(
            enabled = workspaceConfig.enableFunctionCalling,
            enabledBuiltinTools = workspaceConfig.enabledBuiltinTools,
            customFunctions = userPreferences.customFunctions,
            onToggleMaster = viewModel::toggleFunctionCalling,
            onToggleBuiltinTool = viewModel::toggleBuiltinTool,
            onAddCustomFunction = viewModel::addCustomFunction,
            onToggleCustomFunction = viewModel::toggleCustomFunction,
            onDeleteCustomFunction = viewModel::deleteCustomFunction,
            onDismiss = { showFunctionsSheet = false }
        )
    }

    if (showGallerySheet) {
        MediaGallerySheet(
            onOpenFullscreen = { bmp, file, title ->
                fullscreenImage = FullscreenImagePayload(
                    bitmap = bmp,
                    sourceFile = file,
                    title = title
                )
            },
            onEditBitmapInImageMode = { bmp, title ->
                viewModel.editBitmapInImageMode(bmp, title)
            },
            onNotify = viewModel::showMessage,
            onDismiss = { showGallerySheet = false }
        )
    }

    inspectedMessagePair?.let { (msg, telemetry) ->
        MessageInspectorSheet(
            message = msg,
            telemetry = telemetry,
            onNotify = viewModel::showMessage,
            onDismiss = { inspectedMessagePair = null }
        )
    }

    fullscreenImage?.let { payload ->
        FullscreenImageDialog(
            bitmap = payload.bitmap,
            sourceFile = payload.sourceFile,
            title = payload.title,
            onEditInImageMode = {
                viewModel.editBitmapInImageMode(payload.bitmap, payload.title)
            },
            onNotify = viewModel::showMessage,
            onDismiss = { fullscreenImage = null }
        )
    }

    if (showSavePresetDialog) {
        SavePresetDialog(
            onConfirm = { title, description ->
                viewModel.saveCurrentAsPreset(title, description)
                showSavePresetDialog = false
            },
            onDismiss = { showSavePresetDialog = false }
        )
    }

    sessionToRename?.let { session ->
        RenameSessionDialog(
            initialTitle = session.title,
            onConfirm = { newTitle ->
                viewModel.renameSession(session.id, newTitle)
                sessionToRename = null
            },
            onDismiss = { sessionToRename = null }
        )
    }

    sessionToDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            title = { Text("Удалить чат?") },
            text = {
                Text(
                    text = "Чат «${session.title}» и вся история сообщений будут удалены без возможности восстановления.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSession(session.id)
                        sessionToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_delete_session_button")
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { sessionToDelete = null },
                    modifier = Modifier.testTag("cancel_delete_session_button")
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    messageToEdit?.let { msg ->
        EditMessageDialog(
            initialText = msg.text,
            onConfirm = { updatedText ->
                viewModel.editAndResendMessage(msg, updatedText)
                messageToEdit = null
            },
            onDismiss = { messageToEdit = null }
        )
    }

    if (showAccountDialog) {
        AccountProfileDialog(
            user = currentUser,
            themeMode = themeMode,
            userPreferences = userPreferences,
            totalSessionsCount = (sessionsState as? CloudUiState.Success)?.data?.size ?: 0,
            activeMessagesCount = (messagesState as? CloudUiState.Success)?.data?.size ?: 0,
            mediaCacheSizeBytes = mediaCacheSizeBytes,
            onChangeThemeMode = onChangeThemeMode,
            onChangeTtsSpeed = viewModel::setTtsSpeed,
            onToggleAutoSpeak = viewModel::setAutoSpeakReplies,
            onToggleHaptics = viewModel::setHapticsEnabled,
            onToggleCompactDensity = viewModel::setCompactDensity,
            onClearMediaCache = viewModel::clearMediaCache,
            onSignOut = {
                showAccountDialog = false
                signOutFromStudio(credentialManager, scope)
            },
            onDismiss = { showAccountDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioMainScaffold(
    isCompactWidth: Boolean,
    isExpandedLayout: Boolean,
    currentUser: FirebaseUser?,
    workspaceConfig: StudioWorkspaceConfig,
    userPreferences: StudioUserPreferences,
    messagesState: CloudUiState<List<ChatMessage>>,
    generationState: GenerationUiState,
    compareState: CompareSessionState?,
    promptInput: String,
    pendingAttachments: List<PendingAttachment>,
    isRecordingAudio: Boolean,
    recordingSeconds: Int,
    isDictatingSpeech: Boolean,
    speakingMessageId: String?,
    messageTelemetry: Map<String, MessageTelemetry>,
    promptTokenCount: Int?,
    isCountingTokens: Boolean,
    isEnhancingPrompt: Boolean,
    canUndoPromptEnhance: Boolean,
    inChatSearchOpen: Boolean,
    inChatSearchQuery: String,
    snackbarHostState: SnackbarHostState,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onToggleInChatSearch: () -> Unit,
    onInChatSearchChange: (String) -> Unit,
    onSelectModel: (StudioModelOption) -> Unit,
    onSelectCompareModel: (StudioModelOption) -> Unit,
    onSelectRunMode: (StudioRunMode) -> Unit,
    onSelectImageModel: (StudioImageModelOption) -> Unit,
    onSelectAspectRatio: (StudioAspectRatio) -> Unit,
    onSelectImageResolution: (StudioImageResolution) -> Unit,
    onSelectImageStyle: (StudioImageStylePreset) -> Unit,
    onToggleGoogleSearch: (Boolean) -> Unit,
    onToggleUrlContext: (Boolean) -> Unit,
    onToggleCodeExecution: (Boolean) -> Unit,
    onToggleFunctionCalling: (Boolean) -> Unit,
    onOpenSchemaBuilder: () -> Unit,
    onOpenFewShotSheet: () -> Unit,
    onOpenFunctionsSheet: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenCodeExport: () -> Unit,
    onExportChatMarkdown: () -> Unit,
    onShareChatMarkdown: () -> Unit,
    onOpenRunSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenPreview: () -> Unit,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onPromptChange: (String) -> Unit,
    onUpdatePromptVariable: (String, String) -> Unit,
    onEnhancePrompt: () -> Unit,
    onUndoEnhancePrompt: () -> Unit,
    onCountTokens: () -> Unit,
    onSendPrompt: () -> Unit,
    onStopGeneration: () -> Unit,
    onRegenerate: () -> Unit,
    onEditUserMessage: (ChatMessage) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onForkFromMessage: (ChatMessage) -> Unit,
    onInspectMessage: (ChatMessage, MessageTelemetry?) -> Unit,
    onQuickFollowUp: (QuickFollowUpAction) -> Unit,
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onRetryError: () -> Unit,
    onDismissGenError: () -> Unit,
    onToggleSpeakMessage: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickAudio: () -> Unit,
    onToggleDictation: () -> Unit,
    onStartVoiceRecord: () -> Unit,
    onStopVoiceRecord: () -> Unit,
    onCancelVoiceRecord: () -> Unit,
    onRemoveAttachment: (String) -> Unit
) {
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var compareModelMenuExpanded by remember { mutableStateOf(false) }
    var imageModelMenuExpanded by remember { mutableStateOf(false) }
    var aspectMenuExpanded by remember { mutableStateOf(false) }
    var resolutionMenuExpanded by remember { mutableStateOf(false) }
    var overflowMenuExpanded by remember { mutableStateOf(false) }
    val rawMessages = (messagesState as? CloudUiState.Success)?.data.orEmpty()
    val hasLiveArtifact = remember(rawMessages) {
        PreviewArtifactExtractor.extractLatestFromMessages(rawMessages) != null
    }
    val previewAurora = rememberGeminiAuroraBrush(active = hasLiveArtifact, alpha = 0.8f)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    if (!isExpandedLayout) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("open_drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = "Открыть меню истории"
                            )
                        }
                    }
                },
                title = {
                    Box {
                        val activeLabel = if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                            workspaceConfig.imageModel.shortLabel
                        } else {
                            workspaceConfig.model.shortBadge
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(MaterialTheme.shapes.small)
                                .clickable { modelDropdownExpanded = true }
                                .testTag("model_selector_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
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
                                    text = activeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Выбрать модель",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = modelDropdownExpanded,
                            onDismissRequest = { modelDropdownExpanded = false }
                        ) {
                            if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                                StudioImageModelOption.entries.forEach { imgOpt ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = imgOpt.displayName,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = if (imgOpt == workspaceConfig.imageModel) {
                                                            FontWeight.SemiBold
                                                        } else FontWeight.Normal
                                                    )
                                                )
                                                Text(
                                                    text = imgOpt.modelId,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            if (imgOpt == workspaceConfig.imageModel) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSelectImageModel(imgOpt)
                                            modelDropdownExpanded = false
                                        }
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            StudioModelOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = option.displayName,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (option == workspaceConfig.model && workspaceConfig.runMode != StudioRunMode.IMAGE_GEN) {
                                                        FontWeight.SemiBold
                                                    } else FontWeight.Normal
                                                )
                                            )
                                            Text(
                                                text = option.modelId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (option == workspaceConfig.model && workspaceConfig.runMode != StudioRunMode.IMAGE_GEN) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    },
                                    onClick = {
                                        onSelectModel(option)
                                        if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                                            onSelectRunMode(StudioRunMode.CHAT)
                                        }
                                        modelDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                },
                actions = {
                    Surface(
                        onClick = onOpenPreview,
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasLiveArtifact) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            brush = if (hasLiveArtifact) {
                                previewAurora
                            } else {
                                androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant)
                            }
                        ),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .expressivePress()
                            .testTag("open_preview_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (hasLiveArtifact) {
                                GeminiPulseDot(color = GeminiEmerald, size = 6.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "Превью",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasLiveArtifact) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                    if (!isCompactWidth) {
                        IconButton(
                            onClick = onToggleInChatSearch,
                            modifier = Modifier.testTag("in_chat_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Поиск по текущему чату",
                                tint = if (inChatSearchOpen) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(
                            onClick = onOpenGallery,
                            modifier = Modifier.testTag("open_gallery_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = "Галерея медиафайлов"
                            )
                        }
                        IconButton(
                            onClick = onShareChatMarkdown,
                            modifier = Modifier.testTag("share_chat_markdown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Поделиться диалогом (.md)"
                            )
                        }
                        IconButton(
                            onClick = onExportChatMarkdown,
                            modifier = Modifier.testTag("export_markdown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Скопировать чат в Markdown"
                            )
                        }
                        IconButton(
                            onClick = onOpenCodeExport,
                            modifier = Modifier.testTag("export_code_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Code,
                                contentDescription = "Экспорт кода"
                            )
                        }
                    }
                    IconButton(
                        onClick = onNewChat,
                        modifier = Modifier.testTag("new_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddComment,
                            contentDescription = stringResource(R.string.new_chat)
                        )
                    }
                    IconButton(
                        onClick = onOpenRunSettings,
                        modifier = Modifier.testTag("run_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.run_settings)
                        )
                    }
                    if (isCompactWidth) {
                        Box {
                            IconButton(
                                onClick = { overflowMenuExpanded = true },
                                modifier = Modifier.testTag("topbar_overflow_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "Дополнительные действия"
                                )
                            }
                            DropdownMenu(
                                expanded = overflowMenuExpanded,
                                onDismissRequest = { overflowMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Превью проекта (AI Studio)") },
                                    leadingIcon = { Icon(Icons.Outlined.Visibility, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenPreview()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (inChatSearchOpen) "Скрыть поиск по чату" else "Поиск в чате") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    modifier = Modifier.testTag("in_chat_search_button"),
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onToggleInChatSearch()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Галерея медиафайлов") },
                                    leadingIcon = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenGallery()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Few-Shot примеры") },
                                    leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenFewShotSheet()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Функции (Tools)") },
                                    leadingIcon = { Icon(Icons.Outlined.Functions, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenFunctionsSheet()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Получить код API") },
                                    leadingIcon = { Icon(Icons.Outlined.Code, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenCodeExport()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Поделиться диалогом (.md)") },
                                    leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) },
                                    modifier = Modifier.testTag("share_chat_markdown_button"),
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onShareChatMarkdown()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Скопировать диалог (.md)") },
                                    leadingIcon = { Icon(Icons.Outlined.Download, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onExportChatMarkdown()
                                    }
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onOpenAccount,
                        modifier = Modifier.testTag("account_button")
                    ) {
                        val photo = currentUser?.photoUrl
                        if (photo != null) {
                            AsyncImage(
                                model = photo,
                                contentDescription = "Профиль Google",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (currentUser?.displayName?.firstOrNull()
                                        ?: currentUser?.email?.firstOrNull() ?: 'G')
                                        .uppercaseChar().toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            StudioComposerBar(
                runMode = workspaceConfig.runMode,
                systemInstruction = workspaceConfig.systemInstruction,
                imageStylePreset = workspaceConfig.imageStylePreset,
                promptVariables = workspaceConfig.promptVariables,
                promptInput = promptInput,
                pendingAttachments = pendingAttachments,
                generationState = generationState,
                isRecordingAudio = isRecordingAudio,
                recordingSeconds = recordingSeconds,
                isDictatingSpeech = isDictatingSpeech,
                promptTokenCount = promptTokenCount,
                isCountingTokens = isCountingTokens,
                isEnhancingPrompt = isEnhancingPrompt,
                canUndoPromptEnhance = canUndoPromptEnhance,
                hapticsEnabled = userPreferences.hapticsEnabled,
                onPromptChange = onPromptChange,
                onSelectImageStyle = onSelectImageStyle,
                onUpdatePromptVariable = onUpdatePromptVariable,
                onEnhancePrompt = onEnhancePrompt,
                onUndoEnhancePrompt = onUndoEnhancePrompt,
                onCountTokens = onCountTokens,
                onSend = onSendPrompt,
                onStop = onStopGeneration,
                onTakePhoto = onTakePhoto,
                onPickPhoto = onPickPhoto,
                onPickDocument = onPickDocument,
                onPickAudio = onPickAudio,
                onToggleDictation = onToggleDictation,
                onStartVoiceRecord = onStartVoiceRecord,
                onStopVoiceRecord = onStopVoiceRecord,
                onCancelVoiceRecord = onCancelVoiceRecord,
                onRemoveAttachment = onRemoveAttachment,
                onOpenPendingImage = onOpenImage
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode & Quick Tools Switcher Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                    StudioRunMode.entries.forEach { mode ->
                        FilterChip(
                            selected = workspaceConfig.runMode == mode,
                            onClick = { onSelectRunMode(mode) },
                            leadingIcon = {
                                when (mode) {
                                    StudioRunMode.CHAT -> Icon(
                                        painter = painterResource(id = R.drawable.ic_studio_symbol),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    StudioRunMode.COMPARE -> Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    StudioRunMode.STRUCTURED_JSON -> Icon(
                                        imageVector = Icons.Outlined.DataObject,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    StudioRunMode.IMAGE_GEN -> Icon(
                                        imageVector = Icons.Outlined.AutoFixHigh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            label = { Text(mode.label) },
                            modifier = Modifier
                                .expressivePress()
                                .testTag("mode_chip_${mode.name.lowercase()}")
                        )
                    }

                    if (workspaceConfig.runMode == StudioRunMode.CHAT || workspaceConfig.runMode == StudioRunMode.COMPARE) {
                        FilterChip(
                            selected = workspaceConfig.enableGoogleSearch,
                            onClick = { onToggleGoogleSearch(!workspaceConfig.enableGoogleSearch) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Поиск") },
                            modifier = Modifier.testTag("tool_search_chip")
                        )
                        FilterChip(
                            selected = workspaceConfig.enableUrlContext,
                            onClick = { onToggleUrlContext(!workspaceConfig.enableUrlContext) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("URL") },
                            modifier = Modifier.testTag("tool_url_chip")
                        )
                        FilterChip(
                            selected = workspaceConfig.enableCodeExecution,
                            onClick = { onToggleCodeExecution(!workspaceConfig.enableCodeExecution) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Terminal,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Python") },
                            modifier = Modifier.testTag("tool_code_chip")
                        )
                        if (workspaceConfig.runMode == StudioRunMode.CHAT) {
                            FilterChip(
                                selected = workspaceConfig.enableFunctionCalling,
                                onClick = {
                                    if (workspaceConfig.enableFunctionCalling) {
                                        onToggleFunctionCalling(false)
                                    } else {
                                        onToggleFunctionCalling(true)
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Functions,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Функции") },
                                modifier = Modifier.testTag("tool_functions_chip")
                            )
                            val activeFewShot = userPreferences.fewShotExamples.count { it.enabled }
                            AssistChip(
                                onClick = onOpenFewShotSheet,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(if (activeFewShot > 0) "Few-Shot ($activeFewShot)" else "Few-Shot")
                                },
                                modifier = Modifier.testTag("open_few_shot_chip")
                            )
                        }
                    }

                    if (workspaceConfig.runMode == StudioRunMode.COMPARE) {
                        Box {
                            AssistChip(
                                onClick = { compareModelMenuExpanded = true },
                                label = { Text("vs ${workspaceConfig.compareModel.shortBadge}") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            DropdownMenu(
                                expanded = compareModelMenuExpanded,
                                onDismissRequest = { compareModelMenuExpanded = false }
                            ) {
                                StudioModelOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt.displayName) },
                                        trailingIcon = {
                                            if (opt == workspaceConfig.compareModel) {
                                                Icon(Icons.Outlined.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSelectCompareModel(opt)
                                            compareModelMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (workspaceConfig.runMode == StudioRunMode.STRUCTURED_JSON) {
                        AssistChip(
                            onClick = onOpenSchemaBuilder,
                            label = { Text("Схема: ${workspaceConfig.schemaFields.size} пол.") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("open_schema_builder_chip")
                        )
                    }

                    if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                        Box {
                            AssistChip(
                                onClick = { imageModelMenuExpanded = true },
                                label = { Text(workspaceConfig.imageModel.shortLabel) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoFixHigh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            DropdownMenu(
                                expanded = imageModelMenuExpanded,
                                onDismissRequest = { imageModelMenuExpanded = false }
                            ) {
                                StudioImageModelOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt.displayName) },
                                        trailingIcon = {
                                            if (opt == workspaceConfig.imageModel) {
                                                Icon(Icons.Outlined.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSelectImageModel(opt)
                                            imageModelMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            AssistChip(
                                onClick = { aspectMenuExpanded = true },
                                label = { Text(workspaceConfig.aspectRatio.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.AspectRatio,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("aspect_ratio_chip")
                            )
                            DropdownMenu(
                                expanded = aspectMenuExpanded,
                                onDismissRequest = { aspectMenuExpanded = false }
                            ) {
                                StudioAspectRatio.entries.forEach { ratio ->
                                    DropdownMenuItem(
                                        text = { Text(ratio.label) },
                                        trailingIcon = {
                                            if (ratio == workspaceConfig.aspectRatio) {
                                                Icon(Icons.Outlined.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSelectAspectRatio(ratio)
                                            aspectMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            AssistChip(
                                onClick = { resolutionMenuExpanded = true },
                                label = { Text(workspaceConfig.imageResolution.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.HighQuality,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                            DropdownMenu(
                                expanded = resolutionMenuExpanded,
                                onDismissRequest = { resolutionMenuExpanded = false }
                            ) {
                                StudioImageResolution.entries.forEach { res ->
                                    DropdownMenuItem(
                                        text = { Text(res.label) },
                                        trailingIcon = {
                                            if (res == workspaceConfig.imageResolution) {
                                                Icon(Icons.Outlined.Check, contentDescription = null)
                                            }
                                        },
                                        onClick = {
                                            onSelectImageResolution(res)
                                            resolutionMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (workspaceConfig.systemInstruction.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenRunSettings() }
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 920.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "SYSTEM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = workspaceConfig.systemInstruction,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            val trimmedInChatQuery = inChatSearchQuery.trim()
            val filteredMessages = remember(rawMessages, trimmedInChatQuery, inChatSearchOpen) {
                if (!inChatSearchOpen || trimmedInChatQuery.isEmpty()) {
                    rawMessages
                } else {
                    rawMessages.filter { msg ->
                        msg.text.contains(trimmedInChatQuery, ignoreCase = true) ||
                            msg.attachments.any { it.name.contains(trimmedInChatQuery, ignoreCase = true) }
                    }
                }
            }

            AnimatedVisibility(
                visible = inChatSearchOpen,
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 920.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = inChatSearchQuery,
                                    onValueChange = onInChatSearchChange,
                                    placeholder = { Text("Поиск по сообщениям чата…") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    },
                                    trailingIcon = {
                                        if (inChatSearchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { onInChatSearchChange("") },
                                                modifier = Modifier.testTag("clear_in_chat_search_button")
                                            ) {
                                                Icon(Icons.Outlined.Close, contentDescription = "Очистить поиск")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("in_chat_search_input")
                                )
                                if (trimmedInChatQuery.isNotEmpty() && rawMessages.isNotEmpty()) {
                                    Text(
                                        text = "${filteredMessages.size}/${rawMessages.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = onToggleInChatSearch,
                                    modifier = Modifier.testTag("close_in_chat_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Закрыть поиск по чату"
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (messagesState) {
                    is CloudUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    is CloudUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = messagesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    is CloudUiState.Success -> {
                        val isBusy = generationState is GenerationUiState.Thinking ||
                            generationState is GenerationUiState.Streaming
                        if (rawMessages.isEmpty() && !isBusy && compareState == null && generationState !is GenerationUiState.Error) {
                            EmptyStudioWorkspace(
                                modelOption = workspaceConfig.model,
                                onStarterCardClick = onStarterCardClick,
                                onOpenSettings = onOpenRunSettings,
                                onOpenPreview = onOpenPreview
                            )
                        } else if (inChatSearchOpen && trimmedInChatQuery.isNotEmpty() && filteredMessages.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "По запросу «$trimmedInChatQuery» ничего не найдено.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            MessageFeed(
                                messages = filteredMessages,
                                generationState = generationState,
                                compareState = compareState,
                                isWideLayout = isExpandedLayout,
                                compactDensity = userPreferences.compactDensity,
                                speakingMessageId = speakingMessageId,
                                messageTelemetry = messageTelemetry,
                                onToggleSpeak = onToggleSpeakMessage,
                                onOpenImage = onOpenImage,
                                onRegenerate = onRegenerate,
                                onEditUserMessage = onEditUserMessage,
                                onDeleteMessage = onDeleteMessage,
                                onForkFromMessage = onForkFromMessage,
                                onInspectMessage = onInspectMessage,
                                onQuickFollowUp = onQuickFollowUp,
                                onChooseCompareCandidate = onChooseCompareCandidate,
                                onDismissCompare = onDismissCompare,
                                onRetryError = onRetryError,
                                onDismissError = onDismissGenError
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioComposerBar(
    runMode: StudioRunMode,
    systemInstruction: String,
    imageStylePreset: StudioImageStylePreset,
    promptVariables: Map<String, String>,
    promptInput: String,
    pendingAttachments: List<PendingAttachment>,
    generationState: GenerationUiState,
    isRecordingAudio: Boolean,
    recordingSeconds: Int,
    isDictatingSpeech: Boolean,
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
    onStop: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickAudio: () -> Unit,
    onToggleDictation: () -> Unit,
    onStartVoiceRecord: () -> Unit,
    onStopVoiceRecord: () -> Unit,
    onCancelVoiceRecord: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onOpenPendingImage: (FullscreenImagePayload) -> Unit
) {
    val isGenerating = generationState is GenerationUiState.Thinking ||
        generationState is GenerationUiState.Streaming
    var attachMenuExpanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val detectedVariables = remember(promptInput, systemInstruction) {
        PromptVariableUtils.extractVariables(promptInput, systemInstruction)
    }

    val composerAurora = rememberGeminiAuroraBrush(active = isGenerating, alpha = if (isGenerating) 0.7f else 0.16f)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        border = if (isGenerating) BorderStroke(1.dp, composerAurora) else null,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = runMode == StudioRunMode.IMAGE_GEN,
                    enter = StudioMotion.panelExpandTransition,
                    exit = StudioMotion.panelCollapseTransition
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudioImageStylePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = imageStylePreset == preset,
                                onClick = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectImageStyle(preset)
                                },
                                label = { Text(preset.label) },
                                modifier = Modifier.testTag("image_style_${preset.name.lowercase()}")
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = detectedVariables.isNotEmpty(),
                    enter = StudioMotion.panelExpandTransition,
                    exit = StudioMotion.panelCollapseTransition
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(detectedVariables, key = { it }) { varName ->
                            OutlinedTextField(
                                value = promptVariables[varName].orEmpty(),
                                onValueChange = { onUpdatePromptVariable(varName, it) },
                                label = { Text("{{$varName}}") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .widthIn(min = 132.dp, max = 210.dp)
                                    .testTag("prompt_var_$varName")
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = pendingAttachments.isNotEmpty(),
                    enter = StudioMotion.panelExpandTransition,
                    exit = StudioMotion.panelCollapseTransition
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(pendingAttachments, key = { it.id }) { attachment ->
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
                                            modifier = Modifier.widthIn(max = 170.dp)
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

                AnimatedVisibility(
                    visible = isDictatingSpeech,
                    enter = StudioMotion.panelExpandTransition,
                    exit = StudioMotion.panelCollapseTransition
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Слушаю речь… Говорите для ввода текста",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(onClick = onToggleDictation) {
                                Text("Стоп")
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isRecordingAudio,
                    enter = StudioMotion.panelExpandTransition,
                    exit = StudioMotion.panelCollapseTransition
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                                val mins = recordingSeconds / 60
                                val secs = recordingSeconds % 60
                                Text(
                                    text = String.format(Locale.US, "Запись голоса %02d:%02d", mins, secs),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = onCancelVoiceRecord) {
                                    Text("Отмена")
                                }
                                AssistChip(
                                    onClick = onStopVoiceRecord,
                                    label = { Text("Готово") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Composer input row
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box {
                        IconButton(
                            onClick = { attachMenuExpanded = true },
                            enabled = !isGenerating && !isRecordingAudio,
                            modifier = Modifier.testTag("attach_media_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Прикрепить камеру, фото, документ или аудио"
                            )
                        }

                        DropdownMenu(
                            expanded = attachMenuExpanded,
                            onDismissRequest = { attachMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Сделать фото (Камера)") },
                                leadingIcon = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) },
                                onClick = {
                                    attachMenuExpanded = false
                                    onTakePhoto()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.attach_photo)) },
                                leadingIcon = { Icon(Icons.Outlined.Image, contentDescription = null) },
                                onClick = {
                                    attachMenuExpanded = false
                                    onPickPhoto()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.attach_document)) },
                                leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                                onClick = {
                                    attachMenuExpanded = false
                                    onPickDocument()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.attach_audio)) },
                                leadingIcon = { Icon(Icons.Outlined.AudioFile, contentDescription = null) },
                                onClick = {
                                    attachMenuExpanded = false
                                    onPickAudio()
                                }
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleDictation,
                        enabled = !isGenerating && !isRecordingAudio,
                        modifier = Modifier.testTag("dictate_speech_button")
                    ) {
                        Icon(
                            imageVector = if (isDictatingSpeech) Icons.Outlined.Stop else Icons.Outlined.GraphicEq,
                            contentDescription = "Голосовая диктовка текста",
                            tint = if (isDictatingSpeech) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    IconButton(
                        onClick = {
                            if (isRecordingAudio) onStopVoiceRecord() else onStartVoiceRecord()
                        },
                        enabled = !isGenerating,
                        modifier = Modifier.testTag("record_audio_button")
                    ) {
                        Icon(
                            imageVector = if (isRecordingAudio) Icons.Outlined.Stop else Icons.Outlined.Mic,
                            contentDescription = if (isRecordingAudio) {
                                stringResource(R.string.stop_recording)
                            } else {
                                stringResource(R.string.record_voice)
                            },
                            tint = if (isRecordingAudio) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    val placeholderText = when (runMode) {
                        StudioRunMode.CHAT -> stringResource(R.string.prompt_placeholder)
                        StudioRunMode.COMPARE -> "Запрос для сравнения двух моделей…"
                        StudioRunMode.STRUCTURED_JSON -> "Запрос для строгого JSON по схеме…"
                        StudioRunMode.IMAGE_GEN -> "Опишите картинку или правку к фото…"
                    }

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = onPromptChange,
                        placeholder = {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 5,
                        shape = MaterialTheme.shapes.large,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                        keyboardActions = KeyboardActions(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prompt_input")
                    )

                    val canSend = promptInput.isNotBlank() || pendingAttachments.isNotEmpty()
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isGenerating -> MaterialTheme.colorScheme.errorContainer
                            canSend -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .expressivePress(enabled = isGenerating || canSend)
                    ) {
                        IconButton(
                            onClick = {
                                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (isGenerating) onStop() else onSend()
                            },
                            enabled = isGenerating || canSend,
                            modifier = Modifier.testTag("send_prompt_button")
                        ) {
                            AnimatedContent(
                                targetState = isGenerating,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(initialScale = 0.72f, animationSpec = StudioMotion.snappySpring()))
                                        .togetherWith(fadeOut() + scaleOut(targetScale = 0.72f))
                                },
                                label = "sendStopMorph"
                            ) { generating ->
                                Icon(
                                    imageVector = if (generating) {
                                        Icons.Outlined.Stop
                                    } else {
                                        Icons.AutoMirrored.Outlined.Send
                                    },
                                    contentDescription = if (generating) "Остановить генерацию" else "Отправить",
                                    tint = when {
                                        generating -> MaterialTheme.colorScheme.onErrorContainer
                                        canSend -> MaterialTheme.colorScheme.onPrimary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                // Composer utility footer: AI Prompt Enhancer, Undo, Clear, Live Token Counter
                val showFooter = promptInput.isNotBlank() ||
                    pendingAttachments.isNotEmpty() ||
                    promptTokenCount != null ||
                    canUndoPromptEnhance
                if (showFooter) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (promptInput.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable(enabled = !isEnhancingPrompt && !isGenerating) {
                                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onEnhancePrompt()
                                        }
                                        .testTag("enhance_prompt_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (isEnhancingPrompt) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                strokeWidth = 1.5.dp
                                            )
                                            Text(
                                                text = "Улучшаю…",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Outlined.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Улучшить AI",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                            if (canUndoPromptEnhance) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { onUndoEnhancePrompt() }
                                        .testTag("undo_enhance_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Undo,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Отменить",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (promptInput.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { onPromptChange("") }
                                        .testTag("clear_prompt_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Очистить",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (runMode != StudioRunMode.IMAGE_GEN && (promptInput.isNotBlank() || pendingAttachments.isNotEmpty() || promptTokenCount != null)) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable(enabled = !isCountingTokens && !isGenerating) { onCountTokens() }
                                    .testTag("count_tokens_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isCountingTokens) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 1.5.dp
                                        )
                                        Text(
                                            text = "Токены…",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = if (promptTokenCount != null) {
                                                "$promptTokenCount tok"
                                            } else {
                                                "Токены"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingImageThumbnailChip(
    attachment: PendingAttachment,
    onClick: (Bitmap) -> Unit,
    onRemove: () -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = attachment.id) {
        value = withContext(Dispatchers.IO) {
            BitmapFactory.decodeByteArray(attachment.bytes, 0, attachment.bytes.size)
        }
    }

    Box(modifier = Modifier.size(64.dp)) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxSize()
                .clip(MaterialTheme.shapes.medium)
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
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = attachment.name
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
                color = Color.Black.copy(alpha = 0.72f),
                modifier = Modifier
                    .padding(3.dp)
                    .size(22.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Удалить изображение",
                    tint = Color.White,
                    modifier = Modifier.padding(3.dp)
                )
            }
        }
    }
}
