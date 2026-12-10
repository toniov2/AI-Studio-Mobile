package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.ChatMessage
import com.example.ui.theme.GeminiCyan
import com.example.ui.theme.GeminiEmerald
import com.example.ui.theme.GeminiPulseDot
import com.example.ui.theme.GeminiSapphire
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.rememberGeminiAuroraBrush
import kotlinx.coroutines.delay

/**
 * CompositionLocal triggered when the user taps "Превью" on any HTML/SVG code fence in chat.
 */
val LocalCodePreviewHandler = compositionLocalOf<((language: String, code: String) -> Unit)?> { null }

data class PreviewArtifact(
    val title: String,
    val htmlDocument: String,
    val rawCode: String,
    val language: String
)

object PreviewArtifactExtractor {
    private val PREVIEWABLE_LANGUAGES = setOf("html", "htm", "svg")

    fun isPreviewableLanguage(language: String): Boolean =
        language.trim().lowercase() in PREVIEWABLE_LANGUAGES

    fun buildPreviewDocument(language: String, code: String, title: String = "AI Studio Preview"): PreviewArtifact {
        val cleanLang = language.trim().lowercase().ifBlank { "html" }
        val trimmed = code.trim()
        val htmlDoc = when {
            cleanLang == "svg" -> wrapSvgDocument(trimmed)
            trimmed.contains("<!doctype", ignoreCase = true) || trimmed.contains("<html", ignoreCase = true) -> trimmed
            else -> wrapHtmlFragment(trimmed, extraCss = "", extraJs = "")
        }
        return PreviewArtifact(
            title = title,
            htmlDocument = htmlDoc,
            rawCode = trimmed,
            language = cleanLang
        )
    }

    fun extractLatestFromMessages(messages: List<ChatMessage>): PreviewArtifact? {
        for (msg in messages.asReversed()) {
            if (msg.role != "model" && msg.text.isBlank()) continue
            val blocks = parseMarkdownBlocks(msg.text).filterIsInstance<MarkdownBlock.Code>()
            if (blocks.isEmpty()) continue

            val htmlBlock = blocks.lastOrNull {
                val lang = it.language.trim().lowercase()
                lang == "html" || lang == "htm"
            }
            val svgBlock = blocks.lastOrNull { it.language.trim().lowercase() == "svg" }
            val cssBlock = blocks.lastOrNull { it.language.trim().lowercase() == "css" }
            val jsBlock = blocks.lastOrNull {
                val lang = it.language.trim().lowercase()
                lang == "js" || lang == "javascript"
            }

            if (htmlBlock != null) {
                val raw = htmlBlock.code.trim()
                val doc = if (
                    (raw.contains("<!doctype", ignoreCase = true) || raw.contains("<html", ignoreCase = true)) &&
                    cssBlock == null && jsBlock == null
                ) {
                    raw
                } else {
                    wrapHtmlFragment(
                        bodyOrHtml = raw,
                        extraCss = cssBlock?.code.orEmpty(),
                        extraJs = jsBlock?.code.orEmpty()
                    )
                }
                return PreviewArtifact(
                    title = "HTML Live Preview",
                    htmlDocument = doc,
                    rawCode = raw,
                    language = "html"
                )
            }

            if (svgBlock != null) {
                return buildPreviewDocument("svg", svgBlock.code, "SVG Live Preview")
            }
        }
        return null
    }

    private fun wrapSvgDocument(svg: String): String = """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            html, body {
              margin: 0; padding: 16px; min-height: 100vh;
              box-sizing: border-box;
              display: flex; align-items: center; justify-content: center;
              background: #0E1117; color: #E3E7ED;
              font-family: system-ui, -apple-system, sans-serif;
            }
            svg { max-width: 100%; height: auto; }
          </style>
        </head>
        <body>
          $svg
        </body>
        </html>
    """.trimIndent()

    private fun wrapHtmlFragment(bodyOrHtml: String, extraCss: String, extraJs: String): String {
        if (bodyOrHtml.contains("<html", ignoreCase = true) || bodyOrHtml.contains("<!doctype", ignoreCase = true)) {
            var enriched = bodyOrHtml
            if (extraCss.isNotBlank() && enriched.contains("</head>", ignoreCase = true)) {
                enriched = enriched.replace("</head>", "<style>$extraCss</style></head>", ignoreCase = true)
            }
            if (extraJs.isNotBlank() && enriched.contains("</body>", ignoreCase = true)) {
                enriched = enriched.replace("</body>", "<script>$extraJs</script></body>", ignoreCase = true)
            }
            return enriched
        }
        return """
            <!DOCTYPE html>
            <html lang="ru">
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <style>
                body {
                  margin: 0; padding: 16px;
                  font-family: system-ui, -apple-system, Roboto, sans-serif;
                  background: #0E1117; color: #E3E7ED;
                  line-height: 1.5;
                }
                $extraCss
              </style>
            </head>
            <body>
              $bodyOrHtml
              ${if (extraJs.isNotBlank()) "<script>$extraJs</script>" else ""}
            </body>
            </html>
        """.trimIndent()
    }
}

