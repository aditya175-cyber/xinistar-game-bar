package com.xinistar.gamebar.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.xinistar.gamebar.R
import com.xinistar.gamebar.domain.model.DndMode
import com.xinistar.gamebar.domain.repository.BlockedNotificationCounter
import com.xinistar.gamebar.system.BatteryReader
import com.xinistar.gamebar.system.SystemSettingsController
import java.util.Locale

/** Panel kontrol cepat. View biasa tanpa animasi; memperbarui telemetri 1x/detik hanya selagi terpasang. */
@SuppressLint("ViewConstructor")
class PanelView(
    context: Context,
    appName: String,
    private val startTime: Long,
    private val settings: SystemSettingsController,
    private val battery: BatteryReader,
    private val counter: BlockedNotificationCounter,
    showNotificationCount: Boolean,
    private val onClose: () -> Unit,
    onTouchGuard: () -> Unit,
) : ScrollView(context) {

    private val handler = Handler(Looper.getMainLooper())
    private val batteryText = body()
    private val tempText = body()
    private val durationText = body()
    private val notifText = body()
    private val tick = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, REFRESH_MS)
        }
    }

    init {
        background = GradientDrawable().apply {
            cornerRadius = context.dp(16).toFloat()
            setColor(0xEE202124.toInt())
        }
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(context.dp(16), context.dp(12), context.dp(16), context.dp(16))
        }
        addView(column, LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        column.addView(
            LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                addView(text(appName, 16f, bold = true), LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
                addView(
                    text("✕", 18f).apply {
                        contentDescription = context.getString(R.string.panel_close)
                        setPadding(context.dp(12), context.dp(4), 0, context.dp(4))
                        setOnClickListener { onClose() }
                    },
                )
            },
        )
        column.addView(batteryText, lp(8))
        column.addView(tempText, lp(2))
        column.addView(durationText, lp(2))
        if (showNotificationCount) column.addView(notifText, lp(2))

        val brightness = settings.brightnessPercent()
        column.addView(label(R.string.panel_brightness, brightness == null), lp(16))
        column.addView(slider(min = 1, initial = brightness, onChange = settings::setBrightnessPercent), lp(0))

        column.addView(label(R.string.panel_volume, false), lp(12))
        column.addView(
            slider(min = 0, initial = settings.mediaVolumePercent(), onChange = settings::setMediaVolumePercent),
            lp(0),
        )

        val dnd = settings.dndMode()
        column.addView(
            Switch(context).apply {
                text = context.getString(R.string.panel_dnd)
                setTextColor(PRIMARY_TEXT)
                isEnabled = dnd != null
                isChecked = dnd != null && dnd != DndMode.OFF
                setOnCheckedChangeListener { _, on ->
                    settings.setDndMode(if (on) DndMode.PRIORITY else DndMode.OFF)
                }
            },
            lp(12),
        )

        column.addView(
            Button(context).apply {
                text = context.getString(R.string.panel_touch_guard)
                setOnClickListener { onTouchGuard() }
            },
            lp(16),
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        tick.run()
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    /** Sentuhan di luar panel (window ini memakai FLAG_WATCH_OUTSIDE_TOUCH) menutupnya. */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_OUTSIDE) {
            onClose()
            return true
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun refresh() {
        val info = battery.read()
        batteryText.text = context.getString(R.string.panel_battery, info.levelPercent) +
            if (info.charging) " · " + context.getString(R.string.panel_charging) else ""
        tempText.text = context.getString(R.string.panel_temp, info.temperatureC)
        val s = ((System.currentTimeMillis() - startTime) / 1000).coerceAtLeast(0)
        durationText.text = context.getString(
            R.string.panel_duration,
            String.format(Locale.ROOT, "%02d:%02d:%02d", s / 3600, s % 3600 / 60, s % 60),
        )
        notifText.text = context.getString(R.string.panel_notifs, counter.current())
    }

    private fun lp(topDp: Int) = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
        topMargin = context.dp(topDp)
    }

    private fun text(value: String, size: Float, bold: Boolean = false) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(PRIMARY_TEXT)
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun body() = TextView(context).apply {
        textSize = 14f
        setTextColor(SECONDARY_TEXT)
    }

    private fun label(res: Int, needsPermission: Boolean) = TextView(context).apply {
        textSize = 14f
        setTextColor(PRIMARY_TEXT)
        text = context.getString(res) +
            if (needsPermission) " (" + context.getString(R.string.panel_need_permission) + ")" else ""
    }

    private fun slider(min: Int, initial: Int?, onChange: (Int) -> Unit) = SeekBar(context).apply {
        this.min = min
        max = 100
        progress = initial ?: min
        isEnabled = initial != null
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) onChange(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    private companion object {
        const val REFRESH_MS = 1_000L
        const val PRIMARY_TEXT = 0xFFFFFFFF.toInt()
        const val SECONDARY_TEXT = 0xFFB8B8B8.toInt()
    }
}
