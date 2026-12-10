package com.xinistar.gamebar.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import com.xinistar.gamebar.R
import kotlin.math.hypot

/** Pil tipis semi-transparan. Seluruh logika posisi ada di manager; view ini hanya membedakan ketuk vs geser. */
@SuppressLint("ViewConstructor", "ClickableViewAccessibility")
class TriggerView(context: Context, private val callbacks: Callbacks) : View(context) {

    interface Callbacks {
        fun onDragStart()
        /** Selisih dari titik sentuh awal, dalam piksel. */
        fun onDrag(dx: Int, dy: Int)
        fun onDragEnd()
        fun onTap()
    }

    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var dragging = false

    init {
        background = GradientDrawable().apply {
            cornerRadius = context.dp(8).toFloat()
            setColor(0x99FFFFFF.toInt())
            setStroke(context.dp(1), 0x66000000)
        }
        contentDescription = context.getString(R.string.trigger_desc)
        setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX
                    downY = e.rawY
                    dragging = false
                    callbacks.onDragStart()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX
                    val dy = e.rawY - downY
                    if (!dragging && hypot(dx, dy) > slop) dragging = true
                    if (dragging) callbacks.onDrag(dx.toInt(), dy.toInt())
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (dragging) callbacks.onDragEnd() else callbacks.onTap()
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    if (dragging) callbacks.onDragEnd()
                    true
                }
                else -> false
            }
        }
    }
}
