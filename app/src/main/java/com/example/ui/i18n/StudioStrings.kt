package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.model.AppLanguage
import com.example.model.BuiltinToolId
import com.example.model.DEFAULT_STARTER_CARDS
import com.example.model.JsonFieldType
import com.example.model.StarterPromptCard
import com.example.model.StudioAppPlatform
import com.example.model.StudioImageStylePreset
import com.example.model.StudioModelOption
import com.example.model.StudioRunMode
import com.example.model.StudioSafetyPreset
import com.example.model.StudioThinkingLevel
import com.example.ui.theme.ThemeMode
import java.util.Locale

/**
 * Split into [StudioCoreStrings] and [StudioFeatureStrings] to stay well below the JVM 255-parameter
 * method descriptor limit while keeping flat `strings.<property>` ergonomics across all composables.
 */
data class StudioCoreStrings(
    val langCode: String,
    // Beta test branding
    val betaBadgeShort: String,
    val betaPillLabel: String,
    val betaBannerTitle: String,
    val betaBannerSubtitle: String,
    val betaChangelogItems: List<String>,
    val betaDiagnosticsHint: String,
    val betaNoticeChip: String,
    // Auth screen
    val authAppTitle: String,
    val authHeroHeadline: String,
    val authHeroSubtitle: String,
    val authBetaNotice: String,
    val authFeature1Title: String,
    val authFeature1Body: String,
    val authFeature2Title: String,
    val authFeature2Body: String,
    val authFeature3Title: String,
    val authFeature3Body: String,
    val authSignInGoogle: String,
    val authSigningIn: String,
    val authSyncFootnote: String,
    val authSavedAccountsTitle: String,
    val authSavedAccountsHint: String,
    val authDiagnosticsLink: String,
    val authDiagnosticsTitle: String,
    val authDiagnosticsProvider: String,
    val authDiagnosticsStatus: String,
    val authDiagnosticsBetaNote: String,
    val authCopyUuid: String,
    val authRefreshToken: String,
    val close: String,
    val cancel: String,
    val save: String,
    val apply: String,
    val delete: String,
    val rename: String,
    val copy: String,
    val copied: String,
    val retry: String,
    val dismiss: String,
    val done: String,
    val reset: String,
    val add: String,
    // Sidebar
    val chatsTab: String,
    val presetsTab: String,
    val bookmarksTab: String,
    val searchPlaceholder: String,
    val clearSearchDesc: String,
    val newChat: String,
    val loadingCloud: String,
    val cloudErrorTitle: String,
    val cloudRetryCta: String,
    val emptyChatsTitle: String,
    val emptyChatsBody: String,
    val emptyChatsAction: String,
    val emptyBookmarksTitle: String,
    val emptyBookmarksBody: String,
    val syncedChatsCount: (Int) -> String,
    val savedPresetsCount: (Int) -> String,
    val builtinPresetsCount: (Int) -> String,
    val savedBookmarksCount: (Int) -> String,
    val pinnedSection: String,
    val recentSection: String,
    val pinChat: String,
    val unpinChat: String,
    val renameChatTitle: String,
    val renameChatHint: String,
    val deleteChatTitle: String,
    val deleteChatConfirm: (String) -> String,
    val applyPreset: String,
    val sidebarBetaFooter: String,
    val accountProfileDesc: String,
    // Top bar & modes
    val previewLabel: String,
    val projectCountLabel: (Int) -> String,
    val searchInChat: String,
    val hideSearchInChat: String,
    val searchInChatPlaceholder: String,
    val searchMatches: (Int) -> String,
    val runSettings: String,
    val moreActions: String,
    val projectPreviewMenu: String,
    val mediaGalleryMenu: String,
    val fewShotMenu: String,
    val functionsMenu: String,
    val codeExportMenu: String,
    val shareMarkdownMenu: String,
    val copyMarkdownMenu: String,
    val quotaTooltip: String,
    val selectModelDesc: String,
    val appTemplateLabel: String,
    val toolSearchLabel: String,
    val toolUrlLabel: String,
    val toolPythonLabel: String,
    val toolFunctionsLabel: String,
    val schemaChipLabel: (Int) -> String,
    val systemBannerPrefix: String,
    // Empty workspace
    val emptyHeroTitle: String,
    val emptyHeroSubtitle: String,
    val quotaCardRemaining: (Int, Int) -> String,
    val quotaCardTier: String,
    val appBuilderTitle: String,
    val appBuilderTemplateBtn: String,
    val starterSectionTitle: String,
    val presetsSectionTitle: String,
    val settingsShortcutDesc: String,
    // Composer
    val promptHintChat: String,
    val promptHintAppBuilder: (String) -> String,
    val promptHintCompare: String,
    val promptHintJson: String,
    val promptHintImage: String,
    val attachPhoto: String,
    val attachCamera: String,
    val attachFile: String,
    val attachAudio: String,
    val attachMenuTitle: String,
    val dictateStart: String,
    val dictateStop: String,
    val improvePrompt: String,
    val undoImprovePrompt: String,
    val clearPrompt: String,
    val tokensCountBtn: String,
    val tokensCountValue: (Int) -> String,
    val sendPrompt: String,
    val stopGeneration: String,
    val promptVarsChip: (Int) -> String,
    val codeBlockOmittedSpeech: String
)

