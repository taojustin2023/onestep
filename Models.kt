package com.onestep.panes.data

import android.graphics.drawable.Drawable
import android.net.Uri

data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable,
    val user: Int = 0,
    val launchIntent: android.content.Intent
)

data class ClipEntry(
    val id: Long,
    val text: String?,
    val uri: Uri?,
    val type: String,
    val timestamp: Long,
    val pinned: Boolean = false
)

data class MediaEntry(
    val uri: Uri,
    val displayName: String,
    val isVideo: Boolean,
    val dateAdded: Long
)

data class Scene(
    val id: Long,
    val name: String,
    val mainApp: String?,
    val smallApps: List<String>,
    val createdAt: Long
)
