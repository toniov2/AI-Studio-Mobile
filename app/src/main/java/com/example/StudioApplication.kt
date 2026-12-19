package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.media.LocalMediaCache
import com.example.perf.DevicePerformanceProfile
import java.io.File

class StudioApplication : Application(), ImageLoaderFactory {

    @Volatile
    private var coilImageLoader: ImageLoader? = null

    override fun onCreate() {
        super.onCreate()
        DevicePerformanceProfile.init(this)
        LocalMediaCache.configureForDevice(this)
    }

    override fun newImageLoader(): ImageLoader {
        DevicePerformanceProfile.init(this)
        val loader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(DevicePerformanceProfile.coilMemoryCachePercent)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "coil_image_cache"))
                    .maxSizeBytes(DevicePerformanceProfile.coilDiskCacheBytes)
                    .build()
            }
            .allowRgb565(DevicePerformanceProfile.preferRgb565)
            .crossfade(true)
            .build()
        coilImageLoader = loader
        return loader
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        LocalMediaCache.trimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        ) {
            coilImageLoader?.memoryCache?.clear()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        LocalMediaCache.trimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE)
        coilImageLoader?.memoryCache?.clear()
    }
}
