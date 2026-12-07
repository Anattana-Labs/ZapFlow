package com.shizenworks.zapflow.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.ui.components.ShortcutCard
import com.shizenworks.zapflow.ui.theme.GlasmioText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.scaffold.GlasmioPullToRefreshBox
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalContentPadding
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalEdgeToEdge
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize

@Composable
fun LibraryScreen(
    shortcuts: List<Shortcut>,
    isRefreshing: Boolean,
    gridState: LazyGridState,
    contentPadding: PaddingValues,
    collapseProgress: State<Float>,
    onRefresh: () -> Unit,
    onCreateShortcut: () -> Unit,
    onRunShortcut: (Shortcut) -> Unit,
    onEditShortcut: (Shortcut) -> Unit,
    onDuplicateShortcut: (Shortcut) -> Unit,
    onDeleteShortcut: (Shortcut) -> Unit,
) {
    val colors = GlasmioTheme.colors
    GlasmioPullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
        indicatorPadding = PaddingValues(top = contentPadding.calculateTopPadding()),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .glasmioHorizontalEdgeToEdge()
                .consumeWindowInsets(contentPadding),
            contentPadding = glasmioHorizontalContentPadding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "library-large-title", span = { GridItemSpan(maxLineSpan) }) {
                GlasmioText(
                    text = "All Shortcuts",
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

            if (shortcuts.isEmpty()) {
                item(key = "library-empty", span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SfIcon(
                            systemName = "bolt.fill",
                            contentDescription = null,
                            size = 36.dp,
                            tint = colors.tertiaryContent,
                        )
                        GlasmioText(
                            text = "No Shortcuts Yet",
                            style = GlasmioTheme.textStyles.title2,
                        )
                        GlasmioText(
                            text = "Tap + to create your first automated workflow.",
                            style = GlasmioTheme.textStyles.subheadline,
                            color = colors.secondaryContent,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        GlasmioButton(
                            onClick = onCreateShortcut,
                            size = GlasmioButtonSize.Medium,
                        ) {
                            GlasmioText("Create Shortcut")
                        }
                    }
                }
            } else {
                items(shortcuts, key = { it.id }, contentType = { "shortcut_card" }) { shortcut ->
                    ShortcutCard(
                        shortcut = shortcut,
                        onRun = { onRunShortcut(shortcut) },
                        onEdit = { onEditShortcut(shortcut) },
                        onDuplicate = { onDuplicateShortcut(shortcut) },
                        onDelete = { onDeleteShortcut(shortcut) },
                    )
                }
            }
        }
    }
}
