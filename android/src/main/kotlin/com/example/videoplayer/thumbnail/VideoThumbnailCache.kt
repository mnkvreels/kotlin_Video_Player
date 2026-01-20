package com.example.videoplayer

import android.graphics.Bitmap
import android.util.LruCache

object VideoThumbnailCache {

    private val cache = object : LruCache<String, Bitmap>(30) {}

    fun get(url: String): Bitmap? = cache.get(url)

    fun put(url: String, bitmap: Bitmap) {
        cache.put(url, bitmap)
    }
}
