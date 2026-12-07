package io.github.neoruaa.glasmio.glass.render

import io.github.neoruaa.glasmio.core.GlasmioDeviceTier

/** Invalid policies retain full resolution; supported source textures span 1/4x through 1x (capped at 0.5x on 2-3 GB RAM devices). */
internal fun resolveBackdropSamplingScale(requestedScale: Float): Float {
    val maxScale = if (GlasmioDeviceTier.isLowRamDevice) 0.5f else 1f
    return if (requestedScale.isFinite()) requestedScale.coerceIn(0.25f, maxScale) else maxScale
}
