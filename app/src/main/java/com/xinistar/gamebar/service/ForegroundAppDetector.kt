package com.xinistar.gamebar.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/** Mengikuti event ACTIVITY_RESUMED; hanya membaca event sejak poll terakhir sehingga murah. */
class ForegroundAppDetector(context: Context) {
    private val usageStats = context.getSystemService(UsageStatsManager::class.java)
    private val event = UsageEvents.Event()
    private var lastPackage: String? = null
    private var lastQueryEnd = 0L

    fun current(): String? {
        val now = System.currentTimeMillis()
        // shortcut: saat pertama jalan hanya melihat 1 jam ke belakang; naikkan bila gim sering
        // berjalan >1 jam tanpa pergantian activity dan service direstart.
        val begin = if (lastQueryEnd == 0L) now - INITIAL_LOOKBACK_MS else lastQueryEnd - OVERLAP_MS
        val events = usageStats.queryEvents(begin, now)
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) lastPackage = event.packageName
        }
        lastQueryEnd = now
        return lastPackage
    }

    private companion object {
        const val INITIAL_LOOKBACK_MS = 60 * 60 * 1000L
        const val OVERLAP_MS = 1_000L
    }
}
