package com.onestep.panes.ui

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.data.Scene
import com.onestep.panes.repo.AppsRepository
import com.onestep.panes.repo.SceneRepository
import com.onestep.panes.util.Prefs

/** Create a saved scene: one main window + up to three small windows. */
class SceneEditActivity : AppCompatActivity() {

    private lateinit var apps: List<String>   // package names
    private lateinit var labels: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scene_edit)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val repo = SceneRepository(this)
        val all = AppsRepository(this).allApps().take(300)
        apps = all.map { it.packageName }
        labels = all.map { it.label }

        val nameEdit = findViewById<EditText>(R.id.editSceneName)
        val mainSpinner = findViewById<Spinner>(R.id.spinnerMain)
        val smallSpinners = listOf(
            findViewById<Spinner>(R.id.spinnerSmall1),
            findViewById<Spinner>(R.id.spinnerSmall2),
            findViewById<Spinner>(R.id.spinnerSmall3)
        )

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        mainSpinner.adapter = spinnerAdapter
        smallSpinners.forEach { it.adapter = spinnerAdapter }

        findViewById<Button>(R.id.btnSaveScene).setOnClickListener {
            val name = nameEdit.text?.toString()?.trim().orEmpty()
            if (name.isEmpty()) {
                Toast.makeText(this, R.string.scene_name_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val small = smallSpinners.mapNotNull { sp ->
                val pos = sp.selectedItemPosition
                if (pos <= 0) null else apps.getOrNull(pos)
            }.distinct()
            repo.save(Scene(
                id = System.currentTimeMillis(),
                name = name,
                mainApp = apps.getOrNull(mainSpinner.selectedItemPosition),
                smallApps = small,
                createdAt = System.currentTimeMillis()
            ))
            Toast.makeText(this, R.string.scene_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
