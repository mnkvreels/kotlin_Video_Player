package com.example.videoplayer

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.source.preload.DefaultPreloadManager
import androidx.media3.exoplayer.source.preload.TargetPreloadStatusControl
import java.lang.Math.abs

@UnstableApi
class ReelPreloadControl :
    TargetPreloadStatusControl<Int, DefaultPreloadManager.PreloadStatus> {

    override fun getTargetPreloadStatus(index: Int)
            : DefaultPreloadManager.PreloadStatus {

        return DefaultPreloadManager.PreloadStatus
            .specifiedRangeLoaded(2_000L) // preload first 2 seconds
    }
}
