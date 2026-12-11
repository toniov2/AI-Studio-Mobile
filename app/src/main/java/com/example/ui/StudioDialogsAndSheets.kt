package com.example.ui

import android.os.Build
import android.text.format.Formatter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ViewCompact
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.StudioUserPreferences
import com.example.model.ChatMessage
import com.example.model.ChatSession
import com.example.model.DictationLanguage
import com.example.model.MessageTelemetry
import com.example.model.SparkModelQuotaSpec
import com.example.model.StudioAppPlatform
import com.example.model.StudioAspectRatio
import com.example.model.StudioImageModelOption
import com.example.model.StudioImageResolution
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.model.StudioUsageStats
import com.example.security.AppCheckProviderMode
import com.example.security.collectAppCheckDiagnostics
import com.example.ui.theme.ExpressiveAmberBadge
import com.example.ui.theme.ExpressiveCoralBadge
import com.example.ui.theme.ExpressiveGreenBadge
import com.example.ui.theme.ExpressiveLavenderContainer
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveOnAmberBadge
import com.example.ui.theme.ExpressiveOnCoralBadge
import com.example.ui.theme.ExpressiveOnGreenBadge
import com.example.ui.theme.ExpressiveOnLavenderContainer
import com.example.ui.theme.ExpressiveOnPlumContainer
import com.example.ui.theme.ExpressiveOnSapphireBadge
import com.example.ui.theme.ExpressiveOnTealBadge
import com.example.ui.theme.ExpressivePlumContainer
import com.example.ui.theme.ExpressiveSapphireBadge
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.ExpressiveTealBadge
import com.example.ui.theme.PixelPlaySegmentedPillSwitch
import com.example.ui.theme.StudioMotion
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberAnimatedCounter
import com.example.ui.theme.rememberMorphingCornerShape
import com.example.ui.theme.rememberNeighborBounceState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import java.util.Locale

