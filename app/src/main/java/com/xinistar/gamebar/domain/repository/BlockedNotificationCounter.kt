package com.xinistar.gamebar.domain.repository

/** Menghitung notifikasi yang masuk selama sesi (jumlah saja, isi notifikasi tidak pernah dibaca). */
interface BlockedNotificationCounter {
    fun start()
    fun stop(): Int
    fun current(): Int
}
