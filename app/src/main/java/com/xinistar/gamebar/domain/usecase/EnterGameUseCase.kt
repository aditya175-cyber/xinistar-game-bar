package com.xinistar.gamebar.domain.usecase

import com.xinistar.gamebar.domain.model.ActiveSession
import com.xinistar.gamebar.domain.model.GameProfile
import com.xinistar.gamebar.domain.repository.ActiveSessionStore
import com.xinistar.gamebar.domain.repository.SystemSettings

class EnterGameUseCase(
    private val settings: SystemSettings,
    private val store: ActiveSessionStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(profile: GameProfile): ActiveSession {
        val session = ActiveSession(profile.packageName, clock(), settings.capture())
        store.save(session) // simpan snapshot SEBELUM mengubah apa pun
        settings.apply(profile)
        return session
    }
}
