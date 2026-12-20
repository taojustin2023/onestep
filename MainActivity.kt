package com.onestep.panes.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.core.MultiWindowController
import com.onestep.panes.service.EdgeBarService
import com.onestep.panes.util.Prefs

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView
    private lateinit var edgeSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.permissionStatus)
        edgeSwitch = findViewById(R.id.switchEdgeBar)

        findViewById<Button>(R.id.btnOverlay).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } else toast(getString(R.string.already_granted))
        }

        findViewById<Button>(R.id.btnAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnOpenWorkbench).setOnClickListener {
            WorkbenchActivity.open(this)
        }

        edgeSwitch.isChecked = prefs.edgeBarEnabled
        edgeSwitch.setOnCheckedChangeListener { _, on ->
            if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                edgeSwitch.isChecked = false
                toast(getString(R.string.need_overlay_first))
                return@setOnCheckedChangeListener
            }
            prefs.edgeBarEnabled = on
            if (on) EdgeBarService.start(this) else EdgeBarService.stop(this)
        }

        findViewById<Button>(R.id.btnFrequent).setOnClickListener {
            startActivity(Intent(this, FrequentAppsActivity::class.java))
        }
        findViewById<Button>(R.id.btnScenes).setOnClickListener {
            startActivity(Intent(this, SceneListActivity::class.java))
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val overlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)
        val mwc = MultiWindowController.get(this)
        val acc = mwc.isAccessibilityEnabled()
        status.text = getString(
            R.string.permission_status,
            if (overlay) "✓" else "✗",
            if (acc) "✓" else "✗",
            if (mwc.freeformBackend?.available() == true) "✓" else "✗"
        )
        prefs.onboardingDone = overlay
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
