package com.xinistar.gamebar.ui.permission

import androidx.annotation.StringRes
import com.xinistar.gamebar.R

/** Panduan "tidak dibatasi" per pabrikan; null bila pengaturan standar Android sudah cukup. */
@StringRes
fun oemBatteryHintRes(manufacturer: String): Int? {
    val m = manufacturer.lowercase()
    return when {
        listOf("xiaomi", "redmi", "poco").any(m::contains) -> R.string.hint_xiaomi
        listOf("oppo", "realme", "oneplus").any(m::contains) -> R.string.hint_oppo
        listOf("vivo", "iqoo").any(m::contains) -> R.string.hint_vivo
        m.contains("samsung") -> R.string.hint_samsung
        else -> null
    }
}
