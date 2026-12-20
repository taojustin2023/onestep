package com.onestep.panes.service

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.onestep.panes.R
import com.onestep.panes.ui.MainActivity
import com.onestep.panes.util.Actions
import com.onestep.panes.util.Notif
import com.onestep.panes.util.Prefs
import com.onestep.panes.view.EdgeBarView

/** Foreground service that hosts the always-on-top edge bar. */
class EdgeBarService : Service() {

    private lateinit var wm: WindowManager
    private lateinit var prefs: Prefs
    private var barView: EdgeBarView? = null
    private var params: WindowManager.LayoutParams? = null
    private var added = false

    private val toggleReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            when (i.action) {
                Actions.TOGGLE_EDGE_BAR -> if (added) removeBar() else addBar()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        createChannel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(
                toggleReceiver, IntentFilter(Actions.TOGGLE_EDGE_BAR),
                Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(toggleReceiver, IntentFilter(Actions.TOGGLE_EDGE_BAR))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            startForeground(Notif.ID, buildNotification())
        } catch (e: Exception) {
            // Android 15+ can block background FGS starts. Surface a clear message.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                e is ForegroundServiceStartNotAllowedException
            ) {
                Log.w(TAG, "FGS blocked; open the app to start it from the foreground", e)
            } else {
                Log.e(TAG, "startForeground failed", e)
            }
        }

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "请授予「显示在其他应用上层」权限", Toast.LENGTH_LONG).show()
            stopSelf()
            return START_NOT_STICKY
        }
        if (prefs.edgeBarEnabled) addBar() else removeBar()
        return START_STICKY
    }

    private fun addBar() {
        if (added) return
        if (!Settings.canDrawOverlays(this)) return

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or if (prefs.edgeSide == "left") Gravity.START else Gravity.END
            x = 0
            y = (resources.displayMetrics.heightPixels * 0.28f).toInt()
        }

        barView = EdgeBarView(
            this, prefs,
            onDragMove = { dx, dy ->
                params?.let { p ->
                    // The view reports incremental deltas from the handle's own
                    // touch listener, so accumulate them onto the current position.
                    p.x += dx
                    p.y += dy
                    runCatching { wm.updateViewLayout(barView, p) }
                }
            },
            onDragEnd = {
                params?.let { p ->
                    val w = barView?.width?.takeIf { it > 0 } ?: 80
                    val screenW = resources.displayMetrics.widthPixels
                    val center = p.x + w / 2f
                    p.x = if (center < screenW / 2f) -w / 3 else w / 3
                    prefs.edgeSide = if (center < screenW / 2f) "left" else "right"
                    runCatching { wm.updateViewLayout(barView, p) }
                }
            },
            onTapOpen = {
                startActivity(Intent(this, com.onestep.panes.ui.WorkbenchActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        )

        runCatching { wm.addView(barView, params); added = true }
            .onFailure { Log.e(TAG, "addView failed", it) }
    }

    private fun removeBar() {
        if (!added) return
        barView?.let { runCatching { wm.removeView(it) } }
        barView = null
        added = false
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                Notif.CHANNEL_ID, "一步悬浮栏", NotificationManager.IMPORTANCE_LOW
            ).apply { description = "保持边缘悬浮栏常驻" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        )
        return NotificationCompat.Builder(this, Notif.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat)
            .setContentTitle("一步工作台")
            .setContentText("边缘栏已开启，点击打开工作台")
            .setContentIntent(pi)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        removeBar()
        runCatching { unregisterReceiver(toggleReceiver) }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "EdgeBarService"

        fun start(context: Context) {
            val i = Intent(context, EdgeBarService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                context.startForegroundService(i)
            else context.startService(i)
        }

        fun stop(context: Context) = context.stopService(Intent(context, EdgeBarService::class.java))
    }
}
