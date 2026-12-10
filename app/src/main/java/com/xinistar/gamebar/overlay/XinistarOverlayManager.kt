package com.xinistar.gamebar.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Point
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.xinistar.gamebar.domain.model.AppPermission
import com.xinistar.gamebar.domain.model.InGameState
import com.xinistar.gamebar.domain.repository.BlockedNotificationCounter
import com.xinistar.gamebar.system.BatteryReader
import com.xinistar.gamebar.system.PermissionChecker
import com.xinistar.gamebar.system.SystemSettingsController
import kotlin.math.min

/**
 * Pemilik semua window overlay (trigger, panel, touch guard). Semua pemanggilan harus di main thread.
 * Window trigger hanya seukuran pil dan NOT_TOUCH_MODAL, jadi sentuhan di luarnya langsung ke gim.
 */
class XinistarOverlayManager(
    private val context: Context,
    private val settings: SystemSettingsController,
    private val battery: BatteryReader,
    private val counter: BlockedNotificationCounter,
    private val permissions: PermissionChecker,
) {
    private val themed = ContextThemeWrapper(context, android.R.style.Theme_DeviceDefault)
    private val windowManager = context.getSystemService(WindowManager::class.java)

    private var state: InGameState? = null
    private var trigger: TriggerView? = null
    private var triggerParams: WindowManager.LayoutParams? = null
    private var panel: PanelView? = null
    private var guard: TouchGuardView? = null

    private var onRight = true
    private var lastY = -1
    private var dragStartX = 0
    private var dragStartY = 0
    private var panelClosedAt = 0L

    private val triggerWidth get() = context.dp(TRIGGER_WIDTH_DP)
    private val triggerHeight get() = context.dp(TRIGGER_HEIGHT_DP)

    fun show(newState: InGameState) {
        state = newState
        if (trigger != null || !Settings.canDrawOverlays(context)) return
        val screen = screenSize()
        if (lastY < 0) lastY = screen.y / 3

        val view = TriggerView(themed, triggerCallbacks)
        val params = WindowManager.LayoutParams(
            triggerWidth, triggerHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            x = restingX(screen)
            y = clampY(lastY, screen)
        }
        try {
            windowManager.addView(view, params)
            trigger = view
            triggerParams = params
        } catch (e: WindowManager.BadTokenException) {
            Log.w(TAG, "Overlay ditolak sistem (izin dicabut?)", e)
        }
    }

    fun hide() {
        closePanel()
        hideGuard()
        trigger?.let(::removeSafely)
        trigger = null
        triggerParams = null
        state = null
    }

    /** Dipanggil saat rotasi/ukuran layar berubah: hitung ulang batas agar pil tidak keluar layar. */
    fun onConfigurationChanged() {
        closePanel()
        val view = trigger ?: return
        val params = triggerParams ?: return
        val screen = screenSize()
        params.x = restingX(screen)
        params.y = clampY(params.y, screen)
        lastY = params.y
        windowManager.updateViewLayout(view, params)
    }

    private val triggerCallbacks = object : TriggerView.Callbacks {
        override fun onDragStart() {
            val p = triggerParams ?: return
            dragStartX = p.x
            dragStartY = p.y
        }

        override fun onDrag(dx: Int, dy: Int) {
            val p = triggerParams ?: return
            val view = trigger ?: return
            closePanel()
            val screen = screenSize()
            p.x = (dragStartX + dx).coerceIn(0, screen.x - triggerWidth)
            p.y = clampY(dragStartY + dy, screen)
            windowManager.updateViewLayout(view, p)
        }

        override fun onDragEnd() {
            val p = triggerParams ?: return
            val view = trigger ?: return
            val screen = screenSize()
            onRight = p.x + triggerWidth / 2 > screen.x / 2
            p.x = restingX(screen)
            lastY = p.y
            windowManager.updateViewLayout(view, p)
        }

        override fun onTap() {
            // Ketukan pada trigger saat panel terbuka sudah menutup panel lewat ACTION_OUTSIDE; jangan buka lagi.
            if (SystemClock.uptimeMillis() - panelClosedAt < REOPEN_GUARD_MS) return
            if (panel == null) openPanel() else closePanel()
        }
    }

    private fun openPanel() {
        val current = state ?: return
        val trig = triggerParams ?: return
        val screen = screenSize()
        val margin = context.dp(PANEL_MARGIN_DP)
        val width = min(context.dp(PANEL_WIDTH_DP), screen.x - 2 * margin)

        val view = PanelView(
            context = themed,
            appName = current.appName,
            startTime = current.startTime,
            settings = settings,
            battery = battery,
            counter = counter,
            showNotificationCount = permissions.isGranted(AppPermission.NOTIFICATION_LISTENER),
            onClose = ::closePanel,
            onTouchGuard = ::showGuard,
        )
        // Ukur dulu agar tinggi bisa dibatasi layar (landscape) dan panel bisa digulir.
        view.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(screen.y - 2 * margin, View.MeasureSpec.AT_MOST),
        )
        val height = view.measuredHeight
        val params = WindowManager.LayoutParams(
            width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            x = if (onRight) (screen.x - width - triggerWidth - margin).coerceAtLeast(margin)
            else triggerWidth + margin
            y = trig.y.coerceIn(margin, (screen.y - height - margin).coerceAtLeast(margin))
        }
        try {
            windowManager.addView(view, params)
            panel = view
        } catch (e: WindowManager.BadTokenException) {
            Log.w(TAG, "Panel ditolak sistem", e)
        }
    }

    private fun closePanel() {
        val view = panel ?: return
        panel = null
        panelClosedAt = SystemClock.uptimeMillis()
        removeSafely(view)
    }

    private fun showGuard() {
        closePanel()
        if (guard != null) return
        val view = TouchGuardView(themed, ::hideGuard)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            // Meredupkan backlight hanya selama window ini ada; sistem mengembalikannya otomatis saat dilepas.
            screenBrightness = GUARD_BRIGHTNESS
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        try {
            windowManager.addView(view, params)
            guard = view
        } catch (e: WindowManager.BadTokenException) {
            Log.w(TAG, "Touch guard ditolak sistem", e)
        }
    }

    private fun hideGuard() {
        guard?.let(::removeSafely)
        guard = null
    }

    private fun removeSafely(view: View) {
        try {
            windowManager.removeView(view)
        } catch (e: IllegalArgumentException) {
            // sudah terlepas
        }
    }

    private fun restingX(screen: Point) = if (onRight) screen.x - triggerWidth else 0
    private fun clampY(y: Int, screen: Point) = y.coerceIn(0, (screen.y - triggerHeight).coerceAtLeast(0))

    private fun screenSize(): Point =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.maximumWindowMetrics.bounds.let { Point(it.width(), it.height()) }
        } else {
            Point().also {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.getRealSize(it)
            }
        }

    private companion object {
        const val TAG = "XinistarOverlay"
        const val TRIGGER_WIDTH_DP = 16
        const val TRIGGER_HEIGHT_DP = 72
        const val PANEL_WIDTH_DP = 300
        const val PANEL_MARGIN_DP = 8
        const val REOPEN_GUARD_MS = 300L
        const val GUARD_BRIGHTNESS = 0.03f
    }
}
