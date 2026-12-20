package com.onestep.panes.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import com.onestep.panes.util.Actions

/**
 * Optional fallback service. Provides:
 *  - GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN for split-screen on locked-down OEM builds
 *  - TYPE_ACCESSIBILITY_OVERLAY capability (no SYSTEM_ALERT_WINDOW needed)
 * Users must enable it manually in Settings > Accessibility.
 */
class OneStepAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                notificationTimeout = 100
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Track foreground package for scene automation / "open last app" gestures.
        event?.packageName?.toString()?.let { lastPackage = it }
    }

    override fun onInterrupt() { instance = null }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: OneStepAccessibilityService? = null
            private set

        @Volatile
        var lastPackage: String? = null
            private set
    }
}
