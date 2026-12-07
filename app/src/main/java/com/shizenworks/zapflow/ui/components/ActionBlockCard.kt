package com.shizenworks.zapflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import com.shizenworks.zapflow.domain.actions.ActionDefinition
import com.shizenworks.zapflow.domain.actions.ActionParamSchema
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.ActionParam
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import com.shizenworks.zapflow.ui.theme.GlasmioText
import com.shizenworks.zapflow.ui.theme.ShortcutPalette
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioIconButton
import io.github.neoruaa.glasmio.ui.GlasmioPopUpButton
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import io.github.neoruaa.glasmio.ui.GlasmioStepper
import io.github.neoruaa.glasmio.ui.GlasmioSwitch
import io.github.neoruaa.glasmio.ui.GlasmioTextField
import kotlin.math.roundToInt

private val ActionBadgeShape = ContinuousRoundedRectangle(8.dp)

enum class BranchTarget {
    THEN,
    ELSE,
}

/**
 * Custom-composed action block editor card using Glasmio controls, shapes, and typography.
 * Supports top-level blocks as well as nested If/Otherwise and Repeat branches.
 */
@Composable
fun ActionBlockCard(
    block: ActionBlock,
    registry: ActionRegistry,
    onUpdateBlock: (ActionBlock) -> Unit,
    onDeleteBlock: () -> Unit,
    onAddNestedAction: (parentId: String, branch: BranchTarget) -> Unit,
    modifier: Modifier = Modifier,
    depth: Int = 0,
) {
    val definition: ActionDefinition = registry.definitionFor(block.type)
    val badgeColors = ShortcutPalette.resolve(definition.colorToken)
    val colors = GlasmioTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(ActionBadgeShape)
                    .background(badgeColors.start),
                contentAlignment = Alignment.Center,
            ) {
                SfIcon(
                    systemName = definition.iconName,
                    contentDescription = null,
                    size = 16.dp,
                    tint = badgeColors.content,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                GlasmioText(
                    text = definition.title,
                    style = GlasmioTheme.textStyles.headline,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            GlasmioIconButton(
                onClick = onDeleteBlock,
                modifier = Modifier.size(48.dp),
            ) {
                SfIcon(
                    systemName = "xmark",
                    contentDescription = "Remove ${definition.title}",
                    size = 15.dp,
                    tint = colors.secondaryContent,
                )
            }
        }

        definition.paramSchemas.forEach { schema ->
            ActionParamRow(
                schema = schema,
                block = block,
                onParamChanged = { key, value ->
                    val updatedParams = block.params.toMutableMap().apply { put(key, value) }
                    onUpdateBlock(block.copy(params = updatedParams))
                },
            )
        }

        if (definition.supportsChildren) {
            NestedBranchSection(
                label = if (definition.supportsElse) "If True" else "Do",
                blocks = block.children,
                registry = registry,
                depth = depth + 1,
                onUpdateChild = { updatedChild ->
                    onUpdateBlock(
                        block.copy(
                            children = block.children.map { if (it.id == updatedChild.id) updatedChild else it }
                        )
                    )
                },
                onDeleteChild = { childId ->
                    onUpdateBlock(block.copy(children = block.children.filterNot { it.id == childId }))
                },
                onAddNestedAction = onAddNestedAction,
                onAddToThisBranch = { onAddNestedAction(block.id, BranchTarget.THEN) },
            )
        }

        if (definition.supportsElse) {
            NestedBranchSection(
                label = "Otherwise",
                blocks = block.elseChildren,
                registry = registry,
                depth = depth + 1,
                onUpdateChild = { updatedChild ->
                    onUpdateBlock(
                        block.copy(
                            elseChildren = block.elseChildren.map { if (it.id == updatedChild.id) updatedChild else it }
                        )
                    )
                },
                onDeleteChild = { childId ->
                    onUpdateBlock(block.copy(elseChildren = block.elseChildren.filterNot { it.id == childId }))
                },
                onAddNestedAction = onAddNestedAction,
                onAddToThisBranch = { onAddNestedAction(block.id, BranchTarget.ELSE) },
            )
        }
    }
}

