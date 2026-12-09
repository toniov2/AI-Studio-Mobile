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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StudioCodeTextStyle
import kotlinx.coroutines.delay

private sealed interface MarkdownBlock {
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
    modifier: Modifier = Modifier
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }

    SelectionContainer(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blocks.forEach { block ->
                when (block) {
                    is MarkdownBlock.Code -> CodeBlockCard(
                        language = block.language,
                        code = block.code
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
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val palette = rememberSyntaxPalette()
    val highlighted = remember(code, language, palette) {
        highlightCode(code = code, language = language, palette = palette)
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
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Копировать код",
                        tint = if (copied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = highlighted,
                    style = StudioCodeTextStyle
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
            // Header row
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
                            text = buildInlineAnnotated(cellText, codeBg, codeFg),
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

            // Data rows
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
                                text = buildInlineAnnotated(cellText, codeBg, codeFg),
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
            text = buildInlineAnnotated(text, codeBg, codeFg),
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun ProseBlock(text: String) {
    val lines = remember(text) { text.lines() }
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFg = MaterialTheme.colorScheme.primary
    val numberedListRegex = remember { Regex("^(\\d+\\.)\\s+(.*)$") }

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trimStart()
            val numberedMatch = numberedListRegex.matchEntire(trimmed)
            when {
                trimmed.isBlank() -> Unit
                trimmed.startsWith("### ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("### "), codeBg, codeFg),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("## "), codeBg, codeFg),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                trimmed.startsWith("# ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("# "), codeBg, codeFg),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = buildInlineAnnotated(trimmed.drop(2), codeBg, codeFg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                numberedMatch != null -> {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = numberedMatch.groupValues[1],
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = buildInlineAnnotated(numberedMatch.groupValues[2], codeBg, codeFg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                else -> {
                    Text(
                        text = buildInlineAnnotated(rawLine, codeBg, codeFg),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private fun parseMarkdownBlocks(input: String): List<MarkdownBlock> {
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

        // Check Markdown Table: header line with '|', followed by separator line with '---' and '|'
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

        // Horizontal divider
        if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
            flushProse()
            blocks.add(MarkdownBlock.Divider)
            i++
            continue
        }

        // Blockquote
        if (trimmed.startsWith("> ")) {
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
    inlineCodeFg: Color
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append(text.substring(i + 2, end))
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
                        append(text.substring(i + 2, end))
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
            text[i] == '*' && (i + 1 < text.length && text[i + 1] != '*') -> {
                val end = text.indexOf('*', i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(text.substring(i + 1, end))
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
    "suspend", "override", "private", "public", "internal", "return", "if", "else",
    "when", "for", "while", "try", "catch", "finally", "import", "package", "true",
    "false", "null", "def", "async", "await", "from", "as", "with", "yield",
    "lambda", "const", "let", "function", "export", "SELECT", "FROM", "WHERE",
    "INSERT", "UPDATE", "DELETE", "JOIN", "GROUP", "ORDER", "BY", "select", "from", "where"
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
                // Single-line comment // or #
                !isJson && (line.startsWith("//", i) || (ch == '#' && (i == 0 || line[i - 1].isWhitespace()))) -> {
                    withStyle(SpanStyle(color = palette.comment, fontStyle = FontStyle.Italic)) {
                        append(line.substring(i))
                    }
                    i = line.length
                }
                // Quoted string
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
                            fontWeight = if (isJsonKey) FontWeight.Medium else FontWeight.Normal
                        )
                    ) {
                        append(token)
                    }
                    i = end
                }
                // Annotation @Word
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
                // Number literal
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
                // Identifier / Keyword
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
                        else -> {
                            withStyle(SpanStyle(color = palette.base)) {
                                append(word)
                            }
                        }
                    }
                    i = end
                }
                else -> {
                    withStyle(SpanStyle(color = palette.base)) {
                        append(ch)
                    }
                    i++
                }
            }
        }
        if (lineIndex < lines.lastIndex) {
            append('\n')
        }
    }
}
