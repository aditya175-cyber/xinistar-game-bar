package com.xinistar.gamebar.domain.repository

import com.xinistar.gamebar.domain.model.GameProfile
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun observeProfiles(): Flow<List<GameProfile>>
    suspend fun getProfile(packageName: String): GameProfile?
    suspend fun upsert(profile: GameProfile)
    suspend fun delete(packageName: String)
}