private enum class StudioPreviewTab(val label: String) {
    PROJECT("Превью проекта"),
    LIVE_WEB("Live HTML"),
    SOURCE("Код")
}

private enum class PreviewViewport {
    MOBILE,
    FULL
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudioProjectPreviewSheet(
    projectTitle: String,
    workspaceConfig: StudioWorkspaceConfig,
    messages: List<ChatMessage>,
    fewShotCount: Int,
    explicitArtifact: PreviewArtifact?,
    onGenerateHtmlDemo: () -> Unit,
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extractedArtifact = remember(messages) { PreviewArtifactExtractor.extractLatestFromMessages(messages) }
    val activeArtifact = explicitArtifact ?: extractedArtifact

    var activeTab by remember(explicitArtifact, extractedArtifact) {
        mutableStateOf(
            if (activeArtifact != null) StudioPreviewTab.LIVE_WEB else StudioPreviewTab.PROJECT
        )
    }
    var viewport by remember { mutableStateOf(PreviewViewport.FULL) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1600L)
            copied = false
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
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
        ) {
            // Google AI Studio Preview Chrome Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GeminiPulseDot(color = GeminiEmerald, size = 7.dp)
                            Text(
                                text = "AI Studio Preview",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(
                        text = projectTitle.ifBlank { "Новый проект" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-4).dp)
                ) {
                    IconButton(
                        onClick = {
                            viewport = if (viewport == PreviewViewport.FULL) {
                                PreviewViewport.MOBILE
                            } else {
                                PreviewViewport.FULL
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("preview_viewport_toggle")
                    ) {
                        Icon(
                            imageVector = if (viewport == PreviewViewport.MOBILE) {
                                Icons.Outlined.PhoneAndroid
                            } else {
                                Icons.Outlined.DesktopWindows
                            },
                            contentDescription = "Переключить размер экрана превью",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (activeTab == StudioPreviewTab.LIVE_WEB && activeArtifact != null) {
                        IconButton(
                            onClick = { reloadNonce++ },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("preview_reload_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Перезагрузить превью"
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("preview_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Закрыть превью"
                        )
                    }
                }
            }

            // Segmented Google AI Studio Switcher: [Превью проекта | Live HTML | Код]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val visibleTabs = buildList {
                    add(StudioPreviewTab.PROJECT)
                    if (activeArtifact != null) {
                        add(StudioPreviewTab.LIVE_WEB)
                        add(StudioPreviewTab.SOURCE)
                    }
                }
                visibleTabs.forEach { tab ->
                    val selected = activeTab == tab
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = StudioMotion.snappySpring(),
                        label = "previewTabBg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = StudioMotion.snappySpring(),
                        label = "previewTabFg"
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = bg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .expressivePress()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { activeTab = tab }
                            .testTag("preview_tab_${tab.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when (tab) {
                                    StudioPreviewTab.PROJECT -> Icons.Outlined.AutoAwesome
                                    StudioPreviewTab.LIVE_WEB -> Icons.Outlined.Visibility
                                    StudioPreviewTab.SOURCE -> Icons.Outlined.Code
                                },
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = fg
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Responsive Viewport Container with Google AI Studio URL Address Bar
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(12.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                val targetWidth by animateDpAsState(
                    targetValue = if (viewport == PreviewViewport.MOBILE) {
                        360.dp.coerceAtMost(maxWidth)
                    } else {
                        maxWidth
                    },
                    animationSpec = StudioMotion.expressiveSpatialSpring(),
                    label = "previewViewportWidth"
                )
                val auroraBrush = rememberGeminiAuroraBrush(active = true, alpha = 0.55f)

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        width = if (viewport == PreviewViewport.MOBILE) 1.5.dp else 1.dp,
                        brush = auroraBrush
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .width(targetWidth)
                        .fillMaxHeight()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Browser / Device Preview Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF5F57)))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFEBC2E)))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF28C840)))
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (activeTab == StudioPreviewTab.LIVE_WEB && activeArtifact != null) {
                                        "https://aistudio.preview/${activeArtifact.language}-live"
                                    } else {
                                        "https://aistudio.google.com/app/project"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = if (viewport == PreviewViewport.MOBILE) "360dp" else "100%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.97f, animationSpec = StudioMotion.expressiveSpatialSpring())) togetherWith
                                    (fadeOut() + scaleOut(targetScale = 0.98f))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            label = "previewTabContent"
                        ) { tab ->
                            when (tab) {
                                StudioPreviewTab.PROJECT -> {
                                    ProjectShowcasePreviewPane(
                                        projectTitle = projectTitle,
                                        workspaceConfig = workspaceConfig,
                                        messages = messages,
                                        fewShotCount = fewShotCount,
                                        hasWebArtifact = activeArtifact != null,
                                        onOpenWebArtifact = { activeTab = StudioPreviewTab.LIVE_WEB },
                                        onGenerateHtmlDemo = {
                                            onDismiss()
                                            onGenerateHtmlDemo()
                                        }
                                    )
                                }
                                StudioPreviewTab.LIVE_WEB -> {
                                    if (activeArtifact != null) {
                                        key(reloadNonce, activeArtifact.htmlDocument) {
                                            SandboxedHtmlPreview(
                                                html = activeArtifact.htmlDocument,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                                StudioPreviewTab.SOURCE -> {
                                    if (activeArtifact != null) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${activeArtifact.language.uppercase()} · ${activeArtifact.rawCode.lines().size} строк",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Surface(
                                                    shape = MaterialTheme.shapes.small,
                                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .clip(MaterialTheme.shapes.small)
                                                        .clickable {
                                                            clipboard.setText(AnnotatedString(activeArtifact.rawCode))
                                                            copied = true
                                                            onCopyMessage("Код скопирован")
                                                        }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                                            contentDescription = "Копировать код",
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = if (copied) "Скопировано" else "Копировать",
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = activeArtifact.rawCode,
                                                style = StudioCodeTextStyle,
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectShowcasePreviewPane(
    projectTitle: String,
    workspaceConfig: StudioWorkspaceConfig,
    messages: List<ChatMessage>,
    fewShotCount: Int,
    hasWebArtifact: Boolean,
    onOpenWebArtifact: () -> Unit,
    onGenerateHtmlDemo: () -> Unit
) {
    val lastModelReply = messages.lastOrNull { it.role == "model" }
    val userTurns = messages.count { it.role == "user" }
    val modelTurns = messages.count { it.role == "model" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Showcase Banner
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero),
                    contentDescription = "Превью рабочего пространства AI Studio",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_studio_mark),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = projectTitle.ifBlank { "AI Studio Mobile" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${workspaceConfig.model.displayName} · ${workspaceConfig.runMode.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GeminiCyan
                            )
                        }
                    }
                }
            }
        }

        // Runtime Configuration Blueprint Pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PreviewMetricPill("Thinking: ${workspaceConfig.thinkingLevel.label}", GeminiSapphire)
            PreviewMetricPill("Temp: ${workspaceConfig.temperature}", GeminiCyan)
            PreviewMetricPill("Реплики: $userTurns / $modelTurns", GeminiEmerald)
            if (fewShotCount > 0) {
                PreviewMetricPill("Few-Shot: $fewShotCount", MaterialTheme.colorScheme.primary)
            }
            if (workspaceConfig.enableGoogleSearch) {
                PreviewToolPill(Icons.Outlined.Search, "Google Search")
            }
            if (workspaceConfig.enableUrlContext) {
                PreviewToolPill(Icons.Outlined.Link, "URL Context")
            }
            if (workspaceConfig.enableCodeExecution) {
                PreviewToolPill(Icons.Outlined.Terminal, "Python Sandbox")
            }
            if (workspaceConfig.enableFunctionCalling) {
                PreviewToolPill(Icons.Outlined.Functions, "Function Calling")
            }
        }

        if (workspaceConfig.systemInstruction.isNotBlank()) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "SYSTEM INSTRUCTION",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = workspaceConfig.systemInstruction,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (lastModelReply != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ПОСЛЕДНИЙ ВЫВОД МОДЕЛИ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StudioMarkdownContent(markdown = lastModelReply.text.take(1600))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (hasWebArtifact) {
                Button(
                    onClick = onOpenWebArtifact,
                    modifier = Modifier
                        .weight(1f)
                        .expressivePress()
                        .testTag("preview_open_html_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Открыть Live HTML")
                }
            } else {
                Button(
                    onClick = onGenerateHtmlDemo,
                    modifier = Modifier
                        .weight(1f)
                        .expressivePress()
                        .testTag("preview_generate_html_demo_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Создать интерактивное HTML-превью")
                }
            }
        }
    }
}

@Composable
private fun PreviewMetricPill(text: String, dotColor: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PreviewToolPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SandboxedHtmlPreview(
    html: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    @Suppress("DEPRECATION")
                    allowFileAccessFromFileURLs = false
                    @Suppress("DEPRECATION")
                    allowUniversalAccessFromFileURLs = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    builtInZoomControls = true
                    displayZoomControls = false
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString().orEmpty()
                        if (url.startsWith("https://")) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                        return true
                    }
                }
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        },
        modifier = modifier
    )
}
