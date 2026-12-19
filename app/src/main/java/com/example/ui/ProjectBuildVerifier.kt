package com.example.ui

import com.example.model.StudioAppPlatform

enum class BuildIssueSeverity {
    ERROR,
    WARNING,
    INFO
}

data class BuildVerificationIssue(
    val filePath: String,
    val severity: BuildIssueSeverity,
    val message: String
)

enum class BuildStepState {
    DONE,
    ISSUE,
    PENDING
}

data class BuildPipelineStep(
    val label: String,
    val state: BuildStepState
)

data class ProjectVerificationReport(
    val issues: List<BuildVerificationIssue>,
    val steps: List<BuildPipelineStep>,
    val checkedFilesCount: Int,
    val isAndroidProject: Boolean,
    val hasInteractivePreview: Boolean
) {
    val errorCount: Int get() = issues.count { it.severity == BuildIssueSeverity.ERROR }
    val warningCount: Int get() = issues.count { it.severity == BuildIssueSeverity.WARNING }
    val hasFixableIssues: Boolean get() = errorCount > 0 || warningCount > 0
}

/**
 * Lightweight, pure-Kotlin static checker for generated project bundles.
 * Note: Android phones cannot run Gradle/kotlinc locally to compile an APK;
 * this verifies structure, brace/XML balance, package/imports, and unfinished TODOs
 * before the user exports the project to Android Studio or GitHub Actions.
 */
object ProjectBuildVerifier {

    private val COMMON_COMPOSE_IMPORTS = listOf(
        "Scaffold" to "androidx.compose.material3",
        "TopAppBar" to "androidx.compose.material3",
        "ModalBottomSheet" to "androidx.compose.material3",
        "remember(" to "androidx.compose.runtime",
        "mutableStateOf" to "androidx.compose.runtime",
        "StateFlow" to "kotlinx.coroutines.flow",
        "ViewModel" to "androidx.lifecycle"
    )

    private val XML_TAG_REGEX = Regex("""<(/?)([a-zA-Z0-9_.:-]+)(?:\s[^>]*?)?(/?)>""")
    private val XML_COMMENT_REGEX = Regex("""<!--[\s\S]*?-->""")
    private val XML_PI_REGEX = Regex("""<\?[\s\S]*?\?>""")
    private val TODO_REGEX = Regex("""\bTODO\s*\(|//\s*FIXME\b|//\s*TODO:""")

