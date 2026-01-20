package com.example.videoplayer

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*

class ReelAdapter(
    private val videoUrls: List<String>
) : RecyclerView.Adapter<ReelViewHolder>() {

    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReelViewHolder {
        return ReelViewHolder.create(parent)
    }

    override fun onBindViewHolder(
        holder: ReelViewHolder,
        position: Int
    ) {
        val url = videoUrls[position]

        // 🔥 ALWAYS RESET THUMBNAIL
        holder.thumbnail.alpha = 1f
        holder.thumbnail.setImageDrawable(null)

        // 1️⃣ Try cache
        val cached = VideoThumbnailCache.get(url)
        if (cached != null) {
            holder.thumbnail.setImageBitmap(cached)
            return
        }

        // 2️⃣ Load first frame ONCE
        scope.launch {
            val bmp = loadThumbnail(url)
            if (bmp != null) {
                VideoThumbnailCache.put(url, bmp)
                holder.thumbnail.setImageBitmap(bmp)
            }
        }
    }

    override fun getItemCount(): Int = videoUrls.size
}
