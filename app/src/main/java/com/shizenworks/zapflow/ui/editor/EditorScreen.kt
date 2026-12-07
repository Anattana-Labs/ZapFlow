package com.shizenworks.zapflow.ui.editor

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.ShortcutColorToken
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import com.shizenworks.zapflow.ui.components.ActionBlockCard
import com.shizenworks.zapflow.ui.components.BranchTarget
import com.shizenworks.zapflow.ui.theme.GlasmioText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalContentPadding
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalEdgeToEdge
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioListSwipeAction
import io.github.neoruaa.glasmio.ui.GlasmioListSwipeActions
import io.github.neoruaa.glasmio.ui.GlasmioPopUpButton
import io.github.neoruaa.glasmio.ui.GlasmioReorderableGroup
import io.github.neoruaa.glasmio.ui.GlasmioSectionTitle
import io.github.neoruaa.glasmio.ui.GlasmioTextField

private val editorIconOptions = listOf(
    "bolt.fill",
    "sun.max",
    "doc.on.clipboard",
    "speaker.wave.2",
    "square.and.arrow.up",
    "bell",
    "safari",
    "calendar",
    "flashlight.on.fill",
    "gearshape",
)

@Composable
fun EditorScreen(
    shortcut: Shortcut?,
    registry: ActionRegistry,
    listState: LazyListState,
    contentPadding: PaddingValues,
    collapseProgress: State<Float>,
    onNameChange: (String) -> Unit,
    onIconChange: (String) -> Unit,
    onColorChange: (ShortcutColorToken) -> Unit,
    onReorderActions: (List<com.shizenworks.zapflow.domain.model.ActionBlock>) -> Unit,
    onUpdateBlock: (com.shizenworks.zapflow.domain.model.ActionBlock) -> Unit,
    onDeleteBlock: (String) -> Unit,
    onAddAction: (com.shizenworks.zapflow.domain.actions.ActionDefinition, String?, BranchTarget) -> Unit,
    onRun: (Shortcut) -> Unit,
) {
    val colors = GlasmioTheme.colors
    var showAddSheet by remember { mutableStateOf(false) }
    var pendingParentId by remember { mutableStateOf<String?>(null) }
    var pendingBranch by remember { mutableStateOf(BranchTarget.THEN) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .glasmioHorizontalEdgeToEdge()
                .consumeWindowInsets(contentPadding),
            contentPadding = glasmioHorizontalContentPadding(
                PaddingValues(
                    start = contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                    top = contentPadding.calculateTopPadding(),
                    end = contentPadding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                    bottom = contentPadding.calculateBottomPadding() + 88.dp,
                )
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "editor-large-title") {
                GlasmioText(
                    text = shortcut?.name?.ifBlank { "New Shortcut" } ?: "Edit Shortcut",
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

            if (shortcut != null) {
                item(key = "editor-details") {
                    GlasmioSectionTitle("Shortcut")
                    GlasmioGroupedList {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            GlasmioTextField(
                                value = shortcut.name,
                                onValueChange = onNameChange,
                                placeholder = "Shortcut Name",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        GlasmioListRow(
                            title = "Color",
                            trailing = {
                                GlasmioPopUpButton(
                                    selected = shortcut.colorToken,
                                    items = ShortcutColorToken.entries,
                                    onSelected = onColorChange,
                                    label = { it.name },
                                )
                            },
                        )
                        GlasmioListRow(
                            title = "Icon",
                            trailing = {
                                GlasmioPopUpButton(
                                    selected = shortcut.iconName.takeIf { it in editorIconOptions } ?: editorIconOptions.first(),
                                    items = editorIconOptions,
                                    onSelected = onIconChange,
                                    label = { it },
                                )
                            },
                        )
                    }
                }

                item(key = "editor-actions-header") {
                    GlasmioSectionTitle("Actions (${shortcut.actions.size})")
                }

                if (shortcut.actions.isEmpty()) {
                    item(key = "editor-empty-actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SfIcon("plus.circle", null, size = 34.dp, tint = colors.tertiaryContent)
                            GlasmioText(
                                text = "Add actions to build your workflow",
                                style = GlasmioTheme.textStyles.subheadline,
                                color = colors.secondaryContent,
                                textAlign = TextAlign.Center,
                            )
                            GlasmioButton(
                                onClick = {
                                    pendingParentId = null
                                    showAddSheet = true
                                },
                                size = GlasmioButtonSize.Medium,
                            ) {
                                GlasmioText("+ Add Action")
                            }
                        }
                    }
                } else {
                    item(key = "editor-actions-list") {
                        GlasmioReorderableGroup(
                            items = shortcut.actions,
                            onReorder = onReorderActions,
                            dragHandleContentDescription = "Reorder action",
                            moveUpLabel = "Move up",
                            moveDownLabel = "Move down",
                        ) { block ->
                            var swipeRevealed by remember(block.id) { mutableStateOf(false) }
                            GlasmioListSwipeActions(
                                revealed = swipeRevealed,
                                onRevealedChange = { swipeRevealed = it },
                                modifier = Modifier.weight(1f),
                                actions = {
                                    GlasmioListSwipeAction(
                                        systemName = "trash",
                                        onClick = {
                                            swipeRevealed = false
                                            onDeleteBlock(block.id)
                                        },
                                        containerColor = colors.destructive,
                                        label = "Delete",
                                    )
                                },
                            ) {
                                ActionBlockCard(
                                    block = block,
                                    registry = registry,
                                    onUpdateBlock = onUpdateBlock,
                                    onDeleteBlock = { onDeleteBlock(block.id) },
                                    onAddNestedAction = { parentId, branch ->
                                        pendingParentId = parentId
                                        pendingBranch = branch
                                        showAddSheet = true
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (shortcut != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlasmioButton(
                    onClick = {
                        pendingParentId = null
                        showAddSheet = true
                    },
                    size = GlasmioButtonSize.Large,
                    emphasis = GlassEmphasis.Regular,
                    modifier = Modifier.weight(1f),
                ) {
                    GlasmioText("+ Add Action")
                }
                GlasmioButton(
                    onClick = { onRun(shortcut) },
                    size = GlasmioButtonSize.Large,
                    emphasis = GlassEmphasis.Prominent,
                    enabled = shortcut.actions.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                ) {
                    GlasmioText("Run")
                }
            }
        }

        AddActionSheet(
            visible = showAddSheet,
            registry = registry,
            onDismiss = { showAddSheet = false },
            onSelectAction = { def ->
                onAddAction(def, pendingParentId, pendingBranch)
            },
        )
    }
}
