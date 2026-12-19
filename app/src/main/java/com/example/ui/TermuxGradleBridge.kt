package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Bridge for exporting generated Android / Kotlin projects into Downloads/AIStudioProjects/<slug>/
 * and launching a Gradle APK debug build in Termux via `com.termux.RUN_COMMAND`.
 */
object TermuxGradleBridge {

    const val TERMUX_PACKAGE = "com.termux"
    const val TERMUX_RUN_COMMAND_ACTION = "com.termux.RUN_COMMAND"
    const val TERMUX_RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService"
    const val TERMUX_BASH_PATH = "/data/data/com.termux/files/usr/bin/bash"
    const val TERMUX_HOME_PATH = "/data/data/com.termux/files/home"
    const val EXTRA_COMMAND_PATH = "com.termux.RUN_COMMAND_PATH"
    const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
    const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
    const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
    const val EXTRA_SESSION_ACTION = "com.termux.RUN_COMMAND_SESSION_ACTION"

    val SETUP_COMMAND = """
        termux-setup-storage && pkg update -y && pkg install -y openjdk-17 gradle && mkdir -p ~/.termux && (grep -qxF 'allow-external-apps = true' ~/.termux/termux.properties 2>/dev/null || echo 'allow-external-apps = true' >> ~/.termux/termux.properties) && termux-reload-settings
    """.trimIndent()

    data class ExportResult(
        val projectSlug: String,
        val downloadsRelativeRoot: String,
        val exportedFileCount: Int,
        val scriptPathRelative: String,
        val scriptTermuxPath: String
    )

    sealed interface LaunchOutcome {
        data class Launched(val export: ExportResult, val commandCopied: String) : LaunchOutcome
        data class TermuxNotInstalled(val export: ExportResult, val setupCommand: String) : LaunchOutcome
        data class PermissionOrExternalAppsBlocked(
            val export: ExportResult,
            val buildCommand: String,
            val setupCommand: String,
            val reason: String
        ) : LaunchOutcome
        data class ExportFailed(val message: String) : LaunchOutcome
    }

    fun isTermuxInstalled(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    TERMUX_PACKAGE,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sanitizeProjectSlug(title: String): String {
        val normalized = title
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "_")
            .trim('_')
        return (normalized.ifBlank { "compose_app" }).take(36)
    }

    /**
     * Normalizes path separators and strictly rejects traversal (`..`), empty segments, or leading slashes.
     */
    fun sanitizeRelativePath(rawPath: String): String? {
        val cleaned = rawPath
            .replace('\\', '/')
            .trim()
            .trimStart('/')
        if (cleaned.isEmpty()) return null
        val segments = cleaned.split('/')
        if (segments.any { it.isBlank() || it == "." || it == ".." }) return null
        if (segments.any { seg -> seg.any { it == '\u0000' || it == ':' || it == '*' || it == '?' } }) return null
        return segments.joinToString("/")
    }

    /**
     * Ensures the exported Android bundle contains a valid Gradle project layout and `build-apk.sh`.
     */
    fun ensureGradleScaffold(
        files: List<GeneratedProjectFile>,
        projectSlug: String
    ): List<GeneratedProjectFile> {
        val normalized = mutableListOf<GeneratedProjectFile>()
        val usedPaths = mutableSetOf<String>()

        files.forEach { file ->
            val sanitized = sanitizeRelativePath(file.path) ?: return@forEach
            val targetPath = if (
                (sanitized.endsWith(".kt") || sanitized.endsWith(".java")) &&
                !sanitized.contains("/")
            ) {
                "app/src/main/java/com/example/app/$sanitized"
            } else if (sanitized == "AndroidManifest.xml") {
                "app/src/main/AndroidManifest.xml"
            } else {
                sanitized
            }
            if (usedPaths.add(targetPath)) {
                normalized += file.copy(path = targetPath)
            }
        }

        fun hasPath(path: String): Boolean = usedPaths.any { it.equals(path, ignoreCase = true) }

        if (!hasPath("settings.gradle.kts") && !hasPath("settings.gradle")) {
            val path = "settings.gradle.kts"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "kts",
                content = """
                    pluginManagement {
                        repositories {
                            google()
                            mavenCentral()
                            gradlePluginPortal()
                        }
                    }
                    dependencyResolutionManagement {
                        repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
                        repositories {
                            google()
                            mavenCentral()
                        }
                    }
                    rootProject.name = "$projectSlug"
                    include(":app")
                """.trimIndent()
            )
        }

