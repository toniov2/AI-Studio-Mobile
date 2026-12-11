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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import com.example.media.LocalMediaCache
import com.example.model.ChatMessage
import com.example.model.StudioRunMode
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

data class GeneratedProjectFile(
    val path: String,
    val language: String,
    val content: String
)

object PreviewArtifactExtractor {
    private val PREVIEWABLE_LANGUAGES = setOf("html", "htm", "svg", "jsx", "tsx", "react")
    private val FILE_PATH_REGEX = Regex("([a-zA-Z0-9_.-]+(?:/[a-zA-Z0-9_.-]+)*\\.[a-zA-Z0-9]{1,10})")

    fun isPreviewableLanguage(language: String): Boolean =
        language.trim().lowercase() in PREVIEWABLE_LANGUAGES

    fun buildPreviewDocument(language: String, code: String, title: String = "AI Studio Preview"): PreviewArtifact {
        val cleanLang = language.trim().lowercase().ifBlank { "html" }
        val trimmed = code.trim()
        val htmlDoc = when {
            cleanLang == "svg" -> wrapSvgDocument(trimmed)
            cleanLang in setOf("jsx", "tsx", "react") -> wrapReactDocument(trimmed, extraCss = "")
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

    fun extractProjectFiles(messages: List<ChatMessage>): List<GeneratedProjectFile> {
        for (msg in messages.asReversed()) {
            if (msg.role != "model" || msg.text.isBlank()) continue
            val blocks = parseMarkdownBlocks(msg.text)
            val codeBlocks = blocks.filterIsInstance<MarkdownBlock.Code>()
            if (codeBlocks.isEmpty()) continue

            val files = mutableListOf<GeneratedProjectFile>()
            val usedPaths = mutableSetOf<String>()

            blocks.forEachIndexed { idx, block ->
                if (block !is MarkdownBlock.Code) return@forEachIndexed
                val fenceHeader = block.language.trim()
                val headerParts = fenceHeader.split(":", limit = 2)
                val cleanLang = headerParts[0].trim().lowercase().ifBlank { "txt" }
                val explicitFencePath = headerParts.getOrNull(1)?.trim()?.takeIf { it.contains(".") }
                val prevProse = (blocks.getOrNull(idx - 1) as? MarkdownBlock.Prose)?.text.orEmpty()
                val headingPath = extractPathFromProseTail(prevProse)
                val commentPath = extractPathFromCodeComment(block.code)

                var resolvedPath = explicitFencePath
                    ?: headingPath
                    ?: commentPath
                    ?: fallbackPathForLanguage(cleanLang, files.size + 1)

                if (!usedPaths.add(resolvedPath)) {
                    val dotIdx = resolvedPath.lastIndexOf('.')
                    val suffix = files.size + 1
                    resolvedPath = if (dotIdx > 0) {
                        "${resolvedPath.substring(0, dotIdx)}_$suffix${resolvedPath.substring(dotIdx)}"
                    } else {
                        "${resolvedPath}_$suffix"
                    }
                    usedPaths.add(resolvedPath)
                }

                files += GeneratedProjectFile(
                    path = resolvedPath,
                    language = cleanLang,
                    content = block.code.trimEnd()
                )
            }
            if (files.isNotEmpty()) return files
        }
        return emptyList()
    }

    fun formatProjectBundleText(files: List<GeneratedProjectFile>): String =
        files.joinToString("\n\n") { file ->
            "### `${file.path}`\n```${file.language}\n${file.content}\n```"
        }

    private fun extractPathFromProseTail(prose: String): String? {
        val lastLines = prose.lines().map { it.trim() }.filter { it.isNotEmpty() }.takeLast(2)
        for (line in lastLines.asReversed()) {
            val match = FILE_PATH_REGEX.find(line)
            if (match != null) {
                val candidate = match.groupValues[1]
                if (!candidate.startsWith("http", ignoreCase = true) && candidate.length <= 80) {
                    return candidate
                }
            }
        }
        return null
    }

    private fun extractPathFromCodeComment(code: String): String? {
        val firstLine = code.lineSequence().firstOrNull()?.trim().orEmpty()
        if (firstLine.startsWith("//") || firstLine.startsWith("#") || firstLine.startsWith("<!--")) {
            val match = FILE_PATH_REGEX.find(firstLine)
            if (match != null) return match.groupValues[1]
        }
        return null
    }

    private fun fallbackPathForLanguage(lang: String, index: Int): String = when (lang) {
        "kotlin", "kt" -> if (index == 1) "app/src/main/java/com/example/MainActivity.kt" else "app/src/main/java/com/example/File$index.kt"
        "kts" -> "app/build.gradle.kts"
        "xml" -> "app/src/main/res/layout/activity_main.xml"
        "jsx", "react" -> if (index == 1) "src/App.jsx" else "src/Component$index.jsx"
        "tsx" -> if (index == 1) "src/App.tsx" else "src/Component$index.tsx"
        "js", "javascript" -> if (index == 1) "src/index.js" else "src/module$index.js"
        "ts", "typescript" -> if (index == 1) "src/index.ts" else "src/module$index.ts"
        "html", "htm" -> "index.html"
        "css" -> "src/styles.css"
        "json" -> "package.json"
        "svg" -> "assets/graphic_$index.svg"
        "yaml", "yml" -> "config.yaml"
        else -> "file_$index.$lang"
    }

    fun extractLatestFromMessages(messages: List<ChatMessage>): PreviewArtifact? {
        for (msg in messages.asReversed()) {
            if (msg.role != "model" && msg.text.isBlank()) continue
            val blocks = parseMarkdownBlocks(msg.text).filterIsInstance<MarkdownBlock.Code>()
            if (blocks.isEmpty()) continue

            val htmlBlock = blocks.lastOrNull {
                val lang = it.language.substringBefore(':').trim().lowercase()
                lang == "html" || lang == "htm"
            }
            val svgBlock = blocks.lastOrNull {
                it.language.substringBefore(':').trim().lowercase() == "svg"
            }
            val cssBlock = blocks.lastOrNull {
                it.language.substringBefore(':').trim().lowercase() == "css"
            }
            val jsBlock = blocks.lastOrNull {
                val lang = it.language.substringBefore(':').trim().lowercase()
                lang == "js" || lang == "javascript"
            }
            val reactBlock = blocks.lastOrNull {
                val lang = it.language.substringBefore(':').trim().lowercase()
                lang == "jsx" || lang == "tsx" || lang == "react"
            }

            if (htmlBlock != null) {
                val raw = htmlBlock.code.trim()
                val looksLikeViteReactShell = raw.contains("<div id=\"root\">", ignoreCase = true) &&
                    reactBlock != null &&
                    !raw.contains("<script>", ignoreCase = true)
                if (looksLikeViteReactShell) {
                    val reactDoc = wrapReactDocument(
                        reactCode = reactBlock.code.trim(),
                        extraCss = cssBlock?.code.orEmpty()
                    )
                    return PreviewArtifact(
                        title = "React Live Preview",
                        htmlDocument = reactDoc,
                        rawCode = reactBlock.code.trim(),
                        language = "jsx"
                    )
                }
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

            if (reactBlock != null) {
                val raw = reactBlock.code.trim()
                return PreviewArtifact(
                    title = "React Live Preview",
                    htmlDocument = wrapReactDocument(raw, extraCss = cssBlock?.code.orEmpty()),
                    rawCode = raw,
                    language = "jsx"
                )
            }

            if (svgBlock != null) {
                return buildPreviewDocument("svg", svgBlock.code, "SVG Live Preview")
            }
        }
        return null
    }

    private fun wrapReactDocument(reactCode: String, extraCss: String): String {
        val sanitizedCode = reactCode
            .lines()
            .filterNot { line ->
                val t = line.trim()
                t.startsWith("import ") && (t.contains("react") || t.contains(".css") || t.contains("lucide"))
            }
            .joinToString("\n")
            .replace(Regex("\\bexport\\s+default\\s+function\\s+([A-Za-z0-9_]+)"), "function $1")
            .replace(Regex("\\bexport\\s+default\\s+([A-Za-z0-9_]+)\\s*;?"), "")
            .replace(Regex("\\bexport\\s+(const|function|class)\\b"), "$1")
            .replace("</script>", "<\\/script>", ignoreCase = true)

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
                }
                .preview-fallback {
                  padding: 16px; border-radius: 14px;
                  background: #161B22; border: 1px solid #30363D;
                  font-size: 13px; line-height: 1.5;
                }
                $extraCss
              </style>
              <script crossorigin src="https://unpkg.com/react@18/umd/react.production.min.js"></script>
              <script crossorigin src="https://unpkg.com/react-dom@18/umd/react-dom.production.min.js"></script>
              <script crossorigin src="https://unpkg.com/@babel/standalone/babel.min.js"></script>
            </head>
            <body>
              <div id="root"></div>
              <script>
                window.addEventListener('DOMContentLoaded', function() {
                  if (!window.React || !window.ReactDOM || !window.Babel) {
                    document.getElementById('root').innerHTML =
                      '<div class="preview-fallback"><strong>React Live Preview</strong><br/>Для рендера JSX требуется онлайн-доступ к CDN React/Babel, но все исходные файлы уже доступны на вкладке «Файлы».</div>';
                  }
                });
              </script>
              <script type="text/babel" data-presets="react,typescript">
                const { useState, useEffect, useMemo, useRef, useCallback } = React || {};
                $sanitizedCode
                const __RootComp = typeof App !== 'undefined' ? App : (typeof Main !== 'undefined' ? Main : null);
                if (__RootComp && window.ReactDOM) {
                  ReactDOM.createRoot(document.getElementById('root')).render(React.createElement(__RootComp));
                }
              </script>
            </body>
            </html>
        """.trimIndent()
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
    FILES("Файлы"),
    LIVE_WEB("Live Превью"),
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
    val projectFiles = remember(messages) { PreviewArtifactExtractor.extractProjectFiles(messages) }
    val activeArtifact = explicitArtifact ?: extractedArtifact

    var activeTab by remember(explicitArtifact, extractedArtifact, projectFiles) {
        mutableStateOf(
            when {
                activeArtifact != null -> StudioPreviewTab.LIVE_WEB
                projectFiles.isNotEmpty() -> StudioPreviewTab.FILES
                else -> StudioPreviewTab.PROJECT
            }
        )
    }
    var selectedFileIndex by remember(projectFiles) { mutableIntStateOf(0) }
    var viewport by remember { mutableStateOf(PreviewViewport.FULL) }
    var reloadNonce by remember { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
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

            // Segmented Google AI Studio Switcher: [Превью проекта | Файлы | Live Превью | Код]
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
                    if (projectFiles.isNotEmpty()) {
                        add(StudioPreviewTab.FILES)
                    }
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
                    val tabTitle = if (tab == StudioPreviewTab.FILES) {
                        "Файлы (${projectFiles.size})"
                    } else {
                        tab.label
                    }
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
                                    StudioPreviewTab.FILES -> Icons.Outlined.FolderOpen
                                    StudioPreviewTab.LIVE_WEB -> Icons.Outlined.Visibility
                                    StudioPreviewTab.SOURCE -> Icons.Outlined.Code
                                },
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tabTitle,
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
                                        projectFilesCount = projectFiles.size,
                                        onOpenFiles = { activeTab = StudioPreviewTab.FILES },
                                        onOpenWebArtifact = { activeTab = StudioPreviewTab.LIVE_WEB },
                                        onGenerateHtmlDemo = {
                                            onDismiss()
                                            onGenerateHtmlDemo()
                                        }
                                    )
                                }
                                StudioPreviewTab.FILES -> {
                                    if (projectFiles.isNotEmpty()) {
                                        val safeIdx = selectedFileIndex.coerceIn(0, projectFiles.lastIndex)
                                        val selectedFile = projectFiles[safeIdx]
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                projectFiles.forEachIndexed { idx, file ->
                                                    val isSel = idx == safeIdx
                                                    Surface(
                                                        onClick = { selectedFileIndex = idx },
                                                        shape = CircleShape,
                                                        color = if (isSel) {
                                                            MaterialTheme.colorScheme.primaryContainer
                                                        } else {
                                                            MaterialTheme.colorScheme.surfaceContainerHigh
                                                        },
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                                        )
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Description,
                                                                contentDescription = null,
                                                                tint = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = file.path,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = if (isSel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${selectedFile.path} · ${selectedFile.content.lines().size} стр.",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(selectedFile.content))
                                                            onCopyMessage("Скопирован файл ${selectedFile.path}")
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.ContentCopy,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Файл")
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            val bundle = PreviewArtifactExtractor.formatProjectBundleText(projectFiles)
                                                            runCatching {
                                                                val intent = LocalMediaCache.createTextShareIntent(
                                                                    subject = "${projectTitle.ifBlank { "AI Studio App" }} (${projectFiles.size} files)",
                                                                    content = bundle
                                                                )
                                                                context.startActivity(Intent.createChooser(intent, "Экспорт проекта"))
                                                            }.onFailure {
                                                                clipboard.setText(AnnotatedString(bundle))
                                                                onCopyMessage("Весь проект (${projectFiles.size} файлов) скопирован")
                                                            }
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Share,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Весь проект")
                                                    }
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                                    .verticalScroll(rememberScrollState())
                                                    .horizontalScroll(rememberScrollState())
                                            ) {
                                                Text(
                                                    text = selectedFile.content,
                                                    style = StudioCodeTextStyle,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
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
    projectFilesCount: Int,
    onOpenFiles: () -> Unit,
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
                            val subtitle = if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                                "${workspaceConfig.model.displayName} · ${workspaceConfig.runMode.label} (${workspaceConfig.appPlatform.label})"
                            } else {
                                "${workspaceConfig.model.displayName} · ${workspaceConfig.runMode.label}"
                            }
                            Text(
                                text = subtitle,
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
            if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                PreviewMetricPill("Стек: ${workspaceConfig.appPlatform.label}", GeminiCyan)
            }
            if (projectFilesCount > 0) {
                PreviewMetricPill("Файлы: $projectFilesCount", GeminiEmerald)
            }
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
            if (projectFilesCount > 0) {
                OutlinedButton(
                    onClick = onOpenFiles,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Файлы ($projectFilesCount)")
                }
            }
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
                    Text("Live Превью")
                }
            } else if (projectFilesCount == 0) {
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
                    Text(
                        if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                            "Создать ${workspaceConfig.appPlatform.label}-проект"
                        } else {
                            "Создать интерактивное превью"
                        }
                    )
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
