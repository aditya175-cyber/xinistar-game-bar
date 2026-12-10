package com.xinistar.gamebar.domain.model

data class ActiveSession(
    val packageName: String,
    val startTime: Long,
    val snapshot: SettingsSnapshot,
)
