package com.shizenworks.zapflow.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.shizenworks.zapflow.domain.model.ShortcutColorToken
import io.github.neoruaa.glasmio.core.GlasmioTheme

@Immutable
data class ShortcutTileColors(
    val start: Color,
    val end: Color,
    val content: Color = Color.White,
)

object ShortcutPalette {
    @Composable
    @ReadOnlyComposable
    fun resolve(token: ShortcutColorToken): ShortcutTileColors {
        val dark = GlasmioTheme.colors.isDark
        return when (token) {
            ShortcutColorToken.Blue -> if (dark) ShortcutTileColors(Color(0xFF0A84FF), Color(0xFF0055D4)) else ShortcutTileColors(Color(0xFF1A8CFF), Color(0xFF0066FF))
            ShortcutColorToken.Indigo -> if (dark) ShortcutTileColors(Color(0xFF5E5CE6), Color(0xFF3E3CB8)) else ShortcutTileColors(Color(0xFF5856D6), Color(0xFF4240B0))
            ShortcutColorToken.Purple -> if (dark) ShortcutTileColors(Color(0xFFBF5AF2), Color(0xFF8E34BE)) else ShortcutTileColors(Color(0xFFAF52DE), Color(0xFF8832B8))
            ShortcutColorToken.Pink -> if (dark) ShortcutTileColors(Color(0xFFFF375F), Color(0xFFC91E43)) else ShortcutTileColors(Color(0xFFFF2D55), Color(0xFFD1173C))
            ShortcutColorToken.Red -> if (dark) ShortcutTileColors(Color(0xFFFF453A), Color(0xFFC72B22)) else ShortcutTileColors(Color(0xFFFF3B30), Color(0xFFD62218))
            ShortcutColorToken.Orange -> if (dark) ShortcutTileColors(Color(0xFFFF9F0A), Color(0xFFD17700)) else ShortcutTileColors(Color(0xFFFF9500), Color(0xFFD97500))
            ShortcutColorToken.Yellow -> if (dark) ShortcutTileColors(Color(0xFFFFD60A), Color(0xFFC49E00), Color(0xFF1C1C1E)) else ShortcutTileColors(Color(0xFFFFCC00), Color(0xFFD6A300), Color(0xFF1C1C1E))
            ShortcutColorToken.Green -> if (dark) ShortcutTileColors(Color(0xFF30D158), Color(0xFF1E9E3E)) else ShortcutTileColors(Color(0xFF34C759), Color(0xFF209D41))
            ShortcutColorToken.Teal -> if (dark) ShortcutTileColors(Color(0xFF64D2FF), Color(0xFF1C9FD4), Color(0xFF0B2230)) else ShortcutTileColors(Color(0xFF32ADE6), Color(0xFF0E82B8))
            ShortcutColorToken.Slate -> if (dark) ShortcutTileColors(Color(0xFF636366), Color(0xFF48484A)) else ShortcutTileColors(Color(0xFF8E8E93), Color(0xFF636366))
        }
    }
}
