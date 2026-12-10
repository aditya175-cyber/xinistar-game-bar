package com.xinistar.gamebar.domain.model

data class SessionLog(
    val packageName: String,
    val startTime: Long,
    val endTime: Long,
    val maxBatteryTemp: Float,
    val blockedNotificationsCount: Int,
)
