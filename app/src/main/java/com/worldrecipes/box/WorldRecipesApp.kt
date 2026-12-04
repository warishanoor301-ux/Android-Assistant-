package com.worldrecipes.box

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.worldrecipes.box.data.AppSettings
import com.worldrecipes.box.data.RecipeRepository
import com.worldrecipes.box.data.remote.Network

class WorldRecipesApp : Application(), ImageLoaderFactory {
    override fun onCreate() {
        super.onCreate()
        AppSettings.init(this)
        RecipeRepository.init(this)
    }

    /** Coil uses our OkHttp client (with User-Agent) so Wikipedia photos load reliably. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient(Network.client)
            .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.20).build() }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("dish_photos"))
                    .maxSizeBytes(150L * 1024 * 1024)
                    .build()
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
}
