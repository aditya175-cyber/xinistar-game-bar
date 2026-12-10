package com.xinistar.gamebar.ui.permission

import androidx.annotation.StringRes
import com.xinistar.gamebar.R
import com.xinistar.gamebar.domain.model.AppPermission

@StringRes
fun AppPermission.titleRes(): Int = when (this) {
    AppPermission.USAGE_ACCESS -> R.string.perm_usage_title
    AppPermission.OVERLAY -> R.string.perm_overlay_title
    AppPermission.DND_ACCESS -> R.string.perm_dnd_title
    AppPermission.POST_NOTIFICATIONS -> R.string.perm_notif_title
    AppPermission.WRITE_SETTINGS -> R.string.perm_write_title
    AppPermission.NOTIFICATION_LISTENER -> R.string.perm_listener_title
    AppPermission.BATTERY_UNRESTRICTED -> R.string.perm_battery_title
}

@StringRes
fun AppPermission.descRes(): Int = when (this) {
    AppPermission.USAGE_ACCESS -> R.string.perm_usage_desc
    AppPermission.OVERLAY -> R.string.perm_overlay_desc
    AppPermission.DND_ACCESS -> R.string.perm_dnd_desc
    AppPermission.POST_NOTIFICATIONS -> R.string.perm_notif_desc
    AppPermission.WRITE_SETTINGS -> R.string.perm_write_desc
    AppPermission.NOTIFICATION_LISTENER -> R.string.perm_listener_desc
    AppPermission.BATTERY_UNRESTRICTED -> R.string.perm_battery_desc
}
