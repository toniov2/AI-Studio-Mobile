package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BuiltinToolId
import com.example.model.CustomFunctionDef
import com.example.model.FewShotExample
import com.example.ui.i18n.LocalStudioStrings
import com.example.ui.theme.ExpressiveBetaBadge
import com.example.ui.theme.ExpressiveFrostedSectionCard
import com.example.ui.theme.ExpressiveLivingShapeBadge
import com.example.ui.theme.ExpressiveMorphButton
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.FrostedSurfaceStyle
import com.example.ui.theme.expressivePress
import com.example.ui.theme.neighborBounce
import com.example.ui.theme.rememberMorphingCornerShape
import com.example.ui.theme.rememberNeighborBounceState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FewShotExamplesSheet(
    examples: List<FewShotExample>,
    onAddExample: (userText: String, modelText: String) -> Unit,
    onToggleExample: (String) -> Unit,
    onDeleteExample: (String) -> Unit,
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var userInput by remember { mutableStateOf("") }
    var modelInput by remember { mutableStateOf("") }
    val footerBounce = rememberNeighborBounceState()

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveLivingShapeBadge(
                    shape = ExpressiveShapes.SoftHexFlower,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    size = 42.dp
                ) {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.fewShotTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ExpressiveBetaBadge(label = strings.betaNoticeChip)
                    }
                    Text(
                        text = strings.fewShotSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (examples.isEmpty()) {
                ExpressiveFrostedSectionCard(
                    blurEnabled = blurEnabled,
                    style = FrostedSurfaceStyle.GLASS_CARD
                ) {
                    Text(
                        text = strings.fewShotSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = {
                            onAddExample(
                                "Evaluate idea: local Markdown cache",
                                "Pros: instant offline rendering.\nRisks: stale theme tokens.\nVerdict: Recommended."
                            )
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .expressivePress()
                            .testTag("add_sample_few_shot_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.fewShotAddBtn,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            } else {
                examples.forEach { ex ->
                    val cardShape = rememberMorphingCornerShape(
                        selected = ex.enabled,
                        unselectedRadius = 18.dp,
                        selectedRadius = 24.dp
                    )
                    ExpressiveFrostedSectionCard(
                        blurEnabled = blurEnabled,
                        style = FrostedSurfaceStyle.GLASS_CARD,
                        shape = cardShape,
                        borderColor = if (ex.enabled) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Switch(
                                checked = ex.enabled,
                                onCheckedChange = { onToggleExample(ex.id) }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "User: ${ex.userText}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Model: ${ex.modelText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeleteExample(ex.id) },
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

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = strings.fewShotAddBtn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it.take(1500) },
                    label = { Text(strings.fewShotUserHint) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("few_shot_user_input")
                )
                OutlinedTextField(
                    value = modelInput,
                    onValueChange = { modelInput = it.take(2500) },
                    label = { Text(strings.fewShotModelHint) },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("few_shot_model_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .neighborBounce(footerBounce, 0)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.close,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    ExpressiveMorphButton(
                        onClick = {
                            onAddExample(userInput.trim(), modelInput.trim())
                            userInput = ""
                            modelInput = ""
                        },
                        enabled = userInput.trim().isNotEmpty() && modelInput.trim().isNotEmpty(),
                        modifier = Modifier
                            .height(48.dp)
                            .neighborBounce(
                                footerBounce,
                                1,
                                enabled = userInput.trim().isNotEmpty() && modelInput.trim().isNotEmpty()
                            )
                            .testTag("add_few_shot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.fewShotAddBtn,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FunctionCallingSheet(
    enabled: Boolean,
    enabledBuiltinTools: Set<BuiltinToolId>,
    customFunctions: List<CustomFunctionDef>,
    onToggleMaster: (Boolean) -> Unit,
    onToggleBuiltinTool: (BuiltinToolId) -> Unit,
    onAddCustomFunction: (name: String, description: String, paramName: String, mockResponseJson: String) -> Unit,
    onToggleCustomFunction: (String) -> Unit,
    onDeleteCustomFunction: (String) -> Unit,
    onDismiss: () -> Unit,
    blurEnabled: Boolean = true
) {
    val strings = LocalStudioStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fnName by remember { mutableStateOf("") }
    var fnDesc by remember { mutableStateOf("") }
    var fnParam by remember { mutableStateOf("query") }
    var fnResponse by remember { mutableStateOf("{\"status\":\"ok\"}") }
    val footerBounce = rememberNeighborBounceState()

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveLivingShapeBadge(
                        shape = ExpressiveShapes.Clover,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        size = 42.dp
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Functions,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Column {
                        Text(
                            text = strings.functionsTitle,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ExpressiveBetaBadge(label = strings.betaBadgeShort)
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleMaster,
                    modifier = Modifier.testTag("function_calling_master_switch")
                )
            }

            ExpressiveFrostedSectionCard(
                blurEnabled = blurEnabled,
                style = FrostedSurfaceStyle.GLASS_CARD
            ) {
                Text(
                    text = strings.functionsBuiltinsTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )
                BuiltinToolId.entries.forEach { tool ->
                    val active = tool in enabledBuiltinTools
                    val shape = rememberMorphingCornerShape(
                        selected = active && enabled,
                        unselectedRadius = 16.dp,
                        selectedRadius = 22.dp
                    )
                    Surface(
                        shape = shape,
                        color = if (active && enabled) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (active && enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .expressivePress()
                            .clip(shape)
                            .clickable { onToggleBuiltinTool(tool) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.builtinToolTitle(tool),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "${tool.functionName}() — ${strings.builtinToolSubtitle(tool)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = active,
                                onCheckedChange = { onToggleBuiltinTool(tool) }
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
                    text = "${strings.functionsCustomTitle} (${customFunctions.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )

                customFunctions.forEach { fn ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Switch(
                                checked = fn.enabled,
                                onCheckedChange = { onToggleCustomFunction(fn.id) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${fn.name}(${fn.paramName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = fn.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onDeleteCustomFunction(fn.id) },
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

                Text(
                    text = strings.functionsAddCustomTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                OutlinedTextField(
                    value = fnName,
                    onValueChange = { fnName = it.replace(" ", "_").take(48) },
                    label = { Text(strings.functionsNameHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fnDesc,
                    onValueChange = { fnDesc = it.take(180) },
                    label = { Text(strings.functionsDescHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fnParam,
                        onValueChange = { fnParam = it.replace(" ", "_").take(32) },
                        label = {
                            Text(
                                text = strings.functionsParamHint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.45f)
                    )
                    OutlinedTextField(
                        value = fnResponse,
                        onValueChange = { fnResponse = it.take(400) },
                        label = {
                            Text(
                                text = strings.functionsMockHint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.55f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .neighborBounce(footerBounce, 0)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.done,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    ExpressiveMorphButton(
                        onClick = {
                            onAddCustomFunction(
                                fnName.trim(),
                                fnDesc.trim().ifBlank { fnName.trim() },
                                fnParam.trim().ifBlank { "query" },
                                fnResponse.trim().ifBlank { "{\"status\":\"ok\"}" }
                            )
                            fnName = ""
                            fnDesc = ""
                        },
                        enabled = fnName.trim().isNotEmpty(),
                        modifier = Modifier
                            .height(48.dp)
                            .neighborBounce(footerBounce, 1, enabled = fnName.trim().isNotEmpty())
                            .testTag("add_custom_function_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.add,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
