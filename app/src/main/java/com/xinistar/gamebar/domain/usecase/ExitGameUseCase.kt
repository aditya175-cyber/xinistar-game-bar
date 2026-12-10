package com.xinistar.gamebar.domain.usecase

import com.xinistar.gamebar.domain.model.ActiveSession
import com.xinistar.gamebar.domain.model.SessionLog
import com.xinistar.gamebar.domain.repository.ActiveSessionStore
import com.xinistar.gamebar.domain.repository.SessionRepository
import com.xinistar.gamebar.domain.repository.SystemSettings

class ExitGameUseCase(
    private val settings: SystemSettings,
    private val store: ActiveSessionStore,
    private val sessions: SessionRepository,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend operator fun invoke(session: ActiveSession, maxBatteryTemp: Float, notificationCount: Int) {
        settings.restore(session.snapshot) // yang terpenting dulu; log boleh gagal belakangan
        store.clear()
        sessions.add(
            SessionLog(session.packageName, session.startTime, clock(), maxBatteryTemp, notificationCount),
        )
    }
}
