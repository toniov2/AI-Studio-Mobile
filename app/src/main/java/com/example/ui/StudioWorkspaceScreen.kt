package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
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
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.MessageTelemetry
import com.example.model.PendingAttachment
import com.example.model.StarterPromptCard
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.ui.theme.ThemeMode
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

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showRunSettingsSheet by remember { mutableStateOf(false) }
    var isTabletInspectorOpen by remember { mutableStateOf(true) }
    var showCodeExportSheet by remember { mutableStateOf(false) }
    var showSchemaBuilderSheet by remember { mutableStateOf(false) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var sessionToRename by remember { mutableStateOf<ChatSession?>(null) }
    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var fullscreenImage by remember { mutableStateOf<FullscreenImagePayload?>(null) }
    var pendingAudioAction by remember { mutableStateOf(PendingAudioAction.RECORD_MEMO) }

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
                onDeleteSession = { session -> viewModel.deleteSession(session.id) },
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
                snackbarHostState = snackbarHostState,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onNewChat = viewModel::startNewSession,
                onSelectModel = viewModel::updateModel,
                onSelectCompareModel = viewModel::updateCompareModel,
                onSelectRunMode = viewModel::updateRunMode,
                onSelectImageModel = viewModel::updateImageModel,
                onSelectAspectRatio = viewModel::updateAspectRatio,
                onSelectImageResolution = viewModel::updateImageResolution,
                onToggleGoogleSearch = viewModel::toggleGoogleSearch,
                onToggleUrlContext = viewModel::toggleUrlContext,
                onToggleCodeExecution = viewModel::toggleCodeExecution,
                onOpenSchemaBuilder = { showSchemaBuilderSheet = true },
                onOpenCodeExport = { showCodeExportSheet = true },
                onExportChatMarkdown = {
                    val md = viewModel.buildSessionMarkdownExport()
                    clipboard.setText(AnnotatedString(md))
                    viewModel.showMessage("Диалог скопирован в формате Markdown")
                },
                onOpenRunSettings = {
                    if (isDesktopInspectorAvailable) {
                        isTabletInspectorOpen = !isTabletInspectorOpen
                    } else {
                        showRunSettingsSheet = true
                    }
                },
                onOpenAccount = { showAccountDialog = true },
                onStarterCardClick = viewModel::applyStarterCard,
                onPromptChange = viewModel::updatePromptInput,
                onCountTokens = viewModel::countCurrentPromptTokens,
                onSendPrompt = viewModel::sendPrompt,
                onStopGeneration = viewModel::stopGeneration,
                onRegenerate = viewModel::regenerateLastResponse,
                onEditUserMessage = { msg -> messageToEdit = msg },
                onDeleteMessage = viewModel::deleteSingleMessage,
                onChooseCompareCandidate = viewModel::chooseCompareCandidate,
                onDismissCompare = viewModel::dismissComparePanel,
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
                            onSelectRunMode = viewModel::updateRunMode,
                            onSelectCompareModel = viewModel::updateCompareModel,
                            onSelectImageModel = viewModel::updateImageModel,
                            onSelectAspectRatio = viewModel::updateAspectRatio,
                            onSelectImageResolution = viewModel::updateImageResolution,
                            onOpenSchemaBuilder = { showSchemaBuilderSheet = true },
                            onSelectModel = viewModel::updateModel,
                            onSelectThinking = viewModel::updateThinkingLevel,
                            onToggleIncludeThoughts = viewModel::updateIncludeThoughts,
                            onToggleGoogleSearch = viewModel::toggleGoogleSearch,
                            onToggleUrlContext = viewModel::toggleUrlContext,
                            onToggleCodeExecution = viewModel::toggleCodeExecution,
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

    if (showRunSettingsSheet) {
        RunSettingsSheet(
            config = workspaceConfig,
            themeMode = themeMode,
            onSelectRunMode = viewModel::updateRunMode,
            onSelectCompareModel = viewModel::updateCompareModel,
            onSelectImageModel = viewModel::updateImageModel,
            onSelectAspectRatio = viewModel::updateAspectRatio,
            onSelectImageResolution = viewModel::updateImageResolution,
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
            onCopyMessage = viewModel::showMessage,
            onDismiss = { showCodeExportSheet = false }
        )
    }

    if (showSchemaBuilderSheet) {
        JsonSchemaBuilderSheet(
            schemaFields = workspaceConfig.schemaFields,
            onApplyTemplate = viewModel::applySchemaTemplate,
            onAddField = viewModel::addSchemaField,
            onRemoveField = viewModel::removeSchemaField,
            onDismiss = { showSchemaBuilderSheet = false }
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
            onChangeThemeMode = onChangeThemeMode,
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
    snackbarHostState: SnackbarHostState,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onSelectModel: (StudioModelOption) -> Unit,
    onSelectCompareModel: (StudioModelOption) -> Unit,
    onSelectRunMode: (StudioRunMode) -> Unit,
    onSelectImageModel: (StudioImageModelOption) -> Unit,
    onSelectAspectRatio: (StudioAspectRatio) -> Unit,
    onSelectImageResolution: (StudioImageResolution) -> Unit,
    onToggleGoogleSearch: (Boolean) -> Unit,
    onToggleUrlContext: (Boolean) -> Unit,
    onToggleCodeExecution: (Boolean) -> Unit,
    onOpenSchemaBuilder: () -> Unit,
    onOpenCodeExport: () -> Unit,
    onExportChatMarkdown: () -> Unit,
    onOpenRunSettings: () -> Unit,
    onOpenAccount: () -> Unit,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onPromptChange: (String) -> Unit,
    onCountTokens: () -> Unit,
    onSendPrompt: () -> Unit,
    onStopGeneration: () -> Unit,
    onRegenerate: () -> Unit,
    onEditUserMessage: (ChatMessage) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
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
                            StudioModelOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = option.displayName,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (option == workspaceConfig.model) {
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
                    if (!isCompactWidth) {
                        IconButton(
                            onClick = onExportChatMarkdown,
                            modifier = Modifier.testTag("export_markdown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Экспорт чата в Markdown"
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
                            IconButton(onClick = { overflowMenuExpanded = true }) {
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
                                    text = { Text("Получить код API") },
                                    leadingIcon = { Icon(Icons.Outlined.Code, contentDescription = null) },
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onOpenCodeExport()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Экспорт диалога (.md)") },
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
                promptInput = promptInput,
                pendingAttachments = pendingAttachments,
                generationState = generationState,
                isRecordingAudio = isRecordingAudio,
                recordingSeconds = recordingSeconds,
                isDictatingSpeech = isDictatingSpeech,
                promptTokenCount = promptTokenCount,
                isCountingTokens = isCountingTokens,
                onPromptChange = onPromptChange,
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
                Row(
                    modifier = Modifier
                        .widthIn(max = 920.dp)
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
                            modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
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
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (workspaceConfig.systemInstruction.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenRunSettings() }
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                        val messages = messagesState.data
                        val isBusy = generationState is GenerationUiState.Thinking ||
                            generationState is GenerationUiState.Streaming
                        if (messages.isEmpty() && !isBusy && compareState == null && generationState !is GenerationUiState.Error) {
                            EmptyStudioWorkspace(
                                modelOption = workspaceConfig.model,
                                onStarterCardClick = onStarterCardClick,
                                onOpenSettings = onOpenRunSettings
                            )
                        } else {
                            MessageFeed(
                                messages = messages,
                                generationState = generationState,
                                compareState = compareState,
                                isWideLayout = isExpandedLayout,
                                speakingMessageId = speakingMessageId,
                                messageTelemetry = messageTelemetry,
                                onToggleSpeak = onToggleSpeakMessage,
                                onOpenImage = onOpenImage,
                                onRegenerate = onRegenerate,
                                onEditUserMessage = onEditUserMessage,
                                onDeleteMessage = onDeleteMessage,
                                onChooseCompareCandidate = onChooseCompareCandidate,
                                onDismissCompare = onDismissCompare,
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
    promptInput: String,
    pendingAttachments: List<PendingAttachment>,
    generationState: GenerationUiState,
    isRecordingAudio: Boolean,
    recordingSeconds: Int,
    isDictatingSpeech: Boolean,
    promptTokenCount: Int?,
    isCountingTokens: Boolean,
    onPromptChange: (String) -> Unit,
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

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(visible = pendingAttachments.isNotEmpty()) {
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

                AnimatedVisibility(visible = isDictatingSpeech) {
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

                AnimatedVisibility(visible = isRecordingAudio) {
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
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = { if (isGenerating) onStop() else onSend() },
                            enabled = isGenerating || canSend,
                            modifier = Modifier.testTag("send_prompt_button")
                        ) {
                            Icon(
                                imageVector = if (isGenerating) {
                                    Icons.Outlined.Stop
                                } else {
                                    Icons.AutoMirrored.Outlined.Send
                                },
                                contentDescription = if (isGenerating) "Остановить генерацию" else "Отправить",
                                tint = when {
                                    isGenerating -> MaterialTheme.colorScheme.onErrorContainer
                                    canSend -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                // Live prompt token counter footer
                if (runMode != StudioRunMode.IMAGE_GEN && (promptInput.isNotBlank() || pendingAttachments.isNotEmpty() || promptTokenCount != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable(enabled = !isCountingTokens && !isGenerating) { onCountTokens() }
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
                                        text = "Подсчет токенов…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = if (promptTokenCount != null) {
                                            "$promptTokenCount токенов (с учетом контекста)"
                                        } else {
                                            "Посчитать токены"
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
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.72f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(22.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemove)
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
