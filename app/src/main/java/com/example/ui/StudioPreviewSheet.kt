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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphTonalButton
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

@Immutable
data class PreviewArtifact(
    val title: String,
    val htmlDocument: String,
    val rawCode: String,
    val language: String
)

@Immutable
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
        var scannedModelMessages = 0
        for (msg in messages.asReversed()) {
            if (msg.role != "model" || msg.text.isBlank()) continue
            if (++scannedModelMessages > 5) break
            if (!msg.text.contains("```")) continue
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
        var scannedModelMessages = 0
        for (msg in messages.asReversed()) {
            if (msg.role != "model" || msg.text.isBlank()) continue
            if (++scannedModelMessages > 5) break
            if (!msg.text.contains("```")) continue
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

private enum class StudioPreviewTab {
    PROJECT,
    FILES,
    LIVE_WEB,
    SOURCE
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
    onRequestAutoFix: (String) -> Unit = {},
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = com.example.ui.i18n.LocalStudioStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extractedArtifact by produceState<PreviewArtifact?>(initialValue = null, key1 = messages) {
        value = withContext(Dispatchers.Default) {
            PreviewArtifactExtractor.extractLatestFromMessages(messages)
        }
    }
    val projectFiles by produceState<List<GeneratedProjectFile>>(initialValue = emptyList(), key1 = messages) {
        value = withContext(Dispatchers.Default) {
            PreviewArtifactExtractor.extractProjectFiles(messages)
        }
    }
    val activeArtifact = explicitArtifact ?: extractedArtifact
    val verificationReport by produceState<ProjectVerificationReport?>(
        initialValue = null,
        key1 = projectFiles,
        key2 = workspaceConfig.appPlatform,
        key3 = activeArtifact != null
    ) {
        value = withContext(Dispatchers.Default) {
            ProjectBuildVerifier.verify(
                files = projectFiles,
                appPlatform = if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                    workspaceConfig.appPlatform
                } else {
                    null
                },
                hasWebPreview = activeArtifact != null
            )
        }
    }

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
    val sheetScope = rememberCoroutineScope()
    var isExportingTermux by remember { mutableStateOf(false) }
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
                .fillMaxHeight(0.89f)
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
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GeminiPulseDot(color = GeminiEmerald, size = 7.dp)
                                Text(
                                    text = strings.previewSheetTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        com.example.ui.theme.ExpressiveBetaBadge(label = strings.betaBadgeShort)
                    }
                    Text(
                        text = projectTitle.ifBlank { strings.newChat },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                            contentDescription = if (viewport == PreviewViewport.MOBILE) {
                                strings.previewMobileLabel
                            } else {
                                strings.previewDesktopLabel
                            },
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
                                contentDescription = strings.previewReloadDesc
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
                            contentDescription = strings.close
                        )
                    }
                }
            }

            // Frosted Capsule Switcher with PixelPlay neighbor wave & preserved testTags
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visibleTabs.forEachIndexed { idx, tab ->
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
                        val tabTitle = when (tab) {
                            StudioPreviewTab.PROJECT -> strings.previewLabel
                            StudioPreviewTab.FILES -> "${strings.previewFilesTab} (${projectFiles.size})"
                            StudioPreviewTab.LIVE_WEB -> strings.previewLiveTab
                            StudioPreviewTab.SOURCE -> "Source"
                        }
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { activeTab = tab }
                                .testTag("preview_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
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
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Responsive Viewport Container with Frosted Browser Toolbar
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
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        width = if (viewport == PreviewViewport.MOBILE) 1.5.dp else 1.dp,
                        brush = auroraBrush
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .width(targetWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Frosted Browser / Device Preview Top Bar
                        Box(modifier = Modifier.fillMaxWidth()) {
                            com.example.ui.theme.StudioFrostedChromeBackdrop(
                                enabled = blurEnabled,
                                baseColor = MaterialTheme.colorScheme.surfaceContainer,
                                style = com.example.ui.theme.FrostedSurfaceStyle.FLOATING_PILL,
                                modifier = Modifier.matchParentSize()
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f),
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
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = if (viewport == PreviewViewport.MOBILE) strings.previewMobileLabel else strings.previewDesktopLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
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
                                        projectFiles = projectFiles,
                                        verificationReport = verificationReport,
                                        blurEnabled = blurEnabled,
                                        onNotify = onCopyMessage,
                                        onOpenFiles = { activeTab = StudioPreviewTab.FILES },
                                        onOpenWebArtifact = { activeTab = StudioPreviewTab.LIVE_WEB },
                                        onRequestAutoFix = { fixPrompt ->
                                            onDismiss()
                                            onRequestAutoFix(fixPrompt)
                                        },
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
                                                        ),
                                                        modifier = Modifier.expressivePress()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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

                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${selectedFile.path} · ${selectedFile.content.lines().size}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Surface(
                                                        onClick = {
                                                            clipboard.setText(AnnotatedString(selectedFile.content))
                                                            onCopyMessage("${strings.copied}: ${selectedFile.path}")
                                                        },
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .expressivePress()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.ContentCopy,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Text(
                                                                text = strings.copy,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                maxLines = 1,
                                                                softWrap = false
                                                            )
                                                        }
                                                    }
                                                    Surface(
                                                        onClick = {
                                                            val bundle = PreviewArtifactExtractor.formatProjectBundleText(projectFiles)
                                                            runCatching {
                                                                val intent = LocalMediaCache.createTextShareIntent(
                                                                    subject = "${projectTitle.ifBlank { "AI Studio App" }} (${projectFiles.size})",
                                                                    content = bundle
                                                                )
                                                                context.startActivity(Intent.createChooser(intent, strings.previewShareBundle))
                                                            }.onFailure {
                                                                clipboard.setText(AnnotatedString(bundle))
                                                                onCopyMessage(strings.copied)
                                                            }
                                                        },
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .expressivePress()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Outlined.Share,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Text(
                                                                text = strings.previewShareBundle,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                maxLines = 1,
                                                                softWrap = false
                                                            )
                                                        }
                                                    }
                                                    if (verificationReport?.isAndroidProject == true) {
                                                        Surface(
                                                            onClick = {
                                                                if (isExportingTermux) return@Surface
                                                                isExportingTermux = true
                                                                sheetScope.launch {
                                                                    val outcome = TermuxGradleBridge.launchGradleBuildInTermux(
                                                                        context = context,
                                                                        projectTitle = projectTitle,
                                                                        files = projectFiles
                                                                    )
                                                                    isExportingTermux = false
                                                                    when (outcome) {
                                                                        is TermuxGradleBridge.LaunchOutcome.Launched ->
                                                                            onCopyMessage("Сборка Gradle запущена в Termux (${outcome.export.downloadsRelativeRoot})")
                                                                        is TermuxGradleBridge.LaunchOutcome.TermuxNotInstalled ->
                                                                            onCopyMessage("Файлы в ${outcome.export.downloadsRelativeRoot}. Установите Termux")
                                                                        is TermuxGradleBridge.LaunchOutcome.PermissionOrExternalAppsBlocked ->
                                                                            onCopyMessage("Файлы в ${outcome.export.downloadsRelativeRoot}. Команда скопирована")
                                                                        is TermuxGradleBridge.LaunchOutcome.ExportFailed ->
                                                                            onCopyMessage(outcome.message)
                                                                    }
                                                                }
                                                            },
                                                            shape = CircleShape,
                                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                                            modifier = Modifier
                                                                .minimumInteractiveComponentSize()
                                                                .expressivePress()
                                                                .testTag("files_tab_termux_apk_button")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.Terminal,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                                Text(
                                                                    text = if (isExportingTermux) "Termux..." else "Termux APK",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            com.example.ui.theme.ExpressiveFrostedSectionCard(
                                                blurEnabled = blurEnabled,
                                                style = com.example.ui.theme.FrostedSurfaceStyle.GLASS_CARD,
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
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
                                                    text = "${activeArtifact.language.uppercase()} · ${activeArtifact.rawCode.lines().size}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Surface(
                                                    onClick = {
                                                        clipboard.setText(AnnotatedString(activeArtifact.rawCode))
                                                        copied = true
                                                        onCopyMessage(strings.copied)
                                                    },
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .expressivePress()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                                            contentDescription = strings.copy,
                                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                        Text(
                                                            text = if (copied) strings.copied else strings.copy,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState())
                                            ) {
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectShowcasePreviewPane(
    projectTitle: String,
    workspaceConfig: StudioWorkspaceConfig,
    messages: List<ChatMessage>,
    fewShotCount: Int,
    hasWebArtifact: Boolean,
    projectFiles: List<GeneratedProjectFile>,
    verificationReport: ProjectVerificationReport?,
    blurEnabled: Boolean,
    onNotify: (String) -> Unit,
    onOpenFiles: () -> Unit,
    onOpenWebArtifact: () -> Unit,
    onRequestAutoFix: (String) -> Unit,
    onGenerateHtmlDemo: () -> Unit
) {
    val projectFilesCount = projectFiles.size
    val strings = com.example.ui.i18n.LocalStudioStrings.current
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
            shape = RoundedCornerShape(22.dp),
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
                    contentDescription = strings.previewSheetTitle,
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
                            shape = com.example.ui.theme.ExpressiveShapes.Squircle,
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
                                text = projectTitle.ifBlank { strings.authAppTitle },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val modeLabel = strings.runModeLabel(workspaceConfig.runMode)
                            val subtitle = if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                                "${workspaceConfig.model.displayName} · $modeLabel (${workspaceConfig.appPlatform.label})"
                            } else {
                                "${workspaceConfig.model.displayName} · $modeLabel"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = GeminiCyan,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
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
                PreviewMetricPill("${strings.appTemplateLabel}: ${workspaceConfig.appPlatform.label}", GeminiCyan)
            }
            if (projectFilesCount > 0) {
                PreviewMetricPill("${strings.previewFilesTab}: $projectFilesCount", GeminiEmerald)
            }
            PreviewMetricPill("Thinking: ${strings.thinkingLabel(workspaceConfig.thinkingLevel)}", GeminiSapphire)
            PreviewMetricPill("Temp: ${workspaceConfig.temperature}", GeminiCyan)
            PreviewMetricPill("$userTurns / $modelTurns", GeminiEmerald)
            if (fewShotCount > 0) {
                PreviewMetricPill("Few-Shot: $fewShotCount", MaterialTheme.colorScheme.primary)
            }
            if (workspaceConfig.enableGoogleSearch) {
                PreviewToolPill(Icons.Outlined.Search, strings.toolSearchLabel)
            }
            if (workspaceConfig.enableUrlContext) {
                PreviewToolPill(Icons.Outlined.Link, strings.toolUrlLabel)
            }
            if (workspaceConfig.enableCodeExecution) {
                PreviewToolPill(Icons.Outlined.Terminal, strings.toolPythonLabel)
            }
            if (workspaceConfig.enableFunctionCalling) {
                PreviewToolPill(Icons.Outlined.Functions, strings.toolFunctionsLabel)
            }
        }

        if (verificationReport != null && verificationReport.checkedFilesCount > 0) {
            ProjectBuildCheckCard(
                report = verificationReport,
                projectTitle = projectTitle,
                projectFiles = projectFiles,
                blurEnabled = blurEnabled,
                onNotify = onNotify,
                onRequestAutoFix = onRequestAutoFix
            )
        }

        if (workspaceConfig.systemInstruction.isNotBlank()) {
            com.example.ui.theme.ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = com.example.ui.theme.FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = strings.systemBannerPrefix,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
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

        if (lastModelReply != null) {
            com.example.ui.theme.ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = com.example.ui.theme.FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = StudioModelOption.shortLabelForAny(lastModelReply.modelUsed.ifBlank { null }),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                StudioMarkdownContent(markdown = lastModelReply.text.take(1600))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (projectFilesCount > 0) {
                Surface(
                    onClick = onOpenFiles,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .expressivePress()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${strings.previewFilesTab} ($projectFilesCount)",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (hasWebArtifact) {
                ExpressiveMorphButton(
                    onClick = onOpenWebArtifact,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("preview_open_html_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.openPreviewButton,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (projectFilesCount == 0) {
                ExpressiveMorphButton(
                    onClick = onGenerateHtmlDemo,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("preview_generate_html_demo_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (workspaceConfig.runMode == StudioRunMode.APP_BUILDER) {
                            "${workspaceConfig.appPlatform.label} • ${strings.openPreviewButton}"
                        } else {
                            strings.openPreviewButton
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectBuildCheckCard(
    report: ProjectVerificationReport,
    projectTitle: String,
    projectFiles: List<GeneratedProjectFile>,
    blurEnabled: Boolean,
    onNotify: (String) -> Unit,
    onRequestAutoFix: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var expanded by remember(report) { mutableStateOf(report.errorCount > 0) }
    var isBuildingInTermux by remember { mutableStateOf(false) }
    var termuxStatusText by remember { mutableStateOf<String?>(null) }
    var showTermuxSetup by remember { mutableStateOf(false) }
    val statusColor = when {
        report.errorCount > 0 -> MaterialTheme.colorScheme.error
        report.warningCount > 0 -> Color(0xFFF59E0B)
        else -> GeminiEmerald
    }
    val statusLabel = when {
        report.errorCount > 0 -> "Ошибок: ${report.errorCount} · Предупр.: ${report.warningCount}"
        report.warningCount > 0 -> "Предупреждений: ${report.warningCount}"
        else -> "Проверка пройдена (${report.checkedFilesCount} файл.)"
    }

    com.example.ui.theme.ExpressiveFrostedSectionCard(
        blurEnabled = blurEnabled,
        style = com.example.ui.theme.FrostedSurfaceStyle.GLASS_CARD,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = report.issues.isNotEmpty()) { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                report.errorCount > 0 -> Icons.Outlined.ErrorOutline
                                report.warningCount > 0 -> Icons.Outlined.WarningAmber
                                else -> Icons.Outlined.CheckCircle
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Проверка проекта",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (report.issues.isNotEmpty()) {
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 4-step workflow checklist: План -> Код -> Проверка -> Превью
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                report.steps.forEach { step ->
                    val stepColor = when (step.state) {
                        BuildStepState.DONE -> GeminiEmerald
                        BuildStepState.ISSUE -> statusColor
                        BuildStepState.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        shape = CircleShape,
                        color = stepColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, stepColor.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (step.state) {
                                    BuildStepState.DONE -> Icons.Outlined.Check
                                    BuildStepState.ISSUE -> Icons.Outlined.WarningAmber
                                    BuildStepState.PENDING -> Icons.Outlined.Info
                                },
                                contentDescription = null,
                                tint = stepColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = step.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = stepColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            if (report.isAndroidProject && projectFiles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Экспорт Gradle-проекта в Downloads и сборка app-debug.apk через Termux + Gradle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExpressiveMorphTonalButton(
                        onClick = {
                            if (isBuildingInTermux) return@ExpressiveMorphTonalButton
                            isBuildingInTermux = true
                            scope.launch {
                                val outcome = TermuxGradleBridge.launchGradleBuildInTermux(
                                    context = context,
                                    projectTitle = projectTitle,
                                    files = projectFiles
                                )
                                isBuildingInTermux = false
                                when (outcome) {
                                    is TermuxGradleBridge.LaunchOutcome.Launched -> {
                                        termuxStatusText =
                                            "Проект (${outcome.export.exportedFileCount} файл.) сохранен в ${outcome.export.downloadsRelativeRoot} и запущен в Termux."
                                        onNotify("Сборка Gradle запущена в Termux")
                                    }
                                    is TermuxGradleBridge.LaunchOutcome.TermuxNotInstalled -> {
                                        showTermuxSetup = true
                                        termuxStatusText =
                                            "Файлы сохранены в ${outcome.export.downloadsRelativeRoot}. Установите Termux (F-Droid / GitHub) и выполните команду подготовки."
                                        onNotify("Termux не найден; файлы сохранены в Downloads")
                                    }
                                    is TermuxGradleBridge.LaunchOutcome.PermissionOrExternalAppsBlocked -> {
                                        showTermuxSetup = true
                                        termuxStatusText =
                                            "Файлы в ${outcome.export.downloadsRelativeRoot}. Команда сборки скопирована в буфер — вставьте в Termux (${outcome.reason})."
                                        onNotify("Команда сборки скопирована для Termux")
                                    }
                                    is TermuxGradleBridge.LaunchOutcome.ExportFailed -> {
                                        termuxStatusText = outcome.message
                                        onNotify(outcome.message)
                                    }
                                }
                            }
                        },
                        enabled = !isBuildingInTermux,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("preview_termux_gradle_build_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Terminal,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBuildingInTermux) "Экспорт Gradle..." else "Собрать APK в Termux",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { showTermuxSetup = !showTermuxSetup }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (showTermuxSetup) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Подготовка Termux (openjdk-17 + gradle)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!termuxStatusText.isNullOrBlank()) {
                        Text(
                            text = termuxStatusText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (showTermuxSetup) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Выполните один раз в Termux (также потребуется Android SDK в ~/android-sdk):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = TermuxGradleBridge.SETUP_COMMAND,
                                    style = StudioCodeTextStyle,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(TermuxGradleBridge.SETUP_COMMAND))
                                        onNotify("Команда настройки Termux скопирована")
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("copy_termux_setup_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Копировать настройку",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (expanded && report.issues.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.issues.take(10).forEach { issue ->
                        val c = when (issue.severity) {
                            BuildIssueSeverity.ERROR -> MaterialTheme.colorScheme.error
                            BuildIssueSeverity.WARNING -> Color(0xFFF59E0B)
                            BuildIssueSeverity.INFO -> MaterialTheme.colorScheme.primary
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = issue.filePath,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = c,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = issue.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (report.hasFixableIssues) {
                ExpressiveMorphButton(
                    onClick = {
                        onRequestAutoFix(ProjectBuildVerifier.buildAutoFixPrompt(report, projectTitle))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_autofix_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Build,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Исправить ошибки через AI",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewMetricPill(text: String, dotColor: Color) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
    var loadProgress by remember { mutableIntStateOf(100) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            webViewRef?.let { view ->
                runCatching {
                    view.stopLoading()
                    view.webChromeClient = null
                    view.webViewClient = WebViewClient()
                    view.clearCache(false)
                    view.clearHistory()
                    view.loadUrl("about:blank")
                    view.removeAllViews()
                    view.destroy()
                }
            }
            webViewRef = null
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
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
                        setSupportMultipleWindows(false)
                        javaScriptCanOpenWindowsAutomatically = false
                        if (com.example.perf.DevicePerformanceProfile.isLegacyOrLowRam) {
                            cacheMode = WebSettings.LOAD_NO_CACHE
                        }
                    }
                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            val clamped = newProgress.coerceIn(0, 100)
                            if (clamped != loadProgress) {
                                loadProgress = clamped
                            }
                        }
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
                    tag = html
                    loadProgress = 15
                    loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            update = { webView ->
                webViewRef = webView
                if (webView.tag != html) {
                    webView.tag = html
                    loadProgress = 15
                    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (loadProgress in 1..99) {
            androidx.compose.material3.LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }
    }
}
