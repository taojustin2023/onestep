package com.onestep.panes.util

object Actions {
    const val OPEN_WORKBENCH = "com.onestep.panes.action.OPEN_WORKBENCH"
    const val TOGGLE_EDGE_BAR = "com.onestep.panes.action.TOGGLE_EDGE_BAR"
    const val SHARE_TO_PANE = "com.onestep.panes.action.SHARE_TO_PANE"
    const val EXTRA_TARGET_SLOT = "target_slot"          // -1 = main window, 0..n = small window
    const val EXTRA_PAYLOAD_TEXT = "payload_text"
    const val EXTRA_PAYLOAD_URI = "payload_uri"
    const val EXTRA_PAYLOAD_TYPE = "payload_type"
}

object Notif {
    const val CHANNEL_ID = "onestep_edge_bar"
    const val ID = 1001
}

object PayloadType {
    const val TEXT = "text"
    const val IMAGE = "image"
    const val LINK = "link"
    const val FILE = "file"
}
