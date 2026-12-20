package com.onestep.panes.repo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import com.onestep.panes.data.ClipEntry
import com.onestep.panes.util.PayloadType
import org.json.JSONArray
import org.json.JSONObject

/** Local clipboard history. Stores text and content URIs (no upload). */
class ClipboardRepository(private val context: Context) {
    private val sp = context.applicationContext.getSharedPreferences("onestep_clips", Context.MODE_PRIVATE)
    private val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    fun list(): List<ClipEntry> {
        val arr = JSONArray(sp.getString(KEY_ITEMS, "[]") ?: "[]")
        val out = mutableListOf<ClipEntry>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out += ClipEntry(
                id = o.optLong("id"),
                text = o.optString("text").takeIf { it.isNotEmpty() },
                uri = o.optString("uri").takeIf { it.isNotEmpty() }?.let { Uri.parse(it) },
                type = o.optString("type", PayloadType.TEXT),
                timestamp = o.optLong("ts"),
                pinned = o.optBoolean("pinned")
            )
        }
        return out.sortedByDescending { it.id }
    }

    fun addText(text: String) {
        if (text.isBlank()) return
        val entry = ClipEntry(
            id = System.currentTimeMillis(),
            text = text,
            uri = null,
            type = if (isLink(text)) PayloadType.LINK else PayloadType.TEXT,
            timestamp = System.currentTimeMillis()
        )
        persist(listOf(entry) + list())
    }

    fun addUri(uri: Uri, type: String) {
        val entry = ClipEntry(System.currentTimeMillis(), null, uri, type, System.currentTimeMillis())
        persist(listOf(entry) + list())
    }

    fun togglePin(id: Long) {
        persist(list().map { if (it.id == id) it.copy(pinned = !it.pinned) else it })
    }

    fun remove(id: Long) = persist(list().filter { it.id != id })

    fun clear() = persist(emptyList())

    fun currentPrimaryClip(): ClipData? = cm.primaryClip

    fun copyToClipboard(entry: ClipEntry) {
        val clip = entry.text?.let { ClipData.newPlainText("One Step", it) }
            ?: entry.uri?.let { ClipData.newUri(context.contentResolver, "One Step", it) }
            ?: return
        cm.setPrimaryClip(clip)
    }

    private fun persist(entries: List<ClipEntry>) {
        val arr = JSONArray()
        entries.take(200).forEach { e ->
            val o = JSONObject().apply {
                put("id", e.id); put("ts", e.timestamp); put("type", e.type)
                put("pinned", e.pinned)
                e.text?.let { put("text", it) }
                e.uri?.let { put("uri", it.toString()) }
            }
            arr.put(o)
        }
        sp.edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    private fun isLink(s: String) =
        s.startsWith("http://", true) || s.startsWith("https://", true)

    companion object { private const val KEY_ITEMS = "items" }
}
