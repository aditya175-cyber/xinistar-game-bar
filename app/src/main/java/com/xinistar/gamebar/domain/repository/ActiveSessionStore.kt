package com.xinistar.gamebar.domain.repository

import com.xinistar.gamebar.domain.model.ActiveSession

/** Menyimpan sesi aktif agar pengaturan tetap bisa dipulihkan bila proses dimatikan sistem. */
interface ActiveSessionStore {
    suspend fun save(session: ActiveSession)
    suspend fun load(): ActiveSession?
    suspend fun clear()
}
