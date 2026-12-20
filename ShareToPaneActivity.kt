package com.onestep.panes.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.core.MultiWindowController
import com.onestep.panes.util.Prefs

/**
 * System share-sheet entry point ("Share to One Step"). Mirrors the real app's
 * LiteShareToPaneActivity / LiteShareImageActivity: routes text, links and images
 * into the main window or a chosen small window.
 */
class ShareToPaneActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mwc = MultiWindowController.get(this)
        val incoming = intent
        val extras = incoming.extras
        val text = extras?.getCharSequence(Intent.EXTRA_TEXT)?.toString()
        val subject = extras?.getString(Intent.EXTRA_SUBJECT)
        val uris: ArrayList<Uri> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            incoming.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java) ?: arrayListOf()
        } else {
            @Suppress("DEPRECATION")
            (incoming.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM) ?: arrayListOf())
        }
        val single = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            incoming.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        else @Suppress("DEPRECATION") incoming.getParcelableExtra(Intent.EXTRA_STREAM)
        single?.let { if (it !in uris) uris.add(it) }

        if (text.isNullOrBlank() && uris.isEmpty() && subject.isNullOrBlank()) {
            Toast.makeText(this, R.string.share_empty, Toast.LENGTH_SHORT).show()
            finish(); return
        }

        val payload = Intent(Intent.ACTION_SEND).apply {
            type = incoming.type ?: "text/plain"
            text?.let { putExtra(Intent.EXTRA_TEXT, it) }
            subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            if (uris.size == 1) putExtra(Intent.EXTRA_STREAM, uris[0])
            else if (uris.size > 1) putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val labels = arrayOf(
            getString(R.string.open_in_main),
            getString(R.string.open_in_small, 1),
            getString(R.string.open_in_small, 2),
            getString(R.string.open_in_small, 3)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.share_to_pane)
            .setItems(labels) { _, which ->
                if (which == 0) mwc.launchMain(payload)
                else mwc.launchAdjacent(payload)
                Toast.makeText(this, R.string.shared_to_pane, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setOnCancelListener { finish() }
            .show()
    }
}
