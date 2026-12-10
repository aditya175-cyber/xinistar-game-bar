package com.xinistar.gamebar.domain.model

/** Nilai awal pengaturan sistem; null = tidak bisa dibaca karena izinnya belum diberikan. */
data class SettingsSnapshot(
    val interruptionFilter: Int?,
    val mediaVolumeIndex: Int?,
    val brightness: Int?,
    val brightnessMode: Int?,
)
