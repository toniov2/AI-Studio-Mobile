package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuOpen
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BUILTIN_QUICK_PRESETS
import com.example.model.BookmarkedReply
import com.example.model.ChatSession
import com.example.model.PromptPreset
import com.example.model.StudioModelOption
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphIconButton
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.PixelPlaySegmentedPillSwitch
import com.example.ui.theme.StudioFrostedChromeBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.StudioSkeletonPulseRow
import com.example.ui.theme.expressivePress
import com.example.ui.theme.floatingDrift
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberMorphingCornerShape
import com.example.ui.theme.rememberNeighborBounceState

@Composable
fun StudioSidebar(
    sessionsState: CloudUiState<List<ChatSession>>,
    presetsState: CloudUiState<List<PromptPreset>>,
    bookmarkedReplies: List<BookmarkedReply> = emptyList(),
    activeSessionId: String?,
    pinnedSessionIds: Set<String> = emptySet(),
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onNewChat: () -> Unit,
    onCloseSidebar: (() -> Unit)? = null,
    onSelectSession: (ChatSession) -> Unit,
    onOpenSessionActions: (ChatSession) -> Unit = {},
    onSelectPreset: (PromptPreset) -> Unit,
    onDeletePreset: (PromptPreset) -> Unit,
    onInsertBookmarkToPrompt: (BookmarkedReply) -> Unit = {},
    onDeleteBookmark: (String) -> Unit = {},
    onRetryCloudSync: () -> Unit = {},
    onOpenBetaProfile: () -> Unit = {},
    blurEnabled: Boolean = true,
    isVisible: Boolean = true,
    onNotify: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalStudioStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showPinnedOnly by remember { mutableStateOf(false) }
    var searchVisible by remember { mutableStateOf(searchQuery.isNotBlank()) }
    val clipboard = LocalClipboardManager.current
    val headerBounce = rememberNeighborBounceState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // PixelPlay editorial sidebar header with Beta chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = ExpressiveShapes.Squircle,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(36.dp)
                        .floatingDrift(
                            amplitudeDp = 2f,
                            durationMs = 3600,
                            rotationAmplitudeDeg = 2f,
                            enabled = isVisible
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_studio_mark),
                        contentDescription = strings.authAppTitle,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = strings.authAppTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ExpressiveMorphIconButton(
                    onClick = { searchVisible = !searchVisible },
                    selected = searchVisible,
                    visualSize = 36.dp,
                    restingRadius = 18.dp,
                    selectedRadius = 11.dp,
                    modifier = Modifier.neighborBounce(headerBounce, 0)
                ) { tint ->
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = strings.searchInChat,
                        tint = tint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (onCloseSidebar != null) {
                    ExpressiveMorphIconButton(
                        onClick = onCloseSidebar,
                        visualSize = 36.dp,
                        restingRadius = 18.dp,
                        selectedRadius = 11.dp,
                        modifier = Modifier
                            .neighborBounce(headerBounce, 1)
                            .testTag("close_sidebar_button")
                    ) { tint ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuOpen,
                            contentDescription = strings.close,
                            tint = tint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // PixelPlay sliding pill segmented switcher
        PixelPlaySegmentedPillSwitch(
            options = listOf(
                strings.chatsTab,
                strings.presetsTab,
                strings.bookmarksTab
            ),
            selectedIndex = selectedTab,
            onSelectIndex = { selectedTab = it },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            height = 48.dp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        // New Chat stadium pill + pinned filter toggle
        val allSessions = (sessionsState as? CloudUiState.Success)?.data.orEmpty()
        val pinnedCount = remember(allSessions, pinnedSessionIds) {
            allSessions.count { it.id in pinnedSessionIds }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onNewChat,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .weight(1f)
                    .expressivePress()
                    .testTag("new_chat_sidebar_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.newChat,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (selectedTab == 0 && (pinnedCount > 0 || showPinnedOnly)) {
                ExpressiveMorphIconButton(
                    onClick = { showPinnedOnly = !showPinnedOnly },
                    selected = showPinnedOnly,
                    visualSize = 40.dp,
                    restingRadius = 20.dp,
                    selectedRadius = 13.dp
                ) { tint ->
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = strings.pinnedSection,
                        tint = tint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        if (selectedTab == 0 && searchVisible) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("sidebar_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.clearSearchDesc,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                    .testTag("sidebar_search_input")
            )
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
            },
            label = "sidebarTabContent",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { tab ->
            when (tab) {
                0 -> {
                    when (sessionsState) {
                        is CloudUiState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.loadingCloud,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                repeat(4) {
                                    StudioSkeletonPulseRow(
                                        height = 54.dp,
                                        shape = CircleShape
                                    )
                                }
                            }
                        }
                        is CloudUiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                ExpressiveFrostedSectionCard(
                                    blurEnabled = blurEnabled,
                                    style = FrostedSurfaceStyle.GLASS_CARD,
                                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CloudOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Text(
                                            text = strings.cloudErrorTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Text(
                                        text = sessionsState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ExpressiveMorphButton(
                                        onClick = onRetryCloudSync,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sidebar_retry_sync_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.cloudRetryCta)
                                    }
                                }
                            }
                        }
                        is CloudUiState.Success -> {
                            val filtered = remember(sessionsState.data, searchQuery, pinnedSessionIds, showPinnedOnly) {
                                val q = searchQuery.trim()
                                val hasPins = pinnedSessionIds.isNotEmpty()
                                val base = if (q.isEmpty() && !showPinnedOnly) {
                                    sessionsState.data
                                } else {
                                    sessionsState.data.filter { session ->
                                        (!showPinnedOnly || session.id in pinnedSessionIds) &&
                                            (q.isEmpty() || session.title.contains(q, ignoreCase = true))
                                    }
                                }
                                if (hasPins) {
                                    base.sortedByDescending { it.id in pinnedSessionIds }
                                } else {
                                    base
                                }
                            }
                            if (filtered.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = strings.emptyChatsTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = strings.emptyChatsBody,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    item(key = "sessions_summary", contentType = "summary") {
                                        Text(
                                            text = strings.syncedChatsCount(filtered.size),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    items(
                                        items = filtered,
                                        key = { it.id },
                                        contentType = { "session_row" }
                                    ) { session ->
                                        SessionRowItem(
                                            session = session,
                                            selected = session.id == activeSessionId,
                                            isPinned = session.id in pinnedSessionIds,
                                            onClick = { onSelectSession(session) },
                                            onOpenActions = { onOpenSessionActions(session) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val userPresets = (presetsState as? CloudUiState.Success)?.data.orEmpty()
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "header_builtin", contentType = "header") {
                            Text(
                                text = strings.builtinPresetsCount(BUILTIN_QUICK_PRESETS.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        items(
                            items = BUILTIN_QUICK_PRESETS,
                            key = { it.id },
                            contentType = { "preset_card" }
                        ) { preset ->
                            PresetCardItem(
                                preset = preset,
                                isBuiltIn = true,
                                blurEnabled = blurEnabled,
                                animateBadge = isVisible,
                                onClick = { onSelectPreset(preset) },
                                onDelete = {}
                            )
                        }

                        item(key = "header_cloud", contentType = "header") {
                            Text(
                                text = strings.savedPresetsCount(userPresets.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 4.dp)
                            )
                        }

                        when (presetsState) {
                            is CloudUiState.Loading -> {
                                items(2) {
                                    StudioSkeletonPulseRow(
                                        height = 68.dp,
                                        shape = ExpressiveShapes.SettingsCard
                                    )
                                }
                            }
                            is CloudUiState.Error -> {
                                item(key = "presets_error") {
                                    ExpressiveFrostedSectionCard(
                                        blurEnabled = blurEnabled,
                                        style = FrostedSurfaceStyle.GLASS_CARD,
                                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                    ) {
                                        Text(
                                            text = presetsState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        ExpressiveMorphButton(
                                            onClick = onRetryCloudSync,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(strings.cloudRetryCta)
                                        }
                                    }
                                }
                            }
                            is CloudUiState.Success -> {
                                if (userPresets.isEmpty()) {
                                    item(key = "presets_empty") {
                                        Text(
                                            text = strings.settingsSystemPlaceholder,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    items(
                                        items = userPresets,
                                        key = { it.id },
                                        contentType = { "preset_card" }
                                    ) { preset ->
                                        PresetCardItem(
                                            preset = preset,
                                            isBuiltIn = false,
                                            blurEnabled = blurEnabled,
                                            animateBadge = isVisible,
                                            onClick = { onSelectPreset(preset) },
                                            onDelete = { onDeletePreset(preset) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (bookmarkedReplies.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.emptyBookmarksTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = strings.emptyBookmarksBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item(key = "bookmarks_count", contentType = "summary") {
                                Text(
                                    text = strings.savedBookmarksCount(bookmarkedReplies.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(
                                items = bookmarkedReplies,
                                key = { it.id },
                                contentType = { "bookmark_card" }
                            ) { item ->
                                Surface(
                                    onClick = { onInsertBookmarkToPrompt(item) },
                                    color = Color.Transparent,
                                    shape = ExpressiveShapes.SettingsCard,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .expressivePress()
                                        .clip(ExpressiveShapes.SettingsCard)
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        StudioFrostedChromeBackdrop(
                                            enabled = blurEnabled,
                                            baseColor = MaterialTheme.colorScheme.surfaceContainer,
                                            style = FrostedSurfaceStyle.GLASS_CARD,
                                            shape = ExpressiveShapes.SettingsCard,
                                            modifier = Modifier.matchParentSize()
                                        )
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row {
                                                    IconButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(item.fullText))
                                                            onNotify(strings.copied)
                                                        },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.ContentCopy,
                                                            contentDescription = strings.copy,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onDeleteBookmark(item.id) },
                                                        modifier = Modifier.minimumInteractiveComponentSize()
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.DeleteOutline,
                                                            contentDescription = strings.delete,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = item.fullText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = StudioModelOption.shortLabelForAny(item.modelId),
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

        // Interactive Frosted Beta & Google Sync Status Footer -> Opens Profile/Beta/Language
        Surface(
            onClick = onOpenBetaProfile,
            color = Color.Transparent,
            shape = ExpressiveShapes.Squircle,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .expressivePress()
                .clip(ExpressiveShapes.Squircle)
                .testTag("sidebar_beta_footer")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                StudioFrostedChromeBackdrop(
                    enabled = blurEnabled,
                    baseColor = MaterialTheme.colorScheme.surfaceContainer,
                    style = FrostedSurfaceStyle.GLASS_CARD,
                    shape = ExpressiveShapes.Squircle,
                    modifier = Modifier.matchParentSize()
                )
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = ExpressiveShapes.Squircle,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        size = 28.dp,
                        animateRotation = false
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.sidebarBetaFooter,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.accountProfileDesc,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ExpressiveBetaBadge(label = strings.betaNoticeChip, animate = isVisible)
                }
            }
        }
    }
}

@Composable
private fun SessionRowItem(
    session: ChatSession,
    selected: Boolean,
    isPinned: Boolean,
    onClick: () -> Unit,
    onOpenActions: () -> Unit
) {
    val rowShape = rememberMorphingCornerShape(
        selected = selected,
        unselectedRadius = 16.dp,
        selectedRadius = 28.dp
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
        },
        animationSpec = StudioMotion.snappySpring(),
        label = "sessionRowBg"
    )
    val titleColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val subColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = rowShape,
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress(pressedScale = 0.96f)
            .clip(rowShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveLivingShapeBadge(
                shape = ExpressiveShapes.Squircle,
                containerColor = if (selected) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                size = 32.dp,
                animateRotation = false
            ) {
                if (isPinned) {
                    Icon(
                        imageVector = Icons.Outlined.PushPin,
                        contentDescription = null,
                        tint = if (selected) titleColor else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_studio_symbol),
                        contentDescription = null,
                        tint = if (selected) titleColor else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = StudioModelOption.shortLabelForAny(session.modelName),
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ExpressiveMorphIconButton(
                onClick = onOpenActions,
                selected = selected,
                visualSize = 34.dp,
                restingRadius = 17.dp,
                selectedRadius = 12.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                selectedContainerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("session_menu_${session.id}")
            ) { tint ->
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = LocalStudioStrings.current.moreActions,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun PresetCardItem(
    preset: PromptPreset,
    isBuiltIn: Boolean,
    blurEnabled: Boolean,
    animateBadge: Boolean = true,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = ExpressiveShapes.SettingsCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress()
            .clip(ExpressiveShapes.SettingsCard)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            StudioFrostedChromeBackdrop(
                enabled = blurEnabled,
                baseColor = MaterialTheme.colorScheme.surfaceContainer,
                style = FrostedSurfaceStyle.GLASS_CARD,
                shape = ExpressiveShapes.SettingsCard,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = if (isBuiltIn) ExpressiveShapes.Clover else ExpressiveShapes.SoftHexFlower,
                    containerColor = if (isBuiltIn) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    size = 36.dp,
                    animateRotation = animateBadge,
                    rotationDegreesAmplitude = 5f
                ) {
                    Icon(
                        imageVector = if (isBuiltIn) Icons.Outlined.AutoAwesome else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isBuiltIn) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (preset.description.isNotBlank()) {
                        Text(
                            text = preset.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = StudioModelOption.shortLabelForAny(preset.modelName),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (!isBuiltIn) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_preset_${preset.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = LocalStudioStrings.current.delete,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
