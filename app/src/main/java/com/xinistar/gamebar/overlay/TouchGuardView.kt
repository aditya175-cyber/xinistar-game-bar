package com.xinistar.gamebar.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.xinistar.gamebar.R

/** Lapisan gelap layar penuh untuk mode AFK: menelan semua sentuhan; tahan lama untuk membuka. */
@SuppressLint("ViewConstructor")
class TouchGuardView(context: Context, onUnlock: () -> Unit) : FrameLayout(context) {
    init {
        setBackgroundColor(0xF2000000.toInt())
        addView(
            TextView(context).apply {
                text = context.getString(R.string.guard_hint)
                setTextColor(0x66FFFFFF)
                textSize = 14f
            },
            LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER),
        )
        setOnLongClickListener {
            onUnlock()
            true
        }
    }
}
