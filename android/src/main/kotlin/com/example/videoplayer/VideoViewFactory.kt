package com.example.videoplayer

import android.content.Context
import io.flutter.plugin.common.StandardMessageCodec
import io.flutter.plugin.platform.PlatformView
import io.flutter.plugin.platform.PlatformViewFactory

class ReelViewFactory(
    private val onViewCreated: (Int, ReelPlatformView) -> Unit
) : PlatformViewFactory(StandardMessageCodec.INSTANCE) {

    override fun create(
        context: Context,
        viewId: Int,
        args: Any?
    ): PlatformView {
        val view = ReelPlatformView(
            context,
            viewId,
            args as Map<String, Any>
        )
        onViewCreated(viewId, view)
        return view
    }
}