private val MAX_TOKEN_PRESETS = listOf(1024, 2048, 4096, 8192)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunSettingsSheet(
    config: StudioWorkspaceConfig,
    themeMode: ThemeMode,
    dynamicColorsEnabled: Boolean = true,
    ambientBlurEnabled: Boolean = true,
    dictationLanguage: DictationLanguage = DictationLanguage.AUTO,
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
    onSelectAppPlatform: (StudioAppPlatform) -> Unit = {},
    onApplyAppTemplate: (StudioAppPlatform) -> Unit = {},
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
    onToggleDynamicColors: (Boolean) -> Unit = {},
    onToggleAmbientBlur: (Boolean) -> Unit = {},
    onCycleDictationLanguage: () -> Unit = {},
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
            dynamicColorsEnabled = dynamicColorsEnabled,
            ambientBlurEnabled = ambientBlurEnabled,
            dictationLanguage = dictationLanguage,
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
            onSelectAppPlatform = onSelectAppPlatform,
            onApplyAppTemplate = onApplyAppTemplate,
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
            onToggleDynamicColors = onToggleDynamicColors,
            onToggleAmbientBlur = onToggleAmbientBlur,
            onCycleDictationLanguage = onCycleDictationLanguage,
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
    dynamicColorsEnabled: Boolean = true,
    ambientBlurEnabled: Boolean = true,
    dictationLanguage: DictationLanguage = DictationLanguage.AUTO,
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
    onSelectAppPlatform: (StudioAppPlatform) -> Unit = {},
    onApplyAppTemplate: (StudioAppPlatform) -> Unit = {},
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
    onToggleDynamicColors: (Boolean) -> Unit = {},
    onToggleAmbientBlur: (Boolean) -> Unit = {},
    onCycleDictationLanguage: () -> Unit = {},
    onSaveAsPresetClick: () -> Unit,
    onCloseInspector: () -> Unit,
    modifier: Modifier = Modifier
) {
    val runModeBounce = rememberNeighborBounceState()
    val themeBounce = rememberNeighborBounceState()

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
                StudioRunMode.entries.forEachIndexed { idx, mode ->
                    FilterChip(
                        selected = config.runMode == mode,
                        onClick = { onSelectRunMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.neighborBounce(runModeBounce, idx)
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

            if (config.runMode == StudioRunMode.APP_BUILDER) {
                Text(
                    text = "Платформа создаваемого приложения",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioAppPlatform.entries.forEach { platform ->
                        FilterChip(
                            selected = config.appPlatform == platform,
                            onClick = { onSelectAppPlatform(platform) },
                            label = { Text(platform.label) }
                        )
                    }
                }
                Text(
                    text = "${config.appPlatform.description} (${config.appPlatform.stackHint})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = {
                        onApplyAppTemplate(config.appPlatform)
                        if (!isDockedInspector) onCloseInspector()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Подставить шаблон промпта (${config.appPlatform.label})")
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
            val toolsSupported = config.runMode == StudioRunMode.CHAT ||
                config.runMode == StudioRunMode.COMPARE ||
                config.runMode == StudioRunMode.APP_BUILDER
            if (!toolsSupported) {
                Text(
                    text = "Инструменты активны в режимах «Чат», «Приложения» и «Сравнить A/B».",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ToolToggleRow(
                icon = Icons.Outlined.Search,
                title = "Google Поиск (Grounding)",
                subtitle = "Актуальные факты из сети и кликабельные источники",
                checked = config.enableGoogleSearch,
                enabled = toolsSupported,
                onCheckedChange = onToggleGoogleSearch
            )
            ToolToggleRow(
                icon = Icons.Outlined.Link,
                title = "Контекст URL",
                subtitle = "Позволяет модели читать содержимое указанных ссылок",
                checked = config.enableUrlContext,
                enabled = toolsSupported,
                onCheckedChange = onToggleUrlContext
            )
            ToolToggleRow(
                icon = Icons.Outlined.Code,
                title = "Выполнение кода (Python)",
                subtitle = "Запуск вычислений и алгоритмов в облачной песочнице",
                checked = config.enableCodeExecution,
                enabled = toolsSupported,
                onCheckedChange = onToggleCodeExecution
            )
            ToolToggleRow(
                icon = Icons.Outlined.Functions,
                title = "Function Calling (Живые функции)",
                subtitle = "Дата/время, калькулятор, UUID, поиск по чату и свои API (${customFunctionsCount} польз.)",
                checked = config.enableFunctionCalling,
                enabled = toolsSupported,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Модель Gemini",
                    style = MaterialTheme.typography.titleSmall
                )
                Surface(
                    shape = ExpressiveShapes.Pill,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "Тариф: Бесплатный (Spark)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            StudioModelOption.entries.forEach { option ->
                val selected = option == config.model
                val cardShape = rememberMorphingCornerShape(
                    selected = selected,
                    unselectedRadius = 14.dp,
                    selectedRadius = 22.dp
                )
                Surface(
                    shape = cardShape,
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
                        .expressivePress()
                        .clip(cardShape)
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
                                Surface(
                                    shape = ExpressiveShapes.Pill,
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "Без подписки",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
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
                ThemeMode.entries.forEachIndexed { idx, mode ->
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
                        modifier = Modifier
                            .neighborBounce(themeBounce, idx)
                            .testTag("theme_${mode.name.lowercase()}")
                    )
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ToolToggleRow(
                    icon = Icons.Outlined.Palette,
                    title = "Системные цвета (Android 17)",
                    subtitle = "Динамическая палитра из обоев системы (Material You)",
                    checked = dynamicColorsEnabled,
                    enabled = true,
                    onCheckedChange = onToggleDynamicColors
                )
            }
            ToolToggleRow(
                icon = Icons.Outlined.BlurOn,
                title = "Эффект стекла и Aurora Blur",
                subtitle = "Живое размытие фона и полупрозрачные панели",
                checked = ambientBlurEnabled,
                enabled = true,
                onCheckedChange = onToggleAmbientBlur
            )
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onCycleDictationLanguage)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Язык голосовой диктовки", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "Нажмите для смены: AUTO / RU / EN",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = ExpressiveShapes.Pill,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = dictationLanguage.shortBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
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
    val cardColor by animateColorAsState(
        targetValue = if (checked && enabled) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "toolRowColor"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (checked && enabled) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        label = "toolBadgeBg"
    )
    val badgeTint by animateColorAsState(
        targetValue = if (checked && enabled) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "toolBadgeTint"
    )

    Surface(
        shape = ExpressiveShapes.SettingsCard,
        color = cardColor,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress(enabled = enabled)
            .clip(ExpressiveShapes.SettingsCard)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = badgeBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountProfileDialog(
    user: FirebaseUser?,
    themeMode: ThemeMode,
    userPreferences: StudioUserPreferences = StudioUserPreferences(),
    usageStats: StudioUsageStats = StudioUsageStats(),
    activeModelId: String = StudioModelOption.GEMINI_4_HYDROGEN.modelId,
    totalSessionsCount: Int = 0,
    activeMessagesCount: Int = 0,
    mediaCacheSizeBytes: Long = 0L,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColors: (Boolean) -> Unit = {},
    onToggleAmbientBlur: (Boolean) -> Unit = {},
    onCycleDictationLanguage: () -> Unit = {},
    onChangeTtsSpeed: (Float) -> Unit = {},
    onToggleAutoSpeak: (Boolean) -> Unit = {},
    onToggleHaptics: (Boolean) -> Unit = {},
    onToggleCompactDensity: (Boolean) -> Unit = {},
    onClearMediaCache: () -> Unit = {},
    onSwitchOrAddAccount: () -> Unit = {},
    onRemoveSavedAccount: (String) -> Unit = {},
    onResetUsageStats: () -> Unit = {},
    onRefreshAppCheck: suspend () -> Result<String> = { Result.success("") },
    onChangeAppCheckMode: (AppCheckProviderMode) -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ttsPresets = listOf(0.8f to "0.8×", 1.0f to "1.0×", 1.25f to "1.25×", 1.5f to "1.5×")
    val headerBounce = rememberNeighborBounceState()
    val themeBounce = rememberNeighborBounceState()
    val ttsBounce = rememberNeighborBounceState()

    var diagRevision by remember { mutableIntStateOf(0) }
    val appCheckDiag = remember(diagRevision) { collectAppCheckDiagnostics(context) }
    var isRefreshingToken by remember { mutableStateOf(false) }
    var refreshFeedback by remember { mutableStateOf<String?>(null) }

    var accountExpanded by remember { mutableStateOf(true) }
    var quotaExpanded by remember { mutableStateOf(true) }
    var appearanceExpanded by remember { mutableStateOf(true) }
    var voiceExpanded by remember { mutableStateOf(false) }
    var securityExpanded by remember { mutableStateOf(false) }
    var storageExpanded by remember { mutableStateOf(false) }

    val activeQuotaSpec = remember(activeModelId) { SparkModelQuotaSpec.forModelId(activeModelId) }
    val usedTodayForModel = usageStats.requestsByModel[activeModelId] ?: 0
    val remainingRpd = usageStats.remainingRpdEstimate(activeModelId)
    val animatedRemainingRpd = rememberAnimatedCounter(remainingRpd)
    val animatedTokensToday = rememberAnimatedCounter(usageStats.tokensToday.coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
    val remainingRpm = usageStats.remainingRpmEstimate(activeModelId)
    val targetRatio = (remainingRpd.toFloat() / activeQuotaSpec.rpdLimit.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = targetRatio,
        animationSpec = StudioMotion.gentleSpatialSpring(),
        label = "accountQuotaRatio"
    )
    val otherSavedAccounts = remember(userPreferences.savedAccounts, user?.uid) {
        userPreferences.savedAccounts.filterNot { it.uid == user?.uid }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // PixelPlay Settings Header: Circular Back Button + Display Title + Sign Out Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(40.dp)
                            .neighborBounce(headerBounce, 0)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Закрыть настройки",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "Настройки",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    onClick = onSignOut,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .neighborBounce(headerBounce, 1)
                        .testTag("sign_out_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.sign_out),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // 1. Account & Cloud Sync Card (Sapphire tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.CloudSync,
                badgeContainerColor = ExpressiveSapphireBadge,
                badgeContentColor = ExpressiveOnSapphireBadge,
                title = user?.displayName?.takeIf { it.isNotBlank() } ?: "Аккаунт и облако",
                subtitle = "${user?.email ?: "Google"} • чатов: $totalSessionsCount",
                expanded = accountExpanded,
                onToggleExpand = { accountExpanded = !accountExpanded }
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
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (user?.displayName?.firstOrNull() ?: user?.email?.firstOrNull() ?: 'G')
                                    .uppercaseChar().toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Синхронизация активна",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Чатов в облаке: $totalSessionsCount • Сообщений: $activeMessagesCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (otherSavedAccounts.isNotEmpty()) {
                    otherSavedAccounts.forEach { acc ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .expressivePress()
                                .clip(CircleShape)
                                .clickable(onClick = onSwitchOrAddAccount)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (acc.displayName.firstOrNull() ?: acc.email.firstOrNull() ?: 'G')
                                            .uppercaseChar().toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = acc.displayName.ifBlank { acc.email },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (acc.email.isNotBlank()) {
                                        Text(
                                            text = acc.email,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveSavedAccount(acc.uid) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("remove_saved_account_${acc.uid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Убрать аккаунт из списка",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    onClick = onSwitchOrAddAccount,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                        .testTag("switch_google_account_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Добавить / сменить Google аккаунт",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 2. Spark Quota Card (Teal tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.AutoAwesome,
                badgeContainerColor = ExpressiveTealBadge,
                badgeContentColor = ExpressiveOnTealBadge,
                title = "Лимиты Spark (Бесплатно)",
                subtitle = "Осталось: $animatedRemainingRpd/${activeQuotaSpec.rpdLimit} RPD • RPM: $remainingRpm/${activeQuotaSpec.rpmLimit}",
                expanded = quotaExpanded,
                onToggleExpand = { quotaExpanded = !quotaExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeQuotaSpec.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        onClick = onResetUsageStats,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.testTag("reset_usage_stats_button")
                    ) {
                        Text(
                            text = "Сброс",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Запросов сегодня ($usedTodayForModel исп.)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$animatedRemainingRpd / ${activeQuotaSpec.rpdLimit}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (targetRatio < 0.2f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (targetRatio < 0.2f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "В минуту: $remainingRpm/${activeQuotaSpec.rpmLimit} RPM",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Токенов: $animatedTokensToday",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3. Appearance & Android 17 Card (Plum tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.Palette,
                badgeContainerColor = ExpressivePlumContainer,
                badgeContentColor = ExpressiveOnPlumContainer,
                title = "Оформление и Android 17",
                subtitle = "${themeMode.label} • Material You ${if (userPreferences.dynamicColorsEnabled) "Вкл" else "Выкл"} • Blur",
                expanded = appearanceExpanded,
                onToggleExpand = { appearanceExpanded = !appearanceExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        val selected = themeMode == mode
                        Surface(
                            onClick = { onChangeThemeMode(mode) },
                            shape = CircleShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .weight(1f)
                                .neighborBounce(themeBounce, idx)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ToolToggleRow(
                        icon = Icons.Outlined.Palette,
                        title = "Системные цвета (Android 17)",
                        subtitle = "Динамическая палитра из обоев системы",
                        checked = userPreferences.dynamicColorsEnabled,
                        enabled = true,
                        onCheckedChange = onToggleDynamicColors
                    )
                }
                ToolToggleRow(
                    icon = Icons.Outlined.BlurOn,
                    title = "Эффект стекла и Aurora Blur",
                    subtitle = "Живое размытие фона и полупрозрачные бары",
                    checked = userPreferences.ambientBlurEnabled,
                    enabled = true,
                    onCheckedChange = onToggleAmbientBlur
                )
                ToolToggleRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Тактильный отклик",
                    subtitle = "Легкая вибрация при отправке и жестах",
                    checked = userPreferences.hapticsEnabled,
                    enabled = true,
                    onCheckedChange = onToggleHaptics
                )
                ToolToggleRow(
                    icon = Icons.Outlined.ViewCompact,
                    title = "Компактный режим ленты",
                    subtitle = "Больше текста на экране",
                    checked = userPreferences.compactDensity,
                    enabled = true,
                    onCheckedChange = onToggleCompactDensity
                )
            }

            // 4. Voice, TTS & Playback Card (Green tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.AutoMirrored.Outlined.VolumeUp,
                badgeContainerColor = ExpressiveGreenBadge,
                badgeContentColor = ExpressiveOnGreenBadge,
                title = "Голос и озвучка (TTS)",
                subtitle = "Диктовка: ${userPreferences.dictationLanguage.shortBadge} • Скорость: ${userPreferences.ttsSpeed}×",
                expanded = voiceExpanded,
                onToggleExpand = { voiceExpanded = !voiceExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ttsPresets.forEachIndexed { idx, (speedVal, label) ->
                        val selected = kotlin.math.abs(userPreferences.ttsSpeed - speedVal) < 0.08f
                        Surface(
                            onClick = { onChangeTtsSpeed(speedVal) },
                            shape = CircleShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .weight(1f)
                                .neighborBounce(ttsBounce, idx)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Surface(
                    onClick = onCycleDictationLanguage,
                    shape = ExpressiveShapes.SettingsCard,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Язык диктовки речи", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Нажмите для смены: ${userPreferences.dictationLanguage.displayLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = userPreferences.dictationLanguage.shortBadge,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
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
            }

            // 5. App Check Stability Card (Amber tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.VerifiedUser,
                badgeContainerColor = ExpressiveAmberBadge,
                badgeContentColor = ExpressiveOnAmberBadge,
                title = "Защита App Check (403)",
                subtitle = "${appCheckDiag.activeProviderLabel} • ${appCheckDiag.lastStatusText}",
                expanded = securityExpanded,
                onToggleExpand = { securityExpanded = !securityExpanded }
            ) {
                appCheckDiag.lastErrorText?.let { err ->
                    Text(
                        text = "Последнее замечание: $err",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                refreshFeedback?.let { fb ->
                    Text(
                        text = fb,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    onClick = {
                        if (isRefreshingToken) return@Surface
                        isRefreshingToken = true
                        refreshFeedback = null
                        scope.launch {
                            val res = onRefreshAppCheck()
                            refreshFeedback = res.fold(
                                onSuccess = { it },
                                onFailure = { "Ошибка: ${it.localizedMessage ?: "повторите позже"}" }
                            )
                            diagRevision++
                            isRefreshingToken = false
                        }
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                        .testTag("refresh_appcheck_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRefreshingToken) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Обновляю токен…", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Обновить токен App Check",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                if (BuildConfig.DEBUG && !appCheckDiag.isIntentDebugToken) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppCheckProviderMode.entries.forEach { mode ->
                            val selected = appCheckDiag.providerMode == mode
                            Surface(
                                onClick = {
                                    onChangeAppCheckMode(mode)
                                    diagRevision++
                                },
                                shape = CircleShape,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (mode == AppCheckProviderMode.RECAPTCHA_AUTO) "reCAPTCHA" else "Debug UUID",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                    if (appCheckDiag.providerMode == AppCheckProviderMode.DEBUG_TOKEN_MANUAL &&
                        !appCheckDiag.localDebugUuid.isNullOrBlank()
                    ) {
                        Surface(
                            shape = ExpressiveShapes.SettingsCard,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "UUID: ${appCheckDiag.localDebugUuid}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(appCheckDiag.localDebugUuid))
                                        refreshFeedback = "Debug UUID скопирован"
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = "Копировать Debug UUID",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Cache & Storage Card (Coral tonal circle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.CleaningServices,
                badgeContainerColor = ExpressiveCoralBadge,
                badgeContentColor = ExpressiveOnCoralBadge,
                title = "Хранилище и кеш",
                subtitle = "Локальный кеш медиа: ${Formatter.formatShortFileSize(context, mediaCacheSizeBytes)}",
                expanded = storageExpanded,
                onToggleExpand = { storageExpanded = !storageExpanded }
            ) {
                Surface(
                    onClick = onClearMediaCache,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                        .testTag("clear_media_cache_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CleaningServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Очистить локальный кеш медиа",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelPlayExpandableSettingsCard(
    badgeIcon: ImageVector,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = ExpressiveShapes.SettingsCard,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = badgeContainerColor,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                    contentDescription = if (expanded) "Свернуть раздел" else "Развернуть раздел",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = StudioMotion.panelExpandTransition,
                exit = StudioMotion.panelCollapseTransition
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * PixelPlay-inspired asymmetric multi-colored stadium pill Bottom Sheet for chat session actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionActionBottomSheet(
    session: ChatSession,
    isPinned: Boolean,
    isActive: Boolean,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onShare: () -> Unit,
    onDuplicate: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val row1Bounce = rememberNeighborBounceState()
    val row2Bounce = rememberNeighborBounceState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Squircle badge + title + circular rename pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = ExpressiveShapes.Squircle,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(52.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_studio_mark),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = session.title.ifBlank { "Новый чат" },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${StudioModelOption.shortLabelForAny(session.modelName)} • ${session.messageCount} сообщ." +
                            if (isPinned) " • Закреплён" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = {
                        onDismiss()
                        onRename()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(44.dp)
                        .expressivePress()
                        .testTag("session_sheet_quick_rename")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Переименовать чат",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "sessionSheetTabContent"
            ) { tab ->
                if (tab == 0) {
                    // Asymmetric multi-colored PixelPlay stadium pill grid
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelPlayActionPill(
                                icon = Icons.AutoMirrored.Outlined.ArrowForward,
                                label = if (isActive) "Продолжить" else "Открыть",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = {
                                    onDismiss()
                                    onOpen()
                                },
                                modifier = Modifier
                                    .weight(1.45f)
                                    .neighborBounce(row1Bounce, 0)
                                    .testTag("session_sheet_open")
                            )
                            PixelPlayActionPill(
                                icon = Icons.Outlined.PushPin,
                                label = if (isPinned) "Откреп." else "Закреп.",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                onClick = {
                                    onTogglePin()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .neighborBounce(row1Bounce, 1)
                                    .testTag("session_sheet_pin")
                            )
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onShare()
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .height(54.dp)
                                    .weight(0.62f)
                                    .neighborBounce(row1Bounce, 2)
                                    .testTag("session_sheet_share")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Экспорт чата",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelPlayActionPill(
                                icon = Icons.Outlined.ContentCopy,
                                label = "Дублировать",
                                containerColor = ExpressivePlumContainer,
                                contentColor = ExpressiveOnPlumContainer,
                                onClick = {
                                    onDismiss()
                                    onDuplicate()
                                },
                                modifier = Modifier
                                    .weight(1.1f)
                                    .neighborBounce(row2Bounce, 0)
                                    .testTag("session_sheet_duplicate")
                            )
                            PixelPlayActionPill(
                                icon = Icons.Outlined.Edit,
                                label = "Имя",
                                containerColor = ExpressiveLavenderContainer,
                                contentColor = ExpressiveOnLavenderContainer,
                                onClick = {
                                    onDismiss()
                                    onRename()
                                },
                                modifier = Modifier
                                    .weight(0.95f)
                                    .neighborBounce(row2Bounce, 1)
                                    .testTag("session_sheet_rename")
                            )
                        }

                        PixelPlayActionPill(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Удалить чат",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            onClick = {
                                onDismiss()
                                onDelete()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .expressivePress()
                                .testTag("session_sheet_delete")
                        )
                    }
                } else {
                    Surface(
                        shape = ExpressiveShapes.SettingsCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoLineRow("Модель", session.modelName)
                            InfoLineRow("Сообщений", session.messageCount.toString())
                            InfoLineRow("Temperature", String.format(Locale.US, "%.2f", session.temperature))
                            InfoLineRow("Thinking", session.thinkingLevel)
                            if (session.systemInstruction.isNotBlank()) {
                                InfoLineRow("System Prompt", session.systemInstruction.take(120))
                            }
                        }
                    }
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = listOf("ДЕЙСТВИЯ", "ИНФО"),
                selectedIndex = selectedTab,
                onSelectIndex = { selectedTab = it },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                height = 46.dp
            )
        }
    }
}

/**
 * PixelPlay-inspired asymmetric multi-colored stadium pill Bottom Sheet for AI message actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageActionBottomSheet(
    message: ChatMessage,
    telemetry: MessageTelemetry?,
    isSpeaking: Boolean,
    canRegenerate: Boolean,
    onToggleSpeak: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onBookmark: () -> Unit,
    onFork: () -> Unit,
    onInspect: () -> Unit,
    onRegenerate: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    val row1Bounce = rememberNeighborBounceState()
    val row2Bounce = rememberNeighborBounceState()
    val row3Bounce = rememberNeighborBounceState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = ExpressiveShapes.Squircle,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = StudioModelOption.shortLabelForAny(message.modelUsed),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = message.text.lineSequence().firstOrNull()?.take(70).orEmpty()
                            .ifBlank { "Ответ AI • действия" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = {
                        onCopy()
                        onDismiss()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .size(44.dp)
                        .expressivePress()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Копировать текст ответа",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "messageSheetTabContent"
            ) { tab ->
                if (tab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelPlayActionPill(
                                icon = if (isSpeaking) Icons.Outlined.Stop else Icons.AutoMirrored.Outlined.VolumeUp,
                                label = if (isSpeaking) "Стоп" else "Озвучить",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = {
                                    onToggleSpeak()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1.4f)
                                    .neighborBounce(row1Bounce, 0)
                            )
                            PixelPlayActionPill(
                                icon = Icons.Outlined.ContentCopy,
                                label = "Копия",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                onClick = {
                                    onCopy()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(0.92f)
                                    .neighborBounce(row1Bounce, 1)
                            )
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onShare()
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .height(54.dp)
                                    .weight(0.62f)
                                    .neighborBounce(row1Bounce, 2)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Поделиться ответом",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelPlayActionPill(
                                icon = Icons.Outlined.BookmarkAdd,
                                label = "В закладки",
                                containerColor = ExpressivePlumContainer,
                                contentColor = ExpressiveOnPlumContainer,
                                onClick = {
                                    onBookmark()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1.1f)
                                    .neighborBounce(row2Bounce, 0)
                            )
                            PixelPlayActionPill(
                                icon = Icons.AutoMirrored.Outlined.AltRoute,
                                label = "Ответвить",
                                containerColor = ExpressiveLavenderContainer,
                                contentColor = ExpressiveOnLavenderContainer,
                                onClick = {
                                    onDismiss()
                                    onFork()
                                },
                                modifier = Modifier
                                    .weight(0.95f)
                                    .neighborBounce(row2Bounce, 1)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PixelPlayActionPill(
                                icon = Icons.Outlined.Info,
                                label = "Инспектор",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                onClick = {
                                    onDismiss()
                                    onInspect()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .neighborBounce(row3Bounce, 0)
                            )
                            if (canRegenerate) {
                                PixelPlayActionPill(
                                    icon = Icons.Outlined.Refresh,
                                    label = "Повторить",
                                    containerColor = ExpressiveCoralBadge,
                                    contentColor = ExpressiveOnCoralBadge,
                                    onClick = {
                                        onDismiss()
                                        onRegenerate()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .neighborBounce(row3Bounce, 1)
                                )
                            } else {
                                PixelPlayActionPill(
                                    icon = Icons.Outlined.DeleteOutline,
                                    label = "Удалить",
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    onClick = {
                                        onDismiss()
                                        onDelete()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .neighborBounce(row3Bounce, 1)
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = ExpressiveShapes.SettingsCard,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoLineRow("Модель", message.modelUsed)
                            InfoLineRow("Длина текста", "${message.text.length} симв.")
                            if (telemetry != null) {
                                InfoLineRow("Время генерации", "${telemetry.durationMs} мс")
                                telemetry.tokenUsage?.let { usage ->
                                    InfoLineRow("Всего токенов", "${usage.totalTokens} tok")
                                    InfoLineRow("Входные токены", "${usage.promptTokens} tok")
                                    InfoLineRow("Выходные токены", "${usage.candidatesTokens} tok")
                                    if (usage.thoughtsTokens > 0) {
                                        InfoLineRow("Токены мыслей", "${usage.thoughtsTokens} tok")
                                    }
                                }
                                InfoLineRow("Источники / Tools", "${telemetry.groundingSources.size} ист. • ${telemetry.toolCalls.size} функ.")
                            } else {
                                InfoLineRow("Роль / Модель", "${message.role} • ${StudioModelOption.shortLabelForAny(message.modelUsed)}")
                            }
                        }
                    }
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = listOf("ДЕЙСТВИЯ", "ИНФО"),
                selectedIndex = selectedTab,
                onSelectIndex = { selectedTab = it },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                selectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                height = 46.dp
            )
        }
    }
}

@Composable
private fun PixelPlayActionPill(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = modifier.height(54.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InfoLineRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