data class StudioFeatureStrings(
    // Message cards & compare
    val modelThinkingText: (String) -> String,
    val modelStreamingFallback: String,
    val imageGeneratingTitle: (String) -> String,
    val imageGeneratingSubtitle: String,
    val compareCandidateWaiting: String,
    val compareChooseAnswer: String,
    val thoughtsTitle: String,
    val toolCallsTitle: (Int) -> String,
    val searchQueriesLabel: String,
    val groundingSourcesLabel: String,
    val retrievedUrlsLabel: String,
    val openPreviewButton: String,
    val speakReply: String,
    val stopSpeakReply: String,
    val regenerateReply: String,
    val bookmarkReply: String,
    val inspectMessage: String,
    val editMessageTitle: String,
    val editMessageSubtitle: String,
    val editMessageResend: String,
    val savePresetTitle: String,
    val savePresetNameLabel: String,
    val savePresetDescLabel: String,
    // Run Settings & Profile / Beta / Language
    val settingsTabParams: String,
    val settingsTabStudioInfo: String,
    val settingsModelSection: String,
    val settingsAppPlatformSection: String,
    val settingsThinkingSection: String,
    val settingsIncludeThoughts: String,
    val settingsSamplingSection: String,
    val settingsTemperature: String,
    val settingsTopP: String,
    val settingsMaxTokens: String,
    val settingsStopSeqLabel: String,
    val settingsSystemSection: String,
    val settingsSystemPlaceholder: String,
    val settingsImageSection: String,
    val settingsImageStyleLabel: String,
    val settingsImageNegativeLabel: String,
    val settingsSafetySection: String,
    val settingsToolsSection: String,
    val settingsOpenFunctionsBtn: String,
    val settingsOpenFewShotBtn: String,
    val settingsOpenSchemaBtn: String,
    val settingsSavePresetBtn: String,
    val settingsBetaInfoTitle: String,
    val settingsBetaInfoBody: String,
    val profileTitle: String,
    val profilePlanSpark: String,
    val profileQuotasTitle: String,
    val profileRequestsToday: String,
    val profileTokensToday: String,
    val profileLifetimeRequests: String,
    val profileResetUsage: String,
    val profileAppearanceTitle: String,
    val profileThemeLabel: String,
    val profileDynamicColors: String,
    val profileBlurEffects: String,
    val profileHaptics: String,
    val profileCompactDensity: String,
    val profileLanguageTitle: String,
    val profileLanguageSubtitle: String,
    val profileVoiceTitle: String,
    val profileTtsSpeed: String,
    val profileAutoSpeak: String,
    val profileDictationLang: String,
    val profileCacheTitle: String,
    val profileCacheSize: (String) -> String,
    val profileClearCache: String,
    val profileAppCheckTitle: String,
    val profileAppCheckRefresh: String,
    val profileAccountsTitle: String,
    val profileSwitchAccount: String,
    val profileSignOut: String,
    // Extra sheets (Code Export, Schema, FewShot, Functions, Gallery, Inspector, Preview, Fullscreen)
    val codeExportTitle: String,
    val codeExportSubtitle: String,
    val copyCode: String,
    val shareCode: String,
    val schemaTitle: String,
    val schemaTemplatesLabel: String,
    val schemaAddFieldTitle: String,
    val schemaFieldNameHint: String,
    val schemaFieldDescHint: String,
    val schemaRequiredField: String,
    val schemaAddFieldBtn: String,
    val fewShotTitle: String,
    val fewShotSubtitle: String,
    val fewShotUserHint: String,
    val fewShotModelHint: String,
    val fewShotAddBtn: String,
    val functionsTitle: String,
    val functionsBuiltinsTitle: String,
    val functionsCustomTitle: String,
    val functionsAddCustomTitle: String,
    val functionsNameHint: String,
    val functionsDescHint: String,
    val functionsParamHint: String,
    val functionsMockHint: String,
    val galleryTitle: String,
    val galleryImagesTab: String,
    val galleryDocsTab: String,
    val galleryEmptyImages: String,
    val galleryEmptyDocs: String,
    val gallerySaveToDevice: String,
    val inspectorTitle: String,
    val inspectorRoleLabel: String,
    val inspectorModelLabel: String,
    val inspectorLatencyLabel: String,
    val inspectorTokensLabel: String,
    val inspectorRawTextLabel: String,
    val previewSheetTitle: String,
    val previewLiveTab: String,
    val previewFilesTab: String,
    val previewMobileLabel: String,
    val previewTabletLabel: String,
    val previewDesktopLabel: String,
    val previewReloadDesc: String,
    val previewShareBundle: String,
    val previewEmptyTitle: String,
    val previewEmptyBody: String,
    val fullscreenShare: String,
    val fullscreenSave: String,
    val fullscreenZoomHint: String,
    // Enum label resolvers
    val runModeNames: Map<StudioRunMode, String>,
    val themeModeNames: Map<ThemeMode, String>,
    val thinkingLevelNames: Map<StudioThinkingLevel, String>,
    val safetyNames: Map<StudioSafetyPreset, Pair<String, String>>,
    val imageStyleNames: Map<StudioImageStylePreset, String>,
    val jsonFieldTypeNames: Map<JsonFieldType, String>,
    val modelDescriptions: Map<StudioModelOption, String>,
    val appPlatformDescriptions: Map<StudioAppPlatform, String>,
    val builtinToolLabels: Map<BuiltinToolId, Pair<String, String>>,
    val localizedStarterCards: List<StarterPromptCard>,
    val localizedFollowUps: List<Pair<String, String>>
)

