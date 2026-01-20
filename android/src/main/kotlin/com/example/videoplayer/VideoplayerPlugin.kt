package com.example.videoplayer

import androidx.media3.common.util.UnstableApi
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

@UnstableApi
class VideoplayerPlugin :
    FlutterPlugin,
    MethodChannel.MethodCallHandler {

    companion object {
        lateinit var channel: MethodChannel
    }
    private val views = mutableMapOf<Int, ReelPlatformView>()

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, "videoplayer")
        channel.setMethodCallHandler(this)

        binding.platformViewRegistry.registerViewFactory(
            "reel_view",
            ReelViewFactory { viewId, view ->
                views[viewId] = view
            }
        )
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        val viewId = call.argument<Int>("id")
        val view = views[viewId]

        if (view == null) {
            result.error("NO_VIEW", "View not found", null)
            return
        }

        when (call.method) {
            "playIndex" -> {
                val index = call.argument<Int>("index") ?: 0
                view.playIndex(index)
                result.success(null)
            }

            "pause" -> {
                view.pause()
                result.success(null)
            }

            "isPlaying" -> {
                result.success(view.isPlaying())
            }

            else -> result.notImplemented()
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
        views.clear()
    }
}

