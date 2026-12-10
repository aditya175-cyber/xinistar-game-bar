package com.xinistar.gamebar.domain.session

import com.xinistar.gamebar.domain.model.ActiveSession
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.model.InGameState
import com.xinistar.gamebar.domain.repository.ActiveSessionStore
import com.xinistar.gamebar.domain.repository.BlockedNotificationCounter
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.usecase.EnterGameUseCase
import com.xinistar.gamebar.domain.usecase.ExitGameUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * State machine Idle <-> InGame. Hanya menyentuh database saat aplikasi di layar BERGANTI,
 * sehingga polling tiap 2 detik hampir tanpa biaya.
 */
class GameSessionEngine(
    private val games: GameRepository,
    private val enterGame: EnterGameUseCase,
    private val exitGame: ExitGameUseCase,
    private val store: ActiveSessionStore,
    private val counter: BlockedNotificationCounter,
    private val batteryTemp: () -> Float,
) {
    private val mutex = Mutex()
    private var session: ActiveSession? = null
    private var maxTemp = 0f
    private var lastForeground: String? = null

    private val _state = MutableStateFlow<InGameState?>(null)
    /** Non-null selama sesi berjalan; overlay mengikuti ini. */
    val state: StateFlow<InGameState?> = _state.asStateFlow()

    /** Mengadopsi sesi yang tersisa dari proses sebelumnya; poll berikutnya menentukan lanjut atau keluar. */
    suspend fun restoreFromStore() = mutex.withLock {
        val restored = store.load() ?: return@withLock
        session = restored
        lastForeground = restored.packageName
        counter.start() // shortcut: suhu maksimum dan hitungan notifikasi sebelum proses mati tidak ikut pulih
        _state.value = games.getProfile(restored.packageName).toState(restored)
    }

    /** [packageName] null = belum diketahui; tidak mengubah apa pun. */
    suspend fun onForeground(packageName: String?) = mutex.withLock {
        if (session != null) maxTemp = maxOf(maxTemp, batteryTemp())
        if (packageName == null || packageName == lastForeground) return@withLock
        lastForeground = packageName

        session?.let { leave(it) }
        val profile = games.getProfile(packageName)
        if (profile != null && profile.isEnabled) {
            val active = enterGame(profile)
            session = active
            maxTemp = batteryTemp()
            counter.start()
            _state.value = profile.toState(active)
        }
    }

    /** Dipanggil saat service berhenti: pastikan pengaturan pengguna kembali. */
    suspend fun shutdown() = mutex.withLock {
        session?.let { leave(it) }
        lastForeground = null
    }

    private suspend fun leave(active: ActiveSession) {
        session = null
        _state.value = null
        exitGame(active, maxTemp, counter.stop())
    }

    private fun GameProfile?.toState(active: ActiveSession) = InGameState(
        packageName = active.packageName,
        appName = this?.appName ?: active.packageName,
        startTime = active.startTime,
        showGameBar = this?.showGameBar ?: true,
    )
}
