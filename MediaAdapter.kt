package com.onestep.panes.ui.adapter

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.onestep.panes.R
import com.onestep.panes.data.MediaEntry
import com.onestep.panes.util.PayloadType

/** Grid of recent images/videos. Long-press starts a drag with a content URI. */
class MediaAdapter(
    private val items: List<MediaEntry>,
    private val onPick: (MediaEntry) -> Unit
) : RecyclerView.Adapter<MediaAdapter.VH>() {

    inner class VH(val view: android.view.View) : RecyclerView.ViewHolder(view) {
        val thumb: ImageView = view.findViewById(R.id.thumb)
        val videoBadge: ImageView = view.findViewById(R.id.videoBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, type: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_media, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = items[pos]
        h.thumb.setImageURI(item.uri)
        h.videoBadge.visibility = if (item.isVideo) android.view.View.VISIBLE else android.view.View.GONE
        h.view.setOnClickListener { onPick(item) }
        h.view.setOnLongClickListener { v ->
            val clip = android.content.ClipData.newUri(
                v.context.contentResolver,
                item.displayName.ifEmpty { "image" },
                item.uri
            )
            val shadow = android.view.View.DragShadowBuilder(v)
            v.startDragAndDrop(clip, shadow, item, 0)
            true
        }
    }

    override fun getItemCount() = items.size
}
