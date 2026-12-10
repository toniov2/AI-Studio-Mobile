package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import android.text.format.Formatter
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ViewCompact
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.StudioUserPreferences
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.ui.theme.ThemeMode
import com.google.firebase.auth.FirebaseUser
import java.util.Locale

private val MAX_TOKEN_PRESETS = listOf(1024, 2048, 4096, 8192)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunSettingsSheet(
    config: StudioWorkspaceConfig,
    themeMode: ThemeMode,
    fewShotCount: Int = 0,
    customFunctionsCount: Int = 0,
    onOpenFewShotSheet: () -> Unit = {},
    onOpenFunctionsSheet: () -> Unit = {},
    onSelectRunMode: (StudioRunMode) -> Unit,
    onSelectCompareModel: (StudioModelOption) -> Unit,
    onSelectImageModel: (StudioImageModelOption) -> Unit,
    onSelectAspectRatio: (StudioAspectRatio) -> Unit,
    onSelectImageResolution: (StudioImageResolution) -> Unit,
    onSelectImageStyle: (StudioImageStylePreset) -> Unit = {},
    onChangeImageNegativeHint: (String) -> Unit = {},
    onOpenSchemaBuilder: () -> Unit,
    onSelectModel: (StudioModelOption) -> Unit,
    onSelectThinking: (StudioThinkingLevel) -> Unit,
    onToggleIncludeThoughts: (Boolean) -> Unit,
    onToggleGoogleSearch: (Boolean) -> Unit,
    onToggleUrlContext: (Boolean) -> Unit,
    onToggleCodeExecution: (Boolean) -> Unit,
    onToggleFunctionCalling: (Boolean) -> Unit = {},
    onChangeTemperature: (Double) -> Unit,
    onChangeTopP: (Double) -> Unit,
    onChangeMaxOutputTokens: (Int) -> Unit,
    onChangeStopSequences: (String) -> Unit,
    onChangeSafetyPreset: (StudioSafetyPreset) -> Unit,
    onChangeSystemInstruction: (String) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onSaveAsPresetClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        RunSettingsPanelContent(
            config = config,
            themeMode = themeMode,
            isDockedInspector = false,
            fewShotCount = fewShotCount,
            customFunctionsCount = customFunctionsCount,
            onOpenFewShotSheet = onOpenFewShotSheet,
            onOpenFunctionsSheet = onOpenFunctionsSheet,
            onSelectRunMode = onSelectRunMode,
            onSelectCompareModel = onSelectCompareModel,
            onSelectImageModel = onSelectImageModel,
            onSelectAspectRatio = onSelectAspectRatio,
            onSelectImageResolution = onSelectImageResolution,
            onSelectImageStyle = onSelectImageStyle,
            onChangeImageNegativeHint = onChangeImageNegativeHint,
            onOpenSchemaBuilder = onOpenSchemaBuilder,
            onSelectModel = onSelectModel,
            onSelectThinking = onSelectThinking,
            onToggleIncludeThoughts = onToggleIncludeThoughts,
            onToggleGoogleSearch = onToggleGoogleSearch,
            onToggleUrlContext = onToggleUrlContext,
            onToggleCodeExecution = onToggleCodeExecution,
            onToggleFunctionCalling = onToggleFunctionCalling,
            onChangeTemperature = onChangeTemperature,
            onChangeTopP = onChangeTopP,
            onChangeMaxOutputTokens = onChangeMaxOutputTokens,
            onChangeStopSequences = onChangeStopSequences,
            onChangeSafetyPreset = onChangeSafetyPreset,
            onChangeSystemInstruction = onChangeSystemInstruction,
            onChangeThemeMode = onChangeThemeMode,
            onSaveAsPresetClick = onSaveAsPresetClick,
            onCloseInspector = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RunSettingsPanelContent(
    config: StudioWorkspaceConfig,
    themeMode: ThemeMode,
    isDockedInspector: Boolean,
    fewShotCount: Int = 0,
    customFunctionsCount: Int = 0,
    onOpenFewShotSheet: () -> Unit = {},
    onOpenFunctionsSheet: () -> Unit = {},
    onSelectRunMode: (StudioRunMode) -> Unit,
    onSelectCompareModel: (StudioModelOption) -> Unit,
    onSelectImageModel: (StudioImageModelOption) -> Unit,
    onSelectAspectRatio: (StudioAspectRatio) -> Unit,
    onSelectImageResolution: (StudioImageResolution) -> Unit,
    onSelectImageStyle: (StudioImageStylePreset) -> Unit = {},
    onChangeImageNegativeHint: (String) -> Unit = {},
    onOpenSchemaBuilder: () -> Unit,
    onSelectModel: (StudioModelOption) -> Unit,
    onSelectThinking: (StudioThinkingLevel) -> Unit,
    onToggleIncludeThoughts: (Boolean) -> Unit,
    onToggleGoogleSearch: (Boolean) -> Unit,
    onToggleUrlContext: (Boolean) -> Unit,
    onToggleCodeExecution: (Boolean) -> Unit,
    onToggleFunctionCalling: (Boolean) -> Unit = {},
    onChangeTemperature: (Double) -> Unit,
    onChangeTopP: (Double) -> Unit,
    onChangeMaxOutputTokens: (Int) -> Unit,
    onChangeStopSequences: (String) -> Unit,
    onChangeSafetyPreset: (StudioSafetyPreset) -> Unit,
    onChangeSystemInstruction: (String) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onSaveAsPresetClick: () -> Unit,
    onCloseInspector: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isDockedInspector) 16.dp else 20.dp, vertical = if (isDockedInspector) 14.dp else 4.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.run_settings),
                    style = if (isDockedInspector) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onSaveAsPresetClick,
                    modifier = Modifier.testTag("save_preset_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isDockedInspector) "Пресет" else stringResource(R.string.save_preset))
                }
                if (isDockedInspector) {
                    IconButton(onClick = onCloseInspector, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Скрыть панель настроек"
                        )
                    }
                }
            }
        }

        // Run Mode
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Режим генерации",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioRunMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.runMode == mode,
                        onClick = { onSelectRunMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }

            if (config.runMode == StudioRunMode.COMPARE) {
                Text(
                    text = "Модель B для сравнения A/B",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioModelOption.entries.forEach { opt ->
                        FilterChip(
                            selected = config.compareModel == opt,
                            onClick = { onSelectCompareModel(opt) },
                            label = { Text(opt.shortBadge) }
                        )
                    }
                }
            }

            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                OutlinedButton(onClick = onOpenSchemaBuilder) {
                    Text("Настроить JSON-схему (${config.schemaFields.size} пол.)")
                }
            }

            if (config.runMode == StudioRunMode.IMAGE_GEN) {
                Text(
                    text = "Модель генерации изображений",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioImageModelOption.entries.forEach { imgOpt ->
                        FilterChip(
                            selected = config.imageModel == imgOpt,
                            onClick = { onSelectImageModel(imgOpt) },
                            label = { Text(imgOpt.displayName) }
                        )
                    }
                }
                Text(
                    text = "Формат и разрешение (1K / 2K / 4K)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = config.aspectRatio == ratio,
                            onClick = { onSelectAspectRatio(ratio) },
                            label = { Text(ratio.label) }
                        )
                    }
                    StudioImageResolution.entries.forEach { res ->
                        FilterChip(
                            selected = config.imageResolution == res,
                            onClick = { onSelectImageResolution(res) },
                            label = { Text(res.label) }
                        )
                    }
                }
                Text(
                    text = "Художественный стиль",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioImageStylePreset.entries.forEach { style ->
                        FilterChip(
                            selected = config.imageStylePreset == style,
                            onClick = { onSelectImageStyle(style) },
                            label = { Text(style.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = config.imageNegativeHint,
                    onValueChange = onChangeImageNegativeHint,
                    label = { Text("Исключить из кадра (Negative prompt)") },
                    placeholder = { Text("Например: без текста, водяных знаков, размытия") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Google AI Studio Tools
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Инструменты (Tools)",
                style = MaterialTheme.typography.titleSmall
            )
            if (config.runMode == StudioRunMode.STRUCTURED_JSON || config.runMode == StudioRunMode.IMAGE_GEN) {
                Text(
                    text = "Инструменты активны в режимах «Чат» и «Сравнить A/B».",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ToolToggleRow(
                icon = Icons.Outlined.Search,
                title = "Google Поиск (Grounding)",
                subtitle = "Актуальные факты из сети и кликабельные источники",
                checked = config.enableGoogleSearch,
                enabled = config.runMode == StudioRunMode.CHAT || config.runMode == StudioRunMode.COMPARE,
                onCheckedChange = onToggleGoogleSearch
            )
            ToolToggleRow(
                icon = Icons.Outlined.Link,
                title = "Контекст URL",
                subtitle = "Позволяет модели читать содержимое указанных ссылок",
                checked = config.enableUrlContext,
                enabled = config.runMode == StudioRunMode.CHAT || config.runMode == StudioRunMode.COMPARE,
                onCheckedChange = onToggleUrlContext
            )
            ToolToggleRow(
                icon = Icons.Outlined.Code,
                title = "Выполнение кода (Python)",
                subtitle = "Запуск вычислений и алгоритмов в облачной песочнице",
                checked = config.enableCodeExecution,
                enabled = config.runMode == StudioRunMode.CHAT || config.runMode == StudioRunMode.COMPARE,
                onCheckedChange = onToggleCodeExecution
            )
            ToolToggleRow(
                icon = Icons.Outlined.Functions,
                title = "Function Calling (Живые функции)",
                subtitle = "Дата/время, калькулятор, UUID, поиск по чату и свои API (${customFunctionsCount} польз.)",
                checked = config.enableFunctionCalling,
                enabled = config.runMode == StudioRunMode.CHAT || config.runMode == StudioRunMode.COMPARE,
                onCheckedChange = onToggleFunctionCalling
            )
            OutlinedButton(
                onClick = onOpenFunctionsSheet,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_functions_sheet_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Functions,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Настроить функции и инструменты")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // System Instructions & Few-Shot
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.system_instructions),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = config.systemInstruction,
                onValueChange = onChangeSystemInstruction,
                placeholder = {
                    Text(
                        text = stringResource(R.string.system_instructions_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                minLines = 2,
                maxLines = 5,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("system_instructions_input")
            )
            OutlinedButton(
                onClick = onOpenFewShotSheet,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_few_shot_sheet_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.School,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Few-Shot примеры ($fewShotCount активн.)")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Model Picker
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Модель Gemini",
                style = MaterialTheme.typography.titleSmall
            )
            StudioModelOption.entries.forEach { option ->
                val selected = option == config.model
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectModel(option) }
                        .testTag("model_option_${option.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Text(
                                text = option.modelId,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Выбрана",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Thinking Level + Include Thoughts
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Глубина размышления (Thinking Level)",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                config.model.supportedThinkingLevels.forEach { level ->
                    FilterChip(
                        selected = level == config.thinkingLevel,
                        onClick = { onSelectThinking(level) },
                        label = { Text(level.label) },
                        modifier = Modifier.testTag("thinking_${level.name.lowercase()}")
                    )
                }
            }
            ToolToggleRow(
                icon = Icons.Outlined.Psychology,
                title = "Показывать ход мыслей",
                subtitle = "Раскрывающийся блок рассуждений модели в каждом ответе",
                checked = config.includeThoughts,
                enabled = true,
                onCheckedChange = onToggleIncludeThoughts
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Temperature & Top-P
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ParameterSliderHeader(
                title = "Температура",
                valueText = String.format(Locale.US, "%.2f", config.temperature)
            )
            Slider(
                value = config.temperature.toFloat(),
                onValueChange = { onChangeTemperature(it.toDouble()) },
                valueRange = 0f..2f,
                steps = 19
            )

            ParameterSliderHeader(
                title = "Top-P (разнообразие выборки)",
                valueText = String.format(Locale.US, "%.2f", config.topP)
            )
            Slider(
                value = config.topP.toFloat(),
                onValueChange = { onChangeTopP(it.toDouble()) },
                valueRange = 0.05f..1f,
                steps = 18
            )
        }

        // Max Output Tokens
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Максимум выходных токенов (${config.maxOutputTokens})",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MAX_TOKEN_PRESETS.forEach { presetTokens ->
                    FilterChip(
                        selected = config.maxOutputTokens == presetTokens,
                        onClick = { onChangeMaxOutputTokens(presetTokens) },
                        label = { Text("$presetTokens") }
                    )
                }
            }
        }

        // Stop Sequences
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Stop Sequences (через запятую, до 5)",
                style = MaterialTheme.typography.titleSmall
            )
            OutlinedTextField(
                value = config.stopSequencesInput,
                onValueChange = onChangeStopSequences,
                placeholder = { Text("Например: END, ###") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Safety Settings
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Фильтры безопасности (Safety)",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioSafetyPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = config.safetyPreset == preset,
                        onClick = { onChangeSafetyPreset(preset) },
                        label = { Text(preset.label) }
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Theme selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Тема оформления",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val icon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                        ThemeMode.LIGHT -> Icons.Outlined.LightMode
                        ThemeMode.DARK -> Icons.Outlined.DarkMode
                    }
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onChangeThemeMode(mode) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
private fun ParameterSliderHeader(
    title: String,
    valueText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ToolToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked && enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked && enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        }
    }
}

@Composable
fun EditMessageDialog(
    initialText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initialText) { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить сообщение") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ответы ниже этого сообщения будут обновлены с новым запросом.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(8000) },
                    minLines = 3,
                    maxLines = 7,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = text.trim().isNotEmpty()
            ) {
                Text("Переотправить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun SavePresetDialog(
    onConfirm: (title: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Сохранить пресет") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Название пресета") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(400) },
                    label = { Text("Краткое описание (необязательно)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, description) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun RenameSessionDialog(
    initialTitle: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Переименовать чат") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(160) },
                label = { Text("Название чата") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountProfileDialog(
    user: FirebaseUser?,
    themeMode: ThemeMode,
    userPreferences: StudioUserPreferences = StudioUserPreferences(),
    totalSessionsCount: Int = 0,
    activeMessagesCount: Int = 0,
    mediaCacheSizeBytes: Long = 0L,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onChangeTtsSpeed: (Float) -> Unit = {},
    onToggleAutoSpeak: (Boolean) -> Unit = {},
    onToggleHaptics: (Boolean) -> Unit = {},
    onToggleCompactDensity: (Boolean) -> Unit = {},
    onClearMediaCache: () -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val ttsPresets = listOf(0.8f to "0.8×", 1.0f to "1.0×", 1.25f to "1.25×", 1.5f to "1.5×")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Профиль и Настройки студии") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val photoUrl = user?.photoUrl
                    if (photoUrl != null) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Аватар пользователя",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (user?.displayName?.firstOrNull() ?: user?.email?.firstOrNull() ?: 'G')
                                    .uppercaseChar().toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = user?.displayName?.takeIf { it.isNotBlank() } ?: "Пользователь Google",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = user?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Чатов в облаке: $totalSessionsCount • В этом чате: $activeMessagesCount • Кеш: ${Formatter.formatShortFileSize(context, mediaCacheSizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "Тема приложения",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onChangeThemeMode(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }

                Text(
                    text = "Скорость озвучки (TTS)",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ttsPresets.forEach { (speedVal, label) ->
                        FilterChip(
                            selected = kotlin.math.abs(userPreferences.ttsSpeed - speedVal) < 0.08f,
                            onClick = { onChangeTtsSpeed(speedVal) },
                            label = { Text(label, style = MaterialTheme.typography.bodySmall) }
                        )
                    }
                }

                ToolToggleRow(
                    icon = Icons.Outlined.Speed,
                    title = "Авто-озвучка ответов",
                    subtitle = "Автоматически зачитывать новые ответы AI",
                    checked = userPreferences.autoSpeakReplies,
                    enabled = true,
                    onCheckedChange = onToggleAutoSpeak
                )
                ToolToggleRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Тактильный отклик",
                    subtitle = "Легкая вибрация при отправке и действиях",
                    checked = userPreferences.hapticsEnabled,
                    enabled = true,
                    onCheckedChange = onToggleHaptics
                )
                ToolToggleRow(
                    icon = Icons.Outlined.ViewCompact,
                    title = "Компактный режим ленты",
                    subtitle = "Больше текста на экране за счет меньших отступов",
                    checked = userPreferences.compactDensity,
                    enabled = true,
                    onCheckedChange = onToggleCompactDensity
                )

                OutlinedButton(
                    onClick = onClearMediaCache,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_media_cache_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CleaningServices,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Очистить локальный кеш медиа")
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.sign_out))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}
