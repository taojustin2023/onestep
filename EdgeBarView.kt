package com.onestep.panes.view

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import com.onestep.panes.R
import com.onestep.panes.core.MultiWindowController
import com.onestep.panes.data.AppEntry
import com.onestep.panes.repo.AppsRepository
import com.onestep.panes.util.Prefs
import kotlin.math.roundToInt

/**
 * The narrow always-on-top strip that sticks to a screen edge.
 * Shows frequent apps; tap an icon to launch, tap the handle to open the workbench.
 */
class EdgeBarView(
    context: Context,
    private val prefs: Prefs,
    private val onDragMove: (dx: Int, dy: Int) -> Unit,
    private val onDragEnd: () -> Unit,
    private val onTapOpen: () -> Unit
) : LinearLayout(context) {

    private val appsRepo = AppsRepository(context)
    private var iconSize = dp(40)

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setBackgroundDrawable(roundedBg(Color.parseColor("#2E2E2E"), dp(26).toFloat()))
        setPadding(dp(6), dp(10), dp(6), dp(10))
        build()
    }

    private fun build() {
        removeAllViews()
        addView(createHandle())
        addView(divider())
        val packages = prefs.frequentApps.toList()
        for (pkg in packages) {
            appsRepo.find(pkg)?.let { addView(createAppIcon(it)) }
        }
        addView(divider())
        addView(createActionIcon(R.drawable.ic_grid, "工作台") { onTapOpen() })
        addView(createActionIcon(R.drawable.ic_settings, "设置") {
            context.startActivity(Intent(context, com.onestep.panes.ui.SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        })
    }

    fun refresh() = build()

    private fun createHandle(): View = ImageView(context).apply {
        setImageResource(R.drawable.ic_handle)
        layoutParams = LayoutParams(iconSize, dp(24)).apply { bottomMargin = dp(2) }
        setOnTouchListener(object : OnTouchListener {
            var sx = 0f; var sy = 0f
            override fun onTouch(v: View, e: android.view.MotionEvent): Boolean {
                when (e.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        onDragMove((e.rawX - sx).toInt(), (e.rawY - sy).toInt())
                        sx = e.rawX; sy = e.rawY
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        onDragEnd()
                        performClick()
                    }
                }
                return true
            }
        })
        setOnClickListener { onTapOpen() }
        contentDescription = "拖动或点击打开工作台"
    }

    private fun createAppIcon(app: AppEntry): View = ImageView(context).apply {
        setImageDrawable(app.icon)
        layoutParams = LayoutParams(iconSize, iconSize).apply { bottomMargin = dp(4) }
        contentDescription = app.label
        setOnClickListener {
            MultiWindowController.get(context).launchMain(app.launchIntent)
        }
    }

    private fun createActionIcon(res: Int, desc: String, click: () -> Unit): View =
        ImageView(context).apply {
            setImageResource(res)
            layoutParams = LayoutParams(iconSize, iconSize).apply { bottomMargin = dp(4) }
            contentDescription = desc
            setOnClickListener { click() }
        }

    private fun divider(): View = View(context).apply {
        setBackgroundColor(Color.parseColor("#55FFFFFF"))
        layoutParams = LayoutParams(dp(28), 1).apply {
            topMargin = dp(3); bottomMargin = dp(3)
        }
    }

    private fun roundedBg(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadii = floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius)
        }

    private fun dp(v: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).roundToInt()
}
