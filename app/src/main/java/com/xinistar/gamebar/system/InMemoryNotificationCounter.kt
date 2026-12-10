package com.xinistar.gamebar.system

import com.xinistar.gamebar.domain.repository.BlockedNotificationCounter
import java.util.concurrent.ConcurrentHashMap

/** Menghitung kunci notifikasi unik (pembaruan notifikasi yang sama tidak dihitung ganda). */
class InMemoryNotificationCounter : BlockedNotificationCounter {
    private val seen: MutableSet<String> = ConcurrentHashMap.newKeySet()
    @Volatile private var active = false

    override fun start() {
        seen.clear()
        active = true
    }

    override fun stop(): Int {
        active = false
        return seen.size
    }

    override fun current() = seen.size

    fun record(key: String) {
        if (active) seen.add(key)
    }
}
