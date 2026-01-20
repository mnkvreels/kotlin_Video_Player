package com.example.videoplayer

import android.content.Context
import android.view.View
import androidx.media3.common.util.UnstableApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.PagerSnapHelper
import io.flutter.plugin.platform.PlatformView

@UnstableApi
class ReelPlatformView(
    context: Context,
    private val viewId: Int,
    args: Map<String, Any>
) : PlatformView {

    private val recyclerView = RecyclerView(context)
    private val engine = ReelVideoEngine(context,viewId)
    private var currentIndex = -1
    private val snapHelper = PagerSnapHelper()

    init {
        snapHelper.attachToRecyclerView(recyclerView)

        val urls = args["urls"] as List<String>
        engine.setUrls(urls)

        recyclerView.layoutManager =
            LinearLayoutManager(context, RecyclerView.VERTICAL, false)

        recyclerView.adapter = ReelAdapter(urls)

        recyclerView.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrollStateChanged(
                    rv: RecyclerView,
                    newState: Int
                ) {
                    if (newState != RecyclerView.SCROLL_STATE_IDLE) return

                    val snapView =
                        snapHelper.findSnapView(rv.layoutManager) ?: return

                    val position = rv.getChildAdapterPosition(snapView)
                    if (position == RecyclerView.NO_POSITION || position == currentIndex) return

                    playIndex(position)
                }
            }
        )

        recyclerView.post {
            playIndex(0)
        }
    }

    fun playIndex(index: Int) {
        if (index == currentIndex) return
        currentIndex = index

        recyclerView.scrollToPosition(index)

        val holder =
            recyclerView.findViewHolderForAdapterPosition(index)
                    as? ReelViewHolder ?: return

        // Attach video
        engine.attachTo(holder.container, index)

        // Reset thumbnail visibility
        holder.thumbnail.alpha = 1f

        // Hide thumbnail AFTER first frame

    }

    fun pause() {
        engine.pause()
    }

    fun isPlaying(): Boolean = engine.isPlaying()

    override fun getView(): View = recyclerView

    override fun dispose() {
        engine.release()
    }
}
