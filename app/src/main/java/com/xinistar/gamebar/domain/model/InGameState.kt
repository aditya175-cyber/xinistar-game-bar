package com.xinistar.gamebar.domain.model

/** Yang dibutuhkan lapisan overlay untuk sesi yang sedang berjalan. */
data class InGameState(
    val packageName: String,
    val appName: String,
    val startTime: Long,
    val showGameBar: Boolean,
)
