package com.onestep.panes.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.onestep.panes.R
import com.onestep.panes.util.Prefs

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = Prefs(this)
        if (prefs.darkTheme) setTheme(R.style.Theme_OneStepPanes)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
