package com.onestep.panes.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.onestep.panes.R
import com.onestep.panes.data.ClipEntry
import com.onestep.panes.util.PayloadType

/** Clipboard history list with pin/remove and long-press drag. */
class ClipAdapter(
    private val items: MutableList<ClipEntry>,
    private val onPick: (ClipEntry) -> Unit,
    private val onPin: (ClipEntry) -> Unit
) : RecyclerView.Adapter<ClipAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val root: View = v.findViewById(R.id.clipRoot)
        val text: TextView = v.findViewById(R.id.clipText)
        val pin: ImageButton = v.findViewById(R.id.clipPin)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH =
        VH(LayoutInflater.from(p.context).inflate(R.layout.item_clip, p, false))

    override fun onBindViewHolder(h: VH, pos: Int) {
        val e = items[pos]
        h.text.text = e.text ?: e.uri?.lastPathSegment ?: "(内容)"
        h.pin.setImageResource(if (e.pinned) R.drawable.ic_pin_filled else R.drawable.ic_pin)
        h.root.setOnClickListener { onPick(e) }
        h.pin.setOnClickListener { onPin(e) }
        h.root.setOnLongClickListener { v ->
            val clip = if (e.text != null)
                android.content.ClipData.newPlainText("One Step", e.text)
            else e.uri?.let { android.content.ClipData.newUri(v.context.contentResolver, "One Step", it) }
            clip?.let { v.startDragAndDrop(it, android.view.View.DragShadowBuilder(v), e, 0) }
            true
        }
    }

    override fun getItemCount() = items.size
}
