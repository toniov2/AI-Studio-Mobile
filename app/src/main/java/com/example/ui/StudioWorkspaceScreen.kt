package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.MenuOpen
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import com.example.auth.switchOrAddGoogleAccount
import com.example.data.StudioUserPreferences
import com.example.media.LocalMediaCache
import com.example.media.formatFileSize
import com.example.model.AttachmentKind
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.DictationLanguage
import com.example.model.MessageTelemetry
import com.example.model.PendingAttachment
import com.example.model.PromptVariableUtils
import com.example.model.QuickFollowUpAction
import com.example.model.SparkModelQuotaSpec
import com.example.model.StarterPromptCard
import com.example.model.StudioAppPlatform
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioUsageStats
import com.example.security.forceRefreshAppCheckToken
import com.example.security.setAppCheckProviderMode
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.AnimatedVoiceEqualizerBars
import com.example.ui.theme.ExpressiveDialogSurface
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphIconButton
import com.example.ui.theme.ExpressiveMorphPill
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.StudioAmbientBlurBackdrop
import com.example.ui.theme.StudioFrostedChromeBackdrop
import com.example.ui.theme.StudioKineticShapesBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.StudioSkeletonPulseRow
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberGeminiAuroraBrush
import com.example.ui.theme.rememberMorphingCornerShape
import com.example.ui.theme.rememberNeighborBounceState
import com.example.ui.theme.studioModalBackdropBlur
import com.example.ui.theme.studioShimmer
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    val strings = LocalStudioStrings.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val workspaceConfig by viewModel.workspaceConfig.collectAsStateWithLifecycle()
    val sessionsState by viewModel.sessionsState.collectAsStateWithLifecycle()
    val presetsState by viewModel.presetsState.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val userPreferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val usageStats by viewModel.usageStats.collectAsStateWithLifecycle()
    val mediaCacheSizeBytes by viewModel.mediaCacheSizeBytes.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showRunSettingsSheet by remember { mutableStateOf(false) }
    var isTabletSidebarOpen by remember { mutableStateOf(false) }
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
    var actionSheetSession by remember { mutableStateOf<ChatSession?>(null) }
    var actionSheetMessagePair by remember { mutableStateOf<Pair<ChatMessage, MessageTelemetry?>?>(null) }
    var messageToEdit by remember { mutableStateOf<ChatMessage?>(null) }
    var fullscreenImage by remember { mutableStateOf<FullscreenImagePayload?>(null) }
    var inChatSearchOpen by remember { mutableStateOf(false) }
    var inChatSearchQuery by remember { mutableStateOf("") }

    LaunchedEffect(currentUser?.uid) {
        viewModel.syncCurrentGoogleAccount(currentUser)
    }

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
            viewModel.toggleVoiceDictation()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Доступ к микрофону отклонен.")
            }
        }
    }

    val requestMicForDictation = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            viewModel.toggleVoiceDictation()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val hasModalOverlayOpen = showPreviewSheet || showRunSettingsSheet || showCodeExportSheet ||
        showSchemaBuilderSheet || showFewShotSheet || showFunctionsSheet || showGallerySheet ||
        inspectedMessagePair != null || showSavePresetDialog || sessionToRename != null ||
        sessionToDelete != null || messageToEdit != null || showAccountDialog ||
        actionSheetSession != null || actionSheetMessagePair != null || fullscreenImage != null

    CompositionLocalProvider(
        LocalCodePreviewHandler provides { lang, code ->
            previewArtifactOverride = PreviewArtifactExtractor.buildPreviewDocument(lang, code)
            showPreviewSheet = true
        }
    ) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .studioModalBackdropBlur(userPreferences.ambientBlurEnabled && hasModalOverlayOpen)
        ) {
        val isCompactWidth = maxWidth < 600.dp
        val isExpandedLayout = maxWidth >= 840.dp
        val isDesktopInspectorAvailable = maxWidth >= 1120.dp
        val tabletSidebarWidth = if (maxWidth >= 1280.dp) 296.dp else 264.dp
        val tabletInspectorWidth = if (maxWidth >= 1280.dp) 332.dp else 296.dp

        BackHandler(enabled = inChatSearchOpen) {
            inChatSearchOpen = false
            inChatSearchQuery = ""
        }

        if (isExpandedLayout) {
            BackHandler(enabled = isTabletSidebarOpen) {
                isTabletSidebarOpen = false
            }
        } else {
            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }
        }

        val sidebarContent: @Composable (Modifier) -> Unit = { sidebarModifier ->
            StudioSidebar(
                sessionsState = sessionsState,
                presetsState = presetsState,
                bookmarkedReplies = userPreferences.bookmarkedReplies,
                activeSessionId = activeSessionId,
                pinnedSessionIds = userPreferences.pinnedSessionIds,
                searchQuery = searchQuery,
                onSearchChange = viewModel::updateSearchQuery,
                onNewChat = {
                    viewModel.startNewSession()
                    if (isExpandedLayout) isTabletSidebarOpen = false else scope.launch { drawerState.close() }
                },
                onCloseSidebar = if (isExpandedLayout) ({ isTabletSidebarOpen = false }) else ({ scope.launch { drawerState.close() } }),
                onSelectSession = { session ->
                    viewModel.selectSession(session)
                    if (isExpandedLayout) isTabletSidebarOpen = false else scope.launch { drawerState.close() }
                },
                onOpenSessionActions = { session -> actionSheetSession = session },
                onSelectPreset = { preset ->
                    viewModel.applyPreset(preset)
                    if (isExpandedLayout) isTabletSidebarOpen = false else scope.launch { drawerState.close() }
                },
                onDeletePreset = { preset -> viewModel.deletePreset(preset.id) },
                onInsertBookmarkToPrompt = { reply ->
                    viewModel.updatePromptInput(reply.fullText)
                    if (isExpandedLayout) isTabletSidebarOpen = false else scope.launch { drawerState.close() }
                },
                onDeleteBookmark = viewModel::deleteBookmarkedReply,
                onRetryCloudSync = viewModel::retryCloudSync,
                onOpenBetaProfile = {
                    if (isExpandedLayout) isTabletSidebarOpen = false else scope.launch { drawerState.close() }
                    viewModel.refreshMediaCacheSize()
                    showAccountDialog = true
                },
                blurEnabled = userPreferences.ambientBlurEnabled,
                onNotify = viewModel::showMessage,
                modifier = sidebarModifier
            )
        }

        val workspaceScaffold: @Composable () -> Unit = {
            StudioMainScaffold(
                viewModel = viewModel,
                isCompactWidth = isCompactWidth,
                isExpandedLayout = isExpandedLayout,
                isSidebarOpen = if (isExpandedLayout) isTabletSidebarOpen else drawerState.isOpen,
                currentUser = currentUser,
                workspaceConfig = workspaceConfig,
                userPreferences = userPreferences,
                usageStats = usageStats,
                messagesState = messagesState,
                inChatSearchOpen = inChatSearchOpen,
                inChatSearchQuery = inChatSearchQuery,
                snackbarHostState = snackbarHostState,
                onOpenDrawer = {
                    if (isExpandedLayout) {
                        isTabletSidebarOpen = !isTabletSidebarOpen
                    } else {
                        scope.launch { drawerState.open() }
                    }
                },
                onNewChat = viewModel::startNewSession,
                onToggleInChatSearch = {
                    inChatSearchOpen = !inChatSearchOpen
                    if (!inChatSearchOpen) inChatSearchQuery = ""
                },
                onInChatSearchChange = { inChatSearchQuery = it },
                onSelectModel = viewModel::updateModel,
                onSelectCompareModel = viewModel::updateCompareModel,
                onSelectRunMode = viewModel::updateRunMode,
                onSelectAppPlatform = viewModel::updateAppPlatform,
                onApplyAppTemplate = viewModel::applyAppPlatformTemplate,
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
                onBookmarkMessage = viewModel::bookmarkMessage,
                onInspectMessage = { msg, telemetry -> inspectedMessagePair = msg to telemetry },
                onOpenMessageActions = { msg, telemetry -> actionSheetMessagePair = msg to telemetry },
                onQuickFollowUp = viewModel::sendQuickFollowUp,
                onChooseCompareCandidate = viewModel::chooseCompareCandidate,
                onDismissCompare = viewModel::dismissComparePanel,
                onRetryError = viewModel::retryAfterError,
                onRetryCloudSync = viewModel::retryCloudSync,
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
                    if (viewModel.isDictatingSpeech.value) {
                        viewModel.toggleVoiceDictation()
                    } else {
                        requestMicForDictation()
                    }
                },
                onCycleDictationLanguage = viewModel::cycleDictationLanguage,
                onRemoveAttachment = viewModel::removeAttachment
            )
        }

        if (isExpandedLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                StudioTabletNavigationRail(
                    isSidebarOpen = isTabletSidebarOpen,
                    isInspectorOpen = isDesktopInspectorAvailable && isTabletInspectorOpen,
                    userPhotoUrl = currentUser?.photoUrl?.toString(),
                    userLabel = currentUser?.displayName ?: currentUser?.email ?: "Аккаунт",
                    onToggleSidebar = { isTabletSidebarOpen = !isTabletSidebarOpen },
                    onNewChat = viewModel::startNewSession,
                    onOpenPreview = {
                        previewArtifactOverride = null
                        showPreviewSheet = true
                    },
                    onToggleInspector = {
                        if (isDesktopInspectorAvailable) {
                            isTabletInspectorOpen = !isTabletInspectorOpen
                        } else {
                            showRunSettingsSheet = true
                        }
                    },
                    onOpenAccount = {
                        viewModel.refreshMediaCacheSize()
                        showAccountDialog = true
                    }
                )
                VerticalDivider(
                    modifier = Modifier.fillMaxHeight(),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
                AnimatedVisibility(
                    visible = isTabletSidebarOpen,
                    enter = StudioMotion.sidebarExpandTransition,
                    exit = StudioMotion.sidebarCollapseTransition
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        Surface(
                            modifier = Modifier
                                .width(tabletSidebarWidth)
                                .fillMaxHeight(),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 1.dp
                        ) {
                            sidebarContent(Modifier)
                        }
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    workspaceScaffold()
                }
                AnimatedVisibility(
                    visible = isDesktopInspectorAvailable && isTabletInspectorOpen,
                    enter = StudioMotion.sidebarExpandTransition,
                    exit = StudioMotion.sidebarCollapseTransition
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        VerticalDivider(
                            modifier = Modifier.fillMaxHeight(),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Surface(
                            modifier = Modifier
                                .width(tabletInspectorWidth)
                                .fillMaxHeight(),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 1.dp
                        ) {
                            RunSettingsPanelContent(
                                config = workspaceConfig,
                                themeMode = themeMode,
                                dynamicColorsEnabled = userPreferences.dynamicColorsEnabled,
                                ambientBlurEnabled = userPreferences.ambientBlurEnabled,
                                dictationLanguage = userPreferences.dictationLanguage,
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
                                onSelectAppPlatform = viewModel::updateAppPlatform,
                                onApplyAppTemplate = viewModel::applyAppPlatformTemplate,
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
                                onToggleDynamicColors = viewModel::setDynamicColorsEnabled,
                                onToggleAmbientBlur = viewModel::setAmbientBlurEnabled,
                                onCycleDictationLanguage = viewModel::cycleDictationLanguage,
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
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        windowInsets = WindowInsets(0, 0, 0, 0),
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
                if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                    viewModel.applyAppPlatformTemplate(workspaceConfig.appPlatform)
                    viewModel.sendPrompt()
                } else {
                    viewModel.updateRunMode(StudioRunMode.CHAT)
                    viewModel.updatePromptInput(
                        "Создай стильный интерактивный HTML+CSS+JS мини-интерфейс в одном блоке кода ```html (темная тема Obsidian, карточки с метриками и интерактивная кнопка) для Live Preview."
                    )
                    viewModel.sendPrompt()
                }
            },
            onRequestAutoFix = { fixPrompt ->
                showPreviewSheet = false
                previewArtifactOverride = null
                viewModel.sendAutoFixPrompt(fixPrompt)
            },
            onCopyMessage = viewModel::showMessage,
            blurEnabled = userPreferences.ambientBlurEnabled,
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
            dynamicColorsEnabled = userPreferences.dynamicColorsEnabled,
            ambientBlurEnabled = userPreferences.ambientBlurEnabled,
            dictationLanguage = userPreferences.dictationLanguage,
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
            onSelectAppPlatform = viewModel::updateAppPlatform,
            onApplyAppTemplate = viewModel::applyAppPlatformTemplate,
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
            onToggleDynamicColors = viewModel::setDynamicColorsEnabled,
            onToggleAmbientBlur = viewModel::setAmbientBlurEnabled,
            onCycleDictationLanguage = viewModel::cycleDictationLanguage,
            onSaveAsPresetClick = {
                showRunSettingsSheet = false
                showSavePresetDialog = true
            },
            onDismiss = { showRunSettingsSheet = false }
        )
    }

    if (showCodeExportSheet) {
        val samplePrompt by viewModel.promptInput.collectAsStateWithLifecycle()
        CodeExportSheet(
            config = workspaceConfig,
            samplePrompt = samplePrompt,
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
            onDismiss = { showSchemaBuilderSheet = false },
            blurEnabled = userPreferences.ambientBlurEnabled
        )
    }

    if (showFewShotSheet) {
        FewShotExamplesSheet(
            examples = userPreferences.fewShotExamples,
            onAddExample = viewModel::addFewShotExample,
            onToggleExample = viewModel::toggleFewShotExample,
            onDeleteExample = viewModel::deleteFewShotExample,
            onDismiss = { showFewShotSheet = false },
            blurEnabled = userPreferences.ambientBlurEnabled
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
            onDismiss = { showFunctionsSheet = false },
            blurEnabled = userPreferences.ambientBlurEnabled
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
            onDismiss = { showGallerySheet = false },
            blurEnabled = userPreferences.ambientBlurEnabled
        )
    }

    inspectedMessagePair?.let { (msg, telemetry) ->
        MessageInspectorSheet(
            message = msg,
            telemetry = telemetry,
            onNotify = viewModel::showMessage,
            onDismiss = { inspectedMessagePair = null },
            blurEnabled = userPreferences.ambientBlurEnabled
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
            onDismiss = { fullscreenImage = null },
            blurEnabled = userPreferences.ambientBlurEnabled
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
        ExpressiveDialogSurface(
            onDismissRequest = { sessionToDelete = null },
            blurEnabled = userPreferences.ambientBlurEnabled
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = strings.deleteChatTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            Text(
                text = strings.deleteChatConfirm(session.title.ifBlank { strings.newChat }),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { sessionToDelete = null },
                    modifier = Modifier.testTag("cancel_delete_session_button")
                ) {
                    Text(strings.cancel)
                }
                ExpressiveMorphButton(
                    onClick = {
                        viewModel.deleteSession(session.id)
                        sessionToDelete = null
                    },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.testTag("confirm_delete_session_button")
                ) {
                    Text(strings.delete)
                }
            }
        }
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
        val activeModelId = if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
            workspaceConfig.imageModel.modelId
        } else {
            workspaceConfig.model.modelId
        }
        AccountProfileDialog(
            user = currentUser,
            themeMode = themeMode,
            userPreferences = userPreferences,
            usageStats = usageStats,
            activeModelId = activeModelId,
            totalSessionsCount = (sessionsState as? CloudUiState.Success)?.data?.size ?: 0,
            activeMessagesCount = (messagesState as? CloudUiState.Success)?.data?.size ?: 0,
            mediaCacheSizeBytes = mediaCacheSizeBytes,
            onChangeThemeMode = onChangeThemeMode,
            onToggleDynamicColors = viewModel::setDynamicColorsEnabled,
            onToggleAmbientBlur = viewModel::setAmbientBlurEnabled,
            onCycleDictationLanguage = viewModel::cycleDictationLanguage,
            onChangeTtsSpeed = viewModel::setTtsSpeed,
            onToggleAutoSpeak = viewModel::setAutoSpeakReplies,
            onToggleHaptics = viewModel::setHapticsEnabled,
            onToggleCompactDensity = viewModel::setCompactDensity,
            onSelectAppLanguage = viewModel::setAppLanguage,
            onClearMediaCache = viewModel::clearMediaCache,
            onSwitchOrAddAccount = {
                switchOrAddGoogleAccount(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onSwitchSuccess = { switchedUser ->
                        viewModel.syncCurrentGoogleAccount(switchedUser)
                        viewModel.showMessage(
                            "Аккаунт переключен: ${switchedUser?.email ?: switchedUser?.displayName ?: "Google"}"
                        )
                    },
                    onSwitchError = { err -> viewModel.showMessage(err) },
                    onSwitchCancelled = {}
                )
            },
            onRemoveSavedAccount = viewModel::removeSavedAccount,
            onResetUsageStats = viewModel::resetTodayUsageStats,
            onRefreshAppCheck = { forceRefreshAppCheckToken(context) },
            onChangeAppCheckMode = { mode -> setAppCheckProviderMode(context, mode) },
            onSignOut = {
                showAccountDialog = false
                signOutFromStudio(credentialManager, scope)
            },
            onDismiss = { showAccountDialog = false }
        )
    }

    actionSheetSession?.let { session ->
        SessionActionBottomSheet(
            session = session,
            isPinned = session.id in userPreferences.pinnedSessionIds,
            isActive = session.id == activeSessionId,
            onOpen = {
                viewModel.selectSession(session)
                isTabletSidebarOpen = false
                scope.launch { drawerState.close() }
            },
            onTogglePin = { viewModel.togglePinnedSession(session.id) },
            onShare = {
                scope.launch {
                    val md = viewModel.buildSessionMarkdownExportFor(session)
                    if (md.isNullOrBlank()) {
                        viewModel.showMessage("Не удалось загрузить диалог для отправки")
                        return@launch
                    }
                    runCatching {
                        val intent = LocalMediaCache.createTextShareIntent(
                            subject = session.title.ifBlank { "AI Studio Chat" },
                            content = md
                        )
                        context.startActivity(Intent.createChooser(intent, "Поделиться диалогом"))
                    }.onFailure {
                        viewModel.showMessage("Не удалось открыть меню отправки")
                    }
                }
            },
            onDuplicate = {
                viewModel.duplicateSession(session)
                isTabletSidebarOpen = false
                scope.launch { drawerState.close() }
            },
            onRename = { sessionToRename = session },
            onDelete = { sessionToDelete = session },
            onDismiss = { actionSheetSession = null }
        )
    }

    actionSheetMessagePair?.let { (msg, telemetry) ->
        val speakingMessageId by viewModel.speakingMessageId.collectAsStateWithLifecycle()
        val lastMsgId = (messagesState as? CloudUiState.Success)?.data?.lastOrNull()?.id
        MessageActionBottomSheet(
            message = msg,
            telemetry = telemetry,
            isSpeaking = speakingMessageId == msg.id,
            canRegenerate = lastMsgId == msg.id,
            onToggleSpeak = { viewModel.toggleSpeakMessage(msg.id, msg.text) },
            onCopy = {
                clipboard.setText(AnnotatedString(msg.text))
                viewModel.showMessage("Ответ скопирован")
            },
            onShare = {
                runCatching {
                    val intent = LocalMediaCache.createTextShareIntent(
                        subject = "Gemini (${StudioModelOption.shortLabelForAny(msg.modelUsed)})",
                        content = msg.text
                    )
                    context.startActivity(Intent.createChooser(intent, "Поделиться ответом"))
                }.onFailure {
                    viewModel.showMessage("Не удалось открыть меню отправки")
                }
            },
            onBookmark = { viewModel.bookmarkMessage(msg) },
            onFork = { viewModel.forkSessionFromMessage(msg) },
            onInspect = { inspectedMessagePair = msg to telemetry },
            onRegenerate = { viewModel.regenerateLastResponse() },
            onDelete = { viewModel.deleteSingleMessage(msg) },
            onDismiss = { actionSheetMessagePair = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioMainScaffold(
    viewModel: StudioViewModel,
    isCompactWidth: Boolean,
    isExpandedLayout: Boolean,
    isSidebarOpen: Boolean,
    currentUser: FirebaseUser?,
    workspaceConfig: StudioWorkspaceConfig,
    userPreferences: StudioUserPreferences,
    usageStats: StudioUsageStats,
    messagesState: CloudUiState<List<ChatMessage>>,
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
    onSelectAppPlatform: (StudioAppPlatform) -> Unit,
    onApplyAppTemplate: (StudioAppPlatform) -> Unit,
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
    onBookmarkMessage: (ChatMessage) -> Unit,
    onInspectMessage: (ChatMessage, MessageTelemetry?) -> Unit,
    onOpenMessageActions: (ChatMessage, MessageTelemetry?) -> Unit,
    onQuickFollowUp: (QuickFollowUpAction) -> Unit,
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onRetryError: () -> Unit,
    onRetryCloudSync: () -> Unit,
    onDismissGenError: () -> Unit,
    onToggleSpeakMessage: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onTakePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickAudio: () -> Unit,
    onToggleDictation: () -> Unit,
    onCycleDictationLanguage: () -> Unit,
    onRemoveAttachment: (String) -> Unit
) {
    val strings = LocalStudioStrings.current
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var appPlatformMenuExpanded by remember { mutableStateOf(false) }
    var toolsMenuExpanded by remember { mutableStateOf(false) }
    var compareModelMenuExpanded by remember { mutableStateOf(false) }
    var imageModelMenuExpanded by remember { mutableStateOf(false) }
    var aspectMenuExpanded by remember { mutableStateOf(false) }
    var resolutionMenuExpanded by remember { mutableStateOf(false) }
    var overflowMenuExpanded by remember { mutableStateOf(false) }
    val rawMessages = (messagesState as? CloudUiState.Success)?.data.orEmpty()
    val previewSummary by androidx.compose.runtime.produceState(
        initialValue = false to emptyList<GeneratedProjectFile>(),
        key1 = rawMessages
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val hasArtifact = PreviewArtifactExtractor.extractLatestFromMessages(rawMessages) != null
            val files = PreviewArtifactExtractor.extractProjectFiles(rawMessages)
            hasArtifact to files
        }
    }
    val hasLiveArtifact = previewSummary.first
    val projectFiles = previewSummary.second
    val hasPreviewContent = hasLiveArtifact || projectFiles.isNotEmpty()
    val previewAurora = rememberGeminiAuroraBrush(active = false, alpha = 0.72f)

    val activeModelId = if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
        workspaceConfig.imageModel.modelId
    } else {
        workspaceConfig.model.modelId
    }
    val activeQuotaSpec = remember(activeModelId) { SparkModelQuotaSpec.forModelId(activeModelId) }
    val remainingRpd = usageStats.remainingRpdEstimate(activeModelId)
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val rootBackgroundColor = if (isDarkTheme) Color.Black else MaterialTheme.colorScheme.background
    val chromeBaseColor = if (isDarkTheme) Color(0xFF0A0B0E) else MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBackgroundColor)
            .clipToBounds()
    ) {
        StudioAmbientBlurBackdrop(enabled = userPreferences.ambientBlurEnabled)
        StudioKineticShapesBackdrop(
            enabled = false,
            intensity = 0f
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                )
            },
            topBar = {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isTightTopBar = maxWidth < 580.dp
                    StudioFrostedChromeBackdrop(
                        enabled = userPreferences.ambientBlurEnabled,
                        baseColor = chromeBaseColor,
                        style = FrostedSurfaceStyle.CHROME_BAR,
                        modifier = Modifier.matchParentSize()
                    )
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            if (!isExpandedLayout) {
                                ExpressiveMorphIconButton(
                                    onClick = onOpenDrawer,
                                    selected = isSidebarOpen,
                                    visualSize = 38.dp,
                                    restingRadius = 19.dp,
                                    selectedRadius = 12.dp,
                                    modifier = Modifier
                                        .padding(start = 4.dp, end = 2.dp)
                                        .testTag("open_drawer_button")
                                ) { tint ->
                                    Icon(
                                        imageVector = Icons.Outlined.Menu,
                                        contentDescription = if (isSidebarOpen) "Свернуть меню истории" else "Открыть меню истории",
                                        tint = tint,
                                        modifier = Modifier.size(19.dp)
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
                                val modelPillShape = rememberMorphingCornerShape(
                                    selected = modelDropdownExpanded,
                                    unselectedRadius = 22.dp,
                                    selectedRadius = 12.dp
                                )
                                val chevronRot by animateFloatAsState(
                                    targetValue = if (modelDropdownExpanded) 180f else 0f,
                                    animationSpec = StudioMotion.snappySpring(),
                                    label = "modelChevronRot"
                                )
                                Surface(
                                    shape = modelPillShape,
                                    color = if (modelDropdownExpanded) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    contentColor = if (modelDropdownExpanded) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(modelPillShape)
                                        .clickable { modelDropdownExpanded = true }
                                        .testTag("model_selector_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                                            Icon(
                                                imageVector = Icons.Outlined.AutoFixHigh,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        } else {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_studio_symbol),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = activeLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = strings.selectModelDesc,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .graphicsLayer { rotationZ = chevronRot }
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
                                                            FontWeight.Bold
                                                        } else FontWeight.Medium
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
                                                        FontWeight.Bold
                                                    } else FontWeight.Medium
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
                    // Clean Preview trigger (compact icon on tight screens, concise pill when spacious)
                    if (isTightTopBar) {
                        ExpressiveMorphIconButton(
                            onClick = onOpenPreview,
                            selected = hasPreviewContent,
                            visualSize = 36.dp,
                            restingRadius = 18.dp,
                            selectedRadius = 12.dp,
                            border = if (hasPreviewContent) BorderStroke(1.dp, previewAurora) else null,
                            modifier = Modifier.testTag("open_preview_button")
                        ) { tint ->
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = strings.previewLabel,
                                    tint = if (hasPreviewContent) MaterialTheme.colorScheme.onPrimaryContainer else tint,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (hasPreviewContent) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 4.dp, y = (-4).dp)
                                    ) {
                                        GeminiPulseDot(color = GeminiEmerald, size = 6.dp)
                                    }
                                }
                            }
                        }
                    } else {
                        val previewShape = rememberMorphingCornerShape(
                            selected = hasPreviewContent,
                            unselectedRadius = 20.dp,
                            selectedRadius = 13.dp
                        )
                        Surface(
                            onClick = onOpenPreview,
                            shape = previewShape,
                            color = if (hasPreviewContent) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                brush = if (hasPreviewContent) {
                                    previewAurora
                                } else {
                                    androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outlineVariant)
                                }
                            ),
                            modifier = Modifier
                                .padding(end = 2.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("open_preview_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (hasPreviewContent) {
                                    GeminiPulseDot(color = GeminiEmerald, size = 5.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = if (projectFiles.size > 1) {
                                        strings.projectCountLabel(projectFiles.size)
                                    } else {
                                        strings.previewLabel
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (hasPreviewContent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (!isTightTopBar) {
                        ExpressiveMorphIconButton(
                            onClick = onToggleInChatSearch,
                            selected = inChatSearchOpen,
                            visualSize = 36.dp,
                            restingRadius = 18.dp,
                            selectedRadius = 11.dp,
                            modifier = Modifier.testTag("in_chat_search_button")
                        ) { tint ->
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = strings.searchInChat,
                                modifier = Modifier.size(18.dp),
                                tint = tint
                            )
                        }
                    }
                    if (!isExpandedLayout) {
                        ExpressiveMorphIconButton(
                            onClick = onOpenRunSettings,
                            visualSize = 36.dp,
                            restingRadius = 18.dp,
                            selectedRadius = 11.dp,
                            modifier = Modifier.testTag("run_settings_button")
                        ) { tint ->
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = strings.runSettings,
                                tint = tint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box {
                        ExpressiveMorphIconButton(
                            onClick = { overflowMenuExpanded = true },
                            selected = overflowMenuExpanded,
                            visualSize = 36.dp,
                            restingRadius = 18.dp,
                            selectedRadius = 11.dp,
                            modifier = Modifier.testTag("topbar_overflow_button")
                        ) { tint ->
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = strings.moreActions,
                                tint = tint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = overflowMenuExpanded,
                            onDismissRequest = { overflowMenuExpanded = false }
                        ) {
                            if (!isExpandedLayout) {
                                DropdownMenuItem(
                                    text = { Text(strings.newChat) },
                                    leadingIcon = { Icon(Icons.Outlined.AddComment, contentDescription = null) },
                                    modifier = Modifier.testTag("new_chat_button"),
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onNewChat()
                                    }
                                )
                            }
                            if (isTightTopBar) {
                                DropdownMenuItem(
                                    text = { Text(if (inChatSearchOpen) strings.hideSearchInChat else strings.searchInChat) },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    modifier = Modifier.testTag("in_chat_search_button"),
                                    onClick = {
                                        overflowMenuExpanded = false
                                        onToggleInChatSearch()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("${strings.profileQuotasTitle}: $remainingRpd/${activeQuotaSpec.rpdLimit}") },
                                leadingIcon = { Icon(Icons.Outlined.Bolt, contentDescription = null) },
                                modifier = Modifier.testTag("topbar_quota_chip"),
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenAccount()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.projectPreviewMenu) },
                                leadingIcon = { Icon(Icons.Outlined.Visibility, contentDescription = null) },
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenPreview()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.mediaGalleryMenu) },
                                leadingIcon = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) },
                                modifier = Modifier.testTag("open_gallery_button"),
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenGallery()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.fewShotMenu) },
                                leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenFewShotSheet()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.functionsMenu) },
                                leadingIcon = { Icon(Icons.Outlined.Functions, contentDescription = null) },
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenFunctionsSheet()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.codeExportMenu) },
                                leadingIcon = { Icon(Icons.Outlined.Code, contentDescription = null) },
                                modifier = Modifier.testTag("export_code_button"),
                                onClick = {
                                    overflowMenuExpanded = false
                                    onOpenCodeExport()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.shareMarkdownMenu) },
                                leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) },
                                modifier = Modifier.testTag("share_chat_markdown_button"),
                                onClick = {
                                    overflowMenuExpanded = false
                                    onShareChatMarkdown()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.copyMarkdownMenu) },
                                leadingIcon = { Icon(Icons.Outlined.Download, contentDescription = null) },
                                modifier = Modifier.testTag("export_markdown_button"),
                                onClick = {
                                    overflowMenuExpanded = false
                                    onExportChatMarkdown()
                                }
                            )
                        }
                    }
                    if (!isExpandedLayout) {
                        IconButton(
                            onClick = onOpenAccount,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("account_button")
                        ) {
                            val photo = currentUser?.photoUrl
                            if (photo != null) {
                                AsyncImage(
                                    model = photo,
                                    contentDescription = strings.accountProfileDesc,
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
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode & Quick Tools Switcher Bar with lightweight frosted glass backdrop
            Box(modifier = Modifier.fillMaxWidth()) {
                StudioFrostedChromeBackdrop(
                    enabled = userPreferences.ambientBlurEnabled,
                    baseColor = chromeBaseColor,
                    style = FrostedSurfaceStyle.CHROME_BAR,
                    modifier = Modifier.matchParentSize()
                )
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
                        val isModeSelected = workspaceConfig.runMode == mode
                        val modeIcon = when (mode) {
                            StudioRunMode.CHAT -> null
                            StudioRunMode.APP_BUILDER -> Icons.Outlined.Apps
                            StudioRunMode.COMPARE -> Icons.AutoMirrored.Outlined.CompareArrows
                            StudioRunMode.STRUCTURED_JSON -> Icons.Outlined.DataObject
                            StudioRunMode.IMAGE_GEN -> Icons.Outlined.AutoFixHigh
                        }
                        PixelPlayStadiumFilterPill(
                            selected = isModeSelected,
                            label = strings.runModeLabel(mode),
                            icon = modeIcon,
                            painterRes = if (mode == StudioRunMode.CHAT) R.drawable.ic_studio_symbol else null,
                            onClick = { onSelectRunMode(mode) },
                            modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                        )
                    }

                    if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                        Box {
                            PixelPlayStadiumFilterPill(
                                selected = true,
                                label = "${workspaceConfig.appPlatform.label} ▾",
                                icon = Icons.Outlined.Code,
                                onClick = { appPlatformMenuExpanded = true },
                                modifier = Modifier.testTag("app_platform_menu_chip")
                            )
                            DropdownMenu(
                                expanded = appPlatformMenuExpanded,
                                onDismissRequest = { appPlatformMenuExpanded = false }
                            ) {
                                StudioAppPlatform.entries.forEach { platform ->
                                    DropdownMenuItem(
                                        text = { Text(platform.label) },
                                        trailingIcon = {
                                            if (workspaceConfig.appPlatform == platform) {
                                                Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            }
                                        },
                                        modifier = Modifier.testTag("app_platform_chip_${platform.name.lowercase()}"),
                                        onClick = {
                                            appPlatformMenuExpanded = false
                                            onSelectAppPlatform(platform)
                                        }
                                    )
                                }
                            }
                        }
                        PixelPlayStadiumFilterPill(
                            selected = false,
                            label = strings.appTemplateLabel,
                            icon = Icons.Outlined.AutoAwesome,
                            onClick = { onApplyAppTemplate(workspaceConfig.appPlatform) },
                            modifier = Modifier.testTag("apply_app_template_chip")
                        )
                    }

                    if (workspaceConfig.runMode == StudioRunMode.CHAT ||
                        workspaceConfig.runMode == StudioRunMode.COMPARE ||
                        workspaceConfig.runMode == StudioRunMode.APP_BUILDER
                    ) {
                        val activeFewShot = userPreferences.fewShotExamples.count { it.enabled }
                        val activeToolsCount = listOf(
                            workspaceConfig.enableGoogleSearch,
                            workspaceConfig.enableUrlContext,
                            workspaceConfig.enableCodeExecution,
                            workspaceConfig.runMode == StudioRunMode.CHAT && workspaceConfig.enableFunctionCalling,
                            workspaceConfig.runMode == StudioRunMode.CHAT && activeFewShot > 0
                        ).count { it }
                        Box {
                            PixelPlayStadiumFilterPill(
                                selected = activeToolsCount > 0,
                                label = if (activeToolsCount > 0) "Инструменты · $activeToolsCount" else "Инструменты",
                                icon = Icons.Outlined.Tune,
                                onClick = { toolsMenuExpanded = true },
                                modifier = Modifier.testTag("tools_menu_chip")
                            )
                            DropdownMenu(
                                expanded = toolsMenuExpanded,
                                onDismissRequest = { toolsMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.toolSearchLabel) },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (workspaceConfig.enableGoogleSearch) {
                                            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    modifier = Modifier.testTag("tool_search_chip"),
                                    onClick = {
                                        onToggleGoogleSearch(!workspaceConfig.enableGoogleSearch)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.toolUrlLabel) },
                                    leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null) },
                                    trailingIcon = {
                                        if (workspaceConfig.enableUrlContext) {
                                            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    modifier = Modifier.testTag("tool_url_chip"),
                                    onClick = {
                                        onToggleUrlContext(!workspaceConfig.enableUrlContext)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.toolPythonLabel) },
                                    leadingIcon = { Icon(Icons.Outlined.Terminal, contentDescription = null) },
                                    trailingIcon = {
                                        if (workspaceConfig.enableCodeExecution) {
                                            Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    },
                                    modifier = Modifier.testTag("tool_code_chip"),
                                    onClick = {
                                        onToggleCodeExecution(!workspaceConfig.enableCodeExecution)
                                    }
                                )
                                if (workspaceConfig.runMode == StudioRunMode.CHAT) {
                                    DropdownMenuItem(
                                        text = { Text(strings.toolFunctionsLabel) },
                                        leadingIcon = { Icon(Icons.Outlined.Functions, contentDescription = null) },
                                        trailingIcon = {
                                            if (workspaceConfig.enableFunctionCalling) {
                                                Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            }
                                        },
                                        modifier = Modifier.testTag("tool_functions_chip"),
                                        onClick = {
                                            onToggleFunctionCalling(!workspaceConfig.enableFunctionCalling)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (activeFewShot > 0) "Few-Shot ($activeFewShot)" else "Few-Shot")
                                        },
                                        leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                                        modifier = Modifier.testTag("open_few_shot_chip"),
                                        onClick = {
                                            toolsMenuExpanded = false
                                            onOpenFewShotSheet()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (workspaceConfig.runMode == StudioRunMode.COMPARE) {
                        Box {
                            PixelPlayStadiumFilterPill(
                                selected = true,
                                label = "vs ${workspaceConfig.compareModel.shortBadge}",
                                icon = Icons.AutoMirrored.Outlined.CompareArrows,
                                onClick = { compareModelMenuExpanded = true }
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
                        PixelPlayStadiumFilterPill(
                            selected = workspaceConfig.schemaFields.isNotEmpty(),
                            label = strings.schemaChipLabel(workspaceConfig.schemaFields.size),
                            icon = Icons.Outlined.Tune,
                            onClick = onOpenSchemaBuilder,
                            modifier = Modifier.testTag("open_schema_builder_chip")
                        )
                    }

                    if (workspaceConfig.runMode == StudioRunMode.IMAGE_GEN) {
                        Box {
                            PixelPlayStadiumFilterPill(
                                selected = true,
                                label = workspaceConfig.imageModel.shortLabel,
                                icon = Icons.Outlined.AutoFixHigh,
                                onClick = { imageModelMenuExpanded = true }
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
                            PixelPlayStadiumFilterPill(
                                selected = false,
                                label = workspaceConfig.aspectRatio.label,
                                icon = Icons.Outlined.AspectRatio,
                                onClick = { aspectMenuExpanded = true },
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
                            PixelPlayStadiumFilterPill(
                                selected = false,
                                label = workspaceConfig.imageResolution.label,
                                icon = Icons.Outlined.HighQuality,
                                onClick = { resolutionMenuExpanded = true }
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
                                text = strings.systemBannerPrefix,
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
                                    placeholder = { Text(strings.searchInChatPlaceholder) },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    },
                                    trailingIcon = {
                                        if (inChatSearchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { onInChatSearchChange("") },
                                                modifier = Modifier.testTag("clear_in_chat_search_button")
                                            ) {
                                                Icon(Icons.Outlined.Close, contentDescription = strings.clearSearchDesc)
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
                                        contentDescription = strings.hideSearchInChat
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
                    .fillMaxWidth()
                    .clipToBounds(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (messagesState) {
                    is CloudUiState.Loading -> {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 860.dp)
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudioSkeletonPulseRow(height = 52.dp)
                            StudioSkeletonPulseRow(height = 110.dp)
                            StudioSkeletonPulseRow(height = 76.dp)
                        }
                    }
                    is CloudUiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ExpressiveFrostedSectionCard(
                                blurEnabled = userPreferences.ambientBlurEnabled,
                                style = FrostedSurfaceStyle.GLASS_CARD,
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                                modifier = Modifier.widthIn(max = 520.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = strings.cloudErrorTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = messagesState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ExpressiveMorphButton(
                                    onClick = onRetryCloudSync
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.cloudRetryCta)
                                }
                            }
                        }
                    }
                    is CloudUiState.Success -> {
                        WorkspaceMessageFeedHost(
                            viewModel = viewModel,
                            rawMessages = rawMessages,
                            filteredMessages = filteredMessages,
                            inChatSearchOpen = inChatSearchOpen,
                            trimmedInChatQuery = trimmedInChatQuery,
                            workspaceConfig = workspaceConfig,
                            userPreferences = userPreferences,
                            usageStats = usageStats,
                            isExpandedLayout = isExpandedLayout,
                            onStarterCardClick = onStarterCardClick,
                            onSelectAppPlatform = onSelectAppPlatform,
                            onApplyAppTemplate = onApplyAppTemplate,
                            onOpenRunSettings = onOpenRunSettings,
                            onOpenPreview = onOpenPreview,
                            onOpenAccount = onOpenAccount,
                            onToggleSpeakMessage = onToggleSpeakMessage,
                            onOpenImage = onOpenImage,
                            onRegenerate = onRegenerate,
                            onEditUserMessage = onEditUserMessage,
                            onDeleteMessage = onDeleteMessage,
                            onForkFromMessage = onForkFromMessage,
                            onBookmarkMessage = onBookmarkMessage,
                            onInspectMessage = onInspectMessage,
                            onOpenMessageActions = onOpenMessageActions,
                            onQuickFollowUp = onQuickFollowUp,
                            onChooseCompareCandidate = onChooseCompareCandidate,
                            onDismissCompare = onDismissCompare,
                            onRetryError = onRetryError,
                            onDismissGenError = onDismissGenError
                        )
                    }
                }
            }

            StudioComposerBarHost(
                viewModel = viewModel,
                workspaceConfig = workspaceConfig,
                userPreferences = userPreferences,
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
                onCycleDictationLanguage = onCycleDictationLanguage,
                onRemoveAttachment = onRemoveAttachment,
                onOpenPendingImage = onOpenImage
            )
        }
    }
    }
}

@Composable
private fun WorkspaceMessageFeedHost(
    viewModel: StudioViewModel,
    rawMessages: List<ChatMessage>,
    filteredMessages: List<ChatMessage>,
    inChatSearchOpen: Boolean,
    trimmedInChatQuery: String,
    workspaceConfig: StudioWorkspaceConfig,
    userPreferences: StudioUserPreferences,
    usageStats: StudioUsageStats,
    isExpandedLayout: Boolean,
    onStarterCardClick: (StarterPromptCard) -> Unit,
    onSelectAppPlatform: (StudioAppPlatform) -> Unit,
    onApplyAppTemplate: (StudioAppPlatform) -> Unit,
    onOpenRunSettings: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenAccount: () -> Unit,
    onToggleSpeakMessage: (messageId: String, text: String) -> Unit,
    onOpenImage: (FullscreenImagePayload) -> Unit,
    onRegenerate: () -> Unit,
    onEditUserMessage: (ChatMessage) -> Unit,
    onDeleteMessage: (ChatMessage) -> Unit,
    onForkFromMessage: (ChatMessage) -> Unit,
    onBookmarkMessage: (ChatMessage) -> Unit,
    onInspectMessage: (ChatMessage, MessageTelemetry?) -> Unit,
    onOpenMessageActions: (ChatMessage, MessageTelemetry?) -> Unit,
    onQuickFollowUp: (QuickFollowUpAction) -> Unit,
    onChooseCompareCandidate: (CompareCandidateState) -> Unit,
    onDismissCompare: () -> Unit,
    onRetryError: () -> Unit,
    onDismissGenError: () -> Unit
) {
    val strings = LocalStudioStrings.current
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val compareState by viewModel.compareState.collectAsStateWithLifecycle()
    val speakingMessageId by viewModel.speakingMessageId.collectAsStateWithLifecycle()
    val messageTelemetry by viewModel.messageTelemetry.collectAsStateWithLifecycle()

    val isBusy = generationState is GenerationUiState.Thinking ||
        generationState is GenerationUiState.Streaming
    val feedViewState = when {
        rawMessages.isEmpty() && !isBusy && compareState == null && generationState !is GenerationUiState.Error -> 0
        inChatSearchOpen && trimmedInChatQuery.isNotEmpty() && filteredMessages.isEmpty() -> 1
        else -> 2
    }
    AnimatedContent(
        targetState = feedViewState,
        transitionSpec = { StudioMotion.screenTransition },
        label = "workspaceEmptyVsFeedTransition"
    ) { viewMode ->
        when (viewMode) {
            0 -> EmptyStudioWorkspace(
                modelOption = workspaceConfig.model,
                runMode = workspaceConfig.runMode,
                appPlatform = workspaceConfig.appPlatform,
                usageStats = usageStats,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onStarterCardClick = onStarterCardClick,
                onSelectAppPlatform = onSelectAppPlatform,
                onApplyAppTemplate = onApplyAppTemplate,
                onOpenSettings = onOpenRunSettings,
                onOpenPreview = onOpenPreview,
                onOpenQuotaProfile = onOpenAccount
            )
            1 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${strings.searchMatches(0)} ($trimmedInChatQuery)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> MessageFeed(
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
                onBookmarkMessage = onBookmarkMessage,
                onInspectMessage = onInspectMessage,
                onOpenMessageActions = onOpenMessageActions,
                onQuickFollowUp = onQuickFollowUp,
                onChooseCompareCandidate = onChooseCompareCandidate,
                onDismissCompare = onDismissCompare,
                onRetryError = onRetryError,
                onDismissError = onDismissGenError
            )
        }
    }
}

@Composable
private fun StudioComposerBarHost(
    viewModel: StudioViewModel,
    workspaceConfig: StudioWorkspaceConfig,
    userPreferences: StudioUserPreferences,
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
    onCycleDictationLanguage: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onOpenPendingImage: (FullscreenImagePayload) -> Unit
) {
    val promptInput by viewModel.promptInput.collectAsStateWithLifecycle()
    val pendingAttachments by viewModel.pendingAttachments.collectAsStateWithLifecycle()
    val isDictatingSpeech by viewModel.isDictatingSpeech.collectAsStateWithLifecycle()
    val promptTokenCount by viewModel.promptTokenCount.collectAsStateWithLifecycle()
    val isCountingTokens by viewModel.isCountingTokens.collectAsStateWithLifecycle()
    val isEnhancingPrompt by viewModel.isEnhancingPrompt.collectAsStateWithLifecycle()
    val canUndoPromptEnhance by viewModel.canUndoPromptEnhance.collectAsStateWithLifecycle()
    val isGenerating by remember(viewModel) {
        viewModel.generationState
            .map { it is GenerationUiState.Thinking || it is GenerationUiState.Streaming }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    StudioComposerBar(
        runMode = workspaceConfig.runMode,
        appPlatform = workspaceConfig.appPlatform,
        systemInstruction = workspaceConfig.systemInstruction,
        imageStylePreset = workspaceConfig.imageStylePreset,
        promptVariables = workspaceConfig.promptVariables,
        promptInput = promptInput,
        pendingAttachments = pendingAttachments,
        generationState = if (isGenerating) GenerationUiState.Thinking(workspaceConfig.model.modelId) else GenerationUiState.Idle,
        isDictatingSpeech = isDictatingSpeech,
        dictationLanguage = userPreferences.dictationLanguage,
        ambientBlurEnabled = userPreferences.ambientBlurEnabled,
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
        onSend = onSend,
        onStop = onStop,
        onTakePhoto = onTakePhoto,
        onPickPhoto = onPickPhoto,
        onPickDocument = onPickDocument,
        onPickAudio = onPickAudio,
        onToggleDictation = onToggleDictation,
        onCycleDictationLanguage = onCycleDictationLanguage,
        onRemoveAttachment = onRemoveAttachment,
        onOpenPendingImage = onOpenPendingImage
    )
}

@Composable
private fun StudioComposerBar(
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
    var attachMenuExpanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val detectedVariables = remember(promptInput, systemInstruction) {
        PromptVariableUtils.extractVariables(promptInput, systemInstruction)
    }

    val composerAurora = rememberGeminiAuroraBrush(active = false, alpha = if (isGenerating) 0.72f else 0.16f)
    val composerShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    Box(modifier = Modifier.fillMaxWidth().clip(composerShape)) {
        StudioFrostedChromeBackdrop(
            enabled = ambientBlurEnabled,
            baseColor = MaterialTheme.colorScheme.surfaceContainerLow,
            style = FrostedSurfaceStyle.SHEET_SURFACE,
            shape = composerShape,
            modifier = Modifier.matchParentSize()
        )
        Surface(
            shape = composerShape,
            color = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = if (isGenerating) {
                BorderStroke(1.dp, composerAurora)
            } else {
                BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 920.dp)
                        .fillMaxWidth(),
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
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AnimatedVoiceEqualizerBars(
                                    color = MaterialTheme.colorScheme.primary,
                                    barCount = 4,
                                    maxHeight = 16.dp
                                )
                                Text(
                                    text = "Слушаю речь (${dictationLanguage.shortBadge})…",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = ExpressiveShapes.Pill,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .expressivePress(pressedScale = 0.92f)
                                        .clip(ExpressiveShapes.Pill)
                                        .clickable(onClick = onCycleDictationLanguage)
                                        .testTag("dictation_lang_button")
                                ) {
                                    Text(
                                        text = dictationLanguage.shortBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                TextButton(onClick = onToggleDictation) {
                                    Text("Стоп")
                                }
                            }
                        }
                    }
                }

                // Unified composer pill row (+, Mic, borderless input, Send)
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            width = if (isDictatingSpeech) 1.dp else 0.5.dp,
                            color = if (isDictatingSpeech) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Box {
                                val plusRotation by animateFloatAsState(
                                    targetValue = if (attachMenuExpanded) 45f else 0f,
                                    animationSpec = StudioMotion.snappySpring(),
                                    label = "plusAttachRotation"
                                )
                                ExpressiveMorphIconButton(
                                    onClick = { attachMenuExpanded = true },
                                    selected = attachMenuExpanded,
                                    enabled = !isGenerating,
                                    visualSize = 36.dp,
                                    restingRadius = 18.dp,
                                    selectedRadius = 12.dp,
                                    modifier = Modifier.testTag("attach_media_button")
                                ) { tint ->
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Прикрепить камеру, фото, документ или аудио",
                                        tint = tint,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = plusRotation }
                                    )
                                }

                                DropdownMenu(
                                    expanded = attachMenuExpanded,
                                    onDismissRequest = { attachMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(strings.attachCamera) },
                                        leadingIcon = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) },
                                        onClick = {
                                            attachMenuExpanded = false
                                            onTakePhoto()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.attachPhoto) },
                                        leadingIcon = { Icon(Icons.Outlined.Image, contentDescription = null) },
                                        onClick = {
                                            attachMenuExpanded = false
                                            onPickPhoto()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.attachFile) },
                                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                                        onClick = {
                                            attachMenuExpanded = false
                                            onPickDocument()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.attachAudio) },
                                        leadingIcon = { Icon(Icons.Outlined.AudioFile, contentDescription = null) },
                                        onClick = {
                                            attachMenuExpanded = false
                                            onPickAudio()
                                        }
                                    )
                                }
                            }

                            val placeholderText = when (runMode) {
                                StudioRunMode.CHAT -> strings.promptHintChat
                                StudioRunMode.APP_BUILDER -> strings.promptHintAppBuilder(appPlatform.label)
                                StudioRunMode.COMPARE -> strings.promptHintCompare
                                StudioRunMode.STRUCTURED_JSON -> strings.promptHintJson
                                StudioRunMode.IMAGE_GEN -> strings.promptHintImage
                            }

                            OutlinedTextField(
                                value = promptInput,
                                onValueChange = onPromptChange,
                                placeholder = {
                                    Text(
                                        text = placeholderText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                maxLines = 5,
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    disabledBorderColor = Color.Transparent
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                                keyboardActions = KeyboardActions(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prompt_input")
                            )

                            ExpressiveMorphIconButton(
                                onClick = onToggleDictation,
                                selected = isDictatingSpeech,
                                enabled = !isGenerating,
                                visualSize = 36.dp,
                                restingRadius = 18.dp,
                                selectedRadius = 12.dp,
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
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    val canSend = promptInput.isNotBlank() || pendingAttachments.isNotEmpty()
                    val sendCornerRadius by animateDpAsState(
                        targetValue = when {
                            isGenerating -> 14.dp
                            canSend -> 24.dp
                            else -> 16.dp
                        },
                        animationSpec = StudioMotion.snappySpring(),
                        label = "sendCornerMorph"
                    )
                    val sendBg by animateColorAsState(
                        targetValue = when {
                            isGenerating -> MaterialTheme.colorScheme.errorContainer
                            canSend -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        label = "sendBgAnim"
                    )
                    Surface(
                        shape = RoundedCornerShape(sendCornerRadius),
                        color = sendBg,
                        modifier = Modifier.size(48.dp)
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (promptInput.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable(enabled = !isEnhancingPrompt && !isGenerating) {
                                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onEnhancePrompt()
                                    }
                                    .testTag("enhance_prompt_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (isEnhancingPrompt) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 1.5.dp
                                        )
                                        Text(
                                            text = strings.improvePrompt,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = strings.improvePrompt,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        if (canUndoPromptEnhance) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onUndoEnhancePrompt() }
                                    .testTag("undo_enhance_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = strings.undoImprovePrompt,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        if (promptInput.isNotBlank()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable { onPromptChange("") }
                                    .testTag("clear_prompt_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.clearPrompt,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        if (runMode != StudioRunMode.IMAGE_GEN && (promptInput.isNotBlank() || pendingAttachments.isNotEmpty() || promptTokenCount != null)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .expressivePress(enabled = !isCountingTokens && !isGenerating, pressedScale = 0.92f)
                                    .clip(CircleShape)
                                    .clickable(enabled = !isCountingTokens && !isGenerating) { onCountTokens() }
                                    .testTag("count_tokens_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isCountingTokens) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(12.dp),
                                            strokeWidth = 1.5.dp
                                        )
                                        Text(
                                            text = strings.tokensCountBtn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    } else {
                                        Text(
                                            text = if (promptTokenCount != null) {
                                                strings.tokensCountValue(promptTokenCount)
                                            } else {
                                                strings.tokensCountBtn
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            softWrap = false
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
}

@Composable
private fun PixelPlayStadiumFilterPill(
    selected: Boolean,
    label: String,
    icon: ImageVector? = null,
    painterRes: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExpressiveMorphPill(
        selected = selected,
        onClick = onClick,
        unselectedRadius = 13.dp,
        selectedRadius = 24.dp,
        pressedRadius = 9.dp,
        borderColor = Color.Transparent,
        selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        modifier = modifier
    ) { contentColor ->
        if (painterRes != null) {
            Icon(
                painter = painterResource(id = painterRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
            ),
            color = contentColor,
            maxLines = 1
        )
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
            LocalMediaCache.decodeSampledBitmapFromBytes(attachment.bytes, maxDimension = 256)
        }
    }

    Box(modifier = Modifier.size(84.dp)) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 12.dp, end = 12.dp)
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
                color = Color.Black.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier
                    .padding(2.dp)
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

@Composable
private fun StudioTabletNavigationRail(
    isSidebarOpen: Boolean,
    isInspectorOpen: Boolean,
    userPhotoUrl: String?,
    userLabel: String,
    onToggleSidebar: () -> Unit,
    onNewChat: () -> Unit,
    onOpenPreview: () -> Unit,
    onToggleInspector: () -> Unit,
    onOpenAccount: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(68.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveMorphIconButton(
                onClick = onToggleSidebar,
                selected = isSidebarOpen,
                visualSize = 44.dp,
                restingRadius = 22.dp,
                selectedRadius = 14.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.testTag("tablet_rail_sidebar_toggle")
            ) { tint ->
                Icon(
                    imageVector = if (isSidebarOpen) {
                        Icons.AutoMirrored.Outlined.MenuOpen
                    } else {
                        Icons.Outlined.Menu
                    },
                    contentDescription = "История диалогов",
                    tint = tint,
                    modifier = Modifier.size(21.dp)
                )
            }

            ExpressiveMorphIconButton(
                onClick = onNewChat,
                visualSize = 44.dp,
                restingRadius = 16.dp,
                selectedRadius = 12.dp,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("tablet_rail_new_chat")
            ) { tint ->
                Icon(
                    imageVector = Icons.Outlined.AddComment,
                    contentDescription = "Новый чат",
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            HorizontalDivider(
                modifier = Modifier
                    .width(28.dp)
                    .padding(vertical = 2.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            )

            ExpressiveMorphIconButton(
                onClick = onOpenPreview,
                visualSize = 42.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.testTag("tablet_rail_preview")
            ) { tint ->
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "Live Preview",
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            ExpressiveMorphIconButton(
                onClick = onToggleInspector,
                selected = isInspectorOpen,
                visualSize = 42.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("tablet_rail_inspector_toggle")
            ) { tint ->
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Настройки запуска",
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            ExpressiveMorphIconButton(
                onClick = onOpenAccount,
                visualSize = 42.dp,
                restingRadius = 21.dp,
                selectedRadius = 14.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.testTag("tablet_rail_account")
            ) { tint ->
                if (!userPhotoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = userPhotoUrl,
                        contentDescription = userLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = userLabel,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

