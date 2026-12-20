package com.onestep.panes.util

import android.content.Context
import android.content.SharedPreferences

/** Simple typed wrapper around a single SharedPreferences file. */
class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("onestep_panes", Context.MODE_PRIVATE)

    var edgeBarEnabled: Boolean
        get() = sp.getBoolean(KEY_EDGE_BAR, false)
        set(value) = sp.edit().putBoolean(KEY_EDGE_BAR, value).apply()

    var edgeSide: String
        get() = sp.getString(KEY_EDGE_SIDE, "right") ?: "right"
        set(value) = sp.edit().putString(KEY_EDGE_SIDE, value).apply()

    var edgeSensitivity: Int
        get() = sp.getInt(KEY_EDGE_SENSITIVITY, 24)
        set(value) = sp.edit().putInt(KEY_EDGE_SENSITIVITY, value).apply()

    var darkTheme: Boolean
        get() = sp.getBoolean(KEY_DARK, true)
        set(value) = sp.edit().putBoolean(KEY_DARK, value).apply()

    var smallWindowsOnRight: Boolean
        get() = sp.getBoolean(KEY_SMALL_RIGHT, true)
        set(value) = sp.edit().putBoolean(KEY_SMALL_RIGHT, value).apply()

    var immersive: Boolean
        get() = sp.getBoolean(KEY_IMMERSIVE, false)
        set(value) = sp.edit().putBoolean(KEY_IMMERSIVE, value).apply()

    var clipboardHistory: Boolean
        get() = sp.getBoolean(KEY_CLIPBOARD, false)
        set(value) = sp.edit().putBoolean(KEY_CLIPBOARD, value).apply()

    var clipboardDays: Int
        get() = sp.getInt(KEY_CLIP_DAYS, 7)
        set(value) = sp.edit().putInt(KEY_CLIP_DAYS, value).apply()

    var topBarTitle: String
        get() = sp.getString(KEY_TITLE, "One Step") ?: "One Step"
        set(value) = sp.edit().putString(KEY_TITLE, value).apply()

    var maxSmallWindows: Int
        get() = sp.getInt(KEY_MAX_SMALL, 4)
        set(value) = sp.edit().putInt(KEY_MAX_SMALL, value.coerceIn(1, 12)).apply()

    var frequentApps: Set<String>
        get() = sp.getStringSet(KEY_FREQUENT_APPS, emptySet()) ?: emptySet()
        set(value) = sp.edit().putStringSet(KEY_FREQUENT_APPS, value).apply()

    var onboardingDone: Boolean
        get() = sp.getBoolean(KEY_ONBOARDING, false)
        set(value) = sp.edit().putBoolean(KEY_ONBOARDING, value).apply()

    companion object {
        private const val KEY_EDGE_BAR = "edge_bar_enabled"
        private const val KEY_EDGE_SIDE = "edge_side"
        private const val KEY_EDGE_SENSITIVITY = "edge_sensitivity"
        private const val KEY_DARK = "dark_theme"
        private const val KEY_SMALL_RIGHT = "small_right"
        private const val KEY_IMMERSIVE = "immersive"
        private const val KEY_CLIPBOARD = "clipboard_history"
        private const val KEY_CLIP_DAYS = "clip_days"
        private const val KEY_TITLE = "top_bar_title"
        private const val KEY_MAX_SMALL = "max_small_windows"
        private const val KEY_FREQUENT_APPS = "frequent_apps"
        private const val KEY_ONBOARDING = "onboarding_done"
    }
}
