package com.xinistar.gamebar.domain.model

data class GameStats(
    val packageName: String,
    val appName: String,
    val sessions: Int,
    val totalMillis: Long,
    val notifications: Int,
    /** Rata-rata dari suhu maksimum tiap sesi; null bila belum ada data suhu. */
    val avgMaxTemp: Float?,
    val maxTemp: Float?,
)
