package com.example.videoplayer

import android.content.Context
import android.util.Log
import android.view.TextureView
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Player.REPEAT_MODE_ONE
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager

@UnstableApi
class ReelVideoEngine(context: Context,viewId: Int) {

    private val player: ExoPlayer
    private val textureView: TextureView
    private val preloadManager: DefaultPreloadManager
    private lateinit var mediaItems: List<MediaItem>


    init {
        val cacheFactory = CacheDataSource.Factory()
            .setCache(VideoCache.get(context))
            .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        preloadManager =
            DefaultPreloadManager.Builder(
                context,
                ReelPreloadControl()
            )
                .setMediaSourceFactory(
                    DefaultMediaSourceFactory(cacheFactory)
                )
                .build()

        player = ExoPlayer.Builder(context).build()

        // 🔥 THIS IS THE KEY
        textureView = TextureView(context)
        player.setVideoTextureView(textureView)
        player.repeatMode = REPEAT_MODE_ONE
        /*player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                *//*if (state == Player.STATE_READY) {
                    textureView.alpha = 1f
                } else if (state == Player.STATE_BUFFERING) {
                    // keep previous frame visible
                    textureView.alpha = 1f
                }*//*
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                super.onTimelineChanged(timeline, reason)
                player.duration
            }
        })*/
        player.addListener(object : Player.Listener {

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                VideoplayerPlugin.channel.invokeMethod(
                    "onPlaybackChanged",
                    mapOf(
                        "id" to viewId,
                        "playing" to isPlaying,
                        "index" to player.currentMediaItemIndex
                    )
                )
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_BUFFERING) {
                    VideoplayerPlugin.channel.invokeMethod(
                        "onBuffering",
                        mapOf(
                            "id" to viewId,
                            "index" to player.currentMediaItemIndex
                        )
                    )
                }
            }

            override fun onRenderedFirstFrame() {
                VideoplayerPlugin.channel.invokeMethod(
                    "onFirstFrame",
                    mapOf(
                        "id" to viewId,
                        "index" to player.currentMediaItemIndex
                    )
                )
            }

            override fun onPlayerError(error: PlaybackException) {
                VideoplayerPlugin.channel.invokeMethod(
                    "onError",
                    mapOf(
                        "id" to viewId,
                        "index" to player.currentMediaItemIndex,
                        "message" to error.message
                    )
                )
            }
        })


    }

    fun setUrls(urls: List<String>) {
        mediaItems = urls.map {
            MediaItem.Builder()
                .setUri(it)
                .setMimeType(
                    if (it.endsWith(".m3u8"))
                        MimeTypes.APPLICATION_M3U8
                    else MimeTypes.VIDEO_MP4
                )
                .build()
        }

        // 🔥 SET PLAYLIST ONCE
        player.setMediaItems(mediaItems)
        player.prepare()

        // Preload for caching only
        preloadManager.reset()
        mediaItems.forEachIndexed { index, item ->
            preloadManager.add(item, index)
        }
        preloadManager.invalidate()
    }

    fun attachTo(container: FrameLayout, index: Int) {

        // Attach TextureView (do NOT recreate)
        if (textureView.parent !== container) {
            (textureView.parent as? ViewGroup)?.removeView(textureView)
            container.addView(
                textureView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }

        // Update preload priority
        preloadManager.setCurrentPlayingIndex(index)
        preloadManager.invalidate()

        // 🔥 SEEK — DO NOT RESET PLAYLIST
        player.seekTo(index, 0L)
        player.play()

        Log.d(
            "Player",
            "Item ${player.currentMediaItemIndex + 1} of ${player.mediaItemCount}"
        )
    }




    fun pause() {
        player.pause()
    }

    fun isPlaying(): Boolean = player.isPlaying

    fun release() {
        preloadManager.release()
        player.release()
    }
}
