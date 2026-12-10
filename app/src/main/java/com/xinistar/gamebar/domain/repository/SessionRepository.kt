package com.xinistar.gamebar.domain.repository

import com.xinistar.gamebar.domain.model.GameStats
import com.xinistar.gamebar.domain.model.SessionLog
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    suspend fun add(log: SessionLog)
    /** Ringkasan per gim, waktu main terlama di atas. */
    fun observeStats(): Flow<List<GameStats>>
    suspend fun clear()
}
