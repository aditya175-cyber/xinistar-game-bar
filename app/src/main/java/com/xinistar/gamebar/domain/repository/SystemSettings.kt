package com.xinistar.gamebar.domain.repository

import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.SettingsSnapshot

interface SystemSettings {
    /** Membaca semua pengaturan yang bisa diubah sesi (juga lewat panel). Tidak mengubah apa pun. */
    fun capture(): SettingsSnapshot
    fun apply(profile: GameProfile)
    fun restore(snapshot: SettingsSnapshot)
}
