package com.onestep.panes.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.core.MultiWindowController
import com.onestep.panes.data.Scene
import com.onestep.panes.repo.AppsRepository
import com.onestep.panes.repo.SceneRepository

/** Saved app sets that open together (main + small windows). */
class SceneListActivity : AppCompatActivity() {

    private lateinit var repo: SceneRepository
    private lateinit var listView: ListView
    private var scenes: List<Scene> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = com.onestep.panes.util.Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scene_list)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        repo = SceneRepository(this)
        listView = findViewById(R.id.sceneList)

        findViewById<Button>(R.id.btnNewScene).setOnClickListener {
            startActivity(Intent(this, SceneEditActivity::class.java))
        }

        listView.onItemClickListener = AdapterView.OnItemClickListener { _, _, pos, _ ->
            val scene = scenes[pos]
            AlertDialog.Builder(this)
                .setTitle(scene.name)
                .setItems(arrayOf(getString(R.string.launch), getString(R.string.delete))) { _, which ->
                    if (which == 0) launchScene(scene) else {
                        repo.remove(scene.id); refresh()
                    }
                }.show()
        }
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        scenes = repo.list()
        val labels = scenes.map { s ->
            val count = 1 + s.smallApps.size
            "${s.name} · $count apps"
        }
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, labels)
    }

    private fun launchScene(scene: Scene) {
        val mwc = MultiWindowController.get(this)
        val apps = AppsRepository(this).allApps()
        scene.mainApp?.let { pkg -> apps.find { it.packageName == pkg }?.let { mwc.launchMain(it.launchIntent) } }
        scene.smallApps.forEachIndexed { i, pkg ->
            apps.find { it.packageName == pkg }?.let { app ->
                if (i < 2) mwc.launchAdjacent(app.launchIntent) else mwc.launchFreeformIfPossible(
                    app.launchIntent, android.graphics.Rect(100, 100, 800, 600)
                )
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
