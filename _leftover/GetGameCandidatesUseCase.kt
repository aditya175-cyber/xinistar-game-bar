package com.xinistar.gamebar.domain.usecase

import com.xinistar.gamebar.domain.model.InstalledApp
import com.xinistar.gamebar.domain.repository.GameRepository
import kotlinx.coroutines.flow.first

/** Aplikasi yang belum terdaftar; yang berkategori gim di urutan atas, lalu urut abjad. */
class GetGameCandidatesUseCase(private val repository: GameRepository) {
    suspend operator fun invoke(): List<InstalledApp> {
        val registered = repository.observeProfiles().first().map { it.packageName }.toSet()
        return repository.listInstalledApps()
            .filter { it.packageName !in registered }
            .sortedWith(compareByDescending<InstalledApp> { it.isGame }.thenBy { it.appName.lowercase() })
    }
}
