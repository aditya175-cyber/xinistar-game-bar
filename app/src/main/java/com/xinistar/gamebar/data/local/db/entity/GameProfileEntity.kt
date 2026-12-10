package com.xinistar.gamebar.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_profile")
data class GameProfileEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isEnabled: Boolean,
    val dndMode: Int,
    val targetBrightness: Int,
    val targetMediaVolume: Int,
    val showGameBar: Boolean,
)
