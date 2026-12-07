package com.shizenworks.zapflow.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.kyant.capsule.ContinuousRoundedRectangle
import com.shizenworks.zapflow.domain.actions.ActionCategory
import com.shizenworks.zapflow.domain.actions.ActionDefinition
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import com.shizenworks.zapflow.ui.theme.GlasmioText
import com.shizenworks.zapflow.ui.theme.ShortcutPalette
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlassEmphasis
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.scaffold.rememberGlasmioHeaderScrollEdge
import io.github.neoruaa.glasmio.ui.GlasmioBottomSheet
import io.github.neoruaa.glasmio.ui.GlasmioButton
import io.github.neoruaa.glasmio.ui.GlasmioButtonSize
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow
import io.github.neoruaa.glasmio.ui.GlasmioSearchBar
import io.github.neoruaa.glasmio.ui.GlasmioSheetTopToolbar
import io.github.neoruaa.glasmio.ui.LocalGlasmioSheetContentPadding

@Composable
fun AddActionSheet(
    visible: Boolean,
    registry: ActionRegistry,
    onDismiss: () -> Unit,
    onSelectAction: (ActionDefinition) -> Unit,
) {
    val listState = rememberLazyListState()
    var query by remember { mutableStateOf(TextFieldValue("")) }
    var searching by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(ActionCategory.ALL) }

    val allActions = remember(registry) { registry.allDefinitions() }
    val filteredActions = remember(allActions, query.text, selectedCategory) {
        val term = query.text.trim()
        allActions.filter { def ->
            val categoryMatch = selectedCategory == ActionCategory.ALL || def.category == selectedCategory
            val queryMatch = term.isEmpty() ||
                def.title.contains(term, ignoreCase = true) ||
                def.subtitle.contains(term, ignoreCase = true)
            categoryMatch && queryMatch
        }
    }

    GlasmioBottomSheet(
        visible = visible,
        skipPartiallyExpanded = false,
        onDismissRequest = onDismiss,
        topBar = { GlasmioSheetTopToolbar(title = "Add Action") },
        topBarBlurProgress = rememberGlasmioHeaderScrollEdge(listState),
    ) {
        val safePadding = LocalGlasmioSheetContentPadding.current
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = listState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = safePadding.calculateTopPadding() + 8.dp,
                bottom = safePadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "add-action-search") {
                GlasmioSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    active = searching,
                    onActiveChange = { searching = it },
                    onClose = {
                        query = TextFieldValue("")
                        searching = false
                    },
                    placeholder = "Search Actions",
                    closeContentDescription = "Clear search",
                )
            }

            item(key = "add-action-categories") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ActionCategory.entries.forEach { category ->
                        val isSelected = category == selectedCategory
                        GlasmioButton(
                            onClick = { selectedCategory = category },
                            size = GlasmioButtonSize.Small,
                            emphasis = if (isSelected) GlassEmphasis.Prominent else GlassEmphasis.Regular,
                        ) {
                            GlasmioText(category.label)
                        }
                    }
                }
            }

            if (filteredActions.isEmpty()) {
                item(key = "add-action-empty") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GlasmioText(
                            text = "No matching actions",
                            style = GlasmioTheme.textStyles.subheadline,
                            color = GlasmioTheme.colors.secondaryContent,
                        )
                    }
                }
            } else {
                item(key = "add-action-list") {
                    GlasmioGroupedList {
                        filteredActions.forEachIndexed { index, def ->
                            val badge = ShortcutPalette.resolve(def.colorToken)
                            GlasmioListRow(
                                title = def.title,
                                subtitle = def.subtitle,
                                showTopSeparator = index > 0,
                                leading = {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(ContinuousRoundedRectangle(7.dp))
                                            .background(badge.start),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        SfIcon(
                                            systemName = def.iconName,
                                            contentDescription = null,
                                            size = 16.dp,
                                            tint = badge.content,
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectAction(def)
                                    onDismiss()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
