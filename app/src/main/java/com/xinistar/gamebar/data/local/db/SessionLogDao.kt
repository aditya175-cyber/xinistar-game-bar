package com.xinistar.gamebar.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.xinistar.gamebar.data.local.db.entity.SessionLogEntity
import kotlinx.coroutines.flow.Flow

/** Hasil agregasi; nama kolom harus sama dengan alias di query. */
data class GameStatsRow(
    val packageName: String,
    val appName: String?,
    val sessions: Int,
    val totalMillis: Long,
    val notifications: Int,
    val avgMaxTemp: Float?,
    val maxTemp: Float?,
)

@Dao
interface SessionLogDao {
    @Insert
    suspend fun insert(entity: SessionLogEntity)

    @Query(
        """
        SELECT s.packageName AS packageName,
               p.appName AS appName,
               COUNT(*) AS sessions,
               SUM(s.endTime - s.startTime) AS totalMillis,
               SUM(s.blockedNotificationsCount) AS notifications,
               AVG(CASE WHEN s.maxBatteryTemp > 0 THEN s.maxBatteryTemp END) AS avgMaxTemp,
               MAX(CASE WHEN s.maxBatteryTemp > 0 THEN s.maxBatteryTemp END) AS maxTemp
        FROM session_log s
        LEFT JOIN game_profile p ON p.packageName = s.packageName
        GROUP BY s.packageName
        ORDER BY totalMillis DESC
        """,
    )
    fun observeStats(): Flow<List<GameStatsRow>>

    @Query("DELETE FROM session_log")
    suspend fun clear()
}
