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
    var totalRamBytes: Long = Long.MAX_VALUE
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
        val totalRam = runCatching {
            if (am != null) {
                val info = ActivityManager.MemoryInfo()
                am.getMemoryInfo(info)
                info.totalMem.takeIf { it > 0L } ?: Long.MAX_VALUE
            } else {
                Long.MAX_VALUE
            }
        }.getOrDefault(Long.MAX_VALUE)
        val maxHeap = Runtime.getRuntime().maxMemory().coerceAtLeast(32L * MIB)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)

        isLowRamDevice = lowRam
        totalRamBytes = totalRam
        maxHeapBytes = maxHeap
        cpuCores = cores
        tier = resolveTier(
            maxHeapBytes = maxHeap,
            isLowRamDevice = lowRam,
            cpuCores = cores,
            totalRamBytes = totalRam
        )
        initialized = true
    }

    val isLegacyOrLowRam: Boolean
        get() = tier == PerformanceTier.LEGACY_LOW_RAM

    val preferRgb565: Boolean
        get() = tier == PerformanceTier.LEGACY_LOW_RAM

    val thumbnailCacheBytes: Int
        get() = computeThumbnailCacheBytes(maxHeapBytes, isLowRamDevice, totalRamBytes)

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
        cpuCores: Int,
        totalRamBytes: Long = Long.MAX_VALUE
    ): PerformanceTier {
        val heapMb = maxHeapBytes / MIB
        val ramMb = if (totalRamBytes == Long.MAX_VALUE) Long.MAX_VALUE else totalRamBytes / MIB
        return when {
            isLowRamDevice || ramMb <= 2300L || heapMb <= 192L || cpuCores <= 2 -> PerformanceTier.LEGACY_LOW_RAM
            ramMb <= 3400L || heapMb <= 320L || cpuCores <= 4 -> PerformanceTier.MID_TIER
            else -> PerformanceTier.MODERN
        }
    }

    internal fun computeThumbnailCacheBytes(
        maxHeapBytes: Long,
        isLowRamDevice: Boolean,
        totalRamBytes: Long = Long.MAX_VALUE
    ): Int {
        val heapMb = (maxHeapBytes / MIB).coerceAtLeast(32L)
        val ramMb = if (totalRamBytes == Long.MAX_VALUE) Long.MAX_VALUE else totalRamBytes / MIB
        return when {
            isLowRamDevice || ramMb <= 2300L || heapMb <= 192L -> (3 * 1024 * 1024)
            ramMb <= 3400L || heapMb <= 320L -> (6 * 1024 * 1024)
            else -> {
                val dynamicCap = (maxHeapBytes * 0.05).roundToInt()
                dynamicCap.coerceIn(8 * 1024 * 1024, 16 * 1024 * 1024)
            }
        }
    }

    internal fun computeThumbnailMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 288
        PerformanceTier.MID_TIER -> 420
        PerformanceTier.MODERN -> 512
    }

    internal fun computeFullscreenImageMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 960
        PerformanceTier.MID_TIER -> 1280
        PerformanceTier.MODERN -> 1600
    }

    internal fun computeAttachmentImageMaxDimensionPx(tier: PerformanceTier): Int = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 1120
        PerformanceTier.MID_TIER -> 1440
        PerformanceTier.MODERN -> 1600
    }

    internal fun computeCoilMemoryCachePercent(tier: PerformanceTier): Double = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 0.08
        PerformanceTier.MID_TIER -> 0.14
        PerformanceTier.MODERN -> 0.20
    }

    internal fun computeCoilDiskCacheBytes(tier: PerformanceTier): Long = when (tier) {
        PerformanceTier.LEGACY_LOW_RAM -> 12L * MIB
        PerformanceTier.MID_TIER -> 24L * MIB
        PerformanceTier.MODERN -> 32L * MIB
    }

    internal fun computeStreamEmitIntervalMs(tier: PerformanceTier, cpuCores: Int): Long = when {
        tier == PerformanceTier.LEGACY_LOW_RAM || cpuCores <= 2 -> 150L
        tier == PerformanceTier.MID_TIER || cpuCores <= 4 -> 125L
        else -> 100L
    }
}
