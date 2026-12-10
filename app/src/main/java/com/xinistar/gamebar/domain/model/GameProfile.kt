package com.xinistar.gamebar.domain.model

/** targetBrightness: -1 = ikuti sistem, 0..255. targetMediaVolume: -1 = ikuti sistem, 0..100 (%). */
data class GameProfile(
    val packageName: String,
    val appName: String,
    val isEnabled: Boolean = true,
    val dndMode: DndMode = DndMode.PRIORITY,
    val targetBrightness: Int = SYSTEM_DEFAULT,
    val targetMediaVolume: Int = SYSTEM_DEFAULT,
    val showGameBar: Boolean = true,
) {
    companion object {
        const val SYSTEM_DEFAULT = -1
    }
}
