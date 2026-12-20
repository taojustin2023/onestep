package com.onestep.panes.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.repo.AppsRepository
import com.onestep.panes.util.Prefs

/** Pick up to 20 apps shown in the One Step side rail. */
class FrequentAppsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_frequent_apps)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val apps = AppsRepository(this).allApps().take(300)
        val list = findViewById<ListView>(R.id.appList)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_multiple_choice, apps.map { it.label })
        list.adapter = adapter
        list.choiceMode = ListView.CHOICE_MODE_MULTIPLE

        val selected = prefs.frequentApps.toMutableSet()
        apps.forEachIndexed { i, app ->
            if (app.packageName in selected) list.setItemChecked(i, true)
        }

        list.onItemClickListener = AdapterView.OnItemClickListener { _, _, pos, _ ->
            val app = apps[pos]
            if (list.isItemChecked(pos)) {
                if (selected.size >= 20) {
                    list.setItemChecked(pos, false)
                    Toast.makeText(this, R.string.max_20_apps, Toast.LENGTH_SHORT).show()
                } else selected.add(app.packageName)
            } else selected.remove(app.packageName)
            prefs.frequentApps = selected
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
