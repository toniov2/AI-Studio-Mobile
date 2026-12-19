package com.example.perf

import android.app.ActivityManager
import android.content.Context
import kotlin.math.roundToInt

enum class PerformanceTier {
    LEGACY_LOW_RAM,
    MID_TIER,
    MODERN
}

/**
 * Runtime hardware capability detector tuned so older low-RAM / dual-or-quad-core devices
 * (including 2010–2015 phones running custom Android 17 builds) stay fluid without OOM or GC stalls,
 * while preserving 100% of UI features and animations.
 */
object DevicePerformanceProfile {
    private const val MIB = 1024L * 1024L

    @Volatile
    var tier: PerformanceTier = PerformanceTier.MODERN
        private set

    @Volatile
    var cpuCores: Int = 4
        private set

    @Volatile
    var maxHeapBytes: Long = 256L * MIB
        private set

    @Volatile
    var isLowRamDevice: Boolean = false
        private set

    @Volatile
    private var initialized: Boolean = false

    fun init(context: Context) {
        if (initialized) return
        val appContext = context.applicationContext
        val am = runCatching {
            appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        }.getOrNull()
        val lowRam = am?.isLowRamDevice ?: false
        val maxHeap = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * MIB)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

        isLowRamDevice = lowRam
        maxHeapBytes = maxHeap
        cpuCores = cores
        tier = resolveTier(
            maxHeapBytes = maxHeap,
            isLowRamDevice = lowRam,
            cpuCores = cores
        )
        initialized = true
    }

    val isLegacyOrLowRam: Boolean
        get() = tier == PerformanceTier.LEGACY_LOW_RAM

    val preferRgb565: Boolean
        get() = tier == PerformanceTier.LEGACY_LOW_RAM

    val thumbnailCacheBytes: Int
        get() = computeThumbnailCacheBytes(maxHeapBytes, isLowRamDevice)

    val thumbnailMaxDimensionPx: Int
        get() = computeThumbnailMaxDimensionPx(tier)

    val fullscreenImageMaxDimensionPx: Int
        get() = computeFullscreenImageMaxDimensionPx(tier)

    val attachmentImageMaxDimensionPx: Int
        get() = computeAttachmentImageMaxDimensionPx(tier)

    val coilMemoryCachePercent: Double
        get() = computeCoilMemoryCachePercent(tier)

    val coilDiskCacheBytes: Long
        get() = computeCoilDiskCacheBytes(tier)

    val streamEmitIntervalMs: Long
        get() = computeStreamEmitIntervalMs(tier, cpuCores)

    internal fun resolveTier(
        maxHeapBytes: Long,
        isLowRamDevice: Boolean,
        cpuCores: Int
    ): PerformanceTier {
        val heapMb = maxHeapBytes / MIB
        return when {
            isLowRamDevice || heapMb <= 192L || cpuCores <= 2 -> PerformanceTier.LEGACY_LOW_RAM
            heapMb <= 320L || cpuCores <= 4 -> PerformanceTier.MID_TIER
            else -> PerformanceTier.MODERN
        }
    }

    internal fun computeThumbnailCacheBytes(maxHeapBytes: Long, isLowRamDevice: Boolean): Int {
        val heapMb = (maxHeapBytes / MIB).coerceAtLeast(32L)
        return when {
            isLowRamDevice || heapMb <= 192L -> (4 * 1024 * 1024)
            heapMb <= 320L -> (8 * 1024 * 1024)
            else -> {
                val dynamicCap = (maxHeapBytes * 0.05).roundToInt()
                dynamicCap.coerceIn(8 * 1024 * 1024, 16 * 1024 * 1024)
            }
        }
    }

    internal fun computeThumbnailMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 320
        PerformanceTier.MID_TIER -> 440
        PerformanceTier.MODERN -> 512
    }

    internal fun computeFullscreenImageMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 1024
        PerformanceTier.MID_TIER -> 1280
        PerformanceTier.MODERN -> 1600
    }

    internal fun computeAttachmentImageMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 1200
        PerformanceTier.MID_TIER -> 1440
        PerformanceTier.MODERN -> 1600
    }

    internal fun computeCoilMemoryCachePercent(tier: PerformanceTier): Double = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 0.10
        PerformanceTier.MID_TIER -> 0.15
        PerformanceTier.MODERN -> 0.20
    }

    internal fun computeCoilDiskCacheBytes(tier: PerformanceTier): Long = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 16L * MIB
        PerformanceTier.MID_TIER -> 24L * MIB
        PerformanceTier.MODERN -> 32L * MIB
    }

    internal fun computeStreamEmitIntervalMs(tier: PerformanceTier, cpuCores: Int): Long = when {
        tier == PerformanceTier.LEGACY_LOW_RAM || cpuCores <= 2 -> 150L
        tier == PerformanceTier.MID_TIER || cpuCores <= 4 -> 125L
        else -> 100L
    }
}
