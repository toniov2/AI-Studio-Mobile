package com.example.ui

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.PixelPlaySegmentedPillSwitch
import com.example.ui.theme.StudioFrostedChromeBackdrop
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberMorphingCornerShape
import com.example.ui.theme.rememberNeighborBounceState
import kotlinx.coroutines.delay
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
    val strings = LocalStudioStrings.current
    val blurEnabled = userPreferences.ambientBlurEnabled
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var copiedFeedback by remember { mutableStateOf(false) }
    val languages = CodeLanguage.entries
    val currentLanguage = languages[selectedTab]
    val headerBounce = rememberNeighborBounceState()

    LaunchedEffect(copiedFeedback) {
        if (copiedFeedback) {
            delay(1600L)
            copiedFeedback = false
        }
    }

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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = ExpressiveShapes.Squircle,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        size = 42.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.codeExportTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            ExpressiveBetaBadge(label = strings.betaNoticeChip)
                        }
                        Text(
                            text = strings.codeExportSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        runCatching {
                            val intent = LocalMediaCache.createTextShareIntent(
                                subject = "AI Studio (${currentLanguage.label})",
                                content = snippet
                            )
                            context.startActivity(Intent.createChooser(intent, strings.shareCode))
                        }.onFailure {
                            onCopyMessage(strings.shareCode)
                        }
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .neighborBounce(headerBounce, 0)
                        .testTag("share_exported_code_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.shareCode,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                ExpressiveMorphButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(snippet))
                        copiedFeedback = true
                        onCopyMessage("${strings.copied}: ${currentLanguage.label}")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .neighborBounce(headerBounce, 1)
                        .testTag("copy_exported_code_button")
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copiedFeedback) strings.copied else strings.copyCode,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = languages.map { it.label },
                selectedIndex = selectedTab,
                onSelectIndex = { selectedTab = it },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                height = 48.dp
            )

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD,
                shape = RoundedCornerShape(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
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
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboard = LocalClipboardManager.current
    var newFieldName by remember { mutableStateOf("") }
    var newFieldDesc by remember { mutableStateOf("") }
    var newFieldType by remember { mutableStateOf(JsonFieldType.STRING) }
    var newFieldRequired by remember { mutableStateOf(true) }
    val templateBounce = rememberNeighborBounceState()
    val typeBounce = rememberNeighborBounceState()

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = ExpressiveShapes.GemDiamond,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        size = 42.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DataObject,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Text(
                        text = strings.schemaTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = {
                        val jsonPreview = buildSchemaJsonPreview(schemaFields)
                        clipboard.setText(AnnotatedString(jsonPreview))
                        onCopySchema?.invoke(strings.copied)
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .expressivePress()
                        .testTag("copy_json_schema_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "JSON",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = strings.schemaTemplatesLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DEFAULT_JSON_SCHEMA_TEMPLATES.forEachIndexed { idx, tpl ->
                        Surface(
                            onClick = { onApplyTemplate(tpl) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .neighborBounce(templateBounce, idx)
                        ) {
                            Text(
                                text = tpl.title,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = "JSON (${schemaFields.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                schemaFields.forEach { field ->
                    val cardShape = rememberMorphingCornerShape(
                        selected = field.required,
                        unselectedRadius = 14.dp,
                        selectedRadius = 20.dp
                    )
                    Surface(
                        shape = cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.dp,
                            if (field.required) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FlowRow(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = field.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    ) {
                                        Text(
                                            text = strings.jsonFieldTypeLabel(field.type),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = { onToggleFieldRequired(field.id) },
                                        shape = CircleShape,
                                        color = if (field.required) {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                        modifier = Modifier
                                            .align(Alignment.CenterVertically)
                                            .minimumInteractiveComponentSize()
                                            .expressivePress()
                                    ) {
                                        Text(
                                            text = if (field.required) "required" else "optional",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (field.required) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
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
                                IconButton(
                                    onClick = { onRemoveField(field.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = strings.delete
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = strings.schemaAddFieldTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                OutlinedTextField(
                    value = newFieldName,
                    onValueChange = { newFieldName = it.replace(" ", "_").take(40) },
                    label = { Text(strings.schemaFieldNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newFieldDesc,
                    onValueChange = { newFieldDesc = it.take(120) },
                    label = { Text(strings.schemaFieldDescHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JsonFieldType.entries.forEachIndexed { idx, t ->
                        val isSelected = newFieldType == t
                        Surface(
                            onClick = { newFieldType = t },
                            shape = CircleShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .neighborBounce(typeBounce, idx)
                        ) {
                            Text(
                                text = strings.jsonFieldTypeLabel(t),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { newFieldRequired = !newFieldRequired }
                            .padding(end = 8.dp)
                    ) {
                        Checkbox(
                            checked = newFieldRequired,
                            onCheckedChange = { newFieldRequired = it }
                        )
                        Text(
                            text = strings.schemaRequiredField,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ExpressiveMorphButton(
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
                        enabled = newFieldName.trim().isNotEmpty(),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.schemaAddFieldBtn,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.End)
                    .minimumInteractiveComponentSize()
                    .expressivePress()
            ) {
                Text(
                    text = strings.done,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                )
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
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val highResBitmap by produceState(initialValue = bitmap, key1 = sourceFile?.absolutePath) {
        if (sourceFile != null) {
            LocalMediaCache.loadBitmapFromFile(sourceFile, maxDimension = 1600)?.let { value = it }
        }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val animatedScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = StudioMotion.snappySpring(),
        label = "fullscreenZoomScale"
    )
    val bottomBounce = rememberNeighborBounceState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Image(
                bitmap = highResBitmap.asImageBitmap(),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            if (newScale > 1.02f) {
                                offsetX = (offsetX + pan.x).coerceIn(-900f, 900f)
                                offsetY = (offsetY + pan.y).coerceIn(-1200f, 1200f)
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.15f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.25f
                                }
                            }
                        )
                    }
                    .graphicsLayer {
                        scaleX = animatedScale
                        scaleY = animatedScale
                        translationX = offsetX
                        translationY = offsetY
                    }
            )

            // Frosted floating top pill
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .clip(CircleShape)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    StudioFrostedChromeBackdrop(
                        enabled = blurEnabled,
                        baseColor = Color(0xFF101318).copy(alpha = 0.85f),
                        style = FrostedSurfaceStyle.FLOATING_PILL,
                        shape = CircleShape,
                        modifier = Modifier.matchParentSize()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (scale > 1.05f) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "${(scale * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.close,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = scale <= 1.04f,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF12151C).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = strings.fullscreenZoomHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sourceFile != null) {
                        Surface(
                            onClick = {
                                scope.launch {
                                    val res = LocalMediaCache.saveToGallery(
                                        context = context,
                                        sourceFile = sourceFile,
                                        displayName = "AI_Studio_${System.currentTimeMillis()}.jpg"
                                    )
                                    res.onSuccess {
                                        onNotify(strings.fullscreenSave)
                                    }.onFailure { err ->
                                        onNotify(err.localizedMessage ?: strings.fullscreenSave)
                                    }
                                }
                            },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .neighborBounce(bottomBounce, 0)
                        ) {
                            Box {
                                StudioFrostedChromeBackdrop(
                                    enabled = blurEnabled,
                                    baseColor = Color(0xFF161A22).copy(alpha = 0.84f),
                                    style = FrostedSurfaceStyle.FLOATING_PILL,
                                    shape = CircleShape,
                                    modifier = Modifier.matchParentSize()
                                )
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Download,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.save,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                try {
                                    val intent = LocalMediaCache.createShareIntent(context, sourceFile)
                                    context.startActivity(Intent.createChooser(intent, strings.fullscreenShare))
                                } catch (e: Exception) {
                                    onNotify(e.localizedMessage ?: strings.fullscreenShare)
                                }
                            },
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .neighborBounce(bottomBounce, 1)
                        ) {
                            Box {
                                StudioFrostedChromeBackdrop(
                                    enabled = blurEnabled,
                                    baseColor = Color(0xFF161A22).copy(alpha = 0.84f),
                                    style = FrostedSurfaceStyle.FLOATING_PILL,
                                    shape = CircleShape,
                                    modifier = Modifier.matchParentSize()
                                )
                                Row(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = strings.fullscreenShare,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    ExpressiveMorphButton(
                        onClick = {
                            onEditInImageMode()
                            onDismiss()
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .height(48.dp)
                            .neighborBounce(bottomBounce, 2)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI Edit",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