data class StudioStrings(
    val core: StudioCoreStrings,
    val features: StudioFeatureStrings
) {
    val langCode get() = core.langCode
    val betaBadgeShort get() = core.betaBadgeShort
    val betaPillLabel get() = core.betaPillLabel
    val betaBannerTitle get() = core.betaBannerTitle
    val betaBannerSubtitle get() = core.betaBannerSubtitle
    val betaChangelogItems get() = core.betaChangelogItems
    val betaDiagnosticsHint get() = core.betaDiagnosticsHint
    val betaNoticeChip get() = core.betaNoticeChip
    val authAppTitle get() = core.authAppTitle
    val authHeroHeadline get() = core.authHeroHeadline
    val authHeroSubtitle get() = core.authHeroSubtitle
    val authBetaNotice get() = core.authBetaNotice
    val authFeature1Title get() = core.authFeature1Title
    val authFeature1Body get() = core.authFeature1Body
    val authFeature2Title get() = core.authFeature2Title
    val authFeature2Body get() = core.authFeature2Body
    val authFeature3Title get() = core.authFeature3Title
    val authFeature3Body get() = core.authFeature3Body
    val authSignInGoogle get() = core.authSignInGoogle
    val authSigningIn get() = core.authSigningIn
    val authSyncFootnote get() = core.authSyncFootnote
    val authSavedAccountsTitle get() = core.authSavedAccountsTitle
    val authSavedAccountsHint get() = core.authSavedAccountsHint
    val authDiagnosticsLink get() = core.authDiagnosticsLink
    val authDiagnosticsTitle get() = core.authDiagnosticsTitle
    val authDiagnosticsProvider get() = core.authDiagnosticsProvider
    val authDiagnosticsStatus get() = core.authDiagnosticsStatus
    val authDiagnosticsBetaNote get() = core.authDiagnosticsBetaNote
    val authCopyUuid get() = core.authCopyUuid
    val authRefreshToken get() = core.authRefreshToken
    val close get() = core.close
    val cancel get() = core.cancel
    val save get() = core.save
    val apply get() = core.apply
    val delete get() = core.delete
    val rename get() = core.rename
    val copy get() = core.copy
    val copied get() = core.copied
    val retry get() = core.retry
    val dismiss get() = core.dismiss
    val done get() = core.done
    val reset get() = core.reset
    val add get() = core.add
    val chatsTab get() = core.chatsTab
    val presetsTab get() = core.presetsTab
    val bookmarksTab get() = core.bookmarksTab
    val searchPlaceholder get() = core.searchPlaceholder
    val clearSearchDesc get() = core.clearSearchDesc
    val newChat get() = core.newChat
    val loadingCloud get() = core.loadingCloud
    val cloudErrorTitle get() = core.cloudErrorTitle
    val cloudRetryCta get() = core.cloudRetryCta
    val emptyChatsTitle get() = core.emptyChatsTitle
    val emptyChatsBody get() = core.emptyChatsBody
    val emptyChatsAction get() = core.emptyChatsAction
    val emptyBookmarksTitle get() = core.emptyBookmarksTitle
    val emptyBookmarksBody get() = core.emptyBookmarksBody
    val syncedChatsCount get() = core.syncedChatsCount
    val savedPresetsCount get() = core.savedPresetsCount
    val builtinPresetsCount get() = core.builtinPresetsCount
    val savedBookmarksCount get() = core.savedBookmarksCount
    val pinnedSection get() = core.pinnedSection
    val recentSection get() = core.recentSection
    val pinChat get() = core.pinChat
    val unpinChat get() = core.unpinChat
    val renameChatTitle get() = core.renameChatTitle
    val renameChatHint get() = core.renameChatHint
    val deleteChatTitle get() = core.deleteChatTitle
    val deleteChatConfirm get() = core.deleteChatConfirm
    val applyPreset get() = core.applyPreset
    val sidebarBetaFooter get() = core.sidebarBetaFooter
    val accountProfileDesc get() = core.accountProfileDesc
    val previewLabel get() = core.previewLabel
    val projectCountLabel get() = core.projectCountLabel
    val searchInChat get() = core.searchInChat
    val hideSearchInChat get() = core.hideSearchInChat
    val searchInChatPlaceholder get() = core.searchInChatPlaceholder
    val searchMatches get() = core.searchMatches
    val runSettings get() = core.runSettings
    val moreActions get() = core.moreActions
    val projectPreviewMenu get() = core.projectPreviewMenu
    val mediaGalleryMenu get() = core.mediaGalleryMenu
    val fewShotMenu get() = core.fewShotMenu
    val functionsMenu get() = core.functionsMenu
    val codeExportMenu get() = core.codeExportMenu
    val shareMarkdownMenu get() = core.shareMarkdownMenu
    val copyMarkdownMenu get() = core.copyMarkdownMenu
    val quotaTooltip get() = core.quotaTooltip
    val selectModelDesc get() = core.selectModelDesc
    val appTemplateLabel get() = core.appTemplateLabel
    val toolSearchLabel get() = core.toolSearchLabel
    val toolUrlLabel get() = core.toolUrlLabel
    val toolPythonLabel get() = core.toolPythonLabel
    val toolFunctionsLabel get() = core.toolFunctionsLabel
    val schemaChipLabel get() = core.schemaChipLabel
    val systemBannerPrefix get() = core.systemBannerPrefix
    val emptyHeroTitle get() = core.emptyHeroTitle
    val emptyHeroSubtitle get() = core.emptyHeroSubtitle
    val quotaCardRemaining get() = core.quotaCardRemaining
    val quotaCardTier get() = core.quotaCardTier
    val appBuilderTitle get() = core.appBuilderTitle
    val appBuilderTemplateBtn get() = core.appBuilderTemplateBtn
    val starterSectionTitle get() = core.starterSectionTitle
    val presetsSectionTitle get() = core.presetsSectionTitle
    val settingsShortcutDesc get() = core.settingsShortcutDesc
    val promptHintChat get() = core.promptHintChat
    val promptHintAppBuilder get() = core.promptHintAppBuilder
    val promptHintCompare get() = core.promptHintCompare
    val promptHintJson get() = core.promptHintJson
    val promptHintImage get() = core.promptHintImage
    val attachPhoto get() = core.attachPhoto
    val attachCamera get() = core.attachCamera
    val attachFile get() = core.attachFile
    val attachAudio get() = core.attachAudio
    val attachMenuTitle get() = core.attachMenuTitle
    val dictateStart get() = core.dictateStart
    val dictateStop get() = core.dictateStop
    val improvePrompt get() = core.improvePrompt
    val undoImprovePrompt get() = core.undoImprovePrompt
    val clearPrompt get() = core.clearPrompt
    val tokensCountBtn get() = core.tokensCountBtn
    val tokensCountValue get() = core.tokensCountValue
    val sendPrompt get() = core.sendPrompt
    val stopGeneration get() = core.stopGeneration
    val promptVarsChip get() = core.promptVarsChip
    val codeBlockOmittedSpeech get() = core.codeBlockOmittedSpeech

    val modelThinkingText get() = features.modelThinkingText
    val modelStreamingFallback get() = features.modelStreamingFallback
    val imageGeneratingTitle get() = features.imageGeneratingTitle
    val imageGeneratingSubtitle get() = features.imageGeneratingSubtitle
    val compareCandidateWaiting get() = features.compareCandidateWaiting
    val compareChooseAnswer get() = features.compareChooseAnswer
    val thoughtsTitle get() = features.thoughtsTitle
    val toolCallsTitle get() = features.toolCallsTitle
    val searchQueriesLabel get() = features.searchQueriesLabel
    val groundingSourcesLabel get() = features.groundingSourcesLabel
    val retrievedUrlsLabel get() = features.retrievedUrlsLabel
    val openPreviewButton get() = features.openPreviewButton
    val speakReply get() = features.speakReply
    val stopSpeakReply get() = features.stopSpeakReply
    val regenerateReply get() = features.regenerateReply
    val bookmarkReply get() = features.bookmarkReply
    val inspectMessage get() = features.inspectMessage
    val editMessageTitle get() = features.editMessageTitle
    val editMessageSubtitle get() = features.editMessageSubtitle
    val editMessageResend get() = features.editMessageResend
    val savePresetTitle get() = features.savePresetTitle
    val savePresetNameLabel get() = features.savePresetNameLabel
    val savePresetDescLabel get() = features.savePresetDescLabel
    val settingsTabParams get() = features.settingsTabParams
    val settingsTabStudioInfo get() = features.settingsTabStudioInfo
    val settingsModelSection get() = features.settingsModelSection
    val settingsAppPlatformSection get() = features.settingsAppPlatformSection
    val settingsThinkingSection get() = features.settingsThinkingSection
    val settingsIncludeThoughts get() = features.settingsIncludeThoughts
    val settingsSamplingSection get() = features.settingsSamplingSection
    val settingsTemperature get() = features.settingsTemperature
    val settingsTopP get() = features.settingsTopP
    val settingsMaxTokens get() = features.settingsMaxTokens
    val settingsStopSeqLabel get() = features.settingsStopSeqLabel
    val settingsSystemSection get() = features.settingsSystemSection
    val settingsSystemPlaceholder get() = features.settingsSystemPlaceholder
    val settingsImageSection get() = features.settingsImageSection
    val settingsImageStyleLabel get() = features.settingsImageStyleLabel
    val settingsImageNegativeLabel get() = features.settingsImageNegativeLabel
    val settingsSafetySection get() = features.settingsSafetySection
    val settingsToolsSection get() = features.settingsToolsSection
    val settingsOpenFunctionsBtn get() = features.settingsOpenFunctionsBtn
    val settingsOpenFewShotBtn get() = features.settingsOpenFewShotBtn
    val settingsOpenSchemaBtn get() = features.settingsOpenSchemaBtn
    val settingsSavePresetBtn get() = features.settingsSavePresetBtn
    val settingsBetaInfoTitle get() = features.settingsBetaInfoTitle
    val settingsBetaInfoBody get() = features.settingsBetaInfoBody
    val profileTitle get() = features.profileTitle
    val profilePlanSpark get() = features.profilePlanSpark
    val profileQuotasTitle get() = features.profileQuotasTitle
    val profileRequestsToday get() = features.profileRequestsToday
    val profileTokensToday get() = features.profileTokensToday
    val profileLifetimeRequests get() = features.profileLifetimeRequests
    val profileResetUsage get() = features.profileResetUsage
    val profileAppearanceTitle get() = features.profileAppearanceTitle
    val profileThemeLabel get() = features.profileThemeLabel
    val profileDynamicColors get() = features.profileDynamicColors
    val profileBlurEffects get() = features.profileBlurEffects
    val profileHaptics get() = features.profileHaptics
    val profileCompactDensity get() = features.profileCompactDensity
    val profileLanguageTitle get() = features.profileLanguageTitle
    val profileLanguageSubtitle get() = features.profileLanguageSubtitle
    val profileVoiceTitle get() = features.profileVoiceTitle
    val profileTtsSpeed get() = features.profileTtsSpeed
    val profileAutoSpeak get() = features.profileAutoSpeak
    val profileDictationLang get() = features.profileDictationLang
    val profileCacheTitle get() = features.profileCacheTitle
    val profileCacheSize get() = features.profileCacheSize
    val profileClearCache get() = features.profileClearCache
    val profileAppCheckTitle get() = features.profileAppCheckTitle
    val profileAppCheckRefresh get() = features.profileAppCheckRefresh
    val profileAccountsTitle get() = features.profileAccountsTitle
    val profileSwitchAccount get() = features.profileSwitchAccount
    val profileSignOut get() = features.profileSignOut
    val codeExportTitle get() = features.codeExportTitle
    val codeExportSubtitle get() = features.codeExportSubtitle
    val copyCode get() = features.copyCode
    val shareCode get() = features.shareCode
    val schemaTitle get() = features.schemaTitle
    val schemaTemplatesLabel get() = features.schemaTemplatesLabel
    val schemaAddFieldTitle get() = features.schemaAddFieldTitle
    val schemaFieldNameHint get() = features.schemaFieldNameHint
    val schemaFieldDescHint get() = features.schemaFieldDescHint
    val schemaRequiredField get() = features.schemaRequiredField
    val schemaAddFieldBtn get() = features.schemaAddFieldBtn
    val fewShotTitle get() = features.fewShotTitle
    val fewShotSubtitle get() = features.fewShotSubtitle
    val fewShotUserHint get() = features.fewShotUserHint
    val fewShotModelHint get() = features.fewShotModelHint
    val fewShotAddBtn get() = features.fewShotAddBtn
    val functionsTitle get() = features.functionsTitle
    val functionsBuiltinsTitle get() = features.functionsBuiltinsTitle
    val functionsCustomTitle get() = features.functionsCustomTitle
    val functionsAddCustomTitle get() = features.functionsAddCustomTitle
    val functionsNameHint get() = features.functionsNameHint
    val functionsDescHint get() = features.functionsDescHint
    val functionsParamHint get() = features.functionsParamHint
    val functionsMockHint get() = features.functionsMockHint
    val galleryTitle get() = features.galleryTitle
    val galleryImagesTab get() = features.galleryImagesTab
    val galleryDocsTab get() = features.galleryDocsTab
    val galleryEmptyImages get() = features.galleryEmptyImages
    val galleryEmptyDocs get() = features.galleryEmptyDocs
    val gallerySaveToDevice get() = features.gallerySaveToDevice
    val inspectorTitle get() = features.inspectorTitle
    val inspectorRoleLabel get() = features.inspectorRoleLabel
    val inspectorModelLabel get() = features.inspectorModelLabel
    val inspectorLatencyLabel get() = features.inspectorLatencyLabel
    val inspectorTokensLabel get() = features.inspectorTokensLabel
    val inspectorRawTextLabel get() = features.inspectorRawTextLabel
    val previewSheetTitle get() = features.previewSheetTitle
    val previewLiveTab get() = features.previewLiveTab
    val previewFilesTab get() = features.previewFilesTab
    val previewMobileLabel get() = features.previewMobileLabel
    val previewTabletLabel get() = features.previewTabletLabel
    val previewDesktopLabel get() = features.previewDesktopLabel
    val previewReloadDesc get() = features.previewReloadDesc
    val previewShareBundle get() = features.previewShareBundle
    val previewEmptyTitle get() = features.previewEmptyTitle
    val previewEmptyBody get() = features.previewEmptyBody
    val fullscreenShare get() = features.fullscreenShare
    val fullscreenSave get() = features.fullscreenSave
    val fullscreenZoomHint get() = features.fullscreenZoomHint
    val runModeNames get() = features.runModeNames
    val themeModeNames get() = features.themeModeNames
    val thinkingLevelNames get() = features.thinkingLevelNames
    val safetyNames get() = features.safetyNames
    val imageStyleNames get() = features.imageStyleNames
    val jsonFieldTypeNames get() = features.jsonFieldTypeNames
    val modelDescriptions get() = features.modelDescriptions
    val appPlatformDescriptions get() = features.appPlatformDescriptions
    val builtinToolLabels get() = features.builtinToolLabels
    val localizedStarterCards get() = features.localizedStarterCards
    val localizedFollowUps get() = features.localizedFollowUps

    fun runModeLabel(mode: StudioRunMode): String = features.runModeNames[mode] ?: mode.label
    fun themeModeLabel(mode: ThemeMode): String = features.themeModeNames[mode] ?: mode.label
    fun thinkingLabel(level: StudioThinkingLevel): String = features.thinkingLevelNames[level] ?: level.label
    fun safetyLabel(preset: StudioSafetyPreset): String = features.safetyNames[preset]?.first ?: preset.label
    fun safetyDescription(preset: StudioSafetyPreset): String = features.safetyNames[preset]?.second ?: preset.description
    fun imageStyleLabel(preset: StudioImageStylePreset): String = features.imageStyleNames[preset] ?: preset.label
    fun jsonFieldTypeLabel(type: JsonFieldType): String = features.jsonFieldTypeNames[type] ?: type.label
    fun modelDescription(model: StudioModelOption): String = features.modelDescriptions[model] ?: model.description
    fun appPlatformDescription(platform: StudioAppPlatform): String = features.appPlatformDescriptions[platform] ?: platform.description
    fun builtinToolTitle(id: BuiltinToolId): String = features.builtinToolLabels[id]?.first ?: id.title
    fun builtinToolSubtitle(id: BuiltinToolId): String = features.builtinToolLabels[id]?.second ?: id.subtitle
}

