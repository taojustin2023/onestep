package com.onestep.panes.repo

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.onestep.panes.data.AppEntry

/** Enumerates launcher-capable apps with caching. */
class AppsRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private var cache: List<AppEntry>? = null

    fun allApps(force: Boolean = false): List<AppEntry> {
        if (!force) cache?.let { return it }
        val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            PackageManager.ResolveInfoFlags.of(0L)
        else
            @Suppress("DEPRECATION") 0L

        @Suppress("DEPRECATION")
        val infos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            pm.queryIntentActivities(launcher, flags as PackageManager.ResolveInfoFlags)
        else
            pm.queryIntentActivities(launcher, 0)

        val entries = infos.mapNotNull { ri ->
            val intent = pm.getLaunchIntentForPackage(ri.activityInfo.packageName) ?: return@mapNotNull null
            AppEntry(
                label = ri.loadLabel(pm).toString(),
                packageName = ri.activityInfo.packageName,
                activityName = ri.activityInfo.name,
                icon = ri.loadIcon(pm),
                launchIntent = intent
            )
        }.sortedBy { it.label.lowercase() }
        cache = entries
        return entries
    }

    fun find(packageName: String): AppEntry? = allApps().firstOrNull { it.packageName == packageName }

    fun invalidate() { cache = null }
}
