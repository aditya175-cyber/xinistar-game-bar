package com.xinistar.gamebar.data.local.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.xinistar.gamebar.data.local.db.entity.GameProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameProfileDao {
    @Query("SELECT * FROM game_profile ORDER BY appName COLLATE NOCASE")
    fun observeAll(): Flow<List<GameProfileEntity>>

    @Query("SELECT * FROM game_profile WHERE packageName = :packageName")
    suspend fun get(packageName: String): GameProfileEntity?

    @Upsert
    suspend fun upsert(entity: GameProfileEntity)

    @Query("DELETE FROM game_profile WHERE packageName = :packageName")
    suspend fun delete(packageName: String)
}
