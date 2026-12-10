package com.xinistar.gamebar.data.repository

import com.xinistar.gamebar.data.local.db.SessionLogDao
import com.xinistar.gamebar.data.local.db.entity.SessionLogEntity
import com.xinistar.gamebar.domain.model.GameStats
import com.xinistar.gamebar.domain.model.SessionLog
import com.xinistar.gamebar.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(private val dao: SessionLogDao) : SessionRepository {
    override suspend fun add(log: SessionLog) = dao.insert(
        SessionLogEntity(
            packageName = log.packageName,
            startTime = log.startTime,
            endTime = log.endTime,
            maxBatteryTemp = log.maxBatteryTemp,
            blockedNotificationsCount = log.blockedNotificationsCount,
        ),
    )

    override fun observeStats(): Flow<List<GameStats>> = dao.observeStats().map { rows ->
        rows.map {
            GameStats(
                packageName = it.packageName,
                appName = it.appName ?: it.packageName, // profil sudah dihapus: tampilkan nama paket
                sessions = it.sessions,
                totalMillis = it.totalMillis,
                notifications = it.notifications,
                avgMaxTemp = it.avgMaxTemp,
                maxTemp = it.maxTemp,
            )
        }
    }

    override suspend fun clear() = dao.clear()
}