val LocalStudioStrings = staticCompositionLocalOf { russianStudioStrings() }

fun resolveEffectiveLanguage(appLanguage: AppLanguage, systemLocale: Locale = Locale.getDefault()): AppLanguage {
    if (appLanguage != AppLanguage.SYSTEM) return appLanguage
    return when (systemLocale.language.lowercase(Locale.US)) {
        "ru" -> AppLanguage.RU
        "uk" -> AppLanguage.UK
        "de" -> AppLanguage.DE
        "es" -> AppLanguage.ES
        else -> AppLanguage.EN
    }
}

fun studioStringsFor(appLanguage: AppLanguage, systemLocale: Locale = Locale.getDefault()): StudioStrings {
    return when (resolveEffectiveLanguage(appLanguage, systemLocale)) {
        AppLanguage.RU -> russianStudioStrings()
        AppLanguage.EN -> englishStudioStrings()
        AppLanguage.UK -> ukrainianStudioStrings()
        AppLanguage.DE -> germanStudioStrings()
        AppLanguage.ES -> spanishStudioStrings()
        AppLanguage.SYSTEM -> englishStudioStrings()
    }
}

fun russianStudioStrings(): StudioStrings = StudioStrings(
    core = StudioCoreStrings(
        langCode = "ru",
        betaBadgeShort = "БЕТА v1.8",
        betaPillLabel = "Бета-тест • v1.8",
        betaBannerTitle = "Публичный бета-тест AI Studio Mobile",
        betaBannerSubtitle = "Сборка v1.8 • GPU-анимации, многослойное размытие, 5 языков и ускоренный кэш медиа.",
        betaChangelogItems = listOf(
            "5 языков интерфейса с мгновенным переключением (RU / EN / UK / DE / ES)",
            "Многослойное лёгкое размытие и сглаженные GPU-анимации интерфейса",
            "Даунсэмплинг миниатюр с LRU-кэшем и оптимизация WebView Live Preview",
            "Полный редизайн диалогов, настроек запуска, экспорта и галереи"
        ),
        betaDiagnosticsHint = "Нашли баг или артефакт в бета-сборке? Скопируйте отчёт и отправьте его разработчику.",
        betaNoticeChip = "BETA",
        authAppTitle = "AI Studio",
        authHeroHeadline = "Мобильная студия\nGemini и App Builder",
        authHeroSubtitle = "Промпты, мультимодальность, генерация приложений (Android, React, Node.js, Web) и живое превью прямо на устройстве.",
        authBetaNotice = "Открытый бета-тест v1.8 — некоторые экспериментальные функции и квоты могут обновляться.",
        authFeature1Title = "Чат, Compare A/B и Search Grounding",
        authFeature1Body = "Живой поиск Google, URL-контекст, Python, Function Calling и строгие JSON-схемы.",
        authFeature2Title = "Генератор приложений и Live Preview",
        authFeature2Body = "Создавайте проекты на React, Android Compose, Node.js или HTML5 с предпросмотром файлов.",
        authFeature3Title = "Синхронизация и Spark-лимиты",
        authFeature3Body = "Бесплатные модели Gemini 4 Hydrogen / Helium / 3.8 Flash / 3.5 Flash-Lite, история и пресеты в вашем Google-аккаунте.",
        authSignInGoogle = "Войти через Google",
        authSigningIn = "Подключаем аккаунт Google…",
        authSyncFootnote = "История диалогов, пресеты и настройки синхронизируются с вашим Google-аккаунтом.",
        authSavedAccountsTitle = "Сохранённые аккаунты на устройстве",
        authSavedAccountsHint = "Нажмите кнопку входа выше, чтобы выбрать или добавить любой Google-аккаунт.",
        authDiagnosticsLink = "Диагностика входа и App Check",
        authDiagnosticsTitle = "Диагностика входа и App Check",
        authDiagnosticsProvider = "Активный провайдер",
        authDiagnosticsStatus = "Статус аттестации",
        authDiagnosticsBetaNote = "Бета-сборка v1.8: автоматическая перевыдача App Check токена при 403 включена.",
        authCopyUuid = "Копировать Debug UUID",
        authRefreshToken = "Обновить токен",
        close = "Закрыть",
        cancel = "Отмена",
        save = "Сохранить",
        apply = "Применить",
        delete = "Удалить",
        rename = "Переименовать",
        copy = "Копировать",
        copied = "Скопировано",
        retry = "Повторить",
        dismiss = "Скрыть",
        done = "Готово",
        reset = "Сбросить",
        add = "Добавить",
        chatsTab = "Чаты",
        presetsTab = "Пресеты",
        bookmarksTab = "Закладки",
        searchPlaceholder = "Поиск по чатам, пресетам…",
        clearSearchDesc = "Очистить поиск",
        newChat = "Новый чат",
        loadingCloud = "Синхронизируем с облаком…",
        cloudErrorTitle = "Сбой синхронизации с облаком",
        cloudRetryCta = "Повторить синхронизацию",
        emptyChatsTitle = "Диалогов пока нет",
        emptyChatsBody = "Начните новый чат или выберите стартовый шаблон в рабочей области.",
        emptyChatsAction = "Создать первый чат",
        emptyBookmarksTitle = "Нет сохранённых закладок",
        emptyBookmarksBody = "Отмечайте полезные ответы Gemini кнопкой закладки прямо в сообщении.",
        syncedChatsCount = { n -> "Синхронизировано чатов: $n" },
        savedPresetsCount = { n -> "Мои пресеты ($n)" },
        builtinPresetsCount = { n -> "Встроенные шаблоны ($n)" },
        savedBookmarksCount = { n -> "Сохранённые ответы ($n)" },
        pinnedSection = "Закреплённые",
        recentSection = "Недавние",
        pinChat = "Закрепить чат",
        unpinChat = "Открепить чат",
        renameChatTitle = "Переименовать чат",
        renameChatHint = "Новое название диалога",
        deleteChatTitle = "Удалить чат?",
        deleteChatConfirm = { title -> "Диалог «$title» и его сообщения будут удалены без возможности восстановления." },
        applyPreset = "Применить",
        sidebarBetaFooter = "AI Studio v1.8 Бета • Spark",
        accountProfileDesc = "Профиль Google, лимиты и язык",
        previewLabel = "Превью",
        projectCountLabel = { n -> "Проект ($n)" },
        searchInChat = "Поиск в чате",
        hideSearchInChat = "Скрыть поиск по чату",
        searchInChatPlaceholder = "Найти текст в текущем чате…",
        searchMatches = { n -> "Найдено: $n" },
        runSettings = "Параметры запуска",
        moreActions = "Дополнительные действия",
        projectPreviewMenu = "Превью проекта (AI Studio)",
        mediaGalleryMenu = "Галерея медиафайлов",
        fewShotMenu = "Few-Shot примеры",
        functionsMenu = "Функции (Tools)",
        codeExportMenu = "Получить код API",
        shareMarkdownMenu = "Поделиться диалогом (.md)",
        copyMarkdownMenu = "Скопировать диалог (.md)",
        quotaTooltip = "Остаток дневного лимита Spark",
        selectModelDesc = "Выбрать модель",
        appTemplateLabel = "Шаблон",
        toolSearchLabel = "Поиск",
        toolUrlLabel = "URL",
        toolPythonLabel = "Python",
        toolFunctionsLabel = "Функции",
        schemaChipLabel = { n -> "Схема: $n пол." },
        systemBannerPrefix = "SYSTEM",
        emptyHeroTitle = "Google AI Studio",
        emptyHeroSubtitle = "Выберите режим, модель или готовый сценарий ниже — ваши чаты и настройки синхронизируются автоматически.",
        quotaCardRemaining = { rem, total -> "$rem / $total запросов на сегодня" },
        quotaCardTier = "Тариф Spark • Бесплатно",
        appBuilderTitle = "Платформа App Builder",
        appBuilderTemplateBtn = "Шаблон",
        starterSectionTitle = "Быстрый старт",
        presetsSectionTitle = "Быстрые пресеты",
        settingsShortcutDesc = "Открыть параметры модели",
        promptHintChat = "Введите промпт или прикрепите фото, документ…",
        promptHintAppBuilder = { plat -> "Опишите приложение для $plat (экраны, логика, стиль)…" },
        promptHintCompare = "Задайте промпт для одновременного сравнения A/B…",
        promptHintJson = "Опишите данные — модель вернёт строгий JSON по схеме…",
        promptHintImage = "Опишите изображение (1K–4K) или прикрепите фото для правки…",
        attachPhoto = "Фото или картинка",
        attachCamera = "Сделать снимок",
        attachFile = "Документ / PDF / код",
        attachAudio = "Аудиофайл",
        attachMenuTitle = "Добавить вложение",
        dictateStart = "Голосовой ввод",
        dictateStop = "Остановить диктовку",
        improvePrompt = "Улучшить AI",
        undoImprovePrompt = "Откатить",
        clearPrompt = "Очистить",
        tokensCountBtn = "Токены",
        tokensCountValue = { n -> "$n tok" },
        sendPrompt = "Отправить промпт",
        stopGeneration = "Остановить генерацию",
        promptVarsChip = { n -> "Переменные ($n)" },
        codeBlockOmittedSpeech = " Блок кода опущен. "
    ),
    features = StudioFeatureStrings(
        modelThinkingText = { m -> "$m думает…" },
        modelStreamingFallback = "Подготовка ответа…",
        imageGeneratingTitle = { m -> "$m создаёт изображение…" },
        imageGeneratingSubtitle = "Обычно рендеринг занимает 5–15 секунд",
        compareCandidateWaiting = "Генерация ответа…",
        compareChooseAnswer = "Выбрать этот ответ",
        thoughtsTitle = "Ход рассуждений модели",
        toolCallsTitle = { n -> "Вызовы инструментов ($n)" },
        searchQueriesLabel = "Поисковые запросы Google",
        groundingSourcesLabel = "Источники",
        retrievedUrlsLabel = "Изученные URL",
        openPreviewButton = "Открыть Live Превью",
        speakReply = "Озвучить ответ",
        stopSpeakReply = "Остановить озвучку",
        regenerateReply = "Перегенерировать ответ",
        bookmarkReply = "Сохранить в закладки",
        inspectMessage = "Инспектор токенов и JSON",
        editMessageTitle = "Изменить и переотправить",
        editMessageSubtitle = "Отредактируйте текст запроса. Последующие ответы будут пересчитаны.",
        editMessageResend = "Отправить заново",
        savePresetTitle = "Сохранить пресет в облако",
        savePresetNameLabel = "Название пресета",
        savePresetDescLabel = "Краткое описание",
        settingsTabParams = "ПАРАМЕТРЫ",
        settingsTabStudioInfo = "О СТУДИИ",
        settingsModelSection = "Модель Gemini",
        settingsAppPlatformSection = "Стек App Builder",
        settingsThinkingSection = "Глубина мышления (Thinking)",
        settingsIncludeThoughts = "Показывать ход рассуждений в чате",
        settingsSamplingSection = "Генерация и сэмплинг",
        settingsTemperature = "Температура",
        settingsTopP = "Top-P",
        settingsMaxTokens = "Макс. токенов ответа",
        settingsStopSeqLabel = "Стоп-последовательности (через запятую)",
        settingsSystemSection = "Системная инструкция",
        settingsSystemPlaceholder = "Роль модели, формат ответа, ограничения…",
        settingsImageSection = "Параметры изображений (Nano Banana)",
        settingsImageStyleLabel = "Художественный стиль",
        settingsImageNegativeLabel = "Исключить из кадра (Negative prompt)",
        settingsSafetySection = "Фильтры безопасности (Safety Settings)",
        settingsToolsSection = "Инструменты и расширения",
        settingsOpenFunctionsBtn = "Настроить функции и Tools",
        settingsOpenFewShotBtn = "Few-Shot примеры диалога",
        settingsOpenSchemaBtn = "Конструктор JSON-схемы",
        settingsSavePresetBtn = "Сохранить как пресет",
        settingsBetaInfoTitle = "AI Studio Mobile v1.8 Бета",
        settingsBetaInfoBody = "Мобильный клиент Google AI Studio на базе Firebase AI Logic, App Check и Cloud Firestore. Без платных моделей (Argon отключён) — используются только бесплатные квоты Spark.",
        profileTitle = "Профиль, квоты и настройки",
        profilePlanSpark = "Тариф: Spark (Бесплатный) • v1.8 Бета",
        profileQuotasTitle = "Дневные лимиты Spark",
        profileRequestsToday = "Запросов сегодня",
        profileTokensToday = "Токенов сегодня",
        profileLifetimeRequests = "Всего запросов",
        profileResetUsage = "Сбросить счётчик",
        profileAppearanceTitle = "Оформление и анимации Android 17",
        profileThemeLabel = "Тема интерфейса",
        profileDynamicColors = "Динамические цвета системы (Material You)",
        profileBlurEffects = "Многослойное размытие и стекло",
        profileHaptics = "Тактильный отклик (Haptics)",
        profileCompactDensity = "Компактный режим списков",
        profileLanguageTitle = "Язык интерфейса / App Language",
        profileLanguageSubtitle = "Мгновенное переключение без перезапуска приложения",
        profileVoiceTitle = "Голос и озвучка (TTS)",
        profileTtsSpeed = "Скорость озвучки",
        profileAutoSpeak = "Автоматически озвучивать ответы Gemini",
        profileDictationLang = "Язык голосовой диктовки",
        profileCacheTitle = "Локальный кэш медиа",
        profileCacheSize = { s -> "Занято на устройстве: $s" },
        profileClearCache = "Очистить кэш",
        profileAppCheckTitle = "Защита App Check и Beta-диагностика",
        profileAppCheckRefresh = "Обновить токен App Check",
        profileAccountsTitle = "Аккаунты Google",
        profileSwitchAccount = "Сменить аккаунт",
        profileSignOut = "Выйти",
        codeExportTitle = "Экспорт кода SDK",
        codeExportSubtitle = "Готовый фрагмент с текущими параметрами, системной инструкцией и инструментами.",
        copyCode = "Копировать код",
        shareCode = "Поделиться кодом",
        schemaTitle = "Конструктор JSON Schema",
        schemaTemplatesLabel = "Готовые шаблоны схем",
        schemaAddFieldTitle = "Добавить поле",
        schemaFieldNameHint = "Имя поля (например: summary)",
        schemaFieldDescHint = "Описание для модели",
        schemaRequiredField = "Обязательное поле",
        schemaAddFieldBtn = "Добавить в схему",
        fewShotTitle = "Few-Shot примеры",
        fewShotSubtitle = "Пары «Пользователь → Модель», задающие эталон стиля ответа перед вашим вопросом.",
        fewShotUserHint = "Пример запроса пользователя",
        fewShotModelHint = "Эталонный ответ модели",
        fewShotAddBtn = "Добавить пример",
        functionsTitle = "Функции и встроенные Tools",
        functionsBuiltinsTitle = "Встроенные инструменты устройства",
        functionsCustomTitle = "Пользовательские функции (Mock JSON)",
        functionsAddCustomTitle = "Новая пользовательская функция",
        functionsNameHint = "Имя функции (латиница, e.g. get_weather)",
        functionsDescHint = "Описание назначения функции",
        functionsParamHint = "Имя параметра",
        functionsMockHint = "JSON ответа функции",
        galleryTitle = "Галерея медиа и файлов",
        galleryImagesTab = "Изображения",
        galleryDocsTab = "Документы чата",
        galleryEmptyImages = "Сохранённых или сгенерированных изображений пока нет.",
        galleryEmptyDocs = "В текущем чате нет прикреплённых документов и аудио.",
        gallerySaveToDevice = "В галерею",
        inspectorTitle = "Инспектор ответа",
        inspectorRoleLabel = "Роль",
        inspectorModelLabel = "Модель",
        inspectorLatencyLabel = "Задержка",
        inspectorTokensLabel = "Токены (Вход / Выход / Мысли)",
        inspectorRawTextLabel = "Исходный Markdown / JSON",
        previewSheetTitle = "Live Превью проекта",
        previewLiveTab = "Превью",
        previewFilesTab = "Файлы",
        previewMobileLabel = "Телефон",
        previewTabletLabel = "Планшет",
        previewDesktopLabel = "Десктоп",
        previewReloadDesc = "Обновить превью",
        previewShareBundle = "Поделиться кодом",
        previewEmptyTitle = "Превью пока пусто",
        previewEmptyBody = "Попросите модель создать HTML, CSS, JS или React-приложение — результат отобразится здесь в реальном времени.",
        fullscreenShare = "Поделиться",
        fullscreenSave = "Сохранить в Галерею",
        fullscreenZoomHint = "Щипок для масштаба • Двойное нажатие для сброса",
        runModeNames = mapOf(
            StudioRunMode.CHAT to "Чат",
            StudioRunMode.APP_BUILDER to "Приложения",
            StudioRunMode.COMPARE to "Сравнить A/B",
            StudioRunMode.STRUCTURED_JSON to "JSON",
            StudioRunMode.IMAGE_GEN to "Фото AI"
        ),
        themeModeNames = mapOf(
            ThemeMode.SYSTEM to "Авто",
            ThemeMode.LIGHT to "Светлая",
            ThemeMode.DARK to "Тёмная"
        ),
        thinkingLevelNames = mapOf(
            StudioThinkingLevel.MINIMAL to "Минимальный",
            StudioThinkingLevel.LOW to "Низкий",
            StudioThinkingLevel.MEDIUM to "Средний",
            StudioThinkingLevel.HIGH to "Глубокий"
        ),
        safetyNames = mapOf(
            StudioSafetyPreset.STANDARD to ("Стандарт" to "Блокирует средний и высокий риск"),
            StudioSafetyPreset.RELAXED to ("Только высокий" to "Минимальные ограничения"),
            StudioSafetyPreset.OFF to ("Без фильтров" to "Отключена авто-блокировка")
        ),
        imageStyleNames = mapOf(
            StudioImageStylePreset.NONE to "Без стиля",
            StudioImageStylePreset.PHOTOREAL to "Фотореализм",
            StudioImageStylePreset.CINEMATIC to "Кинокадр",
            StudioImageStylePreset.ISOMETRIC_3D to "3D Изометрия",
            StudioImageStylePreset.MINIMALIST to "Минимализм",
            StudioImageStylePreset.NEON_CYBER to "Неон",
            StudioImageStylePreset.WATERCOLOR to "Акварель",
            StudioImageStylePreset.UI_MOCKUP to "UI-концепт"
        ),
        jsonFieldTypeNames = mapOf(
            JsonFieldType.STRING to "Текст",
            JsonFieldType.INTEGER to "Целое",
            JsonFieldType.NUMBER to "Число",
            JsonFieldType.BOOLEAN to "Флаг",
            JsonFieldType.STRING_ARRAY to "Список"
        ),
        modelDescriptions = mapOf(
            StudioModelOption.GEMINI_4_HYDROGEN to "Флагманская быстрая модель для кода, JSON, поиска и мультимодальности",
            StudioModelOption.GEMINI_HELIUM to "Лёгкая и быстрая универсальная модель нового поколения для чата, кода и рассуждений",
            StudioModelOption.GEMINI_3_5_FLASH_LITE to "Сверхбыстрая экономичная модель для мгновенных ответов",
            StudioModelOption.GEMINI_3_8_FLASH to "Сбалансированная модель общего назначения с высокой точностью"
        ),
        appPlatformDescriptions = mapOf(
            StudioAppPlatform.REACT to "SPA на React 18 + CSS с живым Web-превью",
            StudioAppPlatform.ANDROID to "Kotlin + Jetpack Compose + Material 3 + ViewModel",
            StudioAppPlatform.NODE_JS to "Серверный API на Node.js + Express + .env",
            StudioAppPlatform.HTML_WEB to "Автономный HTML5 + CSS3 + JS (офлайн Live Preview)"
        ),
        builtinToolLabels = mapOf(
            BuiltinToolId.DATETIME to ("Текущая дата и время" to "Локальное время устройства и часовой пояс"),
            BuiltinToolId.CALCULATOR to ("Точный калькулятор" to "Безопасные формулы (sin, cos, sqrt, степени)"),
            BuiltinToolId.RANDOM_UUID to ("UUID и генератор чисел" to "Случайные числа и UUID v4"),
            BuiltinToolId.WORKSPACE_INFO to ("Состояние студии" to "Модель, температура, режим и параметры"),
            BuiltinToolId.CHAT_SEARCH to ("Поиск по текущему чату" to "Быстрый поиск фактов в диалоге")
        ),
        localizedStarterCards = DEFAULT_STARTER_CARDS,
        localizedFollowUps = listOf(
            "shorter" to "Короче",
            "deeper" to "Подробнее",
            "code" to "С кодом",
            "table" to "В таблицу",
            "translate_en" to "На English"
        )
    )
)
