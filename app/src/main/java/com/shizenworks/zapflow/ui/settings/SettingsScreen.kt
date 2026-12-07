package com.shizenworks.zapflow.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shizenworks.zapflow.data.preferences.ThemeMode
import com.shizenworks.zapflow.data.preferences.UserSettings
import com.shizenworks.zapflow.ui.theme.GlasmioText
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.IosTextStyle
import io.github.neoruaa.glasmio.core.IosTextVariant
import io.github.neoruaa.glasmio.icons.SfIcon
import io.github.neoruaa.glasmio.preference.GlasmioEnumListPreference
import io.github.neoruaa.glasmio.preference.GlasmioPreferenceGroupTitle
import io.github.neoruaa.glasmio.preference.GlasmioSwitchPreference
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalContentPadding
import io.github.neoruaa.glasmio.scaffold.glasmioHorizontalEdgeToEdge
import io.github.neoruaa.glasmio.ui.GlasmioGroupedList
import io.github.neoruaa.glasmio.ui.GlasmioListRow

@Composable
fun SettingsScreen(
    settings: UserSettings,
    actionCount: Int,
    listState: LazyListState,
    contentPadding: PaddingValues,
    collapseProgress: State<Float>,
    onThemeModeChange: (ThemeMode) -> Unit,
    onReduceTransparencyChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .glasmioHorizontalEdgeToEdge()
            .consumeWindowInsets(contentPadding),
        contentPadding = glasmioHorizontalContentPadding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "settings-large-title") {
            GlasmioText(
                text = "Settings",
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

        item(key = "settings-appearance") {
            Column {
                GlasmioPreferenceGroupTitle("Appearance")
                GlasmioGroupedList {
                    GlasmioEnumListPreference(
                        title = { GlasmioText("Theme") },
                        icon = { SfIcon("moon", null) },
                        selectedValue = settings.themeMode,
                        valueText = { it.label },
                        onValueSelected = onThemeModeChange,
                        showTopSeparator = false,
                    )
                    GlasmioSwitchPreference(
                        title = { GlasmioText("Reduce Transparency") },
                        description = "Uses opaque surfaces in place of backdrop refraction",
                        icon = { SfIcon("eye", null) },
                        checked = settings.reduceTransparency,
                        onCheckedChange = onReduceTransparencyChange,
                        showTopSeparator = true,
                    )
                }
            }
        }

        item(key = "settings-feedback") {
            Column {
                GlasmioPreferenceGroupTitle("Feedback")
                GlasmioGroupedList {
                    GlasmioSwitchPreference(
                        title = { GlasmioText("Haptic Feedback") },
                        icon = { SfIcon("hand.tap", null) },
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onHapticsChange,
                        showTopSeparator = false,
                    )
                }
            }
        }

        item(key = "settings-about") {
            Column {
                GlasmioPreferenceGroupTitle("About")
                GlasmioGroupedList {
                    GlasmioListRow(
                        title = "ZapFlow",
                        detail = "1.0",
                        showTopSeparator = false,
                    )
                    GlasmioListRow(
                        title = "Available Actions",
                        detail = actionCount.toString(),
                    )
                    GlasmioListRow(
                        title = "UI Framework",
                        detail = "Glasmio 0.1.6",
                    )
                }
            }
        }
    }
}
