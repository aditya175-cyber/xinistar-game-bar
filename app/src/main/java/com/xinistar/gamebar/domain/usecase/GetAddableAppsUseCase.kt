package com.xinistar.gamebar.domain.usecase

import com.xinistar.gamebar.domain.model.InstalledApp
import com.xinistar.gamebar.domain.repository.GameRepository
import com.xinistar.gamebar.domain.repository.InstalledAppSource
import kotlinx.coroutines.flow.first

/** Aplikasi terpasang yang belum punya profil; gim di urutan atas, lalu A-Z. */
class GetAddableAppsUseCase(
    private val source: InstalledAppSource,
    private val games: GameRepository,
) {
    suspend operator fun invoke(): List<InstalledApp> {
        val added = games.observeProfiles().first().mapTo(HashSet()) { it.packageName }
        return source.launchableApps()
            .filter { it.packageName !in added }
            .sortedWith(compareByDescending<InstalledApp> { it.isGame }.thenBy { it.label.lowercase() })
    }
}
