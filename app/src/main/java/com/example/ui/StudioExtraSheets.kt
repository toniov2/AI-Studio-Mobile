package com.example.ui

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CodeLanguage
import com.example.data.CodeSnippetGenerator
import com.example.data.StudioUserPreferences
import com.example.media.LocalMediaCache
import com.example.model.DEFAULT_JSON_SCHEMA_TEMPLATES
import com.example.model.JsonFieldType
import com.example.model.JsonSchemaField
import com.example.model.JsonSchemaTemplate
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeExportSheet(
    config: StudioWorkspaceConfig,
    samplePrompt: String,
    userPreferences: StudioUserPreferences = StudioUserPreferences(),
    onCopyMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val languages = CodeLanguage.entries
    val currentLanguage = languages[selectedTab]

    val snippet = remember(config, samplePrompt, currentLanguage, userPreferences) {
        CodeSnippetGenerator.generate(
            language = currentLanguage,
            config = config.toCodeExportConfig(userPreferences),
            samplePrompt = samplePrompt
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Экспорт кода",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            runCatching {
                                val intent = LocalMediaCache.createTextShareIntent(
                                    subject = "AI Studio (${currentLanguage.label})",
                                    content = snippet
                                )
                                context.startActivity(Intent.createChooser(intent, "Поделиться кодом"))
                            }.onFailure {
                                onCopyMessage("Не удалось открыть меню отправки")
                            }
                        },
                        modifier = Modifier.testTag("share_exported_code_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Поделиться кодом"
                        )
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(snippet))
                            onCopyMessage("Код (${currentLanguage.label}) скопирован")
                        },
                        modifier = Modifier.testTag("copy_exported_code_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Копировать")
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                languages.forEachIndexed { index, lang ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(lang.label) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                CodeBlockCard(
                    language = currentLanguage.fenceLang,
                    code = snippet
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JsonSchemaBuilderSheet(
    schemaFields: List<JsonSchemaField>,
    onApplyTemplate: (JsonSchemaTemplate) -> Unit,
    onAddField: (JsonSchemaField) -> Unit,
    onToggleFieldRequired: (String) -> Unit = {},
    onRemoveField: (String) -> Unit,
    onCopySchema: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var newFieldName by remember { mutableStateOf("") }
    var newFieldDesc by remember { mutableStateOf("") }
    var newFieldType by remember { mutableStateOf(JsonFieldType.STRING) }
    var newFieldRequired by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DataObject,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Конструктор JSON-схемы",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                OutlinedButton(
                    onClick = {
                        val jsonPreview = buildSchemaJsonPreview(schemaFields)
                        clipboard.setText(AnnotatedString(jsonPreview))
                        onCopySchema?.invoke("JSON-схема скопирована")
                    },
                    modifier = Modifier.testTag("copy_json_schema_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("JSON")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Готовые шаблоны схем",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DEFAULT_JSON_SCHEMA_TEMPLATES.forEach { tpl ->
                        FilterChip(
                            selected = false,
                            onClick = { onApplyTemplate(tpl) },
                            label = { Text(tpl.title) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Поля объекта (${schemaFields.size})",
                    style = MaterialTheme.typography.titleSmall
                )
                schemaFields.forEach { field ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = field.name,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = field.type.jsonTypeName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    TextButton(
                                        onClick = { onToggleFieldRequired(field.id) },
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text(
                                            text = if (field.required) "required" else "optional",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (field.required) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (field.description.isNotBlank()) {
                                    Text(
                                        text = field.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (schemaFields.size > 1) {
                                IconButton(onClick = { onRemoveField(field.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Удалить поле"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Добавить поле",
                    style = MaterialTheme.typography.titleSmall
                )
                OutlinedTextField(
                    value = newFieldName,
                    onValueChange = { newFieldName = it.replace(" ", "_").take(40) },
                    label = { Text("Имя поля (например: score)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newFieldDesc,
                    onValueChange = { newFieldDesc = it.take(120) },
                    label = { Text("Описание для модели") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JsonFieldType.entries.forEach { t ->
                        FilterChip(
                            selected = newFieldType == t,
                            onClick = { newFieldType = t },
                            label = { Text(t.label) }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { newFieldRequired = !newFieldRequired }
                    ) {
                        Checkbox(
                            checked = newFieldRequired,
                            onCheckedChange = { newFieldRequired = it }
                        )
                        Text("Обязательное поле", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = {
                            val clean = newFieldName.trim()
                            if (clean.isNotEmpty()) {
                                onAddField(
                                    JsonSchemaField(
                                        name = clean,
                                        type = newFieldType,
                                        description = newFieldDesc.trim(),
                                        required = newFieldRequired
                                    )
                                )
                                newFieldName = ""
                                newFieldDesc = ""
                            }
                        },
                        enabled = newFieldName.trim().isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Добавить")
                    }
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Готово")
            }
        }
    }
}

private fun buildSchemaJsonPreview(fields: List<JsonSchemaField>): String {
    val props = fields.filter { it.name.isNotBlank() }.joinToString(",\n") { f ->
        val descPart = if (f.description.isNotBlank()) ", \"description\": \"${f.description.replace("\"", "\\\"")}\"" else ""
        "    \"${f.name}\": {\"type\": \"${f.type.jsonTypeName}\"$descPart}"
    }
    val req = fields.filter { it.required && it.name.isNotBlank() }
        .joinToString(", ") { "\"${it.name}\"" }
    return """
        |{
        |  "type": "object",
        |  "properties": {
        |$props
        |  },
        |  "required": [$req]
        |}
    """.trimMargin()
}

@Composable
fun FullscreenImageDialog(
    bitmap: Bitmap,
    sourceFile: File?,
    title: String,
    onEditInImageMode: () -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Закрыть просмотр",
                        tint = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                if (sourceFile != null) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val res = LocalMediaCache.saveToGallery(
                                    context = context,
                                    sourceFile = sourceFile,
                                    displayName = "AI_Studio_${System.currentTimeMillis()}.jpg"
                                )
                                res.onSuccess {
                                    onNotify("Изображение сохранено в Галерею")
                                }.onFailure { err ->
                                    onNotify(err.localizedMessage ?: "Не удалось сохранить")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Сохранить", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = LocalMediaCache.createShareIntent(context, sourceFile)
                                context.startActivity(Intent.createChooser(intent, "Поделиться изображением"))
                            } catch (e: Exception) {
                                onNotify(e.localizedMessage ?: "Нет приложения для отправки изображения")
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Поделиться", color = Color.White)
                    }
                }

                Button(
                    onClick = {
                        onEditInImageMode()
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Править AI")
                }
            }
        }
    }
}
