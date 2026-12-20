package com.onestep.panes.ui

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.DragEvent
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.onestep.panes.R
import com.onestep.panes.core.MultiWindowController
import com.onestep.panes.data.AppEntry
import com.onestep.panes.data.ClipEntry
import com.onestep.panes.data.MediaEntry
import com.onestep.panes.databinding.ActivityWorkbenchBinding
import com.onestep.panes.databinding.ItemTabBinding
import com.onestep.panes.databinding.ItemWindowSlotBinding
import com.onestep.panes.repo.AppsRepository
import com.onestep.panes.repo.ClipboardRepository
import com.onestep.panes.repo.MediaRepository
import com.onestep.panes.ui.adapter.ClipAdapter
import com.onestep.panes.ui.adapter.MediaAdapter
import com.onestep.panes.ui.adapter.RailAdapter
import com.onestep.panes.util.Actions
import com.onestep.panes.util.PayloadType
import com.onestep.panes.util.Prefs

/**
 * The One Step workbench: a dark top bar with three tabs (recent images, recent
 * files, clipboard), a drop panel, an edge rail of app shortcuts, and a set of
 * main / small window slots. Content can be dragged from the panel onto a rail
 * target or a window slot; an app icon launches into that window.
 */
class WorkbenchActivity : AppCompatActivity() {

    private lateinit var b: ActivityWorkbenchBinding
    private lateinit var prefs: Prefs
    private lateinit var appsRepo: AppsRepository
    private lateinit var mediaRepo: MediaRepository
    private lateinit var clipRepo: ClipboardRepository
    private lateinit var mwc: MultiWindowController

    private var currentTab = TAB_IMAGES
    private val smallSlots = mutableListOf<ItemWindowSlotBinding>()
    private val smallApps = mutableListOf<AppEntry?>()

    private val images = mutableListOf<MediaEntry>()
    private val files = mutableListOf<MediaEntry>()
    private val clips = mutableListOf<ClipEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        b = ActivityWorkbenchBinding.inflate(layoutInflater)
        setContentView(b.root)

        appsRepo = AppsRepository(this)
        mediaRepo = MediaRepository(this)
        clipRepo = ClipboardRepository(this)
        mwc = MultiWindowController.get(this)

        setupTabs()
        setupRail()
        setupSlots()
        setupTopBarButtons()
        setupDropTargets()

        loadTabContent()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    // ---------------------------------------------------------------- tabs
    private fun setupTabs() {
        val specs = listOf(
            Triple(TAB_IMAGES, R.drawable.ic_image, getString(R.string.tab_images)),
            Triple(TAB_FILES, R.drawable.ic_file, getString(R.string.tab_files)),
            Triple(TAB_CLIPBOARD, R.drawable.ic_scissors, getString(R.string.tab_clipboard))
        )
        specs.forEach { (id, icon, label) ->
            val tb = ItemTabBinding.inflate(layoutInflater, b.tabs, false)
            tb.tabIcon.setImageResource(icon)
            tb.tabLabel.text = label
            tb.root.setOnClickListener { selectTab(id) }
            tb.root.tag = id
            b.tabs.addView(tb.root)
        }
        selectTab(TAB_IMAGES)
    }

    private fun selectTab(tab: Int) {
        currentTab = tab
        for (i in 0 until b.tabs.childCount) {
            val v = b.tabs.getChildAt(i)
            val selected = v.tag == tab
            v.background = capsuleBg(selected)
            val label = v.findViewById<TextView>(R.id.tabLabel)
            val icon = v.findViewById<ImageView>(R.id.tabIcon)
            label?.setTextColor(if (selected) Color.parseColor("#212121") else Color.parseColor("#B0B0B0"))
            icon?.setColorFilter(if (selected) Color.parseColor("#212121") else Color.parseColor("#B0B0B0"))
        }
        b.titleText.text = if (tab == TAB_CLIPBOARD) prefs.topBarTitle else prefs.topBarTitle
        loadTabContent()
    }

