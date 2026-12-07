package io.github.neoruaa.glasmio.core

import android.app.ActivityManager
import android.content.Context

/**
 * Caches device memory tier once so Glass rendering can scale offscreen texture and pool
 * budgets on 2-3 GB RAM devices without altering any application logic.
 */
object GlasmioDeviceTier {
    private const val LOW_RAM_THRESHOLD_BYTES = 3_500_000_000L

    @Volatile
    private var initialized = false

    @Volatile
    var isLowRamDevice: Boolean = false
        private set

    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            isLowRamDevice = runCatching {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                if (am == null) {
                    false
                } else if (am.isLowRamDevice) {
                    true
                } else {
                    val info = ActivityManager.MemoryInfo()
                    am.getMemoryInfo(info)
                    info.totalMem in 1L..LOW_RAM_THRESHOLD_BYTES
                }
            }.getOrDefault(false)
            initialized = true
        }
    }
}
