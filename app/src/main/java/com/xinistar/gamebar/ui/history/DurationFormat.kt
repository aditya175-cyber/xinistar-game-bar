package com.xinistar.gamebar.ui.history

/** Pecah durasi jadi (jam, menit); di bawah 1 menit tetap tampil 1 menit agar tidak "0 m". */
fun splitDuration(millis: Long): Pair<Long, Long> {
    val totalMinutes = (millis / 60_000L).coerceAtLeast(1)
    return totalMinutes / 60 to totalMinutes % 60
}
