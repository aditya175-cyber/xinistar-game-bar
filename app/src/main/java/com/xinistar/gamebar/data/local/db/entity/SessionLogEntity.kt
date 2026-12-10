package com.xinistar.gamebar.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Dideklarasikan sekarang agar skema v1 sudah lengkap; DAO-nya ditambah di M2.
@Entity(tableName = "session_log", indices = [Index("packageName")])
data class SessionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val startTime: Long,
    val endTime: Long,
    val maxBatteryTemp: Float,
    val blockedNotificationsCount: Int,
)
