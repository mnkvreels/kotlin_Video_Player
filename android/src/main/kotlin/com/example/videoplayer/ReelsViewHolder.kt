package com.example.videoplayer

import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class ReelViewHolder(
    val container: FrameLayout,
    val thumbnail: ImageView
) : RecyclerView.ViewHolder(container) {

    companion object {
        fun create(parent: ViewGroup): ReelViewHolder {
            val root = FrameLayout(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.BLACK)
            }

            val thumbnail = ImageView(parent.context).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
            }

            root.addView(thumbnail)

            return ReelViewHolder(
                container = root,
                thumbnail = thumbnail
            )
        }
    }
}
