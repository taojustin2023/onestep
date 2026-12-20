package com.onestep.panes.service

import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.onestep.panes.util.Prefs

/** Quick Settings tile to toggle the edge bar / open the workbench. */
class OneStepTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        val prefs = Prefs(this)
        prefs.edgeBarEnabled = !prefs.edgeBarEnabled
        if (prefs.edgeBarEnabled) EdgeBarService.start(this) else EdgeBarService.stop(this)
        updateTile()
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        val on = Prefs(this).edgeBarEnabled
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (on) "一步 · 开" else "一步 · 关"
        tile.updateTile()
    }
}