        if (!hasPath("build.gradle.kts") && !hasPath("build.gradle")) {
            val path = "build.gradle.kts"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "kts",
                content = """
                    plugins {
                        id("com.android.application") version "8.5.2" apply false
                        id("org.jetbrains.kotlin.android") version "2.0.21" apply false
                        id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
                    }
                """.trimIndent()
            )
        }

        if (!hasPath("gradle.properties")) {
            val path = "gradle.properties"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "properties",
                content = """
                    org.gradle.jvmargs=-Xmx1536m -Dfile.encoding=UTF-8
                    android.useAndroidX=true
                    kotlin.code.style=official
                    android.nonTransitiveRClass=true
                """.trimIndent()
            )
        }

        if (!hasPath("app/build.gradle.kts") && !hasPath("app/build.gradle")) {
            val path = "app/build.gradle.kts"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "kts",
                content = """
                    plugins {
                        id("com.android.application")
                        id("org.jetbrains.kotlin.android")
                        id("org.jetbrains.kotlin.plugin.compose")
                    }

                    android {
                        namespace = "com.example.app"
                        compileSdk = 35

                        defaultConfig {
                            applicationId = "com.aistudio.generated.$projectSlug"
                            minSdk = 26
                            targetSdk = 35
                            versionCode = 1
                            versionName = "1.0"
                        }

                        buildFeatures {
                            compose = true
                        }

                        compileOptions {
                            sourceCompatibility = JavaVersion.VERSION_17
                            targetCompatibility = JavaVersion.VERSION_17
                        }
                        kotlinOptions {
                            jvmTarget = "17"
                        }
                    }

                    dependencies {
                        implementation(platform("androidx.compose:compose-bom:2024.10.01"))
                        implementation("androidx.core:core-ktx:1.15.0")
                        implementation("androidx.activity:activity-compose:1.9.3")
                        implementation("androidx.compose.ui:ui")
                        implementation("androidx.compose.material3:material3")
                        implementation("androidx.compose.material:material-icons-extended")
                    }
                """.trimIndent()
            )
        }

        if (!hasPath("app/src/main/AndroidManifest.xml")) {
            val path = "app/src/main/AndroidManifest.xml"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "xml",
                content = """
                    <?xml version="1.0" encoding="utf-8"?>
                    <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                        <application
                            android:allowBackup="true"
                            android:label="$projectSlug"
                            android:supportsRtl="true"
                            android:theme="@android:style/Theme.Material.Light.NoActionBar">
                            <activity
                                android:name=".MainActivity"
                                android:exported="true">
                                <intent-filter>
                                    <action android:name="android.intent.action.MAIN" />
                                    <category android:name="android.intent.category.LAUNCHER" />
                                </intent-filter>
                            </activity>
                        </application>
                    </manifest>
                """.trimIndent()
            )
        }

        if (!hasPath("build-apk.sh")) {
            val path = "build-apk.sh"
            usedPaths.add(path)
            normalized += GeneratedProjectFile(
                path = path,
                language = "bash",
                content = generateBuildScript(projectSlug)
            )
        }

        return normalized
    }

    fun generateBuildScript(projectSlug: String): String = """
        #!/data/data/com.termux/files/usr/bin/bash
        set -euo pipefail

        PROJECT_SLUG="$projectSlug"
        DOWNLOAD_DIR="${'$'}HOME/storage/downloads/AIStudioProjects/${'$'}PROJECT_SLUG"
        WORK_DIR="${'$'}HOME/aistudio_builds/${'$'}PROJECT_SLUG"

        echo "=== AI Studio -> Termux Gradle APK Builder ==="
        if [ ! -d "${'$'}DOWNLOAD_DIR" ]; then
          echo "Папка ${'$'}DOWNLOAD_DIR не найдена."
          echo "Выполните: termux-setup-storage"
          exit 1
        fi

        if ! command -v java >/dev/null 2>&1 || ! command -v gradle >/dev/null 2>&1; then
          echo "Не найден JDK 17 или Gradle. Установите пакеты:"
          echo "  pkg update -y && pkg install -y openjdk-17 gradle"
          exit 1
        fi

        SDK_DIR="${'$'}{ANDROID_SDK_ROOT:-${'$'}{ANDROID_HOME:-}}"
        if [ -z "${'$'}SDK_DIR" ]; then
          for candidate in "${'$'}HOME/android-sdk" "${'$'}PREFIX/opt/android-sdk" "/sdcard/android-sdk"; do
            if [ -d "${'$'}candidate" ]; then
              SDK_DIR="${'$'}candidate"
              break
            fi
          done
        fi

        if [ -z "${'$'}SDK_DIR" ]; then
          echo "Android SDK не найден (ANDROID_SDK_ROOT / ~/android-sdk)."
          echo "Настройте Android SDK (cmdline-tools, platforms;android-35, build-tools) в Termux и повторите запуск."
          exit 1
        fi

        rm -rf "${'$'}WORK_DIR"
        mkdir -p "${'$'}WORK_DIR"
        cp -R "${'$'}DOWNLOAD_DIR/." "${'$'}WORK_DIR/"
        cd "${'$'}WORK_DIR"

        printf "sdk.dir=%s\n" "${'$'}SDK_DIR" > local.properties

        echo "Запуск Gradle assembleDebug..."
        if [ -f "./gradlew" ]; then
          chmod +x ./gradlew
          ./gradlew assembleDebug --no-daemon --console=plain
        else
          gradle assembleDebug --no-daemon --console=plain
        fi

        APK_OUT="${'$'}WORK_DIR/app/build/outputs/apk/debug/app-debug.apk"
        if [ -f "${'$'}APK_OUT" ]; then
          cp "${'$'}APK_OUT" "${'$'}DOWNLOAD_DIR/app-debug.apk"
          echo "Готово! APK сохранен в:"
          echo "  Downloads/AIStudioProjects/${'$'}PROJECT_SLUG/app-debug.apk"
        else
          echo "Сборка завершилась без app-debug.apk. Проверьте лог Gradle выше."
          exit 1
        fi
    """.trimIndent()

    suspend fun exportProjectToDownloads(
        context: Context,
        projectTitle: String,
        files: List<GeneratedProjectFile>
    ): Result<ExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val slug = sanitizeProjectSlug(projectTitle)
            val scaffolded = ensureGradleScaffold(files, slug)
            require(scaffolded.isNotEmpty()) { "Нет файлов для экспорта" }

            val relativeRoot = "AIStudioProjects/$slug"
            var writtenCount = 0

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                for (file in scaffolded) {
                    val safeRel = sanitizeRelativePath(file.path) ?: continue
                    val parentRel = safeRel.substringBeforeLast('/', "")
                    val fileName = safeRel.substringAfterLast('/')
                    val fullDirRel = if (parentRel.isEmpty()) {
                        "${Environment.DIRECTORY_DOWNLOADS}/$relativeRoot"
                    } else {
                        "${Environment.DIRECTORY_DOWNLOADS}/$relativeRoot/$parentRel"
                    }

                    // Remove stale identical path entry if present before writing cleanly
                    runCatching {
                        resolver.delete(
                            collection,
                            "${MediaStore.MediaColumns.RELATIVE_PATH}=? AND ${MediaStore.MediaColumns.DISPLAY_NAME}=?",
                            arrayOf("$fullDirRel/", fileName)
                        )
                    }

                    val mimeType = when {
                        fileName.endsWith(".sh") -> "text/x-shellscript"
                        fileName.endsWith(".xml") -> "text/xml"
                        fileName.endsWith(".json") -> "application/json"
                        else -> "text/plain"
                    }

                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "$fullDirRel/")
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val itemUri: Uri = resolver.insert(collection, values)
                        ?: error("Не удалось создать файл $safeRel в Downloads")
                    try {
                        resolver.openOutputStream(itemUri, "w")?.use { out ->
                            out.write(file.content.toByteArray(Charsets.UTF_8))
                        } ?: error("Не удалось открыть поток записи для $safeRel")
                        val doneValues = ContentValues().apply {
                            put(MediaStore.MediaColumns.IS_PENDING, 0)
                        }
                        resolver.update(itemUri, doneValues, null, null)
                        writtenCount++
                    } catch (e: Exception) {
                        resolver.delete(itemUri, null, null)
                        throw e
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val projectDir = File(downloadsDir, relativeRoot)
                val canonicalRoot = projectDir.canonicalFile
                if (!projectDir.exists()) projectDir.mkdirs()

                for (file in scaffolded) {
                    val safeRel = sanitizeRelativePath(file.path) ?: continue
                    val target = File(projectDir, safeRel)
                    val canonicalTarget = target.canonicalFile
                    if (!canonicalTarget.path.startsWith(canonicalRoot.path + File.separator)) {
                        continue
                    }
                    target.parentFile?.mkdirs()
                    target.writeText(file.content, Charsets.UTF_8)
                    writtenCount++
                }
            }

            ExportResult(
                projectSlug = slug,
                downloadsRelativeRoot = "Downloads/$relativeRoot",
                exportedFileCount = writtenCount,
                scriptPathRelative = "Downloads/$relativeRoot/build-apk.sh",
                scriptTermuxPath = "\$HOME/storage/downloads/$relativeRoot/build-apk.sh"
            )
        }
    }

    suspend fun launchGradleBuildInTermux(
        context: Context,
        projectTitle: String,
        files: List<GeneratedProjectFile>
    ): LaunchOutcome {
        val exportResult = exportProjectToDownloads(context, projectTitle, files)
            .getOrElse { err ->
                return LaunchOutcome.ExportFailed(
                    err.localizedMessage ?: "Ошибка экспорта проекта в Downloads"
                )
            }

        val buildCommand = "bash \"${exportResult.scriptTermuxPath}\"; echo ''; read -n 1 -s -r -p 'Нажмите любую клавишу...'"
        copyToClipboard(context, "AI Studio Gradle Command", buildCommand)

        if (!isTermuxInstalled(context)) {
            return LaunchOutcome.TermuxNotInstalled(
                export = exportResult,
                setupCommand = SETUP_COMMAND
            )
        }

        val runIntent = Intent(TERMUX_RUN_COMMAND_ACTION).apply {
            setClassName(TERMUX_PACKAGE, TERMUX_RUN_COMMAND_SERVICE)
            component = ComponentName(TERMUX_PACKAGE, TERMUX_RUN_COMMAND_SERVICE)
            putExtra(EXTRA_COMMAND_PATH, TERMUX_BASH_PATH)
            putExtra(EXTRA_ARGUMENTS, arrayOf("-lc", buildCommand))
            putExtra(EXTRA_WORKDIR, TERMUX_HOME_PATH)
            putExtra(EXTRA_BACKGROUND, false)
            putExtra(EXTRA_SESSION_ACTION, "0")
        }

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(runIntent)
            } else {
                context.startService(runIntent)
            }
            LaunchOutcome.Launched(export = exportResult, commandCopied = buildCommand)
        } catch (sec: SecurityException) {
            openTermuxAppFallback(context)
            LaunchOutcome.PermissionOrExternalAppsBlocked(
                export = exportResult,
                buildCommand = buildCommand,
                setupCommand = SETUP_COMMAND,
                reason = sec.localizedMessage ?: "Разрешите allow-external-apps = true в Termux"
            )
        } catch (e: Exception) {
            // Try fallback startService / open Termux app so the user already has the command in clipboard
            val fallbackStarted = runCatching { context.startService(runIntent) }.isSuccess
            if (fallbackStarted) {
                LaunchOutcome.Launched(export = exportResult, commandCopied = buildCommand)
            } else {
                openTermuxAppFallback(context)
                LaunchOutcome.PermissionOrExternalAppsBlocked(
                    export = exportResult,
                    buildCommand = buildCommand,
                    setupCommand = SETUP_COMMAND,
                    reason = e.localizedMessage ?: "Откройте Termux и вставьте скопированную команду сборки"
                )
            }
        }
    }

    fun openTermuxAppFallback(context: Context): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(TERMUX_PACKAGE)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?: return false
        return runCatching {
            context.startActivity(launchIntent)
        }.isSuccess
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