    private fun capsuleBg(selected: Boolean): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(8).toFloat()
        setColor(Color.parseColor(if (selected) "#FAFAFA" else "#00000000"))
    }

    private fun loadTabContent() {
        b.dropPanel.visibility = View.VISIBLE
        b.emptyText.visibility = View.GONE
        when (currentTab) {
            TAB_IMAGES -> {
                images.clear(); images.addAll(mediaRepo.recentImages())
                if (images.isEmpty()) showEmpty(getString(R.string.no_recent_images))
                else b.recycler.adapter = MediaAdapter(images) { pickMedia(it) }
                b.recycler.layoutManager = GridLayoutManager(this, 4)
            }
            TAB_FILES -> {
                files.clear(); files.addAll(mediaRepo.recentVideos())
                if (files.isEmpty()) showEmpty(getString(R.string.no_recent_files))
                else b.recycler.adapter = MediaAdapter(files) { pickMedia(it) }
                b.recycler.layoutManager = LinearLayoutManager(this)
            }
            else -> {
                clips.clear(); clips.addAll(clipRepo.list())
                if (clips.isEmpty()) showEmpty(getString(R.string.clipboard_empty))
                else b.recycler.adapter = ClipAdapter(clips, { pickClip(it) }, { clipRepo.togglePin(it.id); loadTabContent() })
                b.recycler.layoutManager = LinearLayoutManager(this)
            }
        }
        b.recycler.adapter?.notifyDataSetChanged()
    }

    private fun showEmpty(msg: String) {
        b.recycler.adapter = null
        b.emptyText.text = msg
        b.emptyText.visibility = View.VISIBLE
    }

    private fun pickMedia(m: MediaEntry) {
        val target = smallApps.indexOfFirst { it == null }.let { if (it >= 0) it else 0 }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(m.uri, if (m.isVideo) "video/*" else "image/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        launchToSlot(intent, target)
    }

    private fun pickClip(c: ClipEntry) {
        val target = smallApps.indexOfFirst { it == null }.let { if (it >= 0) it else 0 }
        val intent = if (c.text != null) Intent(Intent.ACTION_VIEW, Uri.parse(c.text))
        else c.uri?.let { Intent(Intent.ACTION_VIEW, it) } ?: return
        launchToSlot(intent, target)
    }

    // ---------------------------------------------------------------- rail
    private fun setupRail() {
        val apps = prefs.frequentApps.mapNotNull { appsRepo.find(it) }
        b.railRecycler.layoutManager = LinearLayoutManager(this)
        b.railRecycler.adapter = RailAdapter(apps) { app ->
            mwc.launchMain(app.launchIntent)
            finish()
        }
        b.railExit.setOnClickListener { finish() }
        b.railSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    // ---------------------------------------------------------------- slots
    private fun setupSlots() {
        val count = prefs.maxSmallWindows
        b.smallColumn.removeAllViews()
        smallSlots.clear(); smallApps.clear()
        repeat(count) { index ->
            val sb = ItemWindowSlotBinding.inflate(layoutInflater, b.smallColumn, false)
            sb.slotLabel.text = getString(R.string.small_window, index + 1)
            sb.slotRoot.setOnDragListener(slotDragListener(index))
            sb.slotRoot.setOnClickListener { openAppPicker(index) }
            sb.btnSwap.setOnClickListener { swapWithMain(index) }
            sb.btnPin.setOnClickListener { toast(getString(R.string.pinned)) }
            sb.btnClose.setOnClickListener { closeSlot(index) }
            b.smallColumn.addView(sb.root)
            smallSlots.add(sb)
            smallApps.add(null)
        }
    }

    private fun openAppPicker(slot: Int) {
        val apps = appsRepo.allApps()
        val names = apps.map { it.label }.toTypedArray()
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(getString(R.string.open_in_small, slot + 1))
            .setItems(names) { _, which ->
                val app = apps[which]
                smallApps[slot] = app
                smallSlots[slot].slotLabel.text = app.label
                smallSlots[slot].slotIcon.setImageDrawable(app.icon)
                smallSlots[slot].slotIcon.visibility = View.VISIBLE
                mwc.launchAdjacent(app.launchIntent)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun swapWithMain(index: Int) {
        val app = smallApps[index]
        if (app == null) { toast(getString(R.string.slot_empty)); return }
        smallApps[index] = null
        smallSlots[index].slotLabel.text = getString(R.string.small_window, index + 1)
        smallSlots[index].slotIcon.visibility = View.GONE
        mwc.launchMain(app.launchIntent)
        toast(getString(R.string.swapped))
    }

    private fun closeSlot(index: Int) {
        smallApps[index] = null
        smallSlots[index].slotLabel.text = getString(R.string.small_window, index + 1)
        smallSlots[index].slotIcon.visibility = View.GONE
        toast(getString(R.string.slot_closed))
    }

    private fun launchToSlot(intent: Intent, slot: Int) {
        if (slot < smallSlots.size) {
            mwc.launchAdjacent(intent)
            toast(getString(R.string.opened_in_small, slot + 1))
        } else {
            mwc.launchMain(intent)
        }
        b.dropPanel.visibility = View.GONE
    }

    // ---------------------------------------------------------------- drag
    private fun setupDropTargets() {
        val listener = View.OnDragListener { v, e ->
            when (e.action) {
                DragEvent.ACTION_DRAG_ENTERED -> {
                    v.background = highlightBg(true); v.invalidate(); true
                }
                DragEvent.ACTION_DRAG_EXITED -> {
                    v.background = highlightBg(false); v.invalidate(); true
                }
                DragEvent.ACTION_DROP -> {
                    v.background = highlightBg(false)
                    handleDrop(e.clipData)
                    true
                }
                DragEvent.ACTION_DRAG_ENDED -> {
                    v.background = highlightBg(false); true
                }
                else -> true
            }
        }
        b.mainSlot.setOnDragListener(listener)
        b.sideRail.setOnDragListener(listener)
    }

    private fun slotDragListener(index: Int) = View.OnDragListener { v, e ->
        when (e.action) {
            DragEvent.ACTION_DRAG_ENTERED -> { v.background = highlightBg(true); true }
            DragEvent.ACTION_DRAG_EXITED -> { v.background = highlightBg(false); true }
            DragEvent.ACTION_DROP -> {
                v.background = highlightBg(false)
                handleDrop(e.clipData, index)
                true
            }
            DragEvent.ACTION_DRAG_ENDED -> { v.background = highlightBg(false); true }
            else -> true
        }
    }

    private fun highlightBg(on: Boolean): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(8).toFloat()
        setColor(Color.parseColor(if (on) "#554CAF50" else "#00000000"))
        setStroke(if (on) dp(2) else 0, Color.parseColor("#4CAF50"))
    }

    private fun handleDrop(data: ClipData?, slot: Int = 0) {
        if (data == null) return
        val intent = if (data.itemCount > 0) {
            val item = data.getItemAt(0)
            item.uri?.let { uri ->
                val mime = if (data.description.mimeTypeCount > 0)
                    data.description.getMimeType(0) else "*/*"
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mime)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } ?: item.text?.let { text ->
                val typed = if (text.startsWith("http", true))
                    Intent(Intent.ACTION_VIEW, Uri.parse(text.toString()))
                else Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
                }
                typed
            }
        } else null
        intent?.let { launchToSlot(it, slot) }
    }

    // ---------------------------------------------------------------- share
    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != Actions.SHARE_TO_PANE) return
        val slot = intent.getIntExtra(Actions.EXTRA_TARGET_SLOT, -1)
        val text = intent.getStringExtra(Actions.EXTRA_PAYLOAD_TEXT)
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            intent.getParcelableExtra(Actions.EXTRA_PAYLOAD_URI, Uri::class.java)
        else @Suppress("DEPRECATION") intent.getParcelableExtra(Actions.EXTRA_PAYLOAD_URI)

        val forward = Intent(Intent.ACTION_SEND).apply {
            type = intent.type ?: "text/plain"
            text?.let { putExtra(Intent.EXTRA_TEXT, it) }
            uri?.let { putExtra(Intent.EXTRA_STREAM, it) }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (slot >= 0) mwc.launchAdjacent(forward) else mwc.launchMain(forward)
        toast(getString(R.string.shared_to_pane))
        finish()
    }

    // ---------------------------------------------------------------- top bar
    private fun setupTopBarButtons() {
        b.btnHideRail.setOnClickListener {
            b.sideRail.visibility = if (b.sideRail.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        b.btnAddShortcut.setOnClickListener {
            startActivity(Intent(this, FrequentAppsActivity::class.java))
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    companion object {
        private const val TAB_IMAGES = 1
        private const val TAB_FILES = 2
        private const val TAB_CLIPBOARD = 3

        fun open(context: Context) {
            context.startActivity(Intent(context, WorkbenchActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                action = Actions.OPEN_WORKBENCH
            })
        }
    }
}
