package com.onestep.panes.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.onestep.panes.service.EdgeBarService
import com.onestep.panes.util.Prefs

/** Re-arms the edge bar after boot / app update. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Prefs(context).edgeBarEnabled) {
            runCatching { EdgeBarService.start(context) }
        }
    }
}
