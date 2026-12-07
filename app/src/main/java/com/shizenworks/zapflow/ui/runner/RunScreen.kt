package com.shizenworks.zapflow.ui.runner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.shizenworks.zapflow.domain.model.StepStatus
import com.shizenworks.zapflow.ui.theme.GlasmioText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.scaffold.GlasmioProgressIndicator
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalContentPadding
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalEdgeToEdge
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonRole
import io.github.neoruaa.glasmio.ui.GlasmioAlertButtonSpec
import io.github.neoruaa.glasmio.ui.GlasmioAlertDialog
import io.github.neoruaa.glasmio.ui.GlasmioAlertFieldGroup
import io.github.neoruaa.glasmio.ui.GlasmioAlertTextField
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioCard
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioSectionTitle

@Composable
fun RunScreen(
    uiState: RunUiState,
    listState: LazyListState,
    contentPadding: PaddingValues,
    collapseProgress: State<Float>,
    onRunAgain: () -> Unit,
    onDismissError: () -> Unit,
) {
    val colors = GlasmioTheme.colors

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .glasmioHorizontalEdgeToEdge()
            .consumeWindowInsets(contentPadding),
        contentPadding = glasmioHorizontalContentPadding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "run-large-title") {
            GlasmioText(
                text = uiState.shortcut?.name ?: "Run Shortcut",
                style = GlasmioTheme.textStyles[IosTextStyle.LargeTitle, IosTextVariant.Emphasized],
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = collapseProgress.value.coerceIn(0f, 1f)
                        alpha = 1f - p
                        scaleX = 1f - 0.04f * p
                        scaleY = scaleX
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .offset(y = (-10).dp)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }

        item(key = "run-status-banner") {
            GlasmioCard(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when {
                        uiState.isRunning -> {
                            GlasmioProgressIndicator(size = 22.dp, color = colors.accent)
                            GlasmioText(
                                text = "Running workflow…",
                                style = GlasmioTheme.textStyles.headline,
                            )
                        }
                        uiState.errorMessage != null -> {
                            SfIcon("exclamationmark.triangle", null, size = 22.dp, tint = colors.destructive)
                            GlasmioText(
                                text = "Stopped with error",
                                style = GlasmioTheme.textStyles.headline,
                                color = colors.destructive,
                            )
                        }
                        else -> {
                            SfIcon("checkmark", null, size = 22.dp, tint = colors.accent)
                            GlasmioText(
                                text = "Completed",
                                style = GlasmioTheme.textStyles.headline,
                            )
                        }
                    }
                }
            }
        }

        if (uiState.steps.isNotEmpty()) {
            item(key = "run-steps") {
                GlasmioSectionTitle("Execution Steps")
                GlasmioGroupedList {
                    uiState.steps.forEachIndexed { index, step ->
                        val subtitle = when {
                            step.errorMessage != null -> step.errorMessage
                            step.outputPreview.isNotBlank() -> step.outputPreview
                            else -> step.status.name.lowercase().replaceFirstChar { it.uppercase() }
                        }
                        GlasmioListRow(
                            title = "${"  ".repeat(step.depth)}${step.title}",
                            subtitle = subtitle,
                            systemName = step.iconName,
                            showTopSeparator = index > 0,
                            trailing = {
                                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                    when (step.status) {
                                        StepStatus.RUNNING -> GlasmioProgressIndicator(size = 18.dp, color = colors.accent)
                                        StepStatus.COMPLETED -> SfIcon("checkmark", null, size = 18.dp, tint = colors.accent)
                                        StepStatus.FAILED -> SfIcon("xmark", null, size = 18.dp, tint = colors.destructive)
                                        else -> SfIcon("clock", null, size = 18.dp, tint = colors.tertiaryContent)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }

        if (!uiState.isRunning && !uiState.finalOutput.isNullOrBlank()) {
            item(key = "run-output") {
                GlasmioSectionTitle("Result")
                GlasmioCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        GlasmioText(
                            text = uiState.finalOutput,
                            style = GlasmioTheme.textStyles.body,
                        )
                    }
                }
            }
        }

        if (!uiState.isRunning) {
            item(key = "run-again") {
                Spacer(Modifier.height(4.dp))
                GlasmioButton(
                    onClick = onRunAgain,
                    size = GlasmioButtonSize.Large,
                    emphasis = GlassEmphasis.Prominent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    GlasmioText("Run Again")
                }
            }
        }
    }

    when (val prompt = uiState.promptState) {
        is RunPromptState.InputPrompt -> {
            var inputValue by remember(prompt) { mutableStateOf(TextFieldValue(prompt.defaultValue)) }
            GlasmioAlertDialog(
                visible = true,
                onDismissRequest = { prompt.deferred.complete(null) },
                title = prompt.prompt,
                buttons = listOf(
                    GlasmioAlertButtonSpec("Cancel", { prompt.deferred.complete(null) }, GlasmioAlertButtonRole.Cancel),
                    GlasmioAlertButtonSpec("Done", { prompt.deferred.complete(inputValue.text) }),
                ),
            ) {
                GlasmioAlertFieldGroup {
                    GlasmioAlertTextField(
                        value = inputValue,
                        onValueChange = { inputValue = it },
                        placeholder = "Enter value",
                    )
                }
            }
        }

        is RunPromptState.AlertPrompt -> {
            GlasmioAlertDialog(
                visible = true,
                onDismissRequest = { prompt.deferred.complete(Unit) },
                title = prompt.title,
                message = prompt.message,
                buttons = listOf(
                    GlasmioAlertButtonSpec("OK", { prompt.deferred.complete(Unit) }),
                ),
            )
        }

        RunPromptState.None -> Unit
    }

    GlasmioAlertDialog(
        visible = uiState.errorMessage != null,
        onDismissRequest = onDismissError,
        title = "Shortcut Error",
        message = uiState.errorMessage.orEmpty(),
        buttons = listOf(
            GlasmioAlertButtonSpec("OK", onDismissError, GlasmioAlertButtonRole.Cancel),
            GlasmioAlertButtonSpec("Retry", { onDismissError(); onRunAgain() }),
        ),
    )
}
