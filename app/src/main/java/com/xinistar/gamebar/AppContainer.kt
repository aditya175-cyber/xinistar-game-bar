package com.xinistar.gamebar

import android.content.Context
import androidx.room.Room
import com.xinistar.gamebar.data.local.db.XinistarDatabase
import com.xinistar.gamebar.data.local.prefs.SettingsDataStore
import com.xinistar.gamebar.data.repository.GameRepositoryImpl
import com.xinistar.gamebar.data.repository.SessionRepositoryImpl
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.repository.SessionRepository
import com.xinistar.gamebar.domain.session.GameSessionEngine
import com.xinistar.gamebar.domain.usecase.EnterGameUseCase
import com.xinistar.gamebar.domain.usecase.ExitGameUseCase
import com.xinistar.gamebar.domain.usecase.GetAddableAppsUseCase
import com.xinistar.gamebar.overlay.XinistarOverlayManager
import com.xinistar.gamebar.system.BatteryReader
import com.xinistar.gamebar.system.InMemoryNotificationCounter
import com.xinistar.gamebar.system.PackageManagerAppSource
import com.xinistar.gamebar.system.PermissionChecker
import com.xinistar.gamebar.system.ServiceController
import com.xinistar.gamebar.system.SystemSettingsController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** DI manual (tanpa Hilt) agar footprint kecil. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: XinistarDatabase by lazy {
        Room.databaseBuilder(appContext, XinistarDatabase::class.java, "xinistar.db").build()
    }

    /** Untuk kerja yang harus selesai walau service/layar sudah ditutup (mis. restore pengaturan). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val permissionChecker = PermissionChecker(appContext)
    val settingsStore = SettingsDataStore(appContext)
    val serviceController = ServiceController(appContext)
    val gameRepository: GameRepository by lazy { GameRepositoryImpl(database.gameProfileDao()) }
    val getAddableApps by lazy { GetAddableAppsUseCase(PackageManagerAppSource(appContext), gameRepository) }

    val sessionRepository: SessionRepository by lazy { SessionRepositoryImpl(database.sessionLogDao()) }
    private val systemSettings by lazy { SystemSettingsController(appContext) }
    private val battery by lazy { BatteryReader(appContext) }
    val notificationCounter = InMemoryNotificationCounter()

    fun newSessionEngine() = GameSessionEngine(
        games = gameRepository,
        enterGame = EnterGameUseCase(systemSettings, settingsStore),
        exitGame = ExitGameUseCase(systemSettings, settingsStore, sessionRepository),
        store = settingsStore,
        counter = notificationCounter,
        batteryTemp = battery::temperatureC,
    )

    /** [serviceContext] = service pemilik overlay, agar window ikut siklus hidupnya. */
    fun newOverlayManager(serviceContext: Context) = XinistarOverlayManager(
        serviceContext, systemSettings, battery, notificationCounter, permissionChecker,
    )
}
