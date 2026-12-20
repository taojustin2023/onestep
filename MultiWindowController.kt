package com.onestep.panes.core

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.core.app.ActivityOptionsCompat
import com.onestep.panes.data.AppEntry
import com.onestep.panes.service.OneStepAccessibilityService

/**
 * Launches apps into main / small windows.
 *
 * Strategy (in priority order):
 *  1. FLAG_ACTIVITY_LAUNCH_ADJACENT | FLAG_ACTIVITY_NEW_TASK — official multi-window
 *     API, works on AOSP-class builds. OEMs may ignore it (best-effort).
 *  2. AccessibilityService GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN — fallback that
 *     asks the system to split-screen the current app, then launches the target.
 *  3. Optional Shizuku hook — extension point for freeform windows on rooted /
 *     wireless-debugging devices. Not enabled by default.
 */
class MultiWindowController(private val context: Context) {

    /** Launch an app into the main (full) window. */
    fun launchMain(intent: Intent) {
        val opts = ActivityOptionsCompat.makeBasic().toBundle()
        val i = Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Allow background activity start when launched from a visible overlay click.
            val ao = ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS
                )
            context.startActivity(i, ao.toBundle())
        } else {
            context.startActivity(i, opts)
        }
    }

    /**
     * Launch an app adjacent to the current one (split-screen / small window).
     * Returns false if the platform appears to have ignored the adjacent flag.
     */
    fun launchAdjacent(intent: Intent): Boolean {
        val i = Intent(intent).addFlags(
            Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_NEW_TASK
        )
        return try {
            val opts = ActivityOptions.makeBasic()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                opts.setPendingIntentBackgroundActivityStartMode(
                    ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS
                )
            }
            context.startActivity(i, opts.toBundle())
            true
        } catch (e: Exception) {
            Toast.makeText(context, "无法在小窗打开：${e.message}", Toast.LENGTH_SHORT).show()
            false
        }
    }

    /** Ask the system to toggle split-screen via the accessibility fallback. */
    fun toggleSplitViaAccessibility(): Boolean {
        if (!isAccessibilityEnabled()) return false
        return OneStepAccessibilityService.instance?.performGlobalAction(
            android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN
        ) ?: false
    }

    fun isAccessibilityEnabled(): Boolean {
        val expected = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return expected.contains(context.packageName)
    }

    /** Legacy helper retained for API 30 and below (same task replaces itself). */
    fun launchIntoNewTask(intent: Intent) {
        context.startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Optional freeform hook — place for a Shizuku-backed implementation. */
    interface FreeformBackend {
        fun available(): Boolean
        fun launchFreeform(intent: Intent, bounds: Rect): Boolean
    }

    @Volatile
    var freeformBackend: FreeformBackend? = null

    fun launchFreeformIfPossible(intent: Intent, bounds: Rect): Boolean =
        freeformBackend?.takeIf { it.available() }?.launchFreeform(intent, bounds) ?: false

    companion object {
        @Volatile
        private var INSTANCE: MultiWindowController? = null
        fun get(context: Context): MultiWindowController =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: MultiWindowController(context.applicationContext).also { INSTANCE = it }
            }
    }
}
