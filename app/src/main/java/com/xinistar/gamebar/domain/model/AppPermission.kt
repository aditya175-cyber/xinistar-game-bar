package com.xinistar.gamebar.domain.model

enum class AppPermission(val required: Boolean) {
    USAGE_ACCESS(true),
    OVERLAY(true),
    DND_ACCESS(true),
    POST_NOTIFICATIONS(true),
    WRITE_SETTINGS(false),
    NOTIFICATION_LISTENER(false),
    BATTERY_UNRESTRICTED(false),
}