    fun verify(
        files: List<GeneratedProjectFile>,
        appPlatform: StudioAppPlatform?,
        hasWebPreview: Boolean
    ): ProjectVerificationReport {
        if (files.isEmpty()) {
            return ProjectVerificationReport(
                issues = emptyList(),
                steps = listOf(
                    BuildPipelineStep("План", BuildStepState.PENDING),
                    BuildPipelineStep("Код", BuildStepState.PENDING),
                    BuildPipelineStep("Проверка", BuildStepState.PENDING),
                    BuildPipelineStep("Превью", if (hasWebPreview) BuildStepState.DONE else BuildStepState.PENDING)
                ),
                checkedFilesCount = 0,
                isAndroidProject = appPlatform == StudioAppPlatform.ANDROID,
                hasInteractivePreview = hasWebPreview
            )
        }

        val issues = mutableListOf<BuildVerificationIssue>()
        val seenPaths = mutableSetOf<String>()
        val isAndroid = appPlatform == StudioAppPlatform.ANDROID ||
            files.any { it.path.endsWith(".kt", ignoreCase = true) || it.path.endsWith("AndroidManifest.xml", ignoreCase = true) }

        for (file in files) {
            val normalizedPath = file.path.trim().lowercase()
            if (!seenPaths.add(normalizedPath)) {
                issues.add(
                    BuildVerificationIssue(
                        filePath = file.path,
                        severity = BuildIssueSeverity.ERROR,
                        message = "Дублирующийся путь файла"
                    )
                )
            }

            val content = file.content
            when {
                normalizedPath.endsWith(".kt") || normalizedPath.endsWith(".java") ||
                    normalizedPath.endsWith(".js") || normalizedPath.endsWith(".jsx") ||
                    normalizedPath.endsWith(".ts") || normalizedPath.endsWith(".tsx") ||
                    normalizedPath.endsWith(".kts") -> {
                    checkDelimiterBalance(file.path, content)?.let { issues.add(it) }
                    if (TODO_REGEX.containsMatchIn(content)) {
                        issues.add(
                            BuildVerificationIssue(
                                filePath = file.path,
                                severity = BuildIssueSeverity.WARNING,
                                message = "Найдена незавершённая заглушка TODO/FIXME"
                            )
                        )
                    }
                    if (normalizedPath.endsWith(".kt")) {
                        checkKotlinBasics(file.path, content, issues)
                    }
                }
                normalizedPath.endsWith(".xml") -> {
                    checkXmlWellFormed(file.path, content)?.let { issues.add(it) }
                }
            }
        }

        if (isAndroid) {
            val pathsLower = files.map { it.path.lowercase() }
            if (pathsLower.none { it.endsWith("androidmanifest.xml") }) {
                issues.add(
                    BuildVerificationIssue(
                        filePath = "app/src/main/AndroidManifest.xml",
                        severity = BuildIssueSeverity.WARNING,
                        message = "Не найден AndroidManifest.xml"
                    )
                )
            }
            if (pathsLower.none { it.endsWith("build.gradle.kts") || it.endsWith("build.gradle") }) {
                issues.add(
                    BuildVerificationIssue(
                        filePath = "app/build.gradle.kts",
                        severity = BuildIssueSeverity.WARNING,
                        message = "Не найден Gradle build-файл модуля"
                    )
                )
            }
            if (pathsLower.none { it.endsWith("mainactivity.kt") || it.endsWith("mainactivity.java") }) {
                issues.add(
                    BuildVerificationIssue(
                        filePath = "MainActivity.kt",
                        severity = BuildIssueSeverity.WARNING,
                        message = "Не найден MainActivity"
                    )
                )
            }
            if (!hasWebPreview && pathsLower.none { it.endsWith(".html") }) {
                issues.add(
                    BuildVerificationIssue(
                        filePath = "preview.html",
                        severity = BuildIssueSeverity.INFO,
                        message = "Нет HTML-макета для интерактивного Live Preview"
                    )
                )
            }
        }

        val hasErrors = issues.any { it.severity == BuildIssueSeverity.ERROR }
        val hasWarnings = issues.any { it.severity == BuildIssueSeverity.WARNING }
        val steps = listOf(
            BuildPipelineStep("План", BuildStepState.DONE),
            BuildPipelineStep("Код", BuildStepState.DONE),
            BuildPipelineStep(
                label = "Проверка",
                state = if (hasErrors || hasWarnings) BuildStepState.ISSUE else BuildStepState.DONE
            ),
            BuildPipelineStep(
                label = "Превью",
                state = if (hasWebPreview) BuildStepState.DONE else BuildStepState.PENDING
            )
        )

        return ProjectVerificationReport(
            issues = issues,
            steps = steps,
            checkedFilesCount = files.size,
            isAndroidProject = isAndroid,
            hasInteractivePreview = hasWebPreview
        )
    }

