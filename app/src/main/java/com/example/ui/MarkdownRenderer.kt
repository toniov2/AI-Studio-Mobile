package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.WrapText
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioCodeTextStyle
import com.example.ui.theme.expressivePress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

internal sealed interface MarkdownBlock {
    data class Prose(val text: String) : MarkdownBlock
    data class Code(val language: String, val code: String) : MarkdownBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

private data class SyntaxPalette(
    val base: Color,
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val annotation: Color,
    val jsonKey: Color
)

@Composable
private fun rememberSyntaxPalette(): SyntaxPalette {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val base = MaterialTheme.colorScheme.onSurface
    return remember(isDark, base) {
        if (isDark) {
            SyntaxPalette(
                base = base,
                keyword = Color(0xFF93B8F9),
                string = Color(0xFF8BE0B0),
                number = Color(0xFFF6BD78),
                comment = Color(0xFF7D8590),
                annotation = Color(0xFFD2A8FF),
                jsonKey = Color(0xFF78D9EC)
            )
        } else {
            SyntaxPalette(
                base = base,
                keyword = Color(0xFF1558D6),
                string = Color(0xFF137333),
                number = Color(0xFFB06000),
                comment = Color(0xFF6E7781),
                annotation = Color(0xFF7B3EC8),
                jsonKey = Color(0xFF006D75)
            )
        }
    }
}

@Composable
fun StudioMarkdownContent(
    markdown: String,
    isStreaming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val syncParseLimit = if (com.example.perf.DevicePerformanceProfile.isLegacyOrLowRam) 900 else 2_500
    val syncBlocks = remember(markdown, syncParseLimit) {
        if (markdown.length <= syncParseLimit) parseMarkdownBlocks(markdown) else null
    }
    var cachedBlocks by remember {
        mutableStateOf(syncBlocks ?: emptyList())
    }
    LaunchedEffect(markdown) {
        if (syncBlocks != null) {
            cachedBlocks = syncBlocks
        } else {
            cachedBlocks = withContext(Dispatchers.Default) {
                parseMarkdownBlocks(markdown)
            }
        }
    }
    val blocks = syncBlocks ?: cachedBlocks

    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blocks.forEach { block ->
                when (block) {
                    is MarkdownBlock.Code -> CodeBlockCard(
                        language = block.language,
                        code = block.code,
                        isStreaming = isStreaming
                    )
                    is MarkdownBlock.Table -> MarkdownTableCard(
                        headers = block.headers,
                        rows = block.rows
                    )
                    is MarkdownBlock.Quote -> QuoteBlockCard(text = block.text)
                    MarkdownBlock.Divider -> HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    is MarkdownBlock.Prose -> ProseBlock(text = block.text)
                }
            }
        }
    }
}

