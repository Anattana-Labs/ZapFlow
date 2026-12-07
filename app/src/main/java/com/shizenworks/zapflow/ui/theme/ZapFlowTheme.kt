package com.shizenworks.zapflow.ui.theme

import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.neoruaa.glasmio.core.GlassAppearance
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.glasmioTypography
import io.github.neoruaa.glasmio.icons.GlasmioIconProvider
import io.github.neoruaa.glasmio.icons.GlasmioIconResolver
import io.github.neoruaa.glasmio.icons.LocalGlasmioIconTint
import io.github.neoruaa.glasmio.icons.MaterialGlasmioIconResolver

/**
 * Custom icon resolver for ZapFlow.
 * Delegates to Glasmio's Apache-2.0 Material icon fallback by default.
 * Plug in custom ImageVectors here if you want bespoke icons for specific action names.
 */
object ZapFlowIconResolver : GlasmioIconResolver {
    override fun resolve(systemName: String) = MaterialGlasmioIconResolver.resolve(systemName)
}

/**
 * Theme root for ZapFlow.
 *
 * Optional licensed symbol font hook:
 * Pass a host-owned [Typeface] to [symbolTypeface] (e.g. loaded via ResourcesCompat.getFont
 * or Typeface.createFromAsset) to enable custom glyph metrics in [GlasmioIconProvider].
 * By default this stays null so no proprietary font is bundled.
 */
@Composable
fun ZapFlowTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    reduceTransparency: Boolean = false,
    symbolTypeface: Typeface? = null,
    content: @Composable () -> Unit,
) {
    val typography = remember { glasmioTypography() }
    val appearance = remember(reduceTransparency) {
        GlassAppearance(
            liquidGlassEnabled = !reduceTransparency,
            reduceTransparency = reduceTransparency,
        )
    }
    GlasmioIconProvider(
        symbolTypeface = symbolTypeface,
        resolver = ZapFlowIconResolver,
    ) {
        GlasmioTheme(
            isDark = isDark,
            typography = typography,
            appearance = appearance,
            content = content,
        )
    }
}

/**
 * Pure Foundation text component styled exclusively with Glasmio typography and color tokens,
 * avoiding any Material3 Text dependency.
 */
@Composable
fun GlasmioText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = GlasmioTheme.textStyles.body,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val resolvedColor = when {
        color.isSpecified -> color
        style.color.isSpecified -> style.color
        else -> LocalGlasmioIconTint.current()
    }
    val mergedStyle = style.merge(
        TextStyle(
            color = resolvedColor,
            fontWeight = fontWeight,
            textAlign = textAlign ?: TextAlign.Unspecified,
        )
    )
    BasicText(
        text = text,
        modifier = modifier,
        style = mergedStyle,
        maxLines = maxLines,
        overflow = overflow,
    )
}
