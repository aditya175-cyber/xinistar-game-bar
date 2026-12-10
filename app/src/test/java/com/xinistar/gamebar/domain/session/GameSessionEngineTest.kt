package com.xinistar.gamebar.domain.session

import com.xinistar.gamebar.domain.model.ActiveSession
import com.xinistar.gamebar.domain.model.InGameState
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.GameStats
import com.xinistar.gamebar.domain.model.SessionLog
import com.xinistar.gamebar.domain.model.SettingsSnapshot
import com.xinistar.gamebar.domain.repository.ActiveSessionStore
import com.xinistar.gamebar.domain.repository.BlockedNotificationCounter
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.repository.SessionRepository
import com.xinistar.gamebar.domain.repository.SystemSettings
import com.xinistar.gamebar.domain.usecase.EnterGameUseCase
import com.xinistar.gamebar.domain.usecase.ExitGameUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameSessionEngineTest {

    private val calls = mutableListOf<String>()
    private val logs = mutableListOf<SessionLog>()
    private var stored: ActiveSession? = null
    private val snapshot = SettingsSnapshot(1, 2, 3, 4)

    private val settings = object : SystemSettings {
        override fun capture() = snapshot
        override fun apply(profile: GameProfile) { calls += "apply:${profile.packageName}" }
        override fun restore(snapshot: SettingsSnapshot) { calls += "restore:$snapshot" }
    }
    private val store = object : ActiveSessionStore {
        override suspend fun save(session: ActiveSession) { stored = session }
        override suspend fun load() = stored
        override suspend fun clear() { stored = null }
    }
    private val sessions = object : SessionRepository {
        override suspend fun add(log: SessionLog) { logs += log }
        override fun observeStats(): Flow<List<GameStats>> = flowOf(emptyList())
        override suspend fun clear() = Unit
    }
    private var countStarts = 0
    private val counter = object : BlockedNotificationCounter {
        override fun start() { countStarts++ }
        override fun stop() = 3
        override fun current() = 3
    }
    private val profiles = mapOf(
        "game.a" to GameProfile("game.a", "A"),
        "game.off" to GameProfile("game.off", "Off", isEnabled = false),
    )
    private val games = object : GameRepository {
        override fun observeProfiles(): Flow<List<GameProfile>> = flowOf(profiles.values.toList())
        override suspend fun getProfile(packageName: String) = profiles[packageName]
        override suspend fun upsert(profile: GameProfile) = Unit
        override suspend fun delete(packageName: String) = Unit
    }
    private val engine = GameSessionEngine(
        games = games,
        enterGame = EnterGameUseCase(settings, store) { 1_000L },
        exitGame = ExitGameUseCase(settings, store, sessions) { 5_000L },
        store = store,
        counter = counter,
        batteryTemp = { 38.5f },
    )

    @Test
    fun `masuk gim aktif menyimpan snapshot lalu menerapkan profil`() = runTest {
        engine.onForeground("game.a")
        assertEquals(listOf("apply:game.a"), calls)
        assertEquals(snapshot, stored?.snapshot)
    }

    @Test
    fun `keluar gim memulihkan pengaturan, mengosongkan penyimpanan, dan mencatat log`() = runTest {
        engine.onForeground("game.a")
        engine.onForeground("home.launcher")
        assertEquals("restore:$snapshot", calls.last())
        assertNull(stored)
        assertEquals(SessionLog("game.a", 1_000L, 5_000L, 38.5f, 3), logs.single())
    }

    @Test
    fun `gim nonaktif, tidak terdaftar, atau paket null tidak mengubah apa pun`() = runTest {
        engine.onForeground("game.off")
        engine.onForeground("random.app")
        engine.onForeground(null)
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun `sesi sisa proses sebelumnya dipulihkan saat pindah ke aplikasi lain`() = runTest {
        stored = ActiveSession("game.a", 1_000L, snapshot)
        engine.restoreFromStore()
        engine.onForeground("home.launcher")
        assertEquals(listOf("restore:$snapshot"), calls)
        assertNull(stored)
    }

    @Test
    fun `shutdown saat bermain memulihkan pengaturan`() = runTest {
        engine.onForeground("game.a")
        engine.shutdown()
        assertEquals("restore:$snapshot", calls.last())
    }

    @Test
    fun `state mengikuti sesi dan menghormati showGameBar`() = runTest {
        engine.onForeground("game.a")
        assertEquals(InGameState("game.a", "A", 1_000L, showGameBar = true), engine.state.value)
        assertEquals(1, countStarts)
        engine.onForeground("home.launcher")
        assertNull(engine.state.value)
    }
}
