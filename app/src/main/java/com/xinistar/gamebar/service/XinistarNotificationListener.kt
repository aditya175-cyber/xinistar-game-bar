package com.xinistar.gamebar.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.xinistar.gamebar.XinistarApp

/** Hanya menghitung. Isi, judul, dan pengirim notifikasi tidak dibaca maupun disimpan. */
class XinistarNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName || sbn.isOngoing) return
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        (application as XinistarApp).container.notificationCounter.record(sbn.key)
    }
}
