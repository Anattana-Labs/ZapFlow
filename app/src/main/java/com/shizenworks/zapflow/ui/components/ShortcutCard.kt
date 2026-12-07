package com.shizenworks.zapflow.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.ui.theme.GlasmioText
import com.shizenworks.zapflow.ui.theme.ShortcutPalette
import io.github.neoruaa.glasmio.core.GlassDimensions
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.ui.GlasmioMenu
import io.github.neoruaa.glasmio.ui.GlasmioMenuItem

private val ShortcutCardShape = ContinuousRoundedRectangle(GlassDimensions().regularCornerRadius)
private val ShortcutEllipsisOuterShape = ContinuousRoundedRectangle(24.dp)
private val ShortcutEllipsisInnerShape = ContinuousRoundedRectangle(14.dp)

/**
 * Custom-composed colorful shortcut grid tile styled with Glasmio continuous shapes,
 * typography, SF icons, and Glasmio liquid context menu.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortcutCard(
    shortcut: Shortcut,
    onRun: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileColors = ShortcutPalette.resolve(shortcut.colorToken)
    val backgroundBrush = remember(tileColors.start, tileColors.end) {
        Brush.linearGradient(listOf(tileColors.start, tileColors.end))
    }
    var menuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(ShortcutCardShape)
            .background(backgroundBrush)
            .combinedClickable(
                role = Role.Button,
                onClick = onRun,
                onLongClick = { menuExpanded = true },
            )
            .semantics {
                contentDescription = "${shortcut.name}, ${shortcut.actions.size} actions"
            }
            .padding(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    SfIcon(
                        systemName = shortcut.iconName,
                        contentDescription = null,
                        size = 24.dp,
                        tint = tileColors.content,
                    )
                }

                GlasmioMenu(
                    expanded = menuExpanded,
                    onExpandedChange = { menuExpanded = it },
                    itemCount = 4,
                    anchor = { open ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(ShortcutEllipsisOuterShape)
                                .combinedClickable(
                                    role = Role.Button,
                                    onClick = open,
                                )
                                .semantics { contentDescription = "Shortcut options for ${shortcut.name}" },
                            contentAlignment = Alignment.TopEnd,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(ShortcutEllipsisInnerShape)
                                    .background(tileColors.content.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                SfIcon(
                                    systemName = "ellipsis",
                                    contentDescription = null,
                                    size = 14.dp,
                                    tint = tileColors.content,
                                )
                            }
                        }
                    },
                ) { backdrop, close ->
                    GlasmioMenuItem(
                        title = "Run",
                        onClick = { close(); onRun() },
                        systemName = "play.fill",
                        backdrop = backdrop,
                    )
                    GlasmioMenuItem(
                        title = "Edit",
                        onClick = { close(); onEdit() },
                        systemName = "pencil",
                        backdrop = backdrop,
                    )
                    GlasmioMenuItem(
                        title = "Duplicate",
                        onClick = { close(); onDuplicate() },
                        systemName = "plus.square.on.square",
                        backdrop = backdrop,
                    )
                    GlasmioMenuItem(
                        title = "Delete",
                        onClick = { close(); onDelete() },
                        systemName = "trash",
                        destructive = true,
                        backdrop = backdrop,
                    )
                }
            }

            Column {
                GlasmioText(
                    text = shortcut.name,
                    style = GlasmioTheme.textStyles.headline,
                    color = tileColors.content,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val actionCountLabel = if (shortcut.actions.size == 1) "1 action" else "${shortcut.actions.size} actions"
                GlasmioText(
                    text = actionCountLabel,
                    style = GlasmioTheme.textStyles.caption1,
                    color = tileColors.content.copy(alpha = 0.82f),
                    maxLines = 1,
                )
            }
        }
    }
}