@Composable
private fun ActionParamRow(
    schema: ActionParamSchema,
    block: ActionBlock,
    onParamChanged: (String, ActionParam) -> Unit,
) {
    val colors = GlasmioTheme.colors
    when (schema) {
        is ActionParamSchema.Text -> {
            val current = block.textParam(schema.key)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GlasmioText(
                    text = schema.label,
                    style = GlasmioTheme.textStyles.caption1,
                    color = colors.secondaryContent,
                )
                GlasmioTextField(
                    value = current,
                    onValueChange = { onParamChanged(schema.key, ActionParam.TextValue(it)) },
                    placeholder = schema.placeholder,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        is ActionParamSchema.Switch -> {
            val current = block.boolParam(schema.key, true)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlasmioText(
                    text = schema.label,
                    style = GlasmioTheme.textStyles.body,
                )
                GlasmioSwitch(
                    checked = current,
                    onCheckedChange = { onParamChanged(schema.key, ActionParam.BooleanValue(it)) },
                )
            }
        }

        is ActionParamSchema.Slider -> {
            val current = block.floatParam(schema.key, 0.5f).coerceIn(schema.min, schema.max)
            val pct = (current * 100).roundToInt()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    GlasmioText(text = schema.label, style = GlasmioTheme.textStyles.body)
                    GlasmioText(
                        text = "$pct%",
                        style = GlasmioTheme.textStyles.subheadline,
                        color = colors.secondaryContent,
                    )
                }
                GlasmioSlider(
                    value = current,
                    onValueChange = { onParamChanged(schema.key, ActionParam.FloatValue(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        is ActionParamSchema.Stepper -> {
            val current = block.intParam(schema.key, schema.range.first).coerceIn(schema.range)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val unitSuffix = if (schema.unit.isNotEmpty()) " ${schema.unit}" else ""
                GlasmioText(
                    text = "${schema.label}: $current$unitSuffix",
                    style = GlasmioTheme.textStyles.body,
                )
                GlasmioStepper(
                    value = current,
                    onValueChange = { onParamChanged(schema.key, ActionParam.NumberValue(it)) },
                    range = schema.range,
                )
            }
        }

        is ActionParamSchema.Choice -> {
            val current = block.choiceParam(schema.key, schema.options.firstOrNull().orEmpty())
                .takeIf { it in schema.options } ?: schema.options.firstOrNull().orEmpty()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlasmioText(text = schema.label, style = GlasmioTheme.textStyles.body)
                GlasmioPopUpButton(
                    selected = current,
                    items = schema.options,
                    onSelected = { onParamChanged(schema.key, ActionParam.ChoiceValue(it)) },
                    label = { it },
                )
            }
        }
    }
}

@Composable
private fun NestedBranchSection(
    label: String,
    blocks: List<ActionBlock>,
    registry: ActionRegistry,
    depth: Int,
    onUpdateChild: (ActionBlock) -> Unit,
    onDeleteChild: (String) -> Unit,
    onAddNestedAction: (parentId: String, branch: BranchTarget) -> Unit,
    onAddToThisBranch: () -> Unit,
) {
    val colors = GlasmioTheme.colors
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(if (blocks.isEmpty()) 48.dp else 80.dp)
                .clip(ContinuousRoundedRectangle(2.dp))
                .background(colors.accent.copy(alpha = 0.55f)),
        )
        Spacer(Modifier.width(10.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(ContinuousRoundedRectangle(14.dp))
                .background(colors.groupedBackground.copy(alpha = 0.65f))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlasmioText(
                text = label,
                style = GlasmioTheme.textStyles.caption1,
                fontWeight = FontWeight.SemiBold,
                color = colors.accent,
            )
            blocks.forEach { child ->
                ActionBlockCard(
                    block = child,
                    registry = registry,
                    onUpdateBlock = onUpdateChild,
                    onDeleteBlock = { onDeleteChild(child.id) },
                    onAddNestedAction = onAddNestedAction,
                    depth = depth,
                )
            }
            GlasmioButton(
                onClick = onAddToThisBranch,
                size = GlasmioButtonSize.Small,
            ) {
                GlasmioText("+ Add to $label")
            }
        }
    }
}
