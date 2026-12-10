package com.xinistar.gamebar.data.repository

import com.xinistar.gamebar.data.local.db.GameProfileDao
import com.xinistar.gamebar.data.local.db.entity.GameProfileEntity
import com.xinistar.gamebar.domain.model.DndMode
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepositoryImpl(private val dao: GameProfileDao) : GameRepository {
    override fun observeProfiles(): Flow<List<GameProfile>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getProfile(packageName: String): GameProfile? =
        dao.get(packageName)?.toDomain()

    override suspend fun upsert(profile: GameProfile) = dao.upsert(profile.toEntity())

    override suspend fun delete(packageName: String) = dao.delete(packageName)
}

private fun GameProfileEntity.toDomain() = GameProfile(
    packageName, appName, isEnabled, DndMode.fromCode(dndMode),
    targetBrightness, targetMediaVolume, showGameBar,
)

private fun GameProfile.toEntity() = GameProfileEntity(
    packageName, appName, isEnabled, dndMode.code,
    targetBrightness, targetMediaVolume, showGameBar,
)