    private fun checkKotlinBasics(
        path: String,
        content: String,
        out: MutableList<BuildVerificationIssue>
    ) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            out.add(
                BuildVerificationIssue(path, BuildIssueSeverity.ERROR, "Файл пуст")
            )
            return
        }
        val firstCodeLines = trimmed.lineSequence().take(15).joinToString("\n")
        if (!firstCodeLines.contains("package ")) {
            out.add(
                BuildVerificationIssue(path, BuildIssueSeverity.WARNING, "Отсутствует объявление package")
            )
        }
        val importsBlock = content.lineSequence()
            .filter { it.trimStart().startsWith("import ") }
            .joinToString("\n")
        for ((symbol, pkgPrefix) in COMMON_COMPOSE_IMPORTS) {
            if (content.contains(symbol) && !importsBlock.contains(pkgPrefix) && !importsBlock.contains("*")) {
                val cleanName = symbol.removeSuffix("(")
                out.add(
                    BuildVerificationIssue(
                        filePath = path,
                        severity = BuildIssueSeverity.WARNING,
                        message = "Используется $cleanName, но не найден импорт $pkgPrefix"
                    )
                )
            }
        }
    }

    internal fun checkDelimiterBalance(path: String, content: String): BuildVerificationIssue? {
        val stack = ArrayDeque<Char>()
        var i = 0
        val len = content.length
        while (i < len) {
            val ch = content[i]
            val next = if (i + 1 < len) content[i + 1] else '\u0000'
            when {
                ch == '/' && next == '/' -> {
                    while (i < len && content[i] != '\n') i++
                    continue
                }
                ch == '/' && next == '*' -> {
                    i += 2
                    while (i + 1 < len && !(content[i] == '*' && content[i + 1] == '/')) i++
                    i += 2
                    continue
                }
                ch == '"' && next == '"' && i + 2 < len && content[i + 2] == '"' -> {
                    i += 3
                    while (i + 2 < len && !(content[i] == '"' && content[i + 1] == '"' && content[i + 2] == '"')) i++
                    i += 3
                    continue
                }
                ch == '"' || ch == '\'' || ch == '`' -> {
                    val quote = ch
                    i++
                    while (i < len) {
                        if (content[i] == '\\') {
                            i += 2
                            continue
                        }
                        if (content[i] == quote) {
                            i++
                            break
                        }
                        i++
                    }
                    continue
                }
                ch == '{' || ch == '(' || ch == '[' -> stack.addLast(ch)
                ch == '}' || ch == ')' || ch == ']' -> {
                    val expected = when (ch) {
                        '}' -> '{'
                        ')' -> '('
                        else -> '['
                    }
                    if (stack.isEmpty() || stack.last() != expected) {
                        return BuildVerificationIssue(
                            filePath = path,
                            severity = BuildIssueSeverity.ERROR,
                            message = "Несбалансированная скобка '$ch'"
                        )
                    }
                    stack.removeLast()
                }
            }
            i++
        }
        if (stack.isNotEmpty()) {
            return BuildVerificationIssue(
                filePath = path,
                severity = BuildIssueSeverity.ERROR,
                message = "Осталась незакрытая скобка '${stack.last()}'"
            )
        }
        return null
    }

    internal fun checkXmlWellFormed(path: String, content: String): BuildVerificationIssue? {
        val cleaned = content
            .replace(XML_COMMENT_REGEX, "")
            .replace(XML_PI_REGEX, "")
        val stack = ArrayDeque<String>()
        for (match in XML_TAG_REGEX.findAll(cleaned)) {
            val isClosing = match.groupValues[1] == "/"
            val tagName = match.groupValues[2]
            val isSelfClosing = match.groupValues[3] == "/"
            if (isSelfClosing) continue
            if (isClosing) {
                if (stack.isEmpty() || stack.last() != tagName) {
                    return BuildVerificationIssue(
                        filePath = path,
                        severity = BuildIssueSeverity.ERROR,
                        message = "Несоответствие XML-тега </$tagName>"
                    )
                }
                stack.removeLast()
            } else {
                stack.addLast(tagName)
            }
        }
        if (stack.isNotEmpty()) {
            return BuildVerificationIssue(
                filePath = path,
                severity = BuildIssueSeverity.ERROR,
                message = "Незакрытый XML-тег <${stack.last()}>"
            )
        }
        return null
    }

    fun buildAutoFixPrompt(report: ProjectVerificationReport, projectTitle: String): String {
        val issuesLines = report.issues.take(12).joinToString("\n") { issue ->
            "- [${issue.severity}] ${issue.filePath}: ${issue.message}"
        }
        return buildString {
            appendLine("Исправь следующие проблемы, найденные статической проверкой проекта «${projectTitle.ifBlank { "App" }}»:")
            appendLine(issuesLines)
            appendLine()
            appendLine("Выведи исправленные файлы полностью в формате ### `путь/к/файлу.ext` с блоками кода.")
            if (report.isAndroidProject && !report.hasInteractivePreview) {
                appendLine("Также добавь компактный автономный `preview.html` (тёмная тема Obsidian, ширина ~360px) для интерактивного Live Preview.")
            }
        }
    }
}
