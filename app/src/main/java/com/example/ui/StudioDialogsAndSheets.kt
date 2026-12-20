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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BugReport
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
import androidx.compose.material.icons.outlined.Language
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.StudioUserPreferences
import com.example.model.AppLanguage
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
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveAmberBadge
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveCoralBadge
import com.example.ui.theme.ExpressiveDialogSurface
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveGreenBadge
import com.example.ui.theme.ExpressiveLavenderContainer
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveMorphIconButton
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
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.PixelPlaySegmentedPillSwitch
import com.example.ui.theme.StudioFrostedChromeBackdrop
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
    val strings = LocalStudioStrings.current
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.Squircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    size = 34.dp,
                    continuousSpin = false
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = if (isDockedInspector) {
                        if (strings.langCode == "en") "Parameters" else "Параметры"
                    } else {
                        strings.runSettings
                    },
                    style = (if (isDockedInspector) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
                        .copy(fontWeight = FontWeight.ExtraBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isDockedInspector) {
                    ExpressiveMorphIconButton(
                        onClick = onSaveAsPresetClick,
                        visualSize = 36.dp,
                        restingRadius = 12.dp,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("save_preset_button")
                    ) { tint ->
                        Icon(
                            imageVector = Icons.Outlined.BookmarkAdd,
                            contentDescription = strings.settingsSavePresetBtn,
                            tint = tint,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                } else {
                    Surface(
                        onClick = onSaveAsPresetClick,
                        shape = ExpressiveShapes.Pill,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier
                            .expressivePress()
                            .testTag("save_preset_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BookmarkAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.settingsSavePresetBtn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (isDockedInspector) {
                    ExpressiveMorphIconButton(
                        onClick = onCloseInspector,
                        visualSize = 38.dp,
                        restingRadius = 13.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) { tint ->
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = strings.close,
                            tint = tint,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Run Mode
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = strings.settingsTabParams,
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioRunMode.entries.forEachIndexed { idx, mode ->
                    StudioStadiumChip(
                        selected = config.runMode == mode,
                        label = strings.runModeLabel(mode),
                        onClick = { onSelectRunMode(mode) },
                        modifier = Modifier.neighborBounce(runModeBounce, idx)
                    )
                }
            }

            if (config.runMode == StudioRunMode.COMPARE) {
                Text(
                    text = "${strings.runModeLabel(StudioRunMode.COMPARE)} (Model B)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioModelOption.entries.forEach { opt ->
                        StudioStadiumChip(
                            selected = config.compareModel == opt,
                            label = opt.shortBadge,
                            onClick = { onSelectCompareModel(opt) }
                        )
                    }
                }
            }

            if (config.runMode == StudioRunMode.APP_BUILDER) {
                Text(
                    text = strings.settingsAppPlatformSection,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioAppPlatform.entries.forEach { platform ->
                        StudioStadiumChip(
                            selected = config.appPlatform == platform,
                            label = platform.label,
                            onClick = { onSelectAppPlatform(platform) }
                        )
                    }
                }
                Text(
                    text = "${strings.appPlatformDescription(config.appPlatform)} (${config.appPlatform.stackHint})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                StudioFrostedPillButton(
                    icon = Icons.Outlined.AutoAwesome,
                    label = "${strings.appBuilderTemplateBtn} (${config.appPlatform.label})",
                    onClick = {
                        onApplyAppTemplate(config.appPlatform)
                        if (!isDockedInspector) onCloseInspector()
                    }
                )
            }

            if (config.runMode == StudioRunMode.STRUCTURED_JSON) {
                StudioFrostedPillButton(
                    icon = Icons.Outlined.Tune,
                    label = "${strings.settingsOpenSchemaBtn} (${config.schemaFields.size})",
                    onClick = onOpenSchemaBuilder
                )
            }

            if (config.runMode == StudioRunMode.IMAGE_GEN) {
                Text(
                    text = strings.settingsImageSection,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioImageModelOption.entries.forEach { imgOpt ->
                        StudioStadiumChip(
                            selected = config.imageModel == imgOpt,
                            label = imgOpt.displayName,
                            onClick = { onSelectImageModel(imgOpt) }
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioAspectRatio.entries.forEach { ratio ->
                        StudioStadiumChip(
                            selected = config.aspectRatio == ratio,
                            label = ratio.label,
                            onClick = { onSelectAspectRatio(ratio) }
                        )
                    }
                    StudioImageResolution.entries.forEach { res ->
                        StudioStadiumChip(
                            selected = config.imageResolution == res,
                            label = res.label,
                            onClick = { onSelectImageResolution(res) }
                        )
                    }
                }
                Text(
                    text = strings.settingsImageStyleLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioImageStylePreset.entries.forEach { style ->
                        StudioStadiumChip(
                            selected = config.imageStylePreset == style,
                            label = strings.imageStyleLabel(style),
                            onClick = { onSelectImageStyle(style) }
                        )
                    }
                }
                OutlinedTextField(
                    value = config.imageNegativeHint,
                    onValueChange = onChangeImageNegativeHint,
                    label = { Text(strings.settingsImageNegativeLabel) },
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
                text = strings.settingsToolsSection,
                style = MaterialTheme.typography.titleSmall
            )
            val toolsSupported = config.runMode == StudioRunMode.CHAT ||
                config.runMode == StudioRunMode.COMPARE ||
                config.runMode == StudioRunMode.APP_BUILDER
            ToolToggleRow(
                icon = Icons.Outlined.Search,
                title = strings.toolSearchLabel,
                subtitle = if (strings.langCode == "en") "Live web grounding" else "Google Search в реальном времени",
                checked = config.enableGoogleSearch,
                enabled = toolsSupported,
                onCheckedChange = onToggleGoogleSearch
            )
            ToolToggleRow(
                icon = Icons.Outlined.Link,
                title = strings.toolUrlLabel,
                subtitle = strings.retrievedUrlsLabel,
                checked = config.enableUrlContext,
                enabled = toolsSupported,
                onCheckedChange = onToggleUrlContext
            )
            ToolToggleRow(
                icon = Icons.Outlined.Code,
                title = strings.toolPythonLabel,
                subtitle = "Python Sandbox",
                checked = config.enableCodeExecution,
                enabled = toolsSupported,
                onCheckedChange = onToggleCodeExecution
            )
            ToolToggleRow(
                icon = Icons.Outlined.Functions,
                title = strings.toolFunctionsLabel,
                subtitle = "${strings.functionsCustomTitle} ($customFunctionsCount)",
                checked = config.enableFunctionCalling,
                enabled = toolsSupported,
                onCheckedChange = onToggleFunctionCalling
            )
            StudioFrostedPillButton(
                icon = Icons.Outlined.Functions,
                label = strings.settingsOpenFunctionsBtn,
                onClick = onOpenFunctionsSheet,
                modifier = Modifier.testTag("open_functions_sheet_button")
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // System Instructions & Few-Shot
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = strings.settingsSystemSection,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = config.systemInstruction,
                onValueChange = onChangeSystemInstruction,
                placeholder = {
                    Text(
                        text = strings.settingsSystemPlaceholder,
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
            StudioFrostedPillButton(
                icon = Icons.Outlined.School,
                label = "${strings.settingsOpenFewShotBtn} ($fewShotCount)",
                onClick = onOpenFewShotSheet,
                modifier = Modifier.testTag("open_few_shot_sheet_button")
            )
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
                    text = strings.settingsModelSection,
                    style = MaterialTheme.typography.titleSmall
                )
                Surface(
                    shape = ExpressiveShapes.Pill,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = strings.quotaCardTier,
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
                                        text = "Spark",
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
                                text = strings.modelDescription(option),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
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
                text = strings.settingsThinkingSection,
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                config.model.supportedThinkingLevels.forEach { level ->
                    StudioStadiumChip(
                        selected = level == config.thinkingLevel,
                        label = strings.thinkingLabel(level),
                        onClick = { onSelectThinking(level) },
                        modifier = Modifier.testTag("thinking_${level.name.lowercase()}")
                    )
                }
            }
            ToolToggleRow(
                icon = Icons.Outlined.Psychology,
                title = strings.settingsIncludeThoughts,
                subtitle = strings.thoughtsTitle,
                checked = config.includeThoughts,
                enabled = true,
                onCheckedChange = onToggleIncludeThoughts
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Temperature & Top-P
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ParameterSliderHeader(
                title = strings.settingsTemperature,
                valueText = String.format(Locale.US, "%.2f", config.temperature)
            )
            Slider(
                value = config.temperature.toFloat(),
                onValueChange = { onChangeTemperature(it.toDouble()) },
                valueRange = 0f..2f,
                steps = 19
            )

            ParameterSliderHeader(
                title = strings.settingsTopP,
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
                text = "${strings.settingsMaxTokens} (${config.maxOutputTokens})",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MAX_TOKEN_PRESETS.forEach { presetTokens ->
                    StudioStadiumChip(
                        selected = config.maxOutputTokens == presetTokens,
                        label = "$presetTokens",
                        onClick = { onChangeMaxOutputTokens(presetTokens) }
                    )
                }
            }
        }

        // Stop Sequences
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = strings.settingsStopSeqLabel,
                style = MaterialTheme.typography.titleSmall
            )
            OutlinedTextField(
                value = config.stopSequencesInput,
                onValueChange = onChangeStopSequences,
                placeholder = { Text("END, ###") },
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
                    text = strings.settingsSafetySection,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioSafetyPreset.entries.forEach { preset ->
                    StudioStadiumChip(
                        selected = config.safetyPreset == preset,
                        label = strings.safetyLabel(preset),
                        onClick = { onChangeSafetyPreset(preset) }
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Theme selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = strings.profileThemeLabel,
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
                    StudioStadiumChip(
                        selected = themeMode == mode,
                        label = strings.themeModeLabel(mode),
                        icon = icon,
                        onClick = { onChangeThemeMode(mode) },
                        modifier = Modifier
                            .neighborBounce(themeBounce, idx)
                            .testTag("theme_${mode.name.lowercase()}")
                    )
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ToolToggleRow(
                    icon = Icons.Outlined.Palette,
                    title = strings.profileDynamicColors,
                    subtitle = "Material You",
                    checked = dynamicColorsEnabled,
                    enabled = true,
                    onCheckedChange = onToggleDynamicColors
                )
            }
            ToolToggleRow(
                icon = Icons.Outlined.BlurOn,
                title = strings.profileBlurEffects,
                subtitle = "API 31+",
                checked = ambientBlurEnabled,
                enabled = true,
                onCheckedChange = onToggleAmbientBlur
            )
            Surface(
                shape = ExpressiveShapes.SettingsCard,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .expressivePress()
                    .clip(ExpressiveShapes.SettingsCard)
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
                        Text(strings.profileDictationLang, style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "AUTO / RU / EN",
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

        // Beta Test Info Card
        ExpressiveFrostedSectionCard(
            blurEnabled = ambientBlurEnabled,
            style = FrostedSurfaceStyle.GLASS_CARD
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.settingsBetaInfoTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                ExpressiveBetaBadge(label = strings.betaBadgeShort)
            }
            Text(
                text = strings.settingsBetaInfoBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudioStadiumChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = StudioMotion.snappySpring(),
        label = "studioChipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = StudioMotion.snappySpring(),
        label = "studioChipFg"
    )
    val chipShape = rememberMorphingCornerShape(
        selected = selected,
        unselectedRadius = 14.dp,
        selectedRadius = 24.dp
    )
    Surface(
        onClick = onClick,
        shape = chipShape,
        color = bg,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .expressivePress(pressedScale = 0.93f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudioFrostedPillButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .expressivePress()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

    val cardShape = rememberMorphingCornerShape(
        selected = checked && enabled,
        unselectedRadius = 18.dp,
        selectedRadius = 24.dp
    )
    Surface(
        shape = cardShape,
        color = cardColor,
        modifier = Modifier
            .fillMaxWidth()
            .expressivePress(enabled = enabled)
            .clip(cardShape)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExpressiveLivingShapeBadge(
                shape = ExpressiveShapes.Squircle,
                containerColor = badgeBg,
                size = 34.dp,
                continuousSpin = false
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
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
    blurEnabled: Boolean = true,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStudioStrings.current
    var text by remember(initialText) { mutableStateOf(initialText) }

    ExpressiveDialogSurface(
        onDismissRequest = onDismiss,
        blurEnabled = blurEnabled
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = strings.editMessageTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        Text(
            text = strings.editMessageSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(8000) },
            minLines = 3,
            maxLines = 7,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
            ExpressiveMorphButton(
                onClick = { onConfirm(text) },
                enabled = text.trim().isNotEmpty()
            ) {
                Text(strings.editMessageResend)
            }
        }
    }
}

@Composable
fun SavePresetDialog(
    blurEnabled: Boolean = true,
    onConfirm: (title: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStudioStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    ExpressiveDialogSurface(
        onDismissRequest = onDismiss,
        blurEnabled = blurEnabled
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = strings.savePresetTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(120) },
            label = { Text(strings.savePresetNameLabel) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it.take(400) },
            label = { Text(strings.savePresetDescLabel) },
            maxLines = 3,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
            ExpressiveMorphButton(
                onClick = { onConfirm(title, description) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text(strings.save)
            }
        }
    }
}

@Composable
fun RenameSessionDialog(
    initialTitle: String,
    blurEnabled: Boolean = true,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStudioStrings.current
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }

    ExpressiveDialogSurface(
        onDismissRequest = onDismiss,
        blurEnabled = blurEnabled
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = strings.renameChatTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it.take(160) },
            label = { Text(strings.renameChatHint) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
            ExpressiveMorphButton(
                onClick = { onConfirm(title) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text(strings.save)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    onClearMediaCache: () -> Unit = {},
    onSwitchOrAddAccount: () -> Unit = {},
    onRemoveSavedAccount: (String) -> Unit = {},
    onResetUsageStats: () -> Unit = {},
    onRefreshAppCheck: suspend () -> Result<String> = { Result.success("") },
    onChangeAppCheckMode: (AppCheckProviderMode) -> Unit = {},
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStudioStrings.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ttsPresets = listOf(0.8f to "0.8×", 1.0f to "1.0×", 1.25f to "1.25×", 1.5f to "1.5×")
    val headerBounce = rememberNeighborBounceState()
    val themeBounce = rememberNeighborBounceState()
    val ttsBounce = rememberNeighborBounceState()
    val langBounce = rememberNeighborBounceState()

    var diagRevision by remember { mutableIntStateOf(0) }
    val appCheckDiag = remember(diagRevision) { collectAppCheckDiagnostics(context) }
    var isRefreshingToken by remember { mutableStateOf(false) }
    var refreshFeedback by remember { mutableStateOf<String?>(null) }
    var betaReportCopied by remember { mutableStateOf(false) }

    var betaExpanded by remember { mutableStateOf(true) }
    var accountExpanded by remember { mutableStateOf(true) }
    var quotaExpanded by remember { mutableStateOf(true) }
    var languageExpanded by remember { mutableStateOf(true) }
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
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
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
                    ExpressiveMorphIconButton(
                        onClick = onDismiss,
                        visualSize = 42.dp,
                        restingRadius = 14.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.neighborBounce(headerBounce, 0)
                    ) { tint ->
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Закрыть настройки",
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = strings.profileTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    onClick = onSignOut,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .neighborBounce(headerBounce, 1)
                        .testTag("sign_out_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                            text = strings.profileSignOut,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 0. Public Beta Test v1.8 Banner & Changelog Card
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.BugReport,
                badgeContainerColor = ExpressiveLavenderContainer,
                badgeContentColor = ExpressiveOnLavenderContainer,
                badgeShape = ExpressiveShapes.ScallopFlower,
                continuousSpin = false,
                title = strings.betaBannerTitle,
                subtitle = strings.betaPillLabel,
                expanded = betaExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { betaExpanded = !betaExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.betaBannerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ExpressiveBetaBadge(label = strings.betaNoticeChip)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    strings.betaChangelogItems.forEach { item ->
                        Text(
                            text = "• $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = strings.betaDiagnosticsHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    onClick = {
                        val report = buildString {
                            appendLine("AI Studio Mobile Beta Diagnostics")
                            appendLine("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                            appendLine("Android API: ${Build.VERSION.SDK_INT} (${Build.MODEL})")
                            appendLine("Language: ${userPreferences.appLanguage.code} (active: ${strings.langCode})")
                            appendLine("Theme: ${themeMode.name} | DynamicColor=${userPreferences.dynamicColorsEnabled} | Blur=${userPreferences.ambientBlurEnabled}")
                            appendLine("ActiveModel: $activeModelId | RemainingRPD=$remainingRpd/${activeQuotaSpec.rpdLimit}")
                            appendLine("AppCheck: ${appCheckDiag.activeProviderLabel} | ${appCheckDiag.lastStatusText}")
                            if (!appCheckDiag.lastErrorText.isNullOrBlank()) {
                                appendLine("AppCheckError: ${appCheckDiag.lastErrorText}")
                            }
                            appendLine("Sessions=$totalSessionsCount | ActiveMessages=$activeMessagesCount")
                        }
                        clipboard.setText(AnnotatedString(report))
                        betaReportCopied = true
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress()
                        .testTag("copy_beta_report_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (betaReportCopied) strings.copied else "${strings.copy} Beta Diagnostics",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 1. Account & Cloud Sync Card (Sapphire Clover)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.CloudSync,
                badgeContainerColor = ExpressiveSapphireBadge,
                badgeContentColor = ExpressiveOnSapphireBadge,
                badgeShape = ExpressiveShapes.Clover,
                title = user?.displayName?.takeIf { it.isNotBlank() } ?: strings.profileAccountsTitle,
                subtitle = "${user?.email ?: "Google"} • $totalSessionsCount",
                expanded = accountExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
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
                            contentDescription = strings.accountProfileDesc,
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
                            text = strings.profilePlanSpark,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${strings.syncedChatsCount(totalSessionsCount)} • $activeMessagesCount msg",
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
                                ExpressiveMorphIconButton(
                                    onClick = { onRemoveSavedAccount(acc.uid) },
                                    visualSize = 36.dp,
                                    restingRadius = 12.dp,
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.testTag("remove_saved_account_${acc.uid}")
                                ) { tint ->
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = strings.delete,
                                        tint = tint,
                                        modifier = Modifier.size(17.dp)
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
                            text = strings.profileSwitchAccount,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 2. Spark Quota Card (Teal ScallopFlower)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.AutoAwesome,
                badgeContainerColor = ExpressiveTealBadge,
                badgeContentColor = ExpressiveOnTealBadge,
                badgeShape = ExpressiveShapes.SoftHexFlower,
                continuousSpin = false,
                title = strings.profileQuotasTitle,
                subtitle = "$animatedRemainingRpd/${activeQuotaSpec.rpdLimit} RPD • RPM: $remainingRpm/${activeQuotaSpec.rpmLimit}",
                expanded = quotaExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { quotaExpanded = !quotaExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeQuotaSpec.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onResetUsageStats,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reset_usage_stats_button")
                    ) {
                        Text(
                            text = strings.profileResetUsage,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${strings.profileRequestsToday} ($usedTodayForModel)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$animatedRemainingRpd / ${activeQuotaSpec.rpdLimit}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (targetRatio < 0.2f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${strings.profileLifetimeRequests}: ${usageStats.totalLifetimeRequests}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${strings.profileTokensToday}: $animatedTokensToday",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // 2.5 Live Language Switcher Card (Sapphire Cookie7)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.Language,
                badgeContainerColor = ExpressiveSapphireBadge,
                badgeContentColor = ExpressiveOnSapphireBadge,
                badgeShape = ExpressiveShapes.Cookie7,
                title = strings.profileLanguageTitle,
                subtitle = "${userPreferences.appLanguage.shortBadge} • ${userPreferences.appLanguage.nativeLabel}",
                expanded = languageExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { languageExpanded = !languageExpanded }
            ) {
                Text(
                    text = strings.profileLanguageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEachIndexed { idx, lang ->
                        StudioStadiumChip(
                            selected = userPreferences.appLanguage == lang,
                            label = if (lang == AppLanguage.SYSTEM) lang.nativeLabel else "${lang.shortBadge} • ${lang.nativeLabel}",
                            onClick = { onSelectAppLanguage(lang) },
                            modifier = Modifier
                                .neighborBounce(langBounce, idx)
                                .testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }

            // 3. Appearance & Android 17 Card (Plum WavyCircle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.Palette,
                badgeContainerColor = ExpressivePlumContainer,
                badgeContentColor = ExpressiveOnPlumContainer,
                badgeShape = ExpressiveShapes.WavyCircle,
                title = strings.profileAppearanceTitle,
                subtitle = "${strings.themeModeLabel(themeMode)} • Material You • Blur",
                expanded = appearanceExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { appearanceExpanded = !appearanceExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        val selected = themeMode == mode
                        val themeChipShape = rememberMorphingCornerShape(
                            selected = selected,
                            unselectedRadius = 14.dp,
                            selectedRadius = 24.dp
                        )
                        Surface(
                            onClick = { onChangeThemeMode(mode) },
                            shape = themeChipShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .neighborBounce(themeBounce, idx)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = strings.themeModeLabel(mode),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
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
                        title = strings.profileDynamicColors,
                        subtitle = "Material You",
                        checked = userPreferences.dynamicColorsEnabled,
                        enabled = true,
                        onCheckedChange = onToggleDynamicColors
                    )
                }
                ToolToggleRow(
                    icon = Icons.Outlined.BlurOn,
                    title = strings.profileBlurEffects,
                    subtitle = "API 31+",
                    checked = userPreferences.ambientBlurEnabled,
                    enabled = true,
                    onCheckedChange = onToggleAmbientBlur
                )
                ToolToggleRow(
                    icon = Icons.Outlined.Vibration,
                    title = strings.profileHaptics,
                    subtitle = "Haptic feedback",
                    checked = userPreferences.hapticsEnabled,
                    enabled = true,
                    onCheckedChange = onToggleHaptics
                )
                ToolToggleRow(
                    icon = Icons.Outlined.ViewCompact,
                    title = strings.profileCompactDensity,
                    subtitle = "Compact layout",
                    checked = userPreferences.compactDensity,
                    enabled = true,
                    onCheckedChange = onToggleCompactDensity
                )
            }

            // 4. Voice, TTS & Playback Card (Green Pinwheel)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.AutoMirrored.Outlined.VolumeUp,
                badgeContainerColor = ExpressiveGreenBadge,
                badgeContentColor = ExpressiveOnGreenBadge,
                badgeShape = ExpressiveShapes.Pinwheel,
                title = strings.profileVoiceTitle,
                subtitle = "${userPreferences.dictationLanguage.shortBadge} • ${userPreferences.ttsSpeed}×",
                expanded = voiceExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { voiceExpanded = !voiceExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ttsPresets.forEachIndexed { idx, (speedVal, label) ->
                        val selected = kotlin.math.abs(userPreferences.ttsSpeed - speedVal) < 0.08f
                        val speedShape = rememberMorphingCornerShape(
                            selected = selected,
                            unselectedRadius = 14.dp,
                            selectedRadius = 24.dp
                        )
                        Surface(
                            onClick = { onChangeTtsSpeed(speedVal) },
                            shape = speedShape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .neighborBounce(ttsBounce, idx)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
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
                            Text(strings.profileDictationLang, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = userPreferences.dictationLanguage.displayLabel,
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
                    title = strings.profileAutoSpeak,
                    subtitle = "TTS",
                    checked = userPreferences.autoSpeakReplies,
                    enabled = true,
                    onCheckedChange = onToggleAutoSpeak
                )
            }

            // 5. App Check Stability Card (Amber GemDiamond)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.VerifiedUser,
                badgeContainerColor = ExpressiveAmberBadge,
                badgeContentColor = ExpressiveOnAmberBadge,
                badgeShape = ExpressiveShapes.GemDiamond,
                title = strings.profileAppCheckTitle,
                subtitle = "${appCheckDiag.activeProviderLabel} • ${appCheckDiag.lastStatusText}",
                expanded = securityExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
                onToggleExpand = { securityExpanded = !securityExpanded }
            ) {
                appCheckDiag.lastErrorText?.let { err ->
                    Text(
                        text = err,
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
                                onFailure = { it.localizedMessage ?: strings.authDiagnosticsTitle }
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
                            Text(strings.profileAppCheckRefresh, style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.profileAppCheckRefresh,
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
                                ExpressiveMorphIconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(appCheckDiag.localDebugUuid))
                                        refreshFeedback = strings.copied
                                    },
                                    visualSize = 36.dp,
                                    restingRadius = 12.dp,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ) { tint ->
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = strings.authCopyUuid,
                                        tint = tint,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Cache & Storage Card (Coral Squircle)
            PixelPlayExpandableSettingsCard(
                badgeIcon = Icons.Outlined.CleaningServices,
                badgeContainerColor = ExpressiveCoralBadge,
                badgeContentColor = ExpressiveOnCoralBadge,
                badgeShape = ExpressiveShapes.Squircle,
                title = strings.profileCacheTitle,
                subtitle = strings.profileCacheSize(Formatter.formatShortFileSize(context, mediaCacheSizeBytes)),
                expanded = storageExpanded,
                blurEnabled = userPreferences.ambientBlurEnabled,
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
                            text = strings.profileClearCache,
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
    blurEnabled: Boolean = true,
    badgeShape: Shape = ExpressiveShapes.Squircle,
    continuousSpin: Boolean = false,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = StudioMotion.snappySpring(),
        label = "expandCardChevron"
    )
    val badgeRotation by animateFloatAsState(
        targetValue = 0f,
        animationSpec = StudioMotion.gentleSpatialSpring(),
        label = "expandCardBadgeSpin"
    )
    Surface(
        shape = ExpressiveShapes.SettingsCard,
        color = Color.Transparent,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.SettingsCard)
            .animateContentSize(animationSpec = StudioMotion.layoutSizeSpring())
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            StudioFrostedChromeBackdrop(
                enabled = blurEnabled,
                baseColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                style = FrostedSurfaceStyle.GLASS_CARD,
                shape = ExpressiveShapes.SettingsCard,
                modifier = Modifier.matchParentSize()
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .expressivePress(pressedScale = 0.99f)
                        .clickable(onClick = onToggleExpand)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = badgeShape,
                        containerColor = badgeContainerColor,
                        size = 38.dp,
                        continuousSpin = continuousSpin,
                        modifier = Modifier.graphicsLayer { rotationZ = badgeRotation }
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = null,
                            tint = badgeContentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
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
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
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
    val strings = LocalStudioStrings.current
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
                .verticalScroll(rememberScrollState())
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
                        text = session.title.ifBlank { strings.newChat },
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${StudioModelOption.shortLabelForAny(session.modelName)} • ${session.messageCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ExpressiveMorphIconButton(
                    onClick = {
                        onDismiss()
                        onRename()
                    },
                    visualSize = 44.dp,
                    restingRadius = 15.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("session_sheet_quick_rename")
                ) { tint ->
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = strings.renameChatTitle,
                        tint = tint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { StudioMotion.screenTransition },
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
                                label = if (isActive) strings.done else strings.apply,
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
                                label = if (isPinned) strings.unpinChat else strings.pinChat,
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
                                        contentDescription = strings.shareMarkdownMenu,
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
                                label = strings.copy,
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
                                label = strings.rename,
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
                            label = strings.delete,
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
                            InfoLineRow(strings.inspectorModelLabel, session.modelName)
                            InfoLineRow(strings.chatsTab, session.messageCount.toString())
                            InfoLineRow(strings.settingsTemperature, String.format(Locale.US, "%.2f", session.temperature))
                            InfoLineRow("Thinking", session.thinkingLevel)
                            if (session.systemInstruction.isNotBlank()) {
                                InfoLineRow(strings.systemBannerPrefix, session.systemInstruction.take(120))
                            }
                        }
                    }
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = listOf(strings.moreActions.uppercase(), strings.settingsTabStudioInfo),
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
    val strings = LocalStudioStrings.current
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
                .verticalScroll(rememberScrollState())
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
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.Squircle,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    size = 48.dp,
                    continuousSpin = false
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = StudioModelOption.shortLabelForAny(message.modelUsed),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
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
                ExpressiveMorphIconButton(
                    onClick = {
                        onCopy()
                        onDismiss()
                    },
                    visualSize = 44.dp,
                    restingRadius = 15.dp,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) { tint ->
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Копировать текст ответа",
                        tint = tint,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { StudioMotion.screenTransition },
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
                                label = if (isSpeaking) strings.stopSpeakReply else strings.speakReply,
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
                                label = strings.copy,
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
                                        contentDescription = strings.fullscreenShare,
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
                                label = strings.bookmarkReply,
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
                                label = "Fork",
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
                                label = strings.inspectorTitle,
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
                                    label = strings.regenerateReply,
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
                                    label = strings.delete,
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
                            InfoLineRow(strings.inspectorModelLabel, message.modelUsed)
                            InfoLineRow("Length", "${message.text.length}")
                            if (telemetry != null) {
                                InfoLineRow(strings.inspectorLatencyLabel, "${telemetry.durationMs} ms")
                                telemetry.tokenUsage?.let { usage ->
                                    InfoLineRow(strings.inspectorTokensLabel, "${usage.promptTokens} / ${usage.candidatesTokens} / ${usage.thoughtsTokens}")
                                }
                            } else {
                                InfoLineRow(strings.inspectorRoleLabel, "${message.role} • ${StudioModelOption.shortLabelForAny(message.modelUsed)}")
                            }
                        }
                    }
                }
            }

            PixelPlaySegmentedPillSwitch(
                options = listOf(strings.moreActions.uppercase(), strings.settingsTabStudioInfo),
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
        modifier = modifier
            .height(54.dp)
            .expressivePress()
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
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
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
