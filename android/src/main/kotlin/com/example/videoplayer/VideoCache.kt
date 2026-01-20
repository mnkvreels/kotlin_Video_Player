package com.example.videoplayer

import android.content.Context
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

object VideoCache {
    private var cache: SimpleCache? = null

    fun get(context: Context): SimpleCache {
        if (cache == null) {
            cache = SimpleCache(
                File(context.cacheDir, "reel_cache"),
                LeastRecentlyUsedCacheEvictor(300L * 1024 * 1024)
            )
        }
        return cache!!
    }
}