@Composable
fun CodeBlockCard(
    language: String,
    code: String,
    isStreaming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalStudioStrings.current
    val clipboard = LocalClipboardManager.current
    val previewHandler = LocalCodePreviewHandler.current
    val canPreview = previewHandler != null && PreviewArtifactExtractor.isPreviewableLanguage(language)
    var copied by remember { mutableStateOf(false) }
    var wrapLines by remember { mutableStateOf(false) }
    val palette = rememberSyntaxPalette()
    val shouldHighlight = !isStreaming && code.length <= 4_500 && code.count { it == '\n' } <= 140
    val highlighted by produceState(
        AnnotatedString(code),
        code,
        language,
        palette,
        shouldHighlight
    ) {
        value = if (!shouldHighlight) {
            AnnotatedString(code)
        } else if (code.length <= 1_000) {
            highlightCode(code = code, language = language, palette = palette)
        } else {
            withContext(Dispatchers.Default) {
                highlightCode(code = code, language = language, palette = palette)
            }
        }
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = language.ifBlank { "code" }.lowercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (canPreview) {
                        IconButton(
                            onClick = { previewHandler(language, code) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .expressivePress(pressedScale = 0.90f)
                                .testTag("code_preview_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = strings.openPreviewButton,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { wrapLines = !wrapLines },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .expressivePress(pressedScale = 0.90f)
                            .testTag("code_wrap_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.WrapText,
                            contentDescription = "Перенос строк",
                            tint = if (wrapLines) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(code))
                            copied = true
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .expressivePress(pressedScale = 0.90f)
                            .testTag("code_copy_button")
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = strings.copyCode,
                            tint = if (copied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Box(
                modifier = if (wrapLines) {
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                }
            ) {
                Text(
                    text = highlighted,
                    style = StudioCodeTextStyle,
                    color = palette.base
                )
            }
        }
    }
}

@Composable
private fun MarkdownTableCard(
    headers: List<String>,
    rows: List<List<String>>
) {
    val colCount = maxOf(headers.size, rows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary
    val linkColor = MaterialTheme.colorScheme.primary
    val uriHandler = LocalUriHandler.current

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .height(IntrinsicSize.Min)
            ) {
                for (c in 0 until colCount) {
                    val cellText = headers.getOrElse(c) { "" }
                    Box(
                        modifier = Modifier
                            .widthIn(min = 110.dp, max = 240.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = buildInlineAnnotated(cellText, codeBg, codeFg, linkColor, uriHandler),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (c < colCount - 1) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            rows.forEachIndexed { rowIdx, row ->
                val rowBg = if (rowIdx % 2 == 1) {
                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
                } else {
                    Color.Transparent
                }
                Row(
                    modifier = Modifier
                        .background(rowBg)
                        .height(IntrinsicSize.Min)
                ) {
                    for (c in 0 until colCount) {
                        val cellText = row.getOrElse(c) { "" }
                        Box(
                            modifier = Modifier
                                .widthIn(min = 110.dp, max = 240.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = buildInlineAnnotated(cellText, codeBg, codeFg, linkColor, uriHandler),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (c < colCount - 1) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
                if (rowIdx < rows.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun QuoteBlockCard(text: String) {
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary
    val linkColor = MaterialTheme.colorScheme.primary
    val uriHandler = LocalUriHandler.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            )
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(
            text = buildInlineAnnotated(text, codeBg, codeFg, linkColor, uriHandler),
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

private val NUMBERED_LIST_REGEX = Regex("^(\\d+\\.)\\s+(.*)$")

private sealed interface ParsedProseLine {
    data class Heading(val level: Int, val content: AnnotatedString) : ParsedProseLine
    data class Checklist(val checked: Boolean, val nestedPaddingDp: Int, val content: AnnotatedString) : ParsedProseLine
    data class Bullet(val glyph: String, val nestedPaddingDp: Int, val content: AnnotatedString) : ParsedProseLine
    data class Numbered(val marker: String, val nestedPaddingDp: Int, val content: AnnotatedString) : ParsedProseLine
    data class Paragraph(val content: AnnotatedString) : ParsedProseLine
}

@Composable
private fun ProseBlock(text: String) {
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary
    val linkColor = MaterialTheme.colorScheme.primary
    val uriHandler = LocalUriHandler.current
    val lineCache = remember(codeBg, codeFg, linkColor, uriHandler) {
        HashMap<String, ParsedProseLine>(64)
    }

    val parsedLines = remember(text, lineCache) {
        buildList {
            text.lineSequence().forEach { rawLine ->
                if (rawLine.isBlank()) return@forEach
                val cached = lineCache[rawLine]
                if (cached != null) {
                    add(cached)
                    return@forEach
                }
                val indentSpaces = rawLine.takeWhile { it == ' ' || it == '\t' }
                    .sumOf { if (it == '\t') 4 else 1 }
                val nestedPaddingDp = 4 + (indentSpaces / 2).coerceAtMost(4) * 14
                val trimmed = rawLine.trimStart()
                val numberedMatch = NUMBERED_LIST_REGEX.matchEntire(trimmed)
                val parsed = when {
                    trimmed.startsWith("#### ") ->
                        ParsedProseLine.Heading(4, buildInlineAnnotated(trimmed.removePrefix("#### "), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("### ") ->
                        ParsedProseLine.Heading(3, buildInlineAnnotated(trimmed.removePrefix("### "), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("## ") ->
                        ParsedProseLine.Heading(2, buildInlineAnnotated(trimmed.removePrefix("## "), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("# ") ->
                        ParsedProseLine.Heading(1, buildInlineAnnotated(trimmed.removePrefix("# "), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") ->
                        ParsedProseLine.Checklist(true, nestedPaddingDp, buildInlineAnnotated(trimmed.drop(6), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("- [ ] ") ->
                        ParsedProseLine.Checklist(false, nestedPaddingDp, buildInlineAnnotated(trimmed.drop(6), codeBg, codeFg, linkColor, uriHandler))
                    trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("+ ") ->
                        ParsedProseLine.Bullet(if (indentSpaces >= 2) "◦" else "•", nestedPaddingDp, buildInlineAnnotated(trimmed.drop(2), codeBg, codeFg, linkColor, uriHandler))
                    numberedMatch != null ->
                        ParsedProseLine.Numbered(numberedMatch.groupValues[1], nestedPaddingDp, buildInlineAnnotated(numberedMatch.groupValues[2], codeBg, codeFg, linkColor, uriHandler))
                    else ->
                        ParsedProseLine.Paragraph(buildInlineAnnotated(rawLine, codeBg, codeFg, linkColor, uriHandler))
                }
                if (lineCache.size >= 400) {
                    lineCache.clear()
                }
                lineCache[rawLine] = parsed
                add(parsed)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        parsedLines.forEach { line ->
            when (line) {
                is ParsedProseLine.Heading -> {
                    val style = when (line.level) {
                        4 -> MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        3 -> MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        2 -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        else -> MaterialTheme.typography.titleLarge
                    }
                    val color = if (line.level == 4) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    Text(text = line.content, style = style, color = color)
                }
                is ParsedProseLine.Checklist -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(start = line.nestedPaddingDp.dp)
                    ) {
                        Icon(
                            imageVector = if (line.checked) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                            contentDescription = if (line.checked) "Выполнено" else "Не выполнено",
                            tint = if (line.checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = line.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                is ParsedProseLine.Bullet -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = line.nestedPaddingDp.dp)
                    ) {
                        Text(
                            text = line.glyph,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = line.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                is ParsedProseLine.Numbered -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = line.nestedPaddingDp.dp)
                    ) {
                        Text(
                            text = line.marker,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = line.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                is ParsedProseLine.Paragraph -> {
                    Text(
                        text = line.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

internal fun parseMarkdownBlocks(input: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val lines = input.lines()
    val proseBuffer = StringBuilder()
    val codeBuffer = StringBuilder()
    var inCode = false
    var codeLang = ""
    var i = 0

    fun flushProse() {
        val text = proseBuffer.toString().trim()
        if (text.isNotEmpty()) {
            blocks.add(MarkdownBlock.Prose(text))
        }
        proseBuffer.clear()
    }

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        if (trimmed.startsWith("```")) {
            if (!inCode) {
                flushProse()
                inCode = true
                codeLang = trimmed.removePrefix("```").trim()
                codeBuffer.clear()
            } else {
                blocks.add(MarkdownBlock.Code(codeLang, codeBuffer.toString().trimEnd()))
                inCode = false
                codeLang = ""
                codeBuffer.clear()
            }
            i++
            continue
        }

        if (inCode) {
            if (codeBuffer.isNotEmpty()) codeBuffer.append('\n')
            codeBuffer.append(line)
            i++
            continue
        }

        if (isPipeTableRow(trimmed) && i + 1 < lines.size && isPipeTableSeparator(lines[i + 1].trim())) {
            flushProse()
            val headers = splitPipeRow(trimmed)
            i += 2
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && isPipeTableRow(lines[i].trim())) {
                rows.add(splitPipeRow(lines[i].trim()))
                i++
            }
            blocks.add(MarkdownBlock.Table(headers, rows))
            continue
        }

        if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
            flushProse()
            blocks.add(MarkdownBlock.Divider)
            i++
            continue
        }

        if (trimmed.startsWith(">")) {
            flushProse()
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                quoteLines.add(lines[i].trim().removePrefix(">").trimStart())
                i++
            }
            blocks.add(MarkdownBlock.Quote(quoteLines.joinToString("\n")))
            continue
        }

        if (proseBuffer.isNotEmpty()) proseBuffer.append('\n')
        proseBuffer.append(line)
        i++
    }

    if (inCode) {
        blocks.add(MarkdownBlock.Code(codeLang, codeBuffer.toString()))
    } else {
        flushProse()
    }
    return blocks
}

private fun isPipeTableRow(line: String): Boolean {
    return line.contains('|') && line.count { it == '|' } >= 2
}

private fun isPipeTableSeparator(line: String): Boolean {
    if (!line.contains('|') || !line.contains('-')) return false
    val cleaned = line.replace("|", "").replace(":", "").replace("-", "").trim()
    return cleaned.isEmpty()
}

private fun splitPipeRow(line: String): List<String> {
    var s = line.trim()
    if (s.startsWith("|")) s = s.drop(1)
    if (s.endsWith("|")) s = s.dropLast(1)
    return s.split('|').map { it.trim() }
}

private fun buildInlineAnnotated(
    text: String,
    inlineCodeBg: Color,
    inlineCodeFg: Color,
    linkColor: Color,
    uriHandler: UriHandler
): AnnotatedString = buildAnnotatedString {
    appendFormattedInline(
        text = text,
        inlineCodeBg = inlineCodeBg,
        inlineCodeFg = inlineCodeFg,
        linkColor = linkColor,
        uriHandler = uriHandler,
        depth = 0
    )
}

private fun AnnotatedString.Builder.appendFormattedInline(
    text: String,
    inlineCodeBg: Color,
    inlineCodeFg: Color,
    linkColor: Color,
    uriHandler: UriHandler,
    depth: Int
) {
    if (depth > 3) {
        append(text)
        return
    }
    var i = 0
    while (i < text.length) {
        when {
            text[i] == '[' -> {
                val closeBracket = text.indexOf("](", i + 1)
                val closeParen = if (closeBracket != -1) text.indexOf(')', closeBracket + 2) else -1
                if (closeBracket != -1 && closeParen != -1) {
                    val label = text.substring(i + 1, closeBracket)
                    val url = text.substring(closeBracket + 2, closeParen).trim()
                    if (label.isNotEmpty() && (url.startsWith("http://") || url.startsWith("https://"))) {
                        val link = LinkAnnotation.Url(
                            url = url,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Medium
                                )
                            ),
                            linkInteractionListener = {
                                runCatching { uriHandler.openUri(url) }
                            }
                        )
                        withLink(link) {
                            append(label)
                        }
                        i = closeParen + 1
                    } else {
                        append('[')
                        i++
                    }
                } else {
                    append('[')
                    i++
                }
            }
            (text.startsWith("https://", i) || text.startsWith("http://", i)) &&
                (i == 0 || text[i - 1].isWhitespace() || text[i - 1] in setOf('(', '[', '<')) -> {
                var end = i
                while (end < text.length && !text[end].isWhitespace() && text[end] !in setOf('<', '>', '"')) {
                    end++
                }
                while (end > i + 8 && text[end - 1] in setOf('.', ',', ';', ':', ')', ']', '!', '?')) {
                    if (text[end - 1] == ')' && text.substring(i, end).count { it == '(' } == text.substring(i, end).count { it == ')' }) {
                        break
                    }
                    end--
                }
                val url = text.substring(i, end)
                val link = LinkAnnotation.Url(
                    url = url,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = linkColor,
                            textDecoration = TextDecoration.Underline,
                            fontWeight = FontWeight.Medium
                        )
                    ),
                    linkInteractionListener = {
                        runCatching { uriHandler.openUri(url) }
                    }
                )
                withLink(link) {
                    append(url)
                }
                i = end
            }
            text.startsWith("***", i) -> {
                val end = text.indexOf("***", i + 3)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontStyle = FontStyle.Italic)) {
                        appendFormattedInline(text.substring(i + 3, end), inlineCodeBg, inlineCodeFg, linkColor, uriHandler, depth + 1)
                    }
                    i = end + 3
                } else {
                    append("***")
                    i += 3
                }
            }
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        appendFormattedInline(text.substring(i + 2, end), inlineCodeBg, inlineCodeFg, linkColor, uriHandler, depth + 1)
                    }
                    i = end + 2
                } else {
                    append("**")
                    i += 2
                }
            }
            text.startsWith("~~", i) -> {
                val end = text.indexOf("~~", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        appendFormattedInline(text.substring(i + 2, end), inlineCodeBg, inlineCodeFg, linkColor, uriHandler, depth + 1)
                    }
                    i = end + 2
                } else {
                    append("~~")
                    i += 2
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            background = inlineCodeBg,
                            color = inlineCodeFg
                        )
                    ) {
                        append(" ${text.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append('`')
                    i++
                }
            }
            text[i] == '*' && (i + 1 < text.length && text[i + 1] != '*' && !text[i + 1].isWhitespace()) -> {
                val end = text.indexOf('*', i + 1)
                if (end != -1 && end > i + 1 && !text[end - 1].isWhitespace()) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        appendFormattedInline(text.substring(i + 1, end), inlineCodeBg, inlineCodeFg, linkColor, uriHandler, depth + 1)
                    }
                    i = end + 1
                } else {
                    append('*')
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}

private val CODE_KEYWORDS = setOf(
    "fun", "val", "var", "class", "object", "interface", "enum", "sealed", "data",
    "inline", "reified", "companion", "throw", "throws", "this", "super", "in", "is",
    "suspend", "override", "private", "public", "internal", "return", "if", "else",
    "when", "for", "while", "try", "catch", "finally", "import", "package", "true",
    "false", "null", "def", "elif", "None", "True", "False", "print", "async", "await",
    "from", "as", "with", "yield", "lambda", "self", "cls", "except", "raise", "pass",
    "break", "continue", "not", "and", "or", "const", "let", "function", "export",
    "default", "type", "implements", "extends", "undefined", "NaN", "curl", "echo",
    "then", "fi", "done", "SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE",
    "CREATE", "TABLE", "JOIN", "GROUP", "ORDER", "BY", "select", "from", "where"
)

private fun highlightCode(
    code: String,
    language: String,
    palette: SyntaxPalette
): AnnotatedString = buildAnnotatedString {
    val isJson = language.equals("json", ignoreCase = true)
    val lines = code.lines()

    lines.forEachIndexed { lineIndex, line ->
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                !isJson && (line.startsWith("//", i) || (ch == '#' && (i == 0 || line[i - 1].isWhitespace()))) -> {
                    withStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic)) {
                        append(line.substring(i))
                    }
                    i = line.length
                }
                ch == '"' || ch == '\'' -> {
                    val quote = ch
                    var end = i + 1
                    while (end < line.length) {
                        if (line[end] == '\\' && end + 1 < line.length) {
                            end += 2
                        } else if (line[end] == quote) {
                            end++
                            break
                        } else {
                            end++
                        }
                    }
                    val token = line.substring(i, end)
                    val isJsonKey = isJson && line.substring(end).trimStart().startsWith(":")
                    withStyle(
                        SpanStyle(
                            color = if (isJsonKey) palette.jsonKey else palette.string,
                            fontWeight = if (isJsonKey) FontWeight.Bold else FontWeight.Medium
                        )
                    ) {
                        append(token)
                    }
                    i = end
                }
                ch == '@' && i + 1 < line.length && line[i + 1].isLetter() -> {
                    var end = i + 1
                    while (end < line.length && (line[end].isLetterOrDigit() || line[end] == '_')) {
                        end++
                    }
                    withStyle(SpanStyle(color = palette.annotation)) {
                        append(line.substring(i, end))
                    }
                    i = end
                }
                ch.isDigit() && (i == 0 || !line[i - 1].isLetterOrDigit()) -> {
                    var end = i
                    while (end < line.length && (line[end].isLetterOrDigit() || line[end] == '.' || line[end] == '_')) {
                        end++
                    }
                    withStyle(SpanStyle(color = palette.number)) {
                        append(line.substring(i, end))
                    }
                    i = end
                }
                ch.isLetter() || ch == '_' -> {
                    var end = i
                    while (end < line.length && (line[end].isLetterOrDigit() || line[end] == '_')) {
                        end++
                    }
                    val word = line.substring(i, end)
                    when {
                        word in CODE_KEYWORDS -> {
                            withStyle(SpanStyle(color = palette.keyword, fontWeight = FontWeight.Medium)) {
                                append(word)
                            }
                        }
                        word.first().isUpperCase() && word.any { it.isLowerCase() } -> {
                            withStyle(SpanStyle(color = palette.annotation)) {
                                append(word)
                            }
                        }
                        else -> append(word)
                    }
                    i = end
                }
                else -> {
                    append(ch)
                    i++
                }
            }
        }
        if (lineIndex < lines.lastIndex) {
            append('\n')
        }
    }
}
