package com.xinistar.gamebar.domain.usecase

import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.InstalledApp
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.repository.InstalledAppSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetAddableAppsUseCaseTest {

    private val source = object : InstalledAppSource {
        override suspend fun launchableApps() = listOf(
            InstalledApp("b.tool", "Zip", isGame = false),
            InstalledApp("c.game", "beta", isGame = true),
            InstalledApp("a.game", "Alpha", isGame = true),
            InstalledApp("d.added", "Added", isGame = true),
        )
    }

    private val repo = object : GameRepository {
        override fun observeProfiles(): Flow<List<GameProfile>> = flowOf(listOf(GameProfile("d.added", "Added")))
        override suspend fun getProfile(packageName: String): GameProfile? = null
        override suspend fun upsert(profile: GameProfile) = Unit
        override suspend fun delete(packageName: String) = Unit
    }

    @Test
    fun `menyaring yang sudah ditambahkan lalu mengurutkan gim lebih dulu`() = runTest {
        val result = GetAddableAppsUseCase(source, repo)()
        assertEquals(listOf("a.game", "c.game", "b.tool"), result.map { it.packageName })
    }
}
